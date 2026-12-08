package com.crazyalloy.revival.aero;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Transit Bubble (1.0.0, Aero Gardens): the big transparent sphere that carries one traveller between two Transit
 * Bubble Pads. It moves on a straight line from just above the starting pad to just above the receiving pad, easing
 * in and out ({@link #SPEED} blocks per tick at most, no sudden turns, the camera is left alone). On arrival the
 * traveller is set down on the receiving pad and the bubble bursts. If the traveller gets out on the way, the way is
 * blocked, or the trip takes too long, it bursts where it is and the traveller gets Slow Falling ({@link #burst}).
 * Bubbles are never saved: a bubble that would be unloaded just lets go of its traveller safely.
 */
public class TransitBubble extends Entity {
    private static final EntityDataAccessor<Float> DATA_PROGRESS = SynchedEntityData.defineId(TransitBubble.class, EntityDataSerializers.FLOAT);
    public static final double SPEED = 0.22;
    public static final int MAX_TICKS = 600;
    private Vec3 from = Vec3.ZERO;
    private Vec3 to = Vec3.ZERO;
    private @Nullable BlockPos targetPad;
    private double travelled;
    private boolean arrived;

    public TransitBubble(EntityType<? extends TransitBubble> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    /** Creates a bubble at the pad {@code fromPad}, puts {@code rider} in it and sends it to {@code toPad}. */
    public static TransitBubble launch(ServerLevel level, BlockPos fromPad, BlockPos toPad, Entity rider) {
        TransitBubble bubble = new TransitBubble(AeroEntities.TRANSIT_BUBBLE.get(), level);
        bubble.from = new Vec3(fromPad.getX() + 0.5, fromPad.getY() + 0.3, fromPad.getZ() + 0.5);
        bubble.to = new Vec3(toPad.getX() + 0.5, toPad.getY() + 0.3, toPad.getZ() + 0.5);
        bubble.targetPad = toPad;
        bubble.setPos(bubble.from);
        level.addFreshEntity(bubble);
        rider.startRiding(bubble, true, false);
        level.playSound(null, fromPad, AeroSounds.TRANSIT_BUBBLE_POP.get(), net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 0.7F);
        return bubble;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PROGRESS, 0.0F);
    }

    public float progress() {
        return this.entityData.get(DATA_PROGRESS);
    }

    public Vec3 destination() {
        return this.to;
    }

    public boolean arrived() {
        return this.arrived;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.random.nextInt(2) == 0) {
                this.level().addParticle(ParticleTypes.BUBBLE_POP, this.getX() + (this.random.nextDouble() - 0.5) * 1.4,
                        this.getY() + this.random.nextDouble() * 2.0, this.getZ() + (this.random.nextDouble() - 0.5) * 1.4, 0.0, 0.02, 0.0);
            }
            return;
        }
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        Entity rider = this.getFirstPassenger();
        if (rider == null) {
            this.burst(level, null);
            return;
        }
        double total = this.from.distanceTo(this.to);
        if (total < 0.01 || this.tickCount > MAX_TICKS) {
            this.burst(level, rider);
            return;
        }
        // Ease in over the first 2 blocks and out over the last 2.
        double left = total - this.travelled;
        double step = SPEED * Math.min(1.0, Math.min(0.25 + this.travelled / 2.0, 0.15 + left / 2.0));
        this.travelled = Math.min(total, this.travelled + step);
        Vec3 next = this.from.add(this.to.subtract(this.from).scale(this.travelled / total));
        BlockPos at = BlockPos.containing(next.x, next.y + 1.0, next.z);
        if (this.travelled > 1.5 && left > 1.5 && !level.getBlockState(at).getCollisionShape(level, at).isEmpty()) {
            this.burst(level, rider); // something is in the way
            return;
        }
        this.setPos(next);
        this.entityData.set(DATA_PROGRESS, (float) (this.travelled / total));
        if (this.travelled >= total) {
            this.arrive(level, rider);
        }
    }

    private void arrive(ServerLevel level, Entity rider) {
        this.arrived = true;
        rider.stopRiding();
        Vec3 land = this.targetPad != null ? new Vec3(this.targetPad.getX() + 0.5, this.targetPad.getY() + 0.3, this.targetPad.getZ() + 0.5) : this.to;
        rider.teleportTo(land.x, land.y, land.z);
        rider.setDeltaMovement(Vec3.ZERO);
        rider.resetFallDistance();
        rider.getPersistentData().putLong(TransitPadBlock.COOLDOWN_KEY, level.getGameTime() + TransitPadBlock.COOLDOWN);
        if (this.targetPad != null) {
            rider.getPersistentData().putLong(TransitPadBlock.LANDED_KEY, this.targetPad.asLong());
            rider.getPersistentData().putLong(TransitPadBlock.LANDED_SEEN_KEY, level.getGameTime());
        }
        this.pop(level);
    }

    /** Bursts on the way: the traveller (if any) floats down with Slow Falling. */
    public void burst(ServerLevel level, @Nullable Entity rider) {
        if (rider != null) {
            rider.stopRiding();
            if (rider instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0));
            }
            rider.resetFallDistance();
        }
        this.pop(level);
    }

    private void pop(ServerLevel level) {
        level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.6, 0.9, 0.6, 0.05);
        level.playSound(null, this.blockPosition(), AeroSounds.TRANSIT_BUBBLE_POP.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.2F);
        this.discard();
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.arrived && !this.isRemoved() && this.level() instanceof ServerLevel level) {
            // Got out early (sneaking): the bubble lets go gently.
            if (passenger instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0));
            }
            passenger.resetFallDistance();
            this.pop(level);
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        return this.position().add(0.0, 0.25, 0.0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
