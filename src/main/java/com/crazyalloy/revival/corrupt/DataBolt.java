package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.entity.projectile.CandyProjectile;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Data Bolt (1.0.0, Corrupted Sector): a straight bolt with no gravity, in two looks. A violet <b>data</b> bolt is what
 * a Hungry Archive sends back; a red <b>quarantine</b> bolt is a Quarantine Sentinel's linear shot. Each carries its
 * own fixed damage (from the config when it is fired), whatever the target or what was absorbed, and fizzles after
 * 3 seconds. A sentinel's bolt passes through other sentinels.
 */
public class DataBolt extends CandyProjectile {
    private static final DustParticleOptions VIOLET = new DustParticleOptions(0xb04fff, 1.0F);
    private static final DustParticleOptions RED = new DustParticleOptions(0xff3040, 1.0F);
    private float damage = 4.0F;

    public DataBolt(EntityType<? extends DataBolt> type, Level level) {
        super(type, level);
    }

    public DataBolt(Level level, LivingEntity owner, boolean quarantine, float damage) {
        super(CorruptEntities.DATA_BOLT.get(), owner, level, new ItemStack(quarantine ? CorruptItems.QUARANTINE_BOLT.get() : CorruptItems.DATA_BOLT.get()));
        this.damage = damage;
    }

    public boolean quarantine() {
        return this.getItem().is(CorruptItems.QUARANTINE_BOLT.get());
    }

    @Override
    protected Item getDefaultItem() {
        return CorruptItems.DATA_BOLT.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    protected float damage() {
        return this.damage;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (this.quarantine() && target instanceof QuarantineSentinel) {
            return false;
        }
        return super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
    }

    @Override
    protected SoundEvent impactSound() {
        return SoundEvents.AMETHYST_BLOCK_HIT;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(this.quarantine() ? RED : VIOLET, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        } else if (this.tickCount > 60) {
            this.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("Damage", this.damage);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.damage = input.getFloatOr("Damage", 4.0F);
    }
}
