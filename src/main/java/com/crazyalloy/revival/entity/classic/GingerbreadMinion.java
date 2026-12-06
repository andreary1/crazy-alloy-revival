package com.crazyalloy.revival.entity.classic;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/**
 * Gingerbread Minion (1.0.0, Candy tab): a little gingerbread fighter called by a Gingerbread Cannon shot where it lands.
 * It fights for the player who fired the cannon (its owner): it goes for whatever hurts the owner, whatever the owner
 * attacks, and hostile monsters nearby; it never attacks its owner or anything else that belongs to the owner (other
 * minions, the owner's tamed animals). When there is nothing to fight it follows the owner.
 * <p>
 * Revival numbers (André's text leaves them open): 8 health, 3 damage, crumbles after
 * {@code gingerbreadMinionLifetime} ticks (600 = 30 s by default), at most {@code gingerbreadMinionMax} per player.
 */
public class GingerbreadMinion extends PathfinderMob {
    @Nullable
    private UUID owner;
    private int life;

    public GingerbreadMinion(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner == null ? null : owner.getUUID();
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.owner;
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null || !(this.level() instanceof ServerLevel level)) {
            return null;
        }
        Entity e = level.getEntity(this.owner);
        return e instanceof LivingEntity living ? living : null;
    }

    /** Ticks it has been alive (it crumbles at the configured lifetime). */
    public int life() {
        return this.life;
    }

    /** True for its owner and for anything else that belongs to the owner. */
    public boolean isFriend(@Nullable Entity e) {
        if (e == null || this.owner == null) {
            return false;
        }
        if (e.getUUID().equals(this.owner)) {
            return true;
        }
        if (e instanceof GingerbreadMinion other) {
            return this.owner.equals(other.getOwnerUUID());
        }
        LivingEntity master = this.getOwner();
        return master != null && e instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isOwnedBy(master);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(4, new FollowOwner());
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new DefendOwner());
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !this.isFriend(target) && super.canAttack(target);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(this.isFriend(target) ? null : target);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            this.life++;
            if (this.life >= RevivalConfig.GINGERBREAD_MINION_LIFETIME.get() || (this.owner != null && this.getOwner() == null && this.life > 40)) {
                this.crumble(level);
            }
        }
    }

    /** Falls apart into crumbs (end of its time, or replaced by a newer minion). */
    public void crumble(ServerLevel level) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()),
                this.getX(), this.getY(0.5), this.getZ(), 20, 0.25, 0.35, 0.25, 0.05);
        this.playSound(SoundEvents.PACKED_MUD_BREAK, 0.8F, 1.4F);
        this.discard();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    /** Picks what to fight: whatever hurt the owner, whatever the owner attacked, then the nearest monster. */
    private class DefendOwner extends TargetGoal {
        @Nullable
        private LivingEntity pick;

        DefendOwner() {
            super(GingerbreadMinion.this, false);
            this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            LivingEntity current = GingerbreadMinion.this.getTarget();
            if (current != null && current.isAlive()) {
                return false;
            }
            this.pick = this.choose();
            return this.pick != null;
        }

        @Nullable
        private LivingEntity choose() {
            LivingEntity owner = GingerbreadMinion.this.getOwner();
            if (owner != null) {
                LivingEntity attacker = owner.getLastHurtByMob();
                if (valid(attacker)) {
                    return attacker;
                }
                LivingEntity attacked = owner.getLastHurtMob();
                if (valid(attacked) && owner.tickCount - owner.getLastHurtMobTimestamp() < 200) {
                    return attacked;
                }
            }
            AABB area = GingerbreadMinion.this.getBoundingBox().inflate(12.0, 4.0, 12.0);
            LivingEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (LivingEntity e : GingerbreadMinion.this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e instanceof Enemy && valid(e))) {
                double d = e.distanceToSqr(GingerbreadMinion.this);
                if (d < bestD) {
                    bestD = d;
                    best = e;
                }
            }
            return best;
        }

        private boolean valid(@Nullable LivingEntity e) {
            return e != null && e.isAlive() && e != GingerbreadMinion.this && !GingerbreadMinion.this.isFriend(e)
                    && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
        }

        @Override
        public void start() {
            GingerbreadMinion.this.setTarget(this.pick);
            super.start();
        }
    }

    /** Stays close to its owner when there is nothing to fight. */
    private class FollowOwner extends Goal {
        FollowOwner() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            LivingEntity owner = GingerbreadMinion.this.getOwner();
            return GingerbreadMinion.this.getTarget() == null && owner != null && owner.distanceToSqr(GingerbreadMinion.this) > 16.0;
        }

        @Override
        public void tick() {
            LivingEntity owner = GingerbreadMinion.this.getOwner();
            if (owner != null && GingerbreadMinion.this.tickCount % 10 == 0) {
                GingerbreadMinion.this.getNavigation().moveTo(owner, 1.2);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Life", this.life);
        if (this.owner != null) {
            output.store("Owner", UUIDUtil.CODEC, this.owner);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.life = input.getIntOr("Life", 0);
        this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GINGERBREAD.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GINGERBREAD.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GINGERBREAD.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.PACKED_MUD_STEP, 0.25F, 1.6F);
    }
}
