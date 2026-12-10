package com.crazyalloy.revival.royal;

import com.crazyalloy.revival.config.RevivalConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A mass of condensed cloud thrown by the Cloud King (1.0.0 part 7). It flies in a visible arc (strong gravity, so it
 * can be read and dodged) and bursts where it lands: {@link #DAMAGE} to creatures within {@link #BURST_RADIUS} blocks
 * and a short-lived mist ({@link #MIST_TICKS} ticks) that slows whoever stands in it. It never changes blocks.
 */
public class CloudMass extends ThrowableItemProjectile {
    public static final double GRAVITY = 0.05;
    public static final double BURST_RADIUS = 1.8;
    public static final float MIST_RADIUS = 2.5F;
    public static final int MIST_TICKS = 100;

    public CloudMass(EntityType<? extends CloudMass> type, Level level) {
        super(type, level);
    }

    public CloudMass(Level level, LivingEntity owner, Vec3 at) {
        super(RoyalEntities.CLOUD_MASS.get(), owner, level, new ItemStack(RoyalItems.CLOUD_MASS.get()));
        this.setPos(at);
    }

    @Override
    protected Item getDefaultItem() {
        return RoyalItems.CLOUD_MASS.get();
    }

    @Override
    protected double getDefaultGravity() {
        return GRAVITY;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !CloudKing.isCourt(entity);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (this.level() instanceof ServerLevel level && !this.isRemoved()) {
            this.burst(level);
            this.discard();
        }
    }

    /** Hurts what is round the burst and leaves the mist; returns how many creatures it hurt. */
    public int burst(ServerLevel level) {
        float damage = (float) (CloudKing.MASS_DAMAGE * RevivalConfig.CLOUD_KING_DAMAGE_MULTIPLIER.get());
        int hit = 0;
        Entity owner = this.getOwner();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(this.position(), this.position()).inflate(BURST_RADIUS + 1.0),
                e -> e.isAlive() && !CloudKing.isCourt(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (e.distanceToSqr(this.position()) <= (BURST_RADIUS + 0.8) * (BURST_RADIUS + 0.8)
                    && e.hurtServer(level, this.damageSources().thrown(this, owner), damage)) {
                hit++;
            }
        }
        AreaEffectCloud mist = new AreaEffectCloud(level, this.getX(), this.getY(), this.getZ());
        mist.setRadius(MIST_RADIUS);
        mist.setDuration(MIST_TICKS);
        mist.setWaitTime(0);
        mist.setRadiusPerTick(-MIST_RADIUS / (MIST_TICKS * 2.0F));
        mist.setCustomParticle(ParticleTypes.CLOUD);
        mist.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0));
        if (owner instanceof LivingEntity living) {
            mist.setOwner(living);
        }
        level.addFreshEntity(mist);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 40, 1.0, 0.4, 1.0, 0.06);
        this.playSound(RoyalSounds.CLOUD_MASS_BURST.get(), 1.5F, 0.9F);
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
    }
}
