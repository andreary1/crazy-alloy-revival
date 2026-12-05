package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Giant of the Cloud Dimension (0.9.0): a huge humanoid with yellowish beige skin, short messy brown hair, thick brows,
 * small eyes and a big nose, an open brown sleeveless vest, very dark ragged trousers and bare feet. The only creature
 * of the Cloud Dimension; it appears alone.
 * <p>
 * Neutral, as in the original: it never starts a fight. It walks around with heavy steps and looks at players who come
 * close, but only fights back when it is hurt. Then it roars (action A) and chases whoever hurt it, hitting with a
 * two-handed overhead smash (action B) that throws its target back and up. It calms down if it is not hurt again for
 * {@link #CALM_DOWN_TICKS} ticks or loses its target.
 * <p>
 * Revival choices: health, damage and the smash knockback; drops (leather from the vest, bones); the roar.
 */
public class Giant extends PathfinderMob implements AnimatedMob {
    /** Ticks without being hurt after which an angry giant forgets the fight. */
    public static final int CALM_DOWN_TICKS = 600;

    private final AnimationState roarAnimation = new AnimationState();
    private final AnimationState smashAnimation = new AnimationState();
    private float stance, stanceO;
    private int angryTicks;

    public Giant(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    public static boolean checkSpawnRules(EntityType<Giant> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return (EntitySpawnReason.isSpawner(reason) || level.getBlockState(pos.below()).is(ModBlocks.CLOUD_BLOCK.get()))
                && SpawnRules.chance(reason, random, RevivalConfig.GIANT_SPAWN_CHANCE::get);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        // Only fights back: no goal makes it pick a target by itself.
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void setTarget(LivingEntity target) {
        boolean wasCalm = this.getTarget() == null;
        super.setTarget(target);
        if (target != null && wasCalm && !this.level().isClientSide()) {
            this.angryTicks = 0;
            this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
            this.playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.6F);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        if (target == null) {
            this.angryTicks = 0;
            return;
        }
        this.angryTicks++;
        boolean forgotten = this.tickCount - this.getLastHurtByMobTimestamp() > CALM_DOWN_TICKS && this.angryTicks > CALM_DOWN_TICKS;
        if (!target.isAlive() || forgotten || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
            this.setLastHurtByMob(null);
        }
    }

    /** The two-handed smash: normal melee damage, then the target is thrown back and up. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_ACTION_B);
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            Vec3 look = Vec3.directionFromRotation(0.0F, this.getYRot());
            target.push(look.x * 0.6, 0.45, look.z * 0.6);
            target.hurtMarked = true;
            BlockState ground = level.getBlockState(target.blockPosition().below());
            if (!ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), target.getX(), target.getY() + 0.1, target.getZ(),
                        20, 0.6, 0.05, 0.6, 0.15);
            }
            this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0F, 0.7F);
        }
        return hit;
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
            this.roarAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.smashAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** The roar when it becomes angry. */
    @Override
    public AnimationState actionA() {
        return this.roarAnimation;
    }

    /** Two-handed overhead smash. */
    @Override
    public AnimationState actionB() {
        return this.smashAnimation;
    }

    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.stanceO, this.stance);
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
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("AngryTicks", this.angryTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.angryTicks = input.getIntOr("AngryTicks", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GIANT.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GIANT.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GIANT.death().get();
    }

    /** Heavy steps: you hear a giant before you see it. */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.8F, 0.55F);
    }
}
