package com.crazyalloy.revival.entity.tech;

import com.crazyalloy.revival.block.tech.PlanterBoxBlock;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Gardener Robot (1.0.0, Techville): a low, round, peaceful robot in white and green plates, on wide wheels, with a
 * water tank on its back, a pruning tool on one arm and a watering nozzle on the other, and a simple visor.
 * <ul>
 *   <li>It tends the Planter Boxes of its garden (within {@link #GARDEN_RANGE} blocks): rolls up, examines the plant,
 *   prunes it (action A), then waters the box (action B, splash particles). Watering uses one unit of its tank
 *   ({@link #TANK} units). It only ever changes Planter Boxes.</li>
 *   <li>With an empty tank it looks for water within {@link #WATER_RANGE} blocks, rolls to the edge and refills.</li>
 *   <li>Players can refill it: a Water Bucket fills the tank and it hands back the empty bucket and, as thanks,
 *   Signal Flowers; Bone Meal gets a Wired Sapling or a Signal Flower (revival proposal). One gift every
 *   {@link #GIFT_COOLDOWN} ticks.</li>
 *   <li>In danger (hit, or a monster within 6 blocks) it folds its tools away and rolls off; then goes back to work.</li>
 *   <li>It recharges at Charging Stations (see {@link ServiceRobot}).</li>
 * </ul>
 */
public class GardenerRobot extends ServiceRobot {
    public static final int GARDEN_RANGE = 14;
    public static final int WATER_RANGE = 12;
    public static final int TANK = 6;
    public static final int GIFT_COOLDOWN = 600;
    private int water = TANK;
    private int giftCooldown;
    private int tendCooldown;

    public GardenerRobot(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    public static boolean checkSpawnRules(EntityType<GardenerRobot> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return checkRobotSpawnRules(type, level, reason, pos, random, RevivalConfig.GARDENER_ROBOT_SPAWN_CHANCE::get);
    }

    public int water() {
        return this.water;
    }

    public void setWater(int water) {
        this.water = Math.max(0, Math.min(TANK, water));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5) {
            @Override
            public void start() {
                super.start();
                GardenerRobot.this.setTask(TASK_ALERT);
            }

            @Override
            public void stop() {
                super.stop();
                GardenerRobot.this.setTask(TASK_IDLE);
            }
        });
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Monster.class, 6.0F, 1.0, 1.4) {
            @Override
            public void start() {
                super.start();
                GardenerRobot.this.setTask(TASK_ALERT);
            }

            @Override
            public void stop() {
                super.stop();
                GardenerRobot.this.setTask(TASK_IDLE);
            }
        });
        this.goalSelector.addGoal(3, new DockGoal());
        this.goalSelector.addGoal(4, new RefillGoal());
        this.goalSelector.addGoal(5, new TendGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    /** Prunes and waters a Planter Box of the garden. */
    private class TendGoal extends Goal {
        private BlockPos box;
        private int ticks;
        private int travel;

        TendGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            GardenerRobot self = GardenerRobot.this;
            if (self.water <= 0 || self.tendCooldown > 0 || !(self.level() instanceof ServerLevel level)) {
                return false;
            }
            self.tendCooldown = 60 + self.random.nextInt(60);
            // Dry boxes first, then any box of the garden.
            this.box = self.findPoi(level, ModPoiTypes.PLANTER_BOX, GARDEN_RANGE,
                    s -> s.getBlock() instanceof PlanterBoxBlock && !s.getValue(PlanterBoxBlock.WATERED)).orElse(null);
            return this.box != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.box != null && this.travel < 300;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.travel = 0;
            Vec3 c = Vec3.atBottomCenterOf(this.box.above());
            GardenerRobot.this.getNavigation().moveTo(c.x, c.y, c.z, 0.8);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            GardenerRobot self = GardenerRobot.this;
            if (this.box == null) {
                return;
            }
            self.getLookControl().setLookAt(Vec3.atCenterOf(this.box.above()));
            if (this.ticks > 0) {
                self.getNavigation().stop();
                this.ticks--;
                if (this.ticks == 30) {
                    // Done pruning: now water.
                    self.level().broadcastEntityEvent(self, EVENT_ACTION_B);
                    self.playSound(ModSounds.GARDENER_ROBOT_WATER.get(), 0.6F, 1.0F);
                }
                if (this.ticks < 30 && this.ticks % 6 == 0 && self.level() instanceof ServerLevel level) {
                    Vec3 c = Vec3.atCenterOf(this.box.above());
                    level.sendParticles(ParticleTypes.FALLING_WATER, c.x, c.y + 0.3, c.z, 4, 0.2, 0.1, 0.2, 0.0);
                }
                if (this.ticks == 0) {
                    if (PlanterBoxBlock.water(self.level(), this.box)) {
                        self.water--;
                    }
                    this.box = null;
                }
                return;
            }
            this.travel++;
            Vec3 c = Vec3.atBottomCenterOf(this.box);
            double dx = c.x - self.getX(), dz = c.z - self.getZ();
            if (dx * dx + dz * dz < 2.2 * 2.2 && Math.abs(c.y - self.getY()) < 3.0) {
                this.ticks = 50;
                self.setTask(TASK_WORK);
                self.level().broadcastEntityEvent(self, EVENT_ACTION_A);
                self.playSound(ModSounds.GARDENER_ROBOT_PRUNE.get(), 0.6F, 1.1F);
            } else if (self.getNavigation().isDone()) {
                Vec3 t = Vec3.atBottomCenterOf(this.box.above());
                self.getNavigation().moveTo(t.x, t.y, t.z, 0.8);
            }
        }

        @Override
        public void stop() {
            GardenerRobot.this.setTask(TASK_IDLE);
            this.box = null;
            this.ticks = 0;
        }
    }

    /** With an empty tank: rolls to nearby water and refills. */
    private class RefillGoal extends Goal {
        private BlockPos source;
        private int ticks;
        private int travel;

        RefillGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            GardenerRobot self = GardenerRobot.this;
            if (self.water > 0 || self.random.nextInt(20) != 0) {
                return false;
            }
            this.source = BlockPos.findClosestMatch(self.blockPosition(), WATER_RANGE, 4,
                    p -> self.level().getFluidState(p).is(FluidTags.WATER) && self.level().getFluidState(p).isSource()).map(BlockPos::immutable).orElse(null);
            return this.source != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.source != null && GardenerRobot.this.water <= 0 && this.travel < 300 || this.ticks > 0;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.travel = 0;
            GardenerRobot.this.getNavigation().moveTo(this.source.getX() + 0.5, this.source.getY() + 1, this.source.getZ() + 0.5, 0.9);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            GardenerRobot self = GardenerRobot.this;
            if (this.source == null) {
                return;
            }
            self.getLookControl().setLookAt(Vec3.atCenterOf(this.source));
            if (this.ticks > 0) {
                self.getNavigation().stop();
                if (--this.ticks == 0) {
                    self.water = TANK;
                    self.playSound(SoundEvents.BUCKET_FILL, 0.6F, 1.3F);
                    this.source = null;
                }
                return;
            }
            this.travel++;
            if (self.position().distanceToSqr(Vec3.atCenterOf(this.source)) < 2.8 * 2.8) {
                this.ticks = 30;
                self.setTask(TASK_REFILL);
            } else if (self.getNavigation().isDone()) {
                self.getNavigation().moveTo(this.source.getX() + 0.5, this.source.getY() + 1, this.source.getZ() + 0.5, 0.9);
            }
        }

        @Override
        public void stop() {
            GardenerRobot.this.setTask(TASK_IDLE);
            this.ticks = 0;
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean bucket = stack.is(Items.WATER_BUCKET);
        boolean boneMeal = stack.is(Items.BONE_MEAL);
        if (!bucket && !boneMeal) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel level = (ServerLevel) this.level();
        if (bucket) {
            this.water = TANK;
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            this.playSound(SoundEvents.BUCKET_EMPTY, 0.8F, 1.2F);
        }
        if (this.giftCooldown > 0) {
            if (boneMeal) {
                this.playSound(ModSounds.MAINTENANCE_ROBOT_DENY.get(), 0.6F, 1.3F);
            }
            return InteractionResult.SUCCESS;
        }
        if (boneMeal) {
            stack.consume(1, player);
        }
        ItemStack gift = boneMeal && this.random.nextFloat() < 0.4F ? new ItemStack(ModItems.WIRED_SAPLING.get())
                : new ItemStack(ModItems.SIGNAL_FLOWER.get(), bucket ? 2 : 1);
        this.spawnAtLocation(level, gift, 0.6F);
        this.giftCooldown = GIFT_COOLDOWN;
        this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
        this.playSound(ModSounds.MAINTENANCE_ROBOT_TRADE.get(), 0.7F, 1.4F);
        if (player instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "garden_helper");
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.giftCooldown > 0) {
            this.giftCooldown--;
        }
        if (this.tendCooldown > 0) {
            this.tendCooldown--;
        }
    }

    /** Tools folded away while it flees. */
    @Override
    public float stance(float partialTick) {
        return this.task() == TASK_ALERT ? 1.0F : 0.0F;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Water", this.water);
        output.putInt("GiftCooldown", this.giftCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.water = input.getIntOr("Water", TANK);
        this.giftCooldown = input.getIntOr("GiftCooldown", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GARDENER_ROBOT.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GARDENER_ROBOT.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GARDENER_ROBOT.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
