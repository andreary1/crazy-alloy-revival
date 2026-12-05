package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Living Die: a solid white cube with black pips and sharp corners, no limbs. It moves only by tumbling: it tips
 * over an edge, turns a quarter and lands on the next face with a short thud, so the real movement (exactly one die
 * width per tumble, along one of the four directions) matches the rotation the model shows; between tumbles it rests
 * for a moment and picks a new direction. Once it has a target the rests get much shorter and the thuds come fast,
 * so it can be heard coming from behind a table or a counter.
 * <p>
 * Attack: it leans away from the target (wind-up), hops at it and lands on it with its whole body; after landing it
 * sits still for a clear pause (1.5 s) before moving again. On death it tumbles one last time and comes to rest
 * showing its top face. Revival numbers: 20 health, 5 damage. Always drops one Random Die.
 */
public class LivingDice extends CasinoMonster {
    public static final int PHASE_NONE = 0, PHASE_WINDUP = 1, PHASE_LEAP = 2, PHASE_RECOVER = 3;
    /** Ticks one tumble takes; the die moves {@link #SIZE} blocks during it. */
    public static final int TUMBLE_TICKS = 8;
    public static final float SIZE = 0.875F;
    public static final int WINDUP_TICKS = 10, RECOVER_TICKS = 30, ATTACK_COOLDOWN = 20;
    public static final int REST_IDLE_MIN = 30, REST_IDLE_MAX = 70, REST_CHASE = 3;
    public static final double LEAP_RANGE = 2.6;

    private static final EntityDataAccessor<Byte> DATA_PHASE = SynchedEntityData.defineId(LivingDice.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_ROLLS = SynchedEntityData.defineId(LivingDice.class, EntityDataSerializers.INT);

    private final AnimationState tumbleAnimation = new AnimationState();
    private final AnimationState landAnimation = new AnimationState();
    /** Server: ticks left in the current tumble (0 = resting) and its direction. */
    private int tumbleLeft;
    private Direction tumbleDir = Direction.SOUTH;
    private int rest = 20;
    private int idleTumbles;
    private float lean, leanO;

    public LivingDice(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.STEP_HEIGHT, 0.6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, (byte) PHASE_NONE);
        builder.define(DATA_ROLLS, 0);
    }

    @Override
    public int phase() {
        return this.entityData.get(DATA_PHASE);
    }

    private void setPhase(int phase) {
        this.entityData.set(DATA_PHASE, (byte) phase);
    }

    /** How many tumbles it has made: the model turns the cube a quarter per tumble (it shows a different face). */
    public int rolls() {
        return this.entityData.get(DATA_ROLLS);
    }

    @Override
    public int counter() {
        return this.rolls();
    }

    /** The wind-up lean away from the target, 0 to 1. */
    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.leanO, this.lean);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.leanO = this.lean;
            this.lean = Mth.approach(this.lean, this.phase() == PHASE_WINDUP ? 1.0F : 0.0F, this.phase() == PHASE_WINDUP ? 0.12F : 0.3F);
        }
    }

    public boolean isTumbling() {
        return this.tumbleLeft > 0;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new DiceGoal());
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Starts one tumble in {@code dir}: the body snaps to face it and the die moves one width over the next ticks. */
    public void startTumble(Direction dir) {
        this.tumbleDir = dir;
        this.tumbleLeft = TUMBLE_TICKS;
        float yaw = dir.toYRot();
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.entityData.set(DATA_ROLLS, this.rolls() + 1);
        this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
    }

    /** True when the die can tumble into the next block in {@code dir} (open, or a single step up). */
    private boolean canTumble(Direction dir) {
        BlockPos ahead = BlockPos.containing(this.getX() + dir.getStepX() * SIZE, this.getY() + 0.1, this.getZ() + dir.getStepZ() * SIZE);
        Level level = this.level();
        boolean feet = level.getBlockState(ahead).getCollisionShape(level, ahead).isEmpty();
        boolean head = level.getBlockState(ahead.above()).getCollisionShape(level, ahead.above()).isEmpty();
        boolean floor = !level.getBlockState(ahead.below()).getCollisionShape(level, ahead.below()).isEmpty()
                || !level.getBlockState(ahead.below(2)).getCollisionShape(level, ahead.below(2)).isEmpty();
        return feet ? floor : head && level.getBlockState(ahead.above(2)).getCollisionShape(level, ahead.above(2)).isEmpty();
    }

    private Direction towards(Vec3 to) {
        double dx = to.x - this.getX(), dz = to.z - this.getZ();
        Direction main = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
        Direction other = Math.abs(dx) > Math.abs(dz) ? (dz > 0 ? Direction.SOUTH : Direction.NORTH) : (dx > 0 ? Direction.EAST : Direction.WEST);
        if (this.canTumble(main)) {
            return main;
        }
        if (this.canTumble(other)) {
            return other;
        }
        Direction side = this.random.nextBoolean() ? main.getClockWise() : main.getCounterClockWise();
        return this.canTumble(side) ? side : side.getOpposite();
    }

    /** Tumbling, resting, wandering and the hop attack; there is no pathfinding, only tumbles. */
    private class DiceGoal extends Goal {
        private int ticks;
        private int cooldown;
        private boolean hit;
        private Vec3 leapDir = Vec3.ZERO;

        DiceGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingDice self = LivingDice.this;
            LivingEntity target = self.getTarget();
            boolean chasing = target != null && target.isAlive();
            self.setAggressive(chasing);
            if (this.cooldown > 0) {
                this.cooldown--;
            }
            this.ticks++;
            switch (self.phase()) {
                case PHASE_WINDUP -> {
                    if (this.ticks >= WINDUP_TICKS) {
                        Vec3 to = target != null ? target.position().subtract(self.position()) : self.getLookAngle();
                        Vec3 flat = new Vec3(to.x, 0.0, to.z);
                        this.leapDir = flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize();
                        double reach = Math.min(Math.sqrt(flat.lengthSqr()), LEAP_RANGE + 0.4);
                        self.setDeltaMovement(this.leapDir.x * reach * 0.19, 0.48, this.leapDir.z * reach * 0.19);
                        self.needsSync = true;
                        this.hit = false;
                        this.enter(PHASE_LEAP);
                    }
                }
                case PHASE_LEAP -> {
                    if (!this.hit && target != null && self.level() instanceof ServerLevel level
                            && self.getBoundingBox().inflate(0.25).intersects(target.getBoundingBox())) {
                        this.hit = true;
                        self.doHurtTarget(level, target);
                    }
                    if (this.ticks > 3 && self.onGround() || this.ticks > 30) {
                        // Landing thud: the attack lands now if it has not yet.
                        if (!this.hit && target != null && self.distanceTo(target) < 1.7 && self.level() instanceof ServerLevel level) {
                            this.hit = true;
                            self.doHurtTarget(level, target);
                        }
                        self.landEffects();
                        this.enter(PHASE_RECOVER);
                    }
                }
                case PHASE_RECOVER -> {
                    self.setDeltaMovement(0.0, self.getDeltaMovement().y, 0.0);
                    if (this.ticks >= RECOVER_TICKS) {
                        this.cooldown = ATTACK_COOLDOWN;
                        self.rest = REST_CHASE;
                        this.enter(PHASE_NONE);
                    }
                }
                default -> this.move(self, target, chasing);
            }
        }

        private void move(LivingDice self, LivingEntity target, boolean chasing) {
            if (self.tumbleLeft > 0) {
                return; // the tumble itself is driven by aiStep
            }
            if (chasing) {
                double dist = Math.sqrt(self.distanceToSqr(target.getX(), self.getY(), target.getZ()));
                if (this.cooldown <= 0 && dist <= LEAP_RANGE && Math.abs(target.getY() - self.getY()) < 1.5 && self.onGround()
                        && self.getSensing().hasLineOfSight(target)) {
                    // Wind-up: it turns to face the target and leans away from it.
                    float yaw = (float) (Mth.atan2(target.getZ() - self.getZ(), target.getX() - self.getX()) * Mth.RAD_TO_DEG) - 90.0F;
                    self.setYRot(yaw);
                    self.yBodyRot = yaw;
                    self.yHeadRot = yaw;
                    self.playSound(ModSounds.LIVING_DICE_TUMBLE.get(), 1.0F, 0.6F);
                    this.enter(PHASE_WINDUP);
                    return;
                }
                if (--self.rest <= 0 && self.onGround()) {
                    self.rest = REST_CHASE;
                    self.startTumble(self.towards(target.position()));
                }
            } else if (--self.rest <= 0 && self.onGround()) {
                // Wandering: a few tumbles in one direction, then a longer rest.
                Direction dir = self.idleTumbles > 0 && self.canTumble(self.tumbleDir) ? self.tumbleDir : Direction.Plane.HORIZONTAL.getRandomDirection(self.random);
                if (self.idleTumbles <= 0) {
                    self.idleTumbles = 1 + self.random.nextInt(3);
                }
                if (self.canTumble(dir)) {
                    self.startTumble(dir);
                    self.idleTumbles--;
                    self.rest = self.idleTumbles > 0 ? 6 : REST_IDLE_MIN + self.random.nextInt(REST_IDLE_MAX - REST_IDLE_MIN);
                } else {
                    self.idleTumbles = 0;
                    self.rest = 10;
                }
            }
        }

        private void enter(int phase) {
            setPhase(phase);
            this.ticks = 0;
        }
    }

    private void landEffects() {
        this.playSound(ModSounds.LIVING_DICE_SLAM.get(), 1.2F, 0.8F + this.random.nextFloat() * 0.2F);
        this.level().broadcastEntityEvent(this, EVENT_ACTION_B);
        if (this.level() instanceof ServerLevel level) {
            BlockState ground = level.getBlockState(this.blockPosition().below());
            if (!ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.05, this.getZ(), 10, 0.4, 0.02, 0.4, 0.1);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.tumbleLeft > 0 && this.isAlive()) {
            this.tumbleLeft--;
            if (this.tumbleLeft == 0) {
                // The thud of landing on the next face; louder and higher while it chases.
                this.playSound(ModSounds.LIVING_DICE_TUMBLE.get(), this.isAggressive() ? 0.9F : 0.6F, this.isAggressive() ? 1.15F : 0.9F);
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            }
        }
    }

    @Override
    public void travel(Vec3 input) {
        if (this.tumbleLeft > 0 && this.isAlive()) {
            // Exactly one die width over the tumble, matched to the model's quarter turn.
            double step = SIZE / TUMBLE_TICKS;
            this.setDeltaMovement(this.tumbleDir.getStepX() * step, this.getDeltaMovement().y, this.tumbleDir.getStepZ() * step);
            if (this.horizontalCollision && this.onGround()) {
                this.setDeltaMovement(this.getDeltaMovement().x, 0.42, this.getDeltaMovement().z);
            }
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().x, (this.getDeltaMovement().y - 0.08) * 0.98, this.getDeltaMovement().z);
            return;
        }
        if (this.phase() == PHASE_LEAP) {
            // In the air on its own hop: no air control, plain ballistic flight.
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.98, 1.0, 0.98).add(0.0, -0.08, 0.0));
            return;
        }
        super.travel(Vec3.ZERO);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.tumbleAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.landAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** One tumble (quarter turn over the front edge). */
    @Override
    public AnimationState actionA() {
        return this.tumbleAnimation;
    }

    /** The landing wobble after the hop attack. */
    @Override
    public AnimationState actionB() {
        return this.landAnimation;
    }

    @Override
    public boolean isPushable() {
        return !this.isTumbling() && super.isPushable();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.LIVING_DICE.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LIVING_DICE.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LIVING_DICE.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // The tumble thuds are its steps.
    }
}
