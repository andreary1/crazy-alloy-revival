package com.crazyalloy.revival.entity.tech;

import com.crazyalloy.revival.block.tech.MaintenanceBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModPoiTypes;
import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Maintenance Robot (1.0.0, Techville): a compact service robot in light metal plates with grey joints, a small head
 * with a glowing visor, a claw on its left arm and a welding tool on its right. Normally peaceful.
 * <ul>
 *   <li><b>Inspection</b>: it walks from one maintenance block to the next (Maintenance Panels and Service Lamps within
 *   {@link #WORK_RANGE} blocks), stops in front of it and examines it (visor pattern changes).</li>
 *   <li><b>Repair</b>: if the block is sparking or dark it raises the welder (action A) for {@link #REPAIR_TICKS}
 *   ticks, with sparks and short work sounds, and the block comes back on. It only ever repairs the mod's maintenance
 *   blocks and never changes any other block (config {@code robotRepairs} turns repairs off; it still inspects).</li>
 *   <li><b>Players</b>: it follows a passing player with its head, then goes back to work. Given
 *   {@link #SCRAP_PER_TRADE} Scrap Metal it hands back one simple component (revival proposal).</li>
 *   <li><b>Defence</b>: when hit it takes a defensive stance and strikes back with short tool blows; it calms down
 *   when the attacker is gone for {@link #CALM_TICKS} ticks.</li>
 *   <li>It recharges at Charging Stations (see {@link ServiceRobot}).</li>
 * </ul>
 */
public class MaintenanceRobot extends ServiceRobot {
    public static final int WORK_RANGE = 16;
    public static final int REPAIR_TICKS = 40;
    public static final int INSPECT_TICKS = 50;
    public static final int SCRAP_PER_TRADE = 2;
    public static final int TRADE_COOLDOWN = 60;
    public static final int CALM_TICKS = 300;
    private int tradeCooldown;
    private int inspectCooldown;
    private int lastHurtTick;

    public MaintenanceRobot(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    public static boolean checkSpawnRules(EntityType<MaintenanceRobot> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return checkRobotSpawnRules(type, level, reason, pos, random, RevivalConfig.MAINTENANCE_ROBOT_SPAWN_CHANCE::get);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(2, new DockGoal());
        this.goalSelector.addGoal(3, new ServiceGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** Walks to a maintenance block, inspects it and repairs it if it needs it. */
    private class ServiceGoal extends Goal {
        private BlockPos target;
        private boolean repairing;
        private int ticks;
        private int travel;

        ServiceGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            MaintenanceRobot self = MaintenanceRobot.this;
            if (self.getTarget() != null || self.inspectCooldown > 0 || !(self.level() instanceof ServerLevel level)) {
                return false;
            }
            self.inspectCooldown = 40 + self.random.nextInt(40);
            // Damaged blocks first; otherwise now and then a routine inspection of a working one.
            this.target = repairsEnabled() ? self.findPoi(level, ModPoiTypes.MAINTENANCE, WORK_RANGE, MaintenanceBlock::needsRepair).orElse(null) : null;
            if (this.target == null && self.random.nextInt(3) == 0) {
                this.target = level.getPoiManager().getRandom(h -> h.is(ModPoiTypes.MAINTENANCE), p -> true, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY,
                        self.blockPosition(), WORK_RANGE, self.random).orElse(null);
            }
            return this.target != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && MaintenanceRobot.this.getTarget() == null && this.travel < 300;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.travel = 0;
            this.repairing = false;
            moveNear();
        }

        private void moveNear() {
            Vec3 c = Vec3.atBottomCenterOf(this.target);
            MaintenanceRobot.this.getNavigation().moveTo(c.x, c.y, c.z, 0.9);
        }

        private boolean close() {
            Vec3 c = Vec3.atCenterOf(this.target);
            Vec3 eye = MaintenanceRobot.this.position();
            double dx = c.x - eye.x, dz = c.z - eye.z, dy = c.y - eye.y;
            return dx * dx + dz * dz < 2.6 * 2.6 && dy > -1.5 && dy < 4.5;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            MaintenanceRobot self = MaintenanceRobot.this;
            if (this.target == null) {
                return;  // finished this tick; the selector stops the goal next
            }
            self.getLookControl().setLookAt(Vec3.atCenterOf(this.target));
            if (this.ticks > 0) {
                self.getNavigation().stop();
                if (this.repairing && this.ticks % 8 == 0 && self.level() instanceof ServerLevel level) {
                    Vec3 c = Vec3.atCenterOf(this.target);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 6, 0.25, 0.25, 0.25, 0.08);
                    level.sendParticles(ParticleTypes.SMALL_FLAME, c.x, c.y, c.z, 1, 0.15, 0.15, 0.15, 0.0);
                    self.playSound(ModSounds.MAINTENANCE_ROBOT_WELD.get(), 0.6F, 0.9F + self.random.nextFloat() * 0.3F);
                }
                if (--this.ticks == 0) {
                    if (this.repairing && repairsEnabled()) {
                        MaintenanceBlock.repair(self.level(), this.target);
                    }
                    this.target = null;
                }
                return;
            }
            this.travel++;
            if (close()) {
                BlockState state = self.level().getBlockState(this.target);
                if (!(state.getBlock() instanceof MaintenanceBlock)) {
                    this.target = null;
                    return;
                }
                this.repairing = repairsEnabled() && MaintenanceBlock.needsRepair(state);
                this.ticks = this.repairing ? REPAIR_TICKS : INSPECT_TICKS;
                self.setTask(this.repairing ? TASK_WORK : TASK_INSPECT);
                if (this.repairing) {
                    self.level().broadcastEntityEvent(self, EVENT_ACTION_A);
                } else {
                    self.playSound(ModSounds.MAINTENANCE_ROBOT_SCAN.get(), 0.5F, 1.0F);
                }
            } else if (self.getNavigation().isDone()) {
                if (this.travel > 60 && self.random.nextInt(4) == 0) {
                    this.target = null;
                } else {
                    moveNear();
                }
            }
        }

        @Override
        public void stop() {
            MaintenanceRobot.this.setTask(TASK_IDLE);
            this.target = null;
            this.ticks = 0;
        }
    }

    /** Scrap for a component: Recovered Cable (50%), Circuit Board (35%) or an Empty Energy Cell (15%). */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(ModItems.SCRAP_METAL.get()) || this.getTarget() != null) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (this.tradeCooldown > 0 || stack.getCount() < SCRAP_PER_TRADE && !player.getAbilities().instabuild) {
            this.playSound(ModSounds.MAINTENANCE_ROBOT_DENY.get(), 0.7F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(SCRAP_PER_TRADE);
        }
        this.tradeCooldown = TRADE_COOLDOWN;
        float roll = this.random.nextFloat();
        Item reward = roll < 0.5F ? ModItems.RECOVERED_CABLE.get() : roll < 0.85F ? ModItems.CIRCUIT_BOARD.get() : ModItems.EMPTY_ENERGY_CELL.get();
        this.spawnAtLocation((ServerLevel) this.level(), new ItemStack(reward), 0.8F);
        this.level().broadcastEntityEvent(this, EVENT_ACTION_B);
        this.playSound(ModSounds.MAINTENANCE_ROBOT_TRADE.get(), 0.8F, 1.0F);
        if (player instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "scrap_for_parts");
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) {
            this.lastHurtTick = this.tickCount;
        }
        return hurt;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.tradeCooldown > 0) {
            this.tradeCooldown--;
        }
        if (this.inspectCooldown > 0) {
            this.inspectCooldown--;
        }
        if (this.getTarget() != null) {
            this.setTask(TASK_ALERT);
            if (this.tickCount - this.lastHurtTick > CALM_TICKS || !this.getTarget().isAlive()) {
                this.setTarget(null);
                this.setTask(TASK_IDLE);
            }
        } else if (this.task() == TASK_ALERT) {
            this.setTask(TASK_IDLE);
        }
    }

    /** Combat stance while it has a target (raised tool, lowered head). */
    @Override
    public float stance(float partialTick) {
        return this.task() == TASK_ALERT ? 1.0F : 0.0F;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("TradeCooldown", this.tradeCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.tradeCooldown = input.getIntOr("TradeCooldown", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MAINTENANCE_ROBOT.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MAINTENANCE_ROBOT.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MAINTENANCE_ROBOT.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.15F, 1.8F);
    }
}
