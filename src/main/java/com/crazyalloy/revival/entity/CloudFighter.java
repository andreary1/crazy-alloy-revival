package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Cloud Fighter (0.9.0): an aggressive creature of dense cloud with a muscular chest, raised shoulders, oversized
 * fists and a spinning whirlwind instead of legs. It lives in the Cloud Dimension (and guards the Cloud Arenas) and
 * attacks players it notices.
 * <p>
 * Every attack is telegraphed and followed by a pause, so the fight is about reading it:
 * <ul>
 *   <li><b>Threat</b> (action A, {@link #THREAT_TICKS} ticks): the first time it notices a target it pulls its arms in
 *   and flexes before it moves; the start-of-combat warning.</li>
 *   <li><b>Two-punch combo</b> (action B): right punch, then left punch, each with a short reach and mild knockback.
 *   Then it must <b>recover</b> ({@link #COMBO_RECOVERY} ticks): it stands still, its shoulders and arms lose their
 *   shape and shed puffs of vapour. That is the opening to hit back or step away.</li>
 *   <li><b>Gale punch</b> (action C): from a few blocks away it draws one arm back, compresses its body and darkens
 *   for {@link #GALE_WINDUP} ticks, then releases a short gust in front of it that hurts and pushes. The push is
 *   moderate and much weaker when the target stands near a drop. A longer recovery follows.</li>
 * </ul>
 * It never takes fall damage (it rides its own whirlwind) and keeps to the ground. Revival numbers: 40 health,
 * 5 damage per punch, 7 for the gale. Config: {@code cloudFighterSpawnChance}, {@code cloudFighterGalePunch}.
 */
public class CloudFighter extends Monster implements AnimatedMob {
    public static final int PHASE_NONE = 0, PHASE_THREAT = 1, PHASE_COMBO = 2, PHASE_GALE_WINDUP = 3, PHASE_RECOVER = 4,
            PHASE_DASH_WINDUP = 5, PHASE_DASH = 6, PHASE_WAVE_WINDUP = 7, PHASE_WAVE = 8;
    public static final int THREAT_TICKS = 14, COMBO_TICKS = 20, COMBO_HIT_1 = 6, COMBO_HIT_2 = 13, COMBO_RECOVERY = 30;
    public static final int GALE_WINDUP = 24, GALE_RECOVERY = 40, GALE_COOLDOWN = 160;
    public static final double PUNCH_REACH = 2.4, GALE_RANGE = 7.0;
    /** Horizontal push of a punch and of the gale (before the near-a-drop reduction). */
    public static final double PUNCH_PUSH = 0.35, GALE_PUSH = 1.1;

    private static final EntityDataAccessor<Byte> DATA_PHASE = SynchedEntityData.defineId(CloudFighter.class, EntityDataSerializers.BYTE);

    private final AnimationState threatAnimation = new AnimationState();
    private final AnimationState comboAnimation = new AnimationState();
    private final AnimationState galeAnimation = new AnimationState();
    protected int phaseTicks;
    protected int galeCooldown = 40;
    /** The target the threat gesture was made at (only once per target). */
    private LivingEntity threatened;
    private float loose, looseO, dark, darkO, stance, stanceO;

    public CloudFighter(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    /** On Cloud Blocks in the Cloud Dimension, whatever the light (the sky there is always bright). */
    public static boolean checkSpawnRules(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && (EntitySpawnReason.isSpawner(reason) || level.getBlockState(pos.below()).is(ModBlocks.CLOUD_BLOCK.get()))
                && Mob.checkMobSpawnRules(type, level, reason, pos, random)
                && SpawnRules.chance(reason, random, RevivalConfig.CLOUD_FIGHTER_SPAWN_CHANCE::get);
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

    protected void setPhase(int phase, int ticks) {
        this.entityData.set(DATA_PHASE, (byte) phase);
        this.phaseTicks = ticks;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new FightGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Ticks of the phase that just started; the champion adds its own. */
    protected boolean fightTick(ServerLevel level, LivingEntity target, double dist) {
        return false;
    }

    /** Called every tick of a running phase (after phaseTicks was decremented); the champion handles its own phases. */
    protected void phaseTick(ServerLevel level, LivingEntity target, int phase, int elapsed) {
    }

    /** Called when a phase runs out; returns true if it was handled. */
    protected boolean phaseEnd(ServerLevel level, LivingEntity target, int phase) {
        return false;
    }

    protected int durationOf(int phase) {
        return switch (phase) {
            case PHASE_THREAT -> THREAT_TICKS;
            case PHASE_COMBO -> COMBO_TICKS;
            case PHASE_GALE_WINDUP -> GALE_WINDUP;
            default -> 0;
        };
    }

    /** The phase machine behind every attack. Walking only happens in PHASE_NONE. */
    private class FightGoal extends Goal {
        private int repath;

        FightGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = CloudFighter.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = CloudFighter.this.getTarget();
            boolean valid = target != null && target.isAlive() && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
            return valid || CloudFighter.this.phase() != PHASE_NONE;
        }

        @Override
        public void start() {
            CloudFighter.this.setAggressive(true);
            this.repath = 0;
        }

        @Override
        public void stop() {
            CloudFighter.this.setAggressive(false);
            CloudFighter.this.setPhase(PHASE_NONE, 0);
            CloudFighter.this.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            CloudFighter self = CloudFighter.this;
            if (!(self.level() instanceof ServerLevel level)) {
                return;
            }
            LivingEntity target = self.getTarget();
            int phase = self.phase();
            if (phase != PHASE_NONE) {
                if (target != null && phase != PHASE_DASH) {
                    self.getLookControl().setLookAt(target, 30.0F, 30.0F);
                }
                int elapsed = self.durationOf(phase) - self.phaseTicks + 1;
                self.phaseTicks--;
                if (phase == PHASE_COMBO && (elapsed == COMBO_HIT_1 || elapsed == COMBO_HIT_2)) {
                    self.punch(level, elapsed == COMBO_HIT_1);
                } else if (phase == PHASE_GALE_WINDUP && elapsed % 4 == 0) {
                    Vec3 hand = self.handPos(false);
                    level.sendParticles(ParticleTypes.SMALL_GUST, hand.x, hand.y, hand.z, 2, 0.15, 0.15, 0.15, 0.0);
                } else if (phase == PHASE_RECOVER && self.random.nextInt(3) == 0) {
                    level.sendParticles(ParticleTypes.CLOUD, self.getX(), self.getY() + self.getBbHeight() * 0.8, self.getZ(),
                            2, self.getBbWidth() * 0.5, 0.2, self.getBbWidth() * 0.5, 0.01);
                }
                self.phaseTick(level, target, phase, elapsed);
                if (self.phaseTicks <= 0) {
                    if (!self.phaseEnd(level, target, phase)) {
                        switch (phase) {
                            case PHASE_COMBO -> self.setPhase(PHASE_RECOVER, COMBO_RECOVERY);
                            case PHASE_GALE_WINDUP -> {
                                self.galePunch(level);
                                self.galeCooldown = GALE_COOLDOWN;
                                self.setPhase(PHASE_RECOVER, GALE_RECOVERY);
                            }
                            default -> self.setPhase(PHASE_NONE, 0);
                        }
                    }
                }
                return;
            }
            if (target == null) {
                return;
            }
            self.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (self.threatened != target) {
                self.threatened = target;
                self.getNavigation().stop();
                self.setPhase(PHASE_THREAT, THREAT_TICKS);
                level.broadcastEntityEvent(self, EVENT_ACTION_A);
                self.playSound(SoundEvents.BREEZE_INHALE, 1.0F, 0.7F);
                return;
            }
            double dist = Math.sqrt(self.distanceToSqr(target));
            boolean sees = self.getSensing().hasLineOfSight(target);
            if (sees && self.fightTick(level, target, dist)) {
                return;
            }
            if (sees && dist <= PUNCH_REACH + self.getBbWidth() * 0.5 + target.getBbWidth() * 0.5) {
                self.getNavigation().stop();
                self.setPhase(PHASE_COMBO, COMBO_TICKS);
                level.broadcastEntityEvent(self, EVENT_ACTION_B);
                return;
            }
            if (sees && RevivalConfig.CLOUD_FIGHTER_GALE_PUNCH.get() && self.galeCooldown <= 0 && dist >= 3.5 && dist <= GALE_RANGE) {
                self.getNavigation().stop();
                self.setPhase(PHASE_GALE_WINDUP, GALE_WINDUP);
                level.broadcastEntityEvent(self, EVENT_ACTION_C);
                self.playSound(SoundEvents.BREEZE_CHARGE, 1.2F, 0.6F);
                return;
            }
            if (--this.repath <= 0) {
                this.repath = 4 + self.random.nextInt(5);
                self.getNavigation().moveTo(target, 1.0);
            }
        }
    }

    /** Where a fist is in the world (right or left), roughly. */
    protected Vec3 handPos(boolean right) {
        Vec3 look = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        Vec3 side = new Vec3(-look.z, 0.0, look.x).scale(right ? -0.6 : 0.6).scale(this.getBbWidth());
        return this.position().add(look.scale(this.getBbWidth() * 0.6)).add(side).add(0.0, this.getBbHeight() * 0.6, 0.0);
    }

    /** Runs {@code hit} on every living thing (the target, players, and whatever hurt it) in front of it within range. */
    protected int hitInFront(ServerLevel level, double range, double minDot, Consumer<LivingEntity> hit) {
        Vec3 look = Vec3.directionFromRotation(0.0F, this.getYRot());
        int hits = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range, 1.5, range),
                e -> e != this && e.isAlive() && (e == this.getTarget() || e instanceof Player || e == this.getLastHurtByMob()))) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) {
                continue;
            }
            Vec3 to = e.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            double reach = range + this.getBbWidth() * 0.5 + e.getBbWidth() * 0.5;
            if (to.length() > reach || (to.length() > 0.6 && to.normalize().dot(look) < minDot)) {
                continue;
            }
            hit.accept(e);
            hits++;
        }
        return hits;
    }

    /** One punch of the combo. */
    public int punch(ServerLevel level, boolean right) {
        this.swing(right ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND);
        this.playSound(SoundEvents.BREEZE_SHOOT, 0.8F, right ? 0.8F : 0.9F);
        Vec3 hand = this.handPos(right);
        level.sendParticles(ParticleTypes.CLOUD, hand.x, hand.y, hand.z, 3, 0.1, 0.1, 0.1, 0.02);
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        return this.hitInFront(level, PUNCH_REACH, 0.3, e -> {
            if (this.strike(level, e, damage, PUNCH_PUSH, 0.1)) {
            }
        });
    }

    /** The release of the gale punch: a short gust in a narrow cone. */
    public int galePunch(ServerLevel level) {
        Vec3 look = Vec3.directionFromRotation(0.0F, this.getYRot());
        for (int i = 1; i <= 6; i++) {
            Vec3 p = this.position().add(look.scale(i * 1.1)).add(0.0, this.getBbHeight() * 0.55, 0.0);
            level.sendParticles(ParticleTypes.GUST, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
        }
        this.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.4F, 0.7F);
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) + 2.0F;
        return this.hitInFront(level, GALE_RANGE, 0.75, e -> {
            if (this.strike(level, e, damage, GALE_PUSH, 0.2)) {
            }
        });
    }

    /**
     * Hurts {@code e} and replaces the vanilla knockback of the hit with this creature's own push, so the push is
     * the only knockback and can be weakened near drops. Returns true if the hit landed.
     */
    protected boolean strike(ServerLevel level, LivingEntity e, float damage, double strength, double up) {
        Vec3 before = e.getDeltaMovement();
        if (!e.hurtServer(level, this.damageSources().mobAttack(this), damage)) {
            return false;
        }
        e.setDeltaMovement(before);
        this.push(e, strength, up);
        return true;
    }

    /** Pushes {@code e} away from this creature; much weaker when there is a drop behind it. */
    protected void push(LivingEntity e, double strength, double up) {
        Vec3 dir = e.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
        if (dir.lengthSqr() < 1.0E-4) {
            dir = Vec3.directionFromRotation(0.0F, this.getYRot());
        }
        dir = dir.normalize();
        double factor = nearDrop(e, dir) ? 0.35 : 1.0;
        double s = strength * factor * (1.0 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        e.push(dir.x * s, up * factor, dir.z * s);
        e.hurtMarked = true;
    }

    /** True if within 3 blocks behind {@code e} (along {@code dir}) the ground falls away by more than 3 blocks. */
    public static boolean nearDrop(LivingEntity e, Vec3 dir) {
        Level level = e.level();
        for (int i = 1; i <= 3; i++) {
            BlockPos column = BlockPos.containing(e.getX() + dir.x * i, e.getY() - 0.5, e.getZ() + dir.z * i);
            boolean solid = false;
            for (int d = 0; d < 4 && !solid; d++) {
                solid = !level.getBlockState(column.below(d)).getCollisionShape(level, column.below(d)).isEmpty();
            }
            if (!solid) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.galeCooldown > 0) {
            this.galeCooldown--;
        }
        if (this.getTarget() == null) {
            this.threatened = null;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            int phase = this.phase();
            this.looseO = this.loose;
            this.loose = Mth.approach(this.loose, phase == PHASE_RECOVER ? 1.0F : 0.0F, phase == PHASE_RECOVER ? 0.12F : 0.05F);
            this.darkO = this.dark;
            boolean charging = phase == PHASE_GALE_WINDUP || phase == PHASE_DASH_WINDUP || phase == PHASE_WAVE_WINDUP;
            this.dark = Mth.approach(this.dark, charging ? 1.0F : 0.0F, charging ? 0.06F : 0.15F);
            this.stanceO = this.stance;
            this.stance = Mth.approach(this.stance, this.isAggressive() ? 1.0F : 0.0F, 0.08F);
            // The whirlwind drags a little vapour along the ground; loose clouds shed puffs while it recovers.
            if (this.random.nextInt(4) == 0) {
                this.level().addParticle(ParticleTypes.WHITE_SMOKE, this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                        this.getY() + 0.1, this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth(), 0.0, 0.01, 0.0);
            }
            if (this.loose > 0.5F && this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.CLOUD, this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 1.4,
                        this.getY() + this.getBbHeight() * (0.6 + this.random.nextDouble() * 0.3),
                        this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 1.4, 0.0, 0.02, 0.0);
            }
        }
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.threatAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.comboAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_C) {
            this.galeAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** The threat gesture. */
    @Override
    public AnimationState actionA() {
        return this.threatAnimation;
    }

    /** The two-punch combo. */
    @Override
    public AnimationState actionB() {
        return this.comboAnimation;
    }

    /** The gale punch (wind-up and release). */
    @Override
    public AnimationState actionC() {
        return this.galeAnimation;
    }

    /** How loose its clouds are (recovering after an attack). */
    @Override
    public float extra(float partialTick) {
        return Mth.lerp(partialTick, this.looseO, this.loose);
    }

    /** Darker while it charges a heavy attack. */
    @Override
    public int tint(float partialTick) {
        float d = Mth.lerp(partialTick, this.darkO, this.dark);
        if (d <= 0.0F) {
            return -1;
        }
        return ARGB.colorFromFloat(1.0F, 1.0F - 0.45F * d, 1.0F - 0.4F * d, 1.0F - 0.3F * d);
    }

    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.stanceO, this.stance);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("GaleCooldown", this.galeCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.galeCooldown = input.getIntOr("GaleCooldown", 40);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CLOUD_FIGHTER.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CLOUD_FIGHTER.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CLOUD_FIGHTER.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.BREEZE_SLIDE, 0.15F, 1.3F);
    }
}
