package com.crazyalloy.revival.royal;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Royal Giant (1.0.0 part 7): a hostile Giant of the Cloud King's court, younger and smaller than the King, with the
 * common Giant's proportions in castle clothes: a sky-blue tunic, a broad leather belt with a brass buckle, a padded
 * shoulder guard and plain boots. This first variant is a kitchen giant and fights with a huge wooden kitchen spoon.
 * <p>
 * Its blows are slow and direct: it pulls the spoon back over its shoulder and leans ({@link #PHASE_WINDUP},
 * {@link #WINDUP} ticks, a visible warning), brings it down in front ({@link #REACH} blocks, a {@link #ARC} degree arc),
 * and then needs {@link #RECOVERY} ticks to straighten up. Only found in the Cloud King's Castle (no natural spawns).
 */
public class RoyalGiant extends Monster implements AnimatedMob {
    public static final int PHASE_NONE = 0, PHASE_WINDUP = 1, PHASE_RECOVER = 2;
    public static final int WINDUP = 20, RECOVERY = 30, COOLDOWN = 16;
    public static final double REACH = 3.8, ARC = 70.0, START_DISTANCE = 3.4;
    private static final EntityDataAccessor<Byte> DATA_PHASE = SynchedEntityData.defineId(RoyalGiant.class, EntityDataSerializers.BYTE);

    private final AnimationState swingAnimation = new AnimationState();
    private int phaseTicks;
    private int cooldown;
    private float stance, stanceO;

    public RoyalGiant(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 90.0)
                .add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.21)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(RevivalConfig.ROYAL_GIANT_HEALTH.get());
        }
        data = super.finalizeSpawn(level, difficulty, reason, data);
        this.setHealth(this.getMaxHealth());
        return data;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, (byte) PHASE_NONE);
    }

    @Override
    public int phase() {
        return this.entityData.get(DATA_PHASE);
    }

    private void setPhase(int phase, int ticks) {
        this.entityData.set(DATA_PHASE, (byte) phase);
        this.phaseTicks = ticks;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SpoonGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (CloudKing.isCourt(source.getEntity())) {
            return false;   // the court never fights itself
        }
        return super.hurtServer(level, source, amount);
    }

    /** Starts the wind-up: the spoon goes back over the shoulder. */
    public void startWindup() {
        this.setPhase(PHASE_WINDUP, WINDUP);
        this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
        this.playSound(RoyalSounds.ROYAL_GIANT_SWING.get(), 1.0F, 0.6F);
    }

    /** True if {@code pos} is inside the blow's reach and arc for the giant's current facing. */
    public boolean inReach(Vec3 pos) {
        double dx = pos.x - this.getX(), dz = pos.z - this.getZ();
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d > REACH + 0.4 || pos.y < this.getY() - 1.5 || pos.y > this.getY() + 3.5) {
            return false;
        }
        if (d < 0.8) {
            return true;
        }
        Vec3 f = Vec3.directionFromRotation(0.0F, this.getYRot());
        return (dx * f.x + dz * f.z) / d >= Math.cos(Math.toRadians(ARC / 2));
    }

    /** The spoon comes down in front; returns how many creatures it hurt. */
    public int strike(ServerLevel level) {
        float damage = RevivalConfig.ROYAL_GIANT_DAMAGE.get().floatValue();
        int hit = 0;
        Vec3 f = Vec3.directionFromRotation(0.0F, this.getYRot());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(REACH + 1.0, 2.0, REACH + 1.0),
                e -> e != this && e.isAlive() && !CloudKing.isCourt(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (this.inReach(e.position()) && e.hurtServer(level, this.damageSources().mobAttack(this), damage)) {
                hit++;
                e.push(f.x * 0.5, 0.3, f.z * 0.5);
                e.hurtMarked = true;
            }
        }
        BlockState ground = level.getBlockState(BlockPos.containing(this.getX() + f.x * 2.5, this.getY() - 0.5, this.getZ() + f.z * 2.5));
        if (!ground.isAir()) {
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, ground),
                    this.getX() + f.x * 2.5, this.getY() + 0.1, this.getZ() + f.z * 2.5, 16, 0.5, 0.05, 0.5, 0.15);
        }
        this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0F, 0.75F);
        return hit;
    }

    /** Walk in, wind up, strike, recover. Walking only happens between blows. */
    private class SpoonGoal extends Goal {
        private int repath;

        SpoonGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = RoyalGiant.this.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity t = RoyalGiant.this.getTarget();
            return (t != null && t.isAlive() && !(t instanceof Player p && (p.isCreative() || p.isSpectator())))
                    || RoyalGiant.this.phase() != PHASE_NONE;
        }

        @Override
        public void stop() {
            RoyalGiant.this.getNavigation().stop();
            RoyalGiant.this.setPhase(PHASE_NONE, 0);
            RoyalGiant.this.setAggressive(false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            RoyalGiant g = RoyalGiant.this;
            LivingEntity target = g.getTarget();
            g.setAggressive(true);
            if (!(g.level() instanceof ServerLevel level)) {
                return;
            }
            int phase = g.phase();
            if (phase != PHASE_NONE) {
                g.getNavigation().stop();
                if (--g.phaseTicks <= 0) {
                    if (phase == PHASE_WINDUP) {
                        g.strike(level);
                        g.setPhase(PHASE_RECOVER, RECOVERY);
                    } else {
                        g.setPhase(PHASE_NONE, 0);
                        g.cooldown = COOLDOWN;
                    }
                }
                return;
            }
            if (target == null) {
                return;
            }
            g.getLookControl().setLookAt(target, 20.0F, 20.0F);
            double d = Math.sqrt(Math.pow(target.getX() - g.getX(), 2) + Math.pow(target.getZ() - g.getZ(), 2));
            if (g.cooldown > 0) {
                g.cooldown--;
            }
            if (d <= START_DISTANCE && g.cooldown <= 0 && Math.abs(target.getY() - g.getY()) < 3.0) {
                float yaw = (float) (Mth.atan2(target.getZ() - g.getZ(), target.getX() - g.getX()) * Mth.RAD_TO_DEG) - 90.0F;
                g.setYRot(yaw);
                g.yBodyRot = yaw;
                g.getNavigation().stop();
                g.startWindup();
            } else if (d > 2.4 && --this.repath <= 0) {
                this.repath = 8;
                g.getNavigation().moveTo(target, 1.0);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.stanceO = this.stance;
            this.stance = Mth.approach(this.stance, this.isAggressive() ? 1.0F : 0.0F, 0.06F);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.swingAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** Wind-up, blow and recovery of the spoon, as one animation of WINDUP + RECOVERY ticks. */
    @Override
    public AnimationState actionA() {
        return this.swingAnimation;
    }

    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.stanceO, this.stance);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        return false;   // every hit goes through the telegraphed blow
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public int getMaxHeadYRot() {
        return 40;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return RoyalSounds.ROYAL_GIANT.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return RoyalSounds.ROYAL_GIANT.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return RoyalSounds.ROYAL_GIANT.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.8F, 0.6F);
    }

    /** Creatures in front of the giant now (for tests). */
    public java.util.List<LivingEntity> inFront(ServerLevel level) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(this.blockPosition()).inflate(REACH + 1), e -> e != this && this.inReach(e.position()));
    }
}
