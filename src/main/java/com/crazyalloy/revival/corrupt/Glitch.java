package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Glitch (1.0.0, Corrupted Sector): a narrow humanoid of misaligned segments with long arms and a featureless head,
 * whose body jumps between a few configurations (the model) as if the system could not keep it stable. The real body
 * always keeps its full colours and its shadow.
 * <ol>
 * <li><b>Shift</b>: with a target 3 to 14 blocks away and its cooldown over ({@code glitchBlinkCooldown}, halved
 * while infected), it picks a spot next to the target at most {@code glitchBlinkRange} blocks away, with floor, head
 * room and a line of sight, within {@link #LEASH} blocks of where it appeared (so it stays in the fight area and
 * never lands somewhere without access). Its body compresses for {@link #CHARGE_TICKS} ticks while a sign marks the
 * arrival point on the ground; one or two false images ({@link GlitchEcho}: paler, no ground particles, gone in a
 * moment) appear nearby.</li>
 * <li><b>Strike</b>: right after the shift it has {@link #STRIKE_TICKS} ticks for a close attack.</li>
 * <li><b>Stable</b>: if it misses it stays still and steady for {@link #STABLE_TICKS} ticks, taking 50 % more
 * damage: the opening to counter-attack.</li>
 * </ol>
 * On death its segments lose their connection and vanish in steps. Drops a Distortion Fragment.
 */
public class Glitch extends Monster implements AnimatedMob, VirusHost {
    public static final int CHARGE_TICKS = 20, STRIKE_TICKS = 15, STABLE_TICKS = 40;
    public static final int LEASH = 24;
    public static final int PHASE_NORMAL = 0, PHASE_CHARGE = 1, PHASE_STRIKE = 2, PHASE_STABLE = 3;
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(Glitch.class, EntityDataSerializers.INT);
    private static final DustParticleOptions SIGN = new DustParticleOptions(0xc040ff, 1.4F);
    private final AnimationState blinkAnimation = new AnimationState();
    private int cooldown = 60;
    private int phaseTicks;
    private @Nullable Vec3 destination;
    private @Nullable BlockPos home;

    public Glitch(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    public static boolean checkSpawnRules(EntityType<? extends Monster> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (reason == EntitySpawnReason.NATURAL && random.nextDouble() >= RevivalConfig.GLITCH_SPAWN_CHANCE.get()) {
            return false;
        }
        return Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, PHASE_NORMAL);
    }

    public int glitchPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    private void setGlitchPhase(int phase) {
        this.entityData.set(DATA_PHASE, phase);
        this.phaseTicks = 0;
    }

    public BlockPos home() {
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        return this.home;
    }

    public static int blinkCooldown(boolean infected) {
        int c = RevivalConfig.GLITCH_BLINK_COOLDOWN.get();
        return infected ? c / 2 : c;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        this.home = this.blockPosition();
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false) {
            @Override
            public boolean canUse() {
                return Glitch.this.glitchPhase() == PHASE_NORMAL && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return Glitch.this.glitchPhase() == PHASE_NORMAL && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.glitchPhase() == PHASE_STABLE) {
            amount *= 1.5F;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.phaseTicks++;
        LivingEntity target = this.getTarget();
        switch (this.glitchPhase()) {
            case PHASE_CHARGE -> {
                this.getNavigation().stop();
                if (target != null) {
                    this.getLookControl().setLookAt(target);
                }
                if (this.destination != null && this.phaseTicks % 3 == 0) {
                    // The sign at the arrival point: on the ground, bright (false images never make one).
                    level.sendParticles(SIGN, this.destination.x, this.destination.y + 0.1, this.destination.z, 6, 0.35, 0.02, 0.35, 0.0);
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.destination.x, this.destination.y + 0.2, this.destination.z, 3, 0.2, 0.1, 0.2, 0.02);
                }
                if (this.phaseTicks >= CHARGE_TICKS) {
                    this.shift(level);
                }
            }
            case PHASE_STRIKE -> {
                if (target != null) {
                    this.getLookControl().setLookAt(target);
                    this.getNavigation().moveTo(target, 1.3);
                    if (this.distanceToSqr(target) < 2.6 * 2.6 + target.getBbWidth()) {
                        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                        this.doHurtTarget(level, target);
                        this.setGlitchPhase(PHASE_NORMAL);
                        return;
                    }
                }
                if (this.phaseTicks >= STRIKE_TICKS) {
                    this.setGlitchPhase(PHASE_STABLE);
                    this.getNavigation().stop();
                }
            }
            case PHASE_STABLE -> {
                this.getNavigation().stop();
                if (this.phaseTicks >= STABLE_TICKS) {
                    this.setGlitchPhase(PHASE_NORMAL);
                }
            }
            default -> {
                if (this.cooldown > 0) {
                    this.cooldown--;
                } else if (target != null && target.isAlive()) {
                    double d = this.distanceTo(target);
                    if (d >= 3.0 && d <= 14.0) {
                        Vec3 spot = this.pickDestination(level, target);
                        if (spot != null) {
                            this.startCharge(level, spot);
                        } else {
                            this.cooldown = 20;
                        }
                    }
                }
            }
        }
    }

    private void startCharge(ServerLevel level, Vec3 spot) {
        this.destination = spot;
        this.setGlitchPhase(PHASE_CHARGE);
        this.cooldown = blinkCooldown(this.infected());
        level.broadcastEntityEvent(this, EVENT_ACTION_A);
        this.playSound(CorruptSounds.GLITCH_BLINK.get(), 1.0F, 0.7F);
        int echoes = 1 + this.random.nextInt(2);
        for (int i = 0; i < echoes; i++) {
            Vec3 at = this.position().add(this.random.nextGaussian() * 2.5, 0, this.random.nextGaussian() * 2.5);
            BlockPos floor = BlockPos.containing(at);
            if (standable(level, floor)) {
                GlitchEcho echo = new GlitchEcho(level, at.x, floor.getY(), at.z, this.random.nextFloat() * 360.0F);
                level.addFreshEntity(echo);
            }
        }
    }

    private void shift(ServerLevel level) {
        Vec3 to = this.destination;
        this.destination = null;
        if (to == null) {
            this.setGlitchPhase(PHASE_NORMAL);
            return;
        }
        level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.3, 0.8, 0.3, 0.2);
        this.teleportTo(to.x, to.y, to.z);
        this.getNavigation().stop();
        this.playSound(CorruptSounds.GLITCH_BLINK.get(), 1.0F, 1.3F);
        this.setGlitchPhase(PHASE_STRIKE);
    }

    /** A free, reachable spot beside the target, within the shift range and the leash; null if there is none. */
    public @Nullable Vec3 pickDestination(ServerLevel level, LivingEntity target) {
        int range = RevivalConfig.GLITCH_BLINK_RANGE.get();
        BlockPos h = home();
        for (int attempt = 0; attempt < 12; attempt++) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = 1.8 + this.random.nextDouble() * 1.2;
            Vec3 c = target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            BlockPos p = BlockPos.containing(c);
            for (int dy = 1; dy >= -2; dy--) {
                BlockPos q = p.above(dy);
                if (!standable(level, q)) {
                    continue;
                }
                Vec3 spot = new Vec3(c.x, q.getY(), c.z);
                if (spot.distanceTo(this.position()) > range || Math.abs(q.getY() - target.getBlockY()) > 2
                        || q.distSqr(h) > (double) LEASH * LEASH) {
                    break;
                }
                Vec3 eye = spot.add(0, 1.6, 0);
                if (level.clip(new ClipContext(eye, target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
                    break;
                }
                return spot;
            }
        }
        return null;
    }

    /** Solid floor under {@code feet}, and three free blocks from there up (the Glitch is 2.3 tall). */
    public static boolean standable(Level level, BlockPos feet) {
        BlockPos below = feet.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            BlockPos p = feet.above(i);
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getFluidState(p).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (this.level() instanceof ServerLevel level && this.deathTime % 4 == 0) {
            level.sendParticles(new DustParticleOptions(0x8a3cff, 1.0F), this.getX(), this.getY() + 2.2 - this.deathTime * 0.1, this.getZ(), 5, 0.3, 0.1, 0.3, 0.0);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.blinkAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.blinkAnimation;
    }

    @Override
    public int phase() {
        return this.glitchPhase();
    }

    /** How far the body is compressed before a shift (0 to 1). */
    @Override
    public float stance(float partialTick) {
        return this.glitchPhase() == PHASE_CHARGE ? Mth.clamp((this.phaseTicks + partialTick) / CHARGE_TICKS, 0.0F, 1.0F) : 0.0F;
    }

    /** Death progress 0 to 1 (segments vanish in steps). */
    @Override
    public float extra(float partialTick) {
        return Mth.clamp((this.deathTime + partialTick) / 20.0F, 0.0F, 1.0F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        BlockPos h = home();
        output.putInt("HomeX", h.getX());
        output.putInt("HomeY", h.getY());
        output.putInt("HomeZ", h.getZ());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        var x = input.getInt("HomeX");
        if (x.isPresent()) {
            this.home = new BlockPos(x.get(), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CorruptSounds.GLITCH.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CorruptSounds.GLITCH.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CorruptSounds.GLITCH.death().get();
    }
}
