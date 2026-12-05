package com.crazyalloy.revival.entity.projectile;

import com.crazyalloy.revival.item.ThrowingCardItem;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * A thrown Throwing Card: 4 damage, fast, with a gentle drop (much less gravity than a snowball) and a short white
 * trail; it spins in flight (see the client renderer). On impact it bursts into white bits and bits of its suit's
 * colour with a dry snap.
 */
public class ThrowingCardEntity extends CandyProjectile {
    public static final float DAMAGE = 4.0F;

    public ThrowingCardEntity(EntityType<? extends ThrowingCardEntity> type, Level level) {
        super(type, level);
    }

    public ThrowingCardEntity(ServerLevel level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.THROWING_CARD.get(), owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.THROWING_CARD_SPADES.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.012;
    }

    @Override
    protected float damage() {
        return DAMAGE;
    }

    @Override
    protected SoundEvent impactSound() {
        return ModSounds.THROWING_CARD_HIT.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && !this.isRemoved()) {
            this.level().addParticle(new DustParticleOptions(0xFFFFFF, 0.5F), this.xOld, this.yOld, this.zOld, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (this.level() instanceof ServerLevel level) {
            int color = this.getItem().getItem() instanceof ThrowingCardItem card ? card.suit().color() : 0x1A1A1A;
            level.sendParticles(new DustParticleOptions(color, 0.8F), this.getX(), this.getY(), this.getZ(), 6, 0.1, 0.1, 0.1, 0.0);
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 3, 0.05, 0.05, 0.05, 0.1);
        }
        super.onHit(hitResult);
    }
}
