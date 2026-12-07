package com.crazyalloy.revival.entity.tech;

import com.crazyalloy.revival.block.tech.ChargingStationBlock;
import com.crazyalloy.revival.block.tech.ChargingStationBlockEntity;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.registry.ModPoiTypes;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Shared base of Techville's service robots (1.0.0): the Maintenance Robot and the Gardener Robot. Both run on a
 * battery: it slowly drains while they work, and when it runs low they look for a working Charging Station within
 * {@link #STATION_RANGE} blocks, stand in front of its connector for {@link #DOCK_TICKS} ticks (visor dimmed, the
 * station pulses) and take one unit of its energy. Without a station in reach they just keep working (they never
 * shut down). The current task is synced as {@link #task()} for the model.
 */
public abstract class ServiceRobot extends PathfinderMob implements AnimatedMob {
    public static final int MAX_ENERGY = 2400;
    public static final int LOW_ENERGY = 600;
    public static final int DOCK_TICKS = 100;
    public static final int STATION_RANGE = 24;
    public static final int TASK_IDLE = 0, TASK_INSPECT = 1, TASK_WORK = 2, TASK_DOCKED = 3, TASK_ALERT = 4, TASK_REFILL = 5;
    private static final EntityDataAccessor<Integer> DATA_TASK = SynchedEntityData.defineId(ServiceRobot.class, EntityDataSerializers.INT);

    protected final AnimationState workAnimation = new AnimationState();
    protected final AnimationState secondAnimation = new AnimationState();
    private int energy = MAX_ENERGY;
    private int stationSearchCooldown;

    protected ServiceRobot(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    /** Natural spawns: solid ground with sky light, with the configured chance. */
    public static boolean checkRobotSpawnRules(EntityType<? extends ServiceRobot> type, ServerLevelAccessor level, EntitySpawnReason reason,
                                               BlockPos pos, RandomSource random, java.util.function.Supplier<Double> chance) {
        return level.getBlockState(pos.below()).isSolid() && level.getRawBrightness(pos, 0) > 7
                && com.crazyalloy.revival.entity.SpawnRules.chance(reason, random, chance);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TASK, TASK_IDLE);
    }

    public int task() {
        return this.entityData.get(DATA_TASK);
    }

    public void setTask(int task) {
        this.entityData.set(DATA_TASK, task);
    }

    public int energy() {
        return this.energy;
    }

    public void setEnergy(int energy) {
        this.energy = Math.max(0, Math.min(MAX_ENERGY, energy));
    }

    public boolean docked() {
        return this.task() == TASK_DOCKED;
    }

    @Override
    public int phase() {
        return this.task();
    }

    /** Lights on (visor full brightness) unless docked. */
    @Override
    public float extra(float partialTick) {
        return this.docked() ? 0.0F : 1.0F;
    }

    @Override
    public AnimationState actionA() {
        return this.workAnimation;
    }

    @Override
    public AnimationState actionB() {
        return this.secondAnimation;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.workAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.secondAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!this.docked() && this.energy > 0) {
            this.energy--;
        }
        if (this.stationSearchCooldown > 0) {
            this.stationSearchCooldown--;
        }
    }

    /** Closest point of interest of {@code type} within {@code range} whose block passes {@code test}. */
    protected Optional<BlockPos> findPoi(ServerLevel level, Holder<PoiType> type, int range, java.util.function.Predicate<BlockState> test) {
        return level.getPoiManager().findClosest(h -> h.is(type), p -> test.test(level.getBlockState(p)), this.blockPosition(), range,
                PoiManager.Occupancy.ANY);
    }

    /** Walks to a working Charging Station with energy left and docks there. */
    protected class DockGoal extends Goal {
        private BlockPos station;
        private int ticks;
        private int travel;

        public DockGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            ServiceRobot self = ServiceRobot.this;
            if (self.energy >= LOW_ENERGY || self.stationSearchCooldown > 0 || self.getTarget() != null || !(self.level() instanceof ServerLevel level)) {
                return false;
            }
            self.stationSearchCooldown = 100;
            this.station = self.findPoi(level, ModPoiTypes.CHARGING_STATION, STATION_RANGE, s -> s.getBlock() instanceof ChargingStationBlock
                    && !s.getValue(ChargingStationBlock.BROKEN) && s.getValue(ChargingStationBlock.CHARGE) > 0).orElse(null);
            return this.station != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.station != null && (this.ticks > 0 || this.travel < 400) && ServiceRobot.this.getTarget() == null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.travel = 0;
            Vec3 dock = dockSpot();
            ServiceRobot.this.getNavigation().moveTo(dock.x, dock.y, dock.z, 1.0);
        }

        private Vec3 dockSpot() {
            BlockState state = ServiceRobot.this.level().getBlockState(this.station);
            BlockPos dock = state.getBlock() instanceof ChargingStationBlock ? ChargingStationBlock.dockPos(state, this.station) : this.station;
            return Vec3.atBottomCenterOf(dock);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            ServiceRobot self = ServiceRobot.this;
            if (this.station == null) {
                return;
            }
            self.getLookControl().setLookAt(Vec3.atCenterOf(this.station));
            if (this.ticks > 0) {
                self.getNavigation().stop();
                if (--this.ticks == 0) {
                    self.energy = MAX_ENERGY;
                    self.setTask(TASK_IDLE);
                    this.station = null;
                }
                return;
            }
            this.travel++;
            Vec3 dock = dockSpot();
            double dx = self.getX() - dock.x, dz = self.getZ() - dock.z;
            // Close enough: path nodes next to the station's low plate can end a little short of the dock spot.
            if (dx * dx + dz * dz < 1.5 * 1.5 && Math.abs(self.getY() - dock.y) < 1.0) {
                if (self.level().getBlockEntity(this.station) instanceof ChargingStationBlockEntity be && be.dockRobot(DOCK_TICKS)) {
                    this.ticks = DOCK_TICKS;
                    self.setTask(TASK_DOCKED);
                    self.getNavigation().stop();
                    self.playSound(net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT, 0.5F, 1.8F);
                } else {
                    this.station = null;
                    self.stationSearchCooldown = 400;
                }
            } else if (self.getNavigation().isDone()) {
                self.getNavigation().moveTo(dock.x, dock.y, dock.z, 1.0);
            }
        }

        @Override
        public void stop() {
            if (ServiceRobot.this.docked()) {
                ServiceRobot.this.setTask(TASK_IDLE);
            }
            this.station = null;
            this.ticks = 0;
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Energy", this.energy);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.energy = input.getIntOr("Energy", MAX_ENERGY);
    }

    /** Robots do not despawn: they belong to the place they keep up. */
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    static boolean repairsEnabled() {
        return RevivalConfig.ROBOT_REPAIRS.get();
    }
}
