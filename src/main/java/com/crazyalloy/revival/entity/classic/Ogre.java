package com.crazyalloy.revival.entity.classic;

import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.registry.ModSounds;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Ogre (1.0.0, Mystic tab): a big, hostile, green brute that lives in its own house in the Mystic Grove, together
 * with a donkey. It attacks players on sight; the donkey of the house is never its target (it ignores it, and the
 * donkey cannot provoke it). It does not spawn naturally: only with its house (and from its spawn egg).
 * <p>
 * Revival numbers (André's text leaves them open): 50 health, 8 damage, slow (0.24), hard to push back (0.6). An
 * ogre from a house keeps to its home (it wanders within {@link #HOME_RADIUS} blocks and comes back after a chase).
 */
public class Ogre extends Monster implements AnimatedMob {
    public static final int HOME_RADIUS = 10;

    private final AnimationState smashAnimation = new AnimationState();
    private float stance, stanceO;
    private boolean fromStructure;
    @Nullable
    private BlockPos home;

    public Ogre(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.9));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** The house's donkey (or any donkey, mule or llama) is never a target, even if it bumps into the ogre. */
    @Override
    public boolean canAttack(net.minecraft.world.entity.LivingEntity target) {
        return !(target instanceof AbstractChestedHorse) && super.canAttack(target);
    }

    @Nullable
    public BlockPos home() {
        return this.home;
    }

    public boolean isFromStructure() {
        return this.fromStructure;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.fromStructure && this.home == null) {
            this.home = this.blockPosition();
        }
        if (!this.level().isClientSide() && this.home != null && this.tickCount % 20 == 0) {
            // Keeps to the house while idle; a chase may lead it out, then it walks back.
            if (this.getTarget() == null) {
                this.setHomeTo(this.home, HOME_RADIUS);
            } else {
                this.clearHome();
            }
        }
        if (this.level().isClientSide()) {
            this.stanceO = this.stance;
            this.stance = Mth.approach(this.stance, this.isAggressive() ? 1.0F : 0.0F, 0.08F);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_ACTION_A);
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.playSound(SoundEvents.RAVAGER_ATTACK, 0.9F, 1.1F);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.smashAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** One-armed downward club of the fist. */
    @Override
    public AnimationState actionA() {
        return this.smashAnimation;
    }

    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.stanceO, this.stance);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.fromStructure && super.removeWhenFarAway(distance);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("FromStructure", this.fromStructure);
        if (this.home != null) {
            output.putLong("Home", this.home.asLong());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fromStructure = input.getBooleanOr("FromStructure", false);
        this.home = input.getLong("Home").map(BlockPos::of).orElse(null);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.OGRE.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.OGRE.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.OGRE.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.4F, 1.25F);
    }
}
