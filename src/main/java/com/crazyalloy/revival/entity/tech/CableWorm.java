package com.crazyalloy.revival.entity.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.SpawnRules;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Cable Worm (1.0.0, Scrap Caverns): a long hostile creature that looks like a flexible industrial cable (dark
 * segments with coloured insulation bands) and hides among the cables of the caverns. Its head is a connector with
 * metal jaws round a light that comes on when it wakes.
 * <p>
 * Behaviour (from the brief, revival timings):
 * <ul>
 *   <li><b>Dormant</b>: lies coiled or stretched out, not moving, its light off. Every few seconds a small ripple runs
 *   down its body: the hint that this cable is alive.</li>
 *   <li><b>Waking</b>: a player within {@link #DETECT_RANGE} blocks in sight makes it rear up and show its head
 *   ({@link #WAKE_TICKS} ticks, lit, hissing).</li>
 *   <li><b>Lunge, bite, recoil</b>: within {@link #LUNGE_RANGE} blocks it shoots forward using the length of its
 *   body, bites and pulls back for a moment; further away it slithers closer (always low and visible) and rears
 *   again, briefly, before the next lunge.</li>
 *   <li><b>Discharge</b> (config {@code cableWormDischarge}): after a couple of bites it may stop and build up a
 *   charge: lights run along its segments toward the head for {@link #CHARGE_TICKS} ticks, then a short pulse hurts
 *   everything within {@link #DISCHARGE_RADIUS} blocks. Afterwards it is stunned for {@link #STUN_TICKS} ticks and takes
 *   extra damage.</li>
 *   <li>It gives up once its target is far away and lies down again where it is.</li>
 * </ul>
 * Drops Recovered Cable and, now and then, a Conductive Coil.
 */
public class CableWorm extends Monster implements AnimatedMob {
    public static final int DORMANT = 0, REAR = 1, HUNT = 2, LUNGE = 3, RECOIL = 4, CHARGE = 5, STUNNED = 6;
    public static final double DETECT_RANGE = 6.0;
    public static final double LUNGE_RANGE = 4.5;
    public static final double LOSE_RANGE = 16.0;
    public static final int WAKE_TICKS = 16;
    public static final int REAR_TICKS = 8;
    public static final int LUNGE_TICKS = 12;
    public static final int RECOIL_TICKS = 24;
    public static final int CHARGE_TICKS = 30;
    public static final int STUN_TICKS = 50;
    public static final double DISCHARGE_RADIUS = 2.5;
    public static final float DISCHARGE_DAMAGE = 3.0F;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(CableWorm.class, EntityDataSerializers.INT);

    private final AnimationState biteAnimation = new AnimationState();
    private final AnimationState rippleAnimation = new AnimationState();
    private int stateTicks;
    private int rearFor = WAKE_TICKS;
    private int lungeCooldown;
    private int bites;
    private int lostTicks;
    private boolean bitten;
    private float rise, riseO;

    public CableWorm(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    public static boolean checkSpawnRules(EntityType<CableWorm> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && SpawnRules.chance(reason, random, RevivalConfig.CABLE_WORM_SPAWN_CHANCE::get);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, DORMANT);
    }

    public int state() {
        return this.entityData.get(DATA_STATE);
    }

    public int stateTicks() {
        return this.stateTicks;
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key)) {
            this.stateTicks = 0;
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    private boolean valid(@Nullable LivingEntity t) {
        return t != null && t.isAlive() && !(t instanceof Player p && (p.isCreative() || p.isSpectator())) && this.distanceTo(t) < LOSE_RANGE;
    }

    /** Wakes it (if dormant) and turns it on {@code who}. */
    public void wake(LivingEntity who) {
        this.setTarget(who);
        if (this.state() == DORMANT) {
            this.rearFor = WAKE_TICKS;
            this.setState(REAR);
            this.playSound(ModSounds.CABLE_WORM_WAKE.get(), 0.9F, 1.0F);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.stateTicks++;
        if (this.lungeCooldown > 0) {
            this.lungeCooldown--;
        }
        LivingEntity target = this.getTarget();
        int state = this.state();
        if (state != DORMANT && !valid(target)) {
            this.getNavigation().stop();
            if (++this.lostTicks > 100 || target == null || !target.isAlive()) {
                this.setTarget(null);
                this.lostTicks = 0;
                this.setState(DORMANT);
            }
            return;
        }
        this.lostTicks = 0;
        switch (state) {
            case DORMANT -> {
                this.getNavigation().stop();
                if (this.tickCount % 10 == 0) {
                    Player p = level.getNearestPlayer(this, DETECT_RANGE);
                    if (p != null && valid(p) && this.hasLineOfSight(p)) {
                        this.wake(p);
                    }
                }
                if (this.random.nextInt(90) == 0) {
                    level.broadcastEntityEvent(this, EVENT_ACTION_B);
                }
            }
            case REAR -> {
                this.getNavigation().stop();
                this.faceTarget(target);
                if (this.stateTicks >= this.rearFor) {
                    if (this.distanceTo(target) <= LUNGE_RANGE + 0.5) {
                        this.startLunge(target);
                    } else {
                        this.setState(HUNT);
                    }
                }
            }
            case HUNT -> {
                double d = this.distanceTo(target);
                if (RevivalConfig.CABLE_WORM_DISCHARGE.get() && this.bites >= 2 && d <= 4.0 && this.lungeCooldown <= 0) {
                    this.getNavigation().stop();
                    this.setState(CHARGE);
                    this.playSound(ModSounds.CABLE_WORM_CHARGE.get(), 1.0F, 1.0F);
                } else if (d <= LUNGE_RANGE && this.lungeCooldown <= 0 && this.hasLineOfSight(target)) {
                    this.getNavigation().stop();
                    this.rearFor = REAR_TICKS;
                    this.setState(REAR);
                } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
                    this.getNavigation().moveTo(target, 1.1);
                }
            }
            case LUNGE -> {
                if (!this.bitten && this.getBoundingBox().inflate(0.6).intersects(target.getBoundingBox())) {
                    this.bitten = true;
                    this.doHurtTarget(level, target);
                    this.playSound(ModSounds.CABLE_WORM_BITE.get(), 1.0F, 1.0F);
                    level.broadcastEntityEvent(this, EVENT_ACTION_A);
                    this.startRecoil(target);
                } else if (this.stateTicks >= LUNGE_TICKS) {
                    this.startRecoil(target);
                }
            }
            case RECOIL -> {
                this.getNavigation().stop();
                this.faceTarget(target);
                if (this.stateTicks >= RECOIL_TICKS) {
                    this.setState(HUNT);
                }
            }
            case CHARGE -> {
                this.getNavigation().stop();
                this.faceTarget(target);
                if (this.stateTicks % 6 == 0) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.3, this.getZ(), 3 + this.stateTicks / 6, 0.5, 0.15, 0.5, 0.05);
                }
                if (this.stateTicks >= CHARGE_TICKS) {
                    this.discharge(level);
                    this.bites = 0;
                    this.setState(STUNNED);
                }
            }
            case STUNNED -> {
                this.getNavigation().stop();
                if (this.stateTicks >= STUN_TICKS) {
                    this.lungeCooldown = 20;
                    this.setState(HUNT);
                }
            }
            default -> this.setState(DORMANT);
        }
    }

    private void faceTarget(LivingEntity target) {
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
        float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), want, 12.0F));
        this.yBodyRot = this.getYRot();
    }

    private void startLunge(LivingEntity target) {
        Vec3 d = new Vec3(target.getX() - this.getX(), 0.0, target.getZ() - this.getZ()).normalize();
        this.setDeltaMovement(d.x * 0.85, 0.22, d.z * 0.85);
        this.hurtMarked = true;
        this.bitten = false;
        this.setState(LUNGE);
    }

    private void startRecoil(LivingEntity target) {
        Vec3 d = new Vec3(this.getX() - target.getX(), 0.0, this.getZ() - target.getZ()).normalize();
        this.setDeltaMovement(d.x * 0.45, 0.1, d.z * 0.45);
        this.hurtMarked = true;
        this.lungeCooldown = 30;
        this.bites++;
        this.setState(RECOIL);
    }

    /** The electric pulse at the end of a charge: hurts everything (but other worms) within the radius; returns how many were hit. */
    public int discharge(ServerLevel level) {
        this.playSound(ModSounds.CABLE_WORM_DISCHARGE.get(), 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.3, this.getZ(), 40, 1.3, 0.4, 1.3, 0.2);
        int hit = 0;
        float damage = (float) (DISCHARGE_DAMAGE * RevivalConfig.MOB_DAMAGE_MULTIPLIER.get());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(DISCHARGE_RADIUS),
                e -> e != this && !(e instanceof CableWorm) && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (e.distanceTo(this) <= DISCHARGE_RADIUS + 0.5 && e.hurtServer(level, this.damageSources().lightningBolt(), damage)) {
                hit++;
            }
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.state() == STUNNED) {
            amount *= 1.5F;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity attacker && valid(attacker)) {
            this.wake(attacker);
        }
        return hurt;
    }

    @Override
    public boolean isPushable() {
        return this.state() != DORMANT && super.isPushable();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.stateTicks++;
            this.riseO = this.rise;
            int s = this.state();
            float want = switch (s) {
                case DORMANT -> 0.0F;
                case REAR, CHARGE -> 1.0F;
                case STUNNED -> 0.0F;
                default -> 0.55F;
            };
            this.rise = Mth.approach(this.rise, want, want > this.rise ? 0.12F : 0.08F);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.biteAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.rippleAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.biteAnimation;
    }

    @Override
    public AnimationState actionB() {
        return this.rippleAnimation;
    }

    /** How far the front of the body is raised: 0 lying down, 1 reared up. */
    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.riseO, this.rise);
    }

    /** 0 to 1 through a charge. */
    @Override
    public float extra(float partialTick) {
        return this.state() == CHARGE ? Mth.clamp((this.stateTicks + partialTick) / CHARGE_TICKS, 0.0F, 1.0F) : 0.0F;
    }

    /**
     * Render phase for the model and the lights: 0 dormant (dark), 1 awake (head lit), 2 to 4 charging (the lights run
     * along the body in three steps), 5 stunned (blinking head).
     */
    @Override
    public int phase() {
        return switch (this.state()) {
            case DORMANT -> 0;
            case CHARGE -> 2 + Math.min(2, this.stateTicks * 3 / CHARGE_TICKS);
            case STUNNED -> 5;
            default -> 1;
        };
    }

    /** Whether this worm lies coiled (1) or stretched out (0) while dormant. */
    @Override
    public int counter() {
        return (this.getUUID().hashCode() & 1);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.state() == DORMANT ? null : ModSounds.CABLE_WORM.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CABLE_WORM.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CABLE_WORM.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        return super.doHurtTarget(level, target);
    }
}
