package com.crazyalloy.revival.entity.projectile;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The end of a Cotton Candy Hook's thread (1.0.0). It flies where the player looks; when it touches a block it sticks
 * there and the thread pulls the player to it. Revival choices (André leaves them open): the pull moves the player with
 * normal collision (no passing through walls) at up to {@link #PULL_SPEED} blocks per tick, and ends when the player
 * arrives (within {@link #ARRIVE} blocks), is blocked for half a second, sneaks, uses the hook again, or after
 * {@link #MAX_PULL_TICKS}. On arrival the player is set down on the nearest free spot with ground under it next to the
 * hook (at most two blocks away: the top of a ledge, the floor in front of a wall); when there is none (a hook in a
 * ceiling, a sheer wall) or the pull ends early in mid-air, the player gets a short Slow Falling instead. Fall distance
 * is cleared while pulling and on release, so the pull itself never causes a fall. A thread that touches nothing within the configured range falls slack and is gone. The thread is drawn with
 * pink sugar particles between the player and the hook.
 */
public class CottonCandyHook extends ThrowableItemProjectile {
    public static final double PULL_SPEED = 0.9;
    public static final double ARRIVE = 1.6;
    public static final int MAX_PULL_TICKS = 80;
    private static final EntityDataAccessor<Boolean> DATA_ANCHORED = SynchedEntityData.defineId(CottonCandyHook.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_OWNER = SynchedEntityData.defineId(CottonCandyHook.class, EntityDataSerializers.INT);
    private static final DustParticleOptions THREAD = new DustParticleOptions(0xFFB8E6, 0.6F);

    private Vec3 start = Vec3.ZERO;
    private int pullTicks;
    private int stuckTicks;
    private Vec3 lastOwnerPos = Vec3.ZERO;
    private BlockPos anchorBlock = BlockPos.ZERO;
    private Direction anchorFace = Direction.UP;

    public CottonCandyHook(EntityType<? extends CottonCandyHook> type, Level level) {
        super(type, level);
    }

    public CottonCandyHook(Level level, LivingEntity owner, ItemStack ignored) {
        super(ModEntities.COTTON_CANDY_HOOK.get(), owner, level, new ItemStack(ModItems.COTTON_CANDY_HOOK.get()));
        this.start = owner.getEyePosition();
        this.entityData.set(DATA_OWNER, owner.getId());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANCHORED, false);
        builder.define(DATA_OWNER, -1);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.COTTON_CANDY_HOOK.get();
    }

    public boolean anchored() {
        return this.entityData.get(DATA_ANCHORED);
    }

    @Nullable
    private Entity ownerEntity() {
        int id = this.entityData.get(DATA_OWNER);
        return id < 0 ? null : this.level().getEntity(id);
    }

    @Override
    public void tick() {
        if (this.level().isClientSide()) {
            this.drawThread();
        }
        if (this.anchored()) {
            this.baseTick();
            if (this.level() instanceof ServerLevel level) {
                this.pull(level);
            }
            return;
        }
        super.tick();
        if (!this.level().isClientSide() && !this.isRemoved()) {
            Entity owner = this.getOwner();
            double range = RevivalConfig.COTTON_CANDY_HOOK_RANGE.get();
            if (owner == null || !owner.isAlive() || this.position().distanceTo(this.start) > range || this.tickCount > 100) {
                this.discard(); // the thread falls slack
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (this.level().isClientSide()) {
            return;
        }
        Vec3 at = hit.getLocation();
        this.setPos(at.x, at.y, at.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
        this.entityData.set(DATA_ANCHORED, true);
        this.anchorBlock = hit.getBlockPos();
        this.anchorFace = hit.getDirection();
        this.pullTicks = 0;
        this.stuckTicks = 0;
        Entity owner = this.getOwner();
        this.lastOwnerPos = owner == null ? Vec3.ZERO : owner.position();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.PLAYERS, 0.8F, 1.6F);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        // It only sticks to surfaces: a creature in the way just breaks the thread.
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    private void pull(ServerLevel level) {
        Entity owner = this.getOwner();
        if (!(owner instanceof LivingEntity living) || !living.isAlive() || living.level() != level
                || living.distanceTo(this) > RevivalConfig.COTTON_CANDY_HOOK_RANGE.get() + 8.0) {
            this.discard();
            return;
        }
        this.pullTicks++;
        Vec3 to = this.position().subtract(living.position().add(0.0, living.getBbHeight() * 0.5, 0.0));
        double dist = to.length();
        boolean blocked = false;
        if (this.pullTicks > 4) {
            this.stuckTicks = living.position().distanceTo(this.lastOwnerPos) < 0.05 ? this.stuckTicks + 1 : 0;
            blocked = this.stuckTicks >= 10;
        }
        this.lastOwnerPos = living.position();
        if (dist < ARRIVE || blocked && dist < 3.5) {
            this.arrive(level, living);
            return;
        }
        if (blocked || living.isShiftKeyDown() || this.pullTicks > MAX_PULL_TICKS) {
            this.release(living);
            return;
        }
        Vec3 v = to.normalize().scale(Math.min(PULL_SPEED, 0.25 + dist * 0.35));
        living.setDeltaMovement(v);
        living.resetFallDistance();
        living.hurtMarked = true;
    }

    /** Arrived (or blocked right by the target): stand on a free spot by the hook if there is one, else let go gently. */
    private void arrive(ServerLevel level, LivingEntity owner) {
        BlockPos spot = landing(level, owner);
        if (spot != null) {
            owner.teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
            owner.setDeltaMovement(Vec3.ZERO);
        }
        this.release(owner);
    }

    /**
     * The free spot nearest the player where it can stand, within two blocks of the block in front of the hook: its
     * whole body fits (no block, no fluid) and there is a sturdy block under its feet. Null if there is none.
     */
    @Nullable
    public BlockPos landing(ServerLevel level, LivingEntity owner) {
        BlockPos front = this.anchorBlock.relative(this.anchorFace);
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(front.offset(-2, -2, -2), front.offset(2, 2, 2))) {
            BlockPos below = p.below();
            if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                continue;
            }
            net.minecraft.world.phys.AABB body = owner.getDimensions(owner.getPose()).makeBoundingBox(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            if (!level.noCollision(owner, body) || level.containsAnyLiquid(body)) {
                continue;
            }
            double d = Vec3.atBottomCenterOf(p).distanceToSqr(this.position()) + Vec3.atBottomCenterOf(p).distanceToSqr(owner.position()) * 0.25;
            if (d < bestDist) {
                bestDist = d;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Lets go: the player keeps a little of the speed and no fall distance; in mid-air it floats down (Slow Falling). */
    public void release(LivingEntity owner) {
        owner.setDeltaMovement(owner.getDeltaMovement().scale(0.2));
        owner.resetFallDistance();
        owner.hurtMarked = true;
        if (!owner.onGround() && !owner.isInWater() && !this.level().isClientSide()) {
            owner.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 60, 0, false, false, true));
        }
        this.level().playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.6F, 1.5F);
        this.discard();
    }

    private void drawThread() {
        Entity owner = this.ownerEntity();
        if (owner == null) {
            return;
        }
        Vec3 from = owner.position().add(0.0, owner.getBbHeight() * 0.6, 0.0);
        Vec3 to = this.position();
        int steps = (int) Math.min(24, Math.max(4, from.distanceTo(to) * 1.5));
        for (int i = 1; i < steps; i++) {
            Vec3 p = from.lerp(to, i / (double) steps);
            this.level().addParticle(THREAD, p.x, p.y, p.z, 0.0, 0.0, 0.0);
        }
    }

    /** True if this hook belongs to {@code player}. */
    public boolean ownedBy(Player player) {
        return this.entityData.get(DATA_OWNER) == player.getId() || this.getOwner() == player;
    }
}
