package com.crazyalloy.revival.entity.projectile;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Energy pulse fired by the Security Drone (1.0.0): a slow, straight bolt of red-orange energy that can be dodged or
 * blocked by cover. Damage from the config ({@code securityDroneDamage}). No gravity; it fizzles after 3 seconds.
 */
public class EnergyPulse extends CandyProjectile {
    private static final DustParticleOptions CORE = new DustParticleOptions(0xff4a2a, 1.1F);
    private static final DustParticleOptions GLOW = new DustParticleOptions(0xffb347, 0.7F);

    public EnergyPulse(EntityType<? extends EnergyPulse> type, Level level) {
        super(type, level);
    }

    public EnergyPulse(Level level, LivingEntity owner) {
        super(ModEntities.ENERGY_PULSE.get(), owner, level, new ItemStack(ModItems.ENERGY_PULSE.get()));
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ENERGY_PULSE.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    protected float damage() {
        return RevivalConfig.SECURITY_DRONE_DAMAGE.get().floatValue();
    }

    @Override
    protected SoundEvent impactSound() {
        return SoundEvents.REDSTONE_TORCH_BURNOUT;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(CORE, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            this.level().addParticle(GLOW, this.getX() - this.getDeltaMovement().x * 0.5, this.getY() - this.getDeltaMovement().y * 0.5,
                    this.getZ() - this.getDeltaMovement().z * 0.5, 0.0, 0.0, 0.0);
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            }
        } else if (this.tickCount > 60) {
            this.discard();
        }
    }
}
