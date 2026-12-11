package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.SpawnRules;
import com.crazyalloy.revival.registry.ModTags;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Aero Dolphin (1.0.0, Aero Gardens): a peaceful dolphin that swims through water and, in the Aero Gardens, through
 * the air as if it were water. Blue back, pale belly, cyan lines along the sides.
 * <p>
 * Bond (revival design, "few clear steps"): offer it fish or a Bubble Bloom; each treat raises its trust and it
 * answers with a playful flip and a short loop round you. After {@link RevivalConfig#AERO_DOLPHIN_BOND_TREATS} treats
 * it is bonded to you: it stays round the place you left it, comes over and dips down to your height when you are
 * near, and lets you ride it (use it with an empty hand; only you can).
 * <p>
 * Riding (in the Aero Gardens): look where to go and hold forward; it speeds up gradually and turns smoothly. Jump to
 * rise, look down to dive. Passing through a Suspended Current gives a boost for {@link #BOOST_TICKS} ticks. Flight
 * uses stamina ({@link #DATA_STAMINA}): it comes back quickly in water or in a current and slowly at rest. Below a
 * quarter it slows down and drips water; at zero it glides down to land or water and will not climb again until it
 * has got a third back. Outside the Aero Gardens it is an ordinary water animal: it swims, and can be ridden only
 * while in water.
 */
public class AeroDolphin extends PathfinderMob implements AnimatedMob {
    private static final EntityDataAccessor<Integer> DATA_STAMINA = SynchedEntityData.defineId(AeroDolphin.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BONDED = SynchedEntityData.defineId(AeroDolphin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_EXHAUSTED = SynchedEntityData.defineId(AeroDolphin.class, EntityDataSerializers.BOOLEAN);
    public static final int BOOST_TICKS = 60;
    private static final DustParticleOptions TRAIL = new DustParticleOptions(0xBFF4FF, 0.7F);

    private final AnimationState play = new AnimationState();
    private final boolean flight;
    private @Nullable UUID owner;
    private int trust;
    private int playTicks;
    private @Nullable Player playmate;
    private int boostTicks;
    private float throttle;
    private @Nullable BlockPos home;

    public AeroDolphin(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.flight = AeroGardens.isAero(level);
        if (this.flight) {
            this.moveControl = new FlyingMoveControl(this, 12, true);
            this.setNoGravity(true);
        } else {
            this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.04F, 0.1F, true);
            this.lookControl = new SmoothSwimmingLookControl(this, 10);
        }
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 1.0)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.TEMPT_RANGE, 10.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    public static boolean checkSpawnRules(EntityType<AeroDolphin> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return SpawnRules.chance(reason, random, RevivalConfig.AERO_DOLPHIN_SPAWN_CHANCE)
                && (level.getBlockState(pos).isAir() || level.getFluidState(pos).isSource());
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        if (AeroGardens.isAero(level)) {
            FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
            nav.setCanOpenDoors(false);
            nav.setCanFloat(true);
            return nav;
        }
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STAMINA, 1200);
        builder.define(DATA_BONDED, false);
        builder.define(DATA_EXHAUSTED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PlayGoal());
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.1, AeroDolphin::isTreat, false, 2.5));
        this.goalSelector.addGoal(3, new GreetOwnerGoal());
        if (AeroGardens.isAero(this.level())) {
            this.goalSelector.addGoal(5, new AeroWanderGoal());
        } else {
            this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
            this.goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1.0, 10));
        }
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public static boolean isTreat(ItemStack stack) {
        return stack.is(ModTags.Items.AERO_DOLPHIN_FOOD);
    }

    // ============================================================ state
    public boolean flightAllowed() {
        return this.flight;
    }

    public int stamina() {
        return this.entityData.get(DATA_STAMINA);
    }

    public void setStamina(int value) {
        this.entityData.set(DATA_STAMINA, Mth.clamp(value, 0, maxStamina()));
        if (value <= 0) {
            this.entityData.set(DATA_EXHAUSTED, true);
        } else if (this.exhausted() && value >= maxStamina() / 3) {
            this.entityData.set(DATA_EXHAUSTED, false);
        }
    }

    public static int maxStamina() {
        return RevivalConfig.AERO_DOLPHIN_STAMINA.get();
    }

    public boolean exhausted() {
        return this.entityData.get(DATA_EXHAUSTED);
    }

    public boolean tired() {
        return this.exhausted() || this.stamina() < maxStamina() / 4;
    }

    public boolean bonded() {
        return this.entityData.get(DATA_BONDED);
    }

    public @Nullable UUID owner() {
        return this.owner;
    }

    public int trust() {
        return this.trust;
    }

    public int boostTicks() {
        return this.boostTicks;
    }

    public boolean isOwner(Player player) {
        return this.owner != null && this.owner.equals(player.getUUID());
    }

    public void bond(Player player) {
        this.owner = player.getUUID();
        this.entityData.set(DATA_BONDED, true);
        this.home = this.blockPosition();
        this.setPersistenceRequired();
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.6, this.getZ(), 7, 0.5, 0.3, 0.5, 0.0);
        }
        player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.aero_dolphin.bonded"));
        AeroGardens.award(player, "aero_dolphin_bond");
    }

    /** True while inside water or a Suspended Current (where stamina comes back quickly). */
    public boolean inWaterOrCurrent() {
        if (this.isInWater()) {
            return true;
        }
        AABB box = this.getBoundingBox();
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (this.level().getBlockState(p).is(AeroBlocks.SUSPENDED_CURRENT.get())) {
                return true;
            }
        }
        return false;
    }

    /** Called by a Suspended Current the dolphin is in. */
    public void onCurrent(Direction flow) {
        this.boostTicks = BOOST_TICKS;
        Vec3 v = this.getDeltaMovement();
        Vec3 dir = new Vec3(flow.getStepX(), flow.getStepY(), flow.getStepZ());
        if (this.isVehicle()) {
            // An extra shove along the flow on top of the rider's input.
            if (v.dot(dir) < AeroCurrentBlock.MAX_SPEED * 1.4) {
                this.setDeltaMovement(v.add(dir.scale(0.05)));
            }
        } else {
            this.setDeltaMovement(AeroCurrentBlock.pushed(v, flow));
        }
        this.resetFallDistance();
    }

    // ============================================================ interaction
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isTreat(stack)) {
            if (!this.level().isClientSide()) {
                stack.consume(1, player);
                feed(player);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.isEmpty() && this.bonded() && !this.isVehicle()) {
            if (!this.isOwner(player)) {
                if (!this.level().isClientSide()) {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.aero_dolphin.not_yours"));
                }
                return InteractionResult.SUCCESS;
            }
            if (!this.flight && !this.isInWater()) {
                if (!this.level().isClientSide()) {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.aero_dolphin.needs_water"));
                }
                return InteractionResult.SUCCESS;
            }
            if (!this.level().isClientSide()) {
                this.getNavigation().stop();
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    /** One treat: more trust (and the bond once there is enough), a flip and a loop round the giver. */
    public void feed(Player player) {
        this.heal(4.0F);
        this.setStamina(this.stamina() + maxStamina() / 4);
        this.playmate = player;
        this.playTicks = 50;
        this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
        this.playSound(AeroSounds.AERO_DOLPHIN_PLAY.get(), 1.0F, 1.0F);
        if (!this.bonded()) {
            this.trust++;
            if (this.trust >= RevivalConfig.AERO_DOLPHIN_BOND_TREATS.get()) {
                this.bond(player);
            } else if (this.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.6, this.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.aero_dolphin.trust", this.trust,
                        RevivalConfig.AERO_DOLPHIN_BOND_TREATS.get()));
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.play.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    // ============================================================ riding
    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player && steerable(this.level().isClientSide(), this.bonded(), this.isOwner(player))
                ? player : super.getControllingPassenger();
    }

    /**
     * Whether a player riding the dolphin steers it. Ridden movement is simulated by the rider's own client, but the
     * owner's UUID is kept only on the server: checking it on the client made the dolphin refuse its rider there, so
     * the client never moved it and the server (which waits for the rider's client) kept it still. The client trusts
     * the synced bond instead; only the owner can mount it in the first place, and the server still checks the owner.
     */
    public static boolean steerable(boolean clientSide, boolean bonded, boolean riderIsOwner) {
        return clientSide ? bonded : riderIsOwner;
    }

    @Override
    public boolean isFlyingVehicle() {
        return this.flight;
    }

    @Override
    protected Vec3 getRiddenInput(Player controller, Vec3 selfInput) {
        float target = controller.zza > 0.0F ? 1.0F : controller.zza < 0.0F ? 0.4F : 0.0F;
        this.throttle += Mth.clamp(target - this.throttle, -0.06F, 0.035F);
        if (!this.flight && !this.isInWater()) {
            return Vec3.ZERO;
        }
        float pitch = controller.getXRot() * Mth.DEG_TO_RAD;
        float forward = Mth.cos(pitch);
        float up = -Mth.sin(pitch);
        if (controller.zza < 0.0F) {
            forward = -forward;
            up = -up;
        }
        Vec3 in = new Vec3(controller.xxa * 0.4F, up, forward).scale(this.throttle);
        if (controller.isJumping()) {
            in = in.add(0.0, 0.6, 0.0);
        }
        if (this.flight && this.exhausted() && !this.inWaterOrCurrent()) {
            // Out of breath: a controlled glide down, forward at half speed, no climbing.
            in = new Vec3(in.x * 0.5, -0.45, in.z * 0.5);
        }
        return in.length() > 1.0 ? in.normalize() : in;
    }

    @Override
    protected float getRiddenSpeed(Player controller) {
        float speed = (float) this.getAttributeValue(Attributes.FLYING_SPEED) * 0.1F;
        if (this.boostTicks > 0) {
            speed *= 1.7F;
        }
        if (this.tired()) {
            speed *= 0.6F;
        }
        return speed;
    }

    @Override
    protected void tickRidden(Player controller, Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        float yRot = this.getYRot();
        yRot += Mth.wrapDegrees(controller.getYRot() - yRot) * 0.12F;
        this.setRot(yRot, controller.getXRot() * 0.4F);
        this.yRotO = this.yBodyRot = this.yHeadRot = yRot;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.flight) {
            float speed = this.isVehicle() && this.getControllingPassenger() instanceof Player ? this.getSpeed()
                    : (float) this.getAttributeValue(Attributes.FLYING_SPEED) * 0.12F;
            this.travelFlying(input, speed * 1.6F, speed, speed);
        } else if (this.isVehicle() && this.isInWater()) {
            this.moveRelative(this.getSpeed() * 1.5F, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        } else {
            super.travel(input);
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (this.flight) {
            Vec3 below = super.getDismountLocationForPassenger(passenger);
            return below;
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    // ============================================================ ticking
    @Override
    public void tick() {
        super.tick();
        if (this.boostTicks > 0) {
            this.boostTicks--;
        }
        if (this.level().isClientSide()) {
            Vec3 v = this.getDeltaMovement();
            if (v.lengthSqr() > 0.01 && this.random.nextInt(2) == 0) {
                // A thin trail of little bubbles behind it, fading out.
                Vec3 back = this.position().subtract(v.normalize().scale(0.8));
                this.level().addParticle(this.random.nextInt(3) == 0 ? ParticleTypes.BUBBLE_POP : TRAIL,
                        back.x + (this.random.nextDouble() - 0.5) * 0.3, back.y + 0.3, back.z + (this.random.nextDouble() - 0.5) * 0.3, 0.0, 0.0, 0.0);
            }
            if (this.tired() && this.random.nextInt(6) == 0) {
                this.level().addParticle(ParticleTypes.FALLING_WATER, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            }
            return;
        }
        this.tickStamina();
        if (this.playTicks > 0) {
            this.playTicks--;
        }
        if (!this.flight && !this.isInWater() && this.onGround() && this.random.nextInt(20) == 0) {
            // Out of water outside the gardens it flops toward somewhere better.
            this.setDeltaMovement(this.getDeltaMovement().add((this.random.nextFloat() - 0.5) * 0.4, 0.35, (this.random.nextFloat() - 0.5) * 0.4));
        }
    }

    private void tickStamina() {
        int s = this.stamina();
        boolean ridden = this.isVehicle();
        if (this.inWaterOrCurrent()) {
            s += 10;
        } else if (ridden && this.flight && !this.onGround()) {
            s -= 1;
        } else if (!ridden) {
            s += 2;
        }
        boolean wasTired = this.tired();
        this.setStamina(s);
        if (!wasTired && this.tired()) {
            this.playSound(AeroSounds.AERO_DOLPHIN_TIRED.get(), 0.8F, 0.9F);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.bonded() && super.removeWhenFarAway(distance);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    // ============================================================ save
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Stamina", this.stamina());
        output.putInt("Trust", this.trust);
        if (this.owner != null) {
            output.store("Owner", UUIDUtil.CODEC, this.owner);
        }
        if (this.home != null) {
            output.store("Home", BlockPos.CODEC, this.home);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_STAMINA, input.getIntOr("Stamina", 1200));
        this.trust = input.getIntOr("Trust", 0);
        this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.entityData.set(DATA_BONDED, this.owner != null);
        this.home = input.read("Home", BlockPos.CODEC).orElse(null);
    }

    // ============================================================ animation and sounds
    @Override
    public AnimationState actionA() {
        return this.play;
    }

    /** Flight effort for the model: 1 while boosting, lower when tired. */
    @Override
    public float stance(float partialTick) {
        return this.boostTicks > 0 ? 1.0F : this.tired() ? 0.0F : 0.5F;
    }

    @Override
    public float extra(float partialTick) {
        return this.tired() ? 1.0F : 0.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AeroSounds.AERO_DOLPHIN.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return AeroSounds.AERO_DOLPHIN.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AeroSounds.AERO_DOLPHIN.death().get();
    }

    // ============================================================ goals
    /** After a treat: a quick loop round the player who gave it. */
    private class PlayGoal extends Goal {
        private float angle;

        PlayGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return playTicks > 0 && playmate != null && playmate.isAlive() && !isVehicle();
        }

        @Override
        public void start() {
            this.angle = (float) Math.atan2(getZ() - playmate.getZ(), getX() - playmate.getX());
        }

        @Override
        public void tick() {
            this.angle += 0.18F;
            double r = 2.5;
            double y = flight ? playmate.getY() + 1.2 + Mth.sin(this.angle * 2.0F) * 0.6 : playmate.getY();
            getMoveControl().setWantedPosition(playmate.getX() + Mth.cos(this.angle) * r, y, playmate.getZ() + Mth.sin(this.angle) * r, 1.4);
        }
    }

    /** A bonded dolphin comes to its owner and dips to their height; otherwise it stays round its home. */
    private class GreetOwnerGoal extends Goal {
        private @Nullable Player target;

        GreetOwnerGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!bonded() || isVehicle() || owner == null) {
                return false;
            }
            Player p = level().getPlayerByUUID(owner);
            if (p != null && p.distanceToSqr(AeroDolphin.this) < 14 * 14 && p.distanceToSqr(AeroDolphin.this) > 3.5 * 3.5) {
                this.target = p;
                return true;
            }
            if (home != null && home.distSqr(blockPosition()) > 12 * 12 && random.nextInt(20) == 0) {
                this.target = null;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return !getNavigation().isDone() && !isVehicle();
        }

        @Override
        public void start() {
            if (this.target != null) {
                Vec3 front = this.target.position().add(this.target.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(2.5));
                getNavigation().moveTo(front.x, this.target.getY() + 0.2, front.z, 1.2);
            } else if (home != null) {
                getNavigation().moveTo(home.getX() + 0.5, home.getY() + 1.0, home.getZ() + 0.5, 1.0);
            }
        }
    }

    /** Free swimming through the air of the gardens: up and down between the fields, the trees and the water. */
    private class AeroWanderGoal extends Goal {
        AeroWanderGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !isVehicle() && getNavigation().isDone() && random.nextInt(10) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !getNavigation().isDone() && !isVehicle();
        }

        @Override
        public void start() {
            BlockPos centre = bonded() && home != null ? home : blockPosition();
            for (int i = 0; i < 8; i++) {
                int x = centre.getX() + random.nextInt(33) - 16, z = centre.getZ() + random.nextInt(33) - 16;
                int ground = level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                BlockPos surface = new BlockPos(x, ground - 1, z);
                boolean water = level().getFluidState(surface).isSource();
                int y = water && random.nextInt(3) == 0 ? ground - 1 : ground + 3 + random.nextInt(10);
                if (getNavigation().moveTo(x + 0.5, y, z + 0.5, 1.0)) {
                    return;
                }
            }
        }
    }
}
