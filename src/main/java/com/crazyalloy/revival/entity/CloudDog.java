package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModPoiTypes;
import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.Nullable;

/**
 * Cloud Dog (0.9.0): a peaceful dog that looks like a komondor made of cloud. Long cords of white cloud hang from its
 * head, back and sides and hide almost all of it: small paws show under them when it walks and its snout peeks out
 * between the cords of its face; the eyes stay hidden. Soft blue and grey shading separates the cords.
 * <ul>
 *   <li><b>Companion</b>: tamed with Bones (1 in 3), like a wolf; tamed dogs follow, sit on command and defend their
 *   owner, and eat meat to heal and breed.</li>
 *   <li><b>Finds updrafts</b>: a tamed dog that is following its owner notices Updraft Vents within
 *   {@link #UPDRAFT_SEARCH} blocks, walks up to the edge of the column (never into it), looks at its owner and barks.
 *   It shows each updraft once every couple of minutes.</li>
 *   <li><b>Brushing</b>: brushing a tamed dog (vanilla Brush) gives 1–2 Cloud Fiber. Its cords are then short and the
 *   dog looks much less fluffy; they grow back over {@code cloudDogBrushCooldown} ticks (config), and it can be
 *   brushed again once they are full.</li>
 *   <li><b>Storms</b>: near Charged Clouds (or in a thunderstorm) its cords turn greyer and small sparks run through
 *   them.</li>
 *   <li><b>Safety</b> (revival choices): it takes no fall damage, walks no further than 3 blocks down a drop, never
 *   walks into an updraft, and a tamed dog that falls out of the world is brought back to its owner.</li>
 * </ul>
 */
public class CloudDog extends TamableAnimal implements AnimatedMob, VariantMob {
    public static final int FUR_FULL = 100;
    public static final int UPDRAFT_SEARCH = 20;
    private static final int SHOWN_MEMORY = 2400;
    private static final EntityDataAccessor<Integer> DATA_FUR = SynchedEntityData.defineId(CloudDog.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CHARGED = SynchedEntityData.defineId(CloudDog.class, EntityDataSerializers.BOOLEAN);

    private final AnimationState barkAnimation = new AnimationState();
    private final Map<BlockPos, Long> shownUpdrafts = new HashMap<>();
    private int regrowTimer;
    private float fur = 1.0F, furO = 1.0F;

    public CloudDog(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    public static boolean checkSpawnRules(EntityType<CloudDog> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return (EntitySpawnReason.isSpawner(reason) || level.getBlockState(pos.below()).is(ModBlocks.CLOUD_BLOCK.get()))
                && SpawnRules.chance(reason, random, RevivalConfig.CLOUD_DOG_SPAWN_CHANCE::get);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FUR, FUR_FULL);
        builder.define(DATA_CHARGED, false);
    }

    public int furLevel() {
        return this.entityData.get(DATA_FUR);
    }

    public void setFurLevel(int fur) {
        this.entityData.set(DATA_FUR, Mth.clamp(fur, 0, FUR_FULL));
    }

    public boolean isCharged() {
        return this.entityData.get(DATA_CHARGED);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4) {
            @Override
            public boolean canUse() {
                return !CloudDog.this.isTame() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(4, new ShowUpdraftGoal());
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0, 8.0F, 2.0F));
        this.goalSelector.addGoal(6, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(7, new TemptGoal(this, 1.1, stack -> stack.is(Items.BONE) || this.isFood(stack), false));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return CloudDog.this.isTame() && super.canUse();
            }
        });
    }

    /** The nearest Updraft Vent within reach that it has not shown recently, if any. */
    public Optional<BlockPos> findUpdraft(ServerLevel level) {
        long now = level.getGameTime();
        this.shownUpdrafts.values().removeIf(t -> now - t > SHOWN_MEMORY);
        PoiManager poi = level.getPoiManager();
        return poi.findAllClosestFirstWithType(type -> type.is(ModPoiTypes.UPDRAFT.getKey()), p -> !this.shownUpdrafts.containsKey(p),
                        this.blockPosition(), UPDRAFT_SEARCH, PoiManager.Occupancy.ANY)
                .map(pair -> pair.getSecond())
                .filter(p -> level.getBlockState(p).is(ModBlocks.UPDRAFT_VENT.get()))
                .findFirst();
    }

    public void markShown(BlockPos vent) {
        this.shownUpdrafts.put(vent.immutable(), this.level().getGameTime());
    }

    /** The bark that points out an updraft. */
    public void announce(ServerLevel level, BlockPos vent) {
        this.markShown(vent);
        level.broadcastEntityEvent(this, EVENT_ACTION_A);
        this.playSound(ModSounds.CLOUD_DOG.ambient().get(), 1.4F, 1.1F);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.9, this.getZ(), 6, 0.2, 0.1, 0.2, 0.02);
        level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 1.2, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
    }

    /** Walks to the edge of an updraft's column, then looks at its owner and barks. */
    private class ShowUpdraftGoal extends Goal {
        private BlockPos vent;
        private int ticks, scan;
        private boolean arrived;

        ShowUpdraftGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            CloudDog dog = CloudDog.this;
            if (!dog.isTame() || dog.isOrderedToSit() || dog.getTarget() != null || !(dog.getOwner() instanceof Player owner)
                    || owner.distanceToSqr(dog) > 20 * 20 || --this.scan > 0 || !(dog.level() instanceof ServerLevel level)) {
                return false;
            }
            this.scan = 40;
            Optional<BlockPos> found = dog.findUpdraft(level);
            if (found.isEmpty()) {
                return false;
            }
            this.vent = found.get();
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.vent != null && this.ticks < 200 && !CloudDog.this.isOrderedToSit() && CloudDog.this.getOwner() != null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.arrived = false;
            CloudDog dog = CloudDog.this;
            Vec3 spot = edgeSpot(dog, this.vent);
            Path path = dog.getNavigation().createPath(BlockPos.containing(spot), 0);
            if (path == null) {
                dog.markShown(this.vent); // unreachable: do not try again for a while
                this.vent = null;
                return;
            }
            dog.getNavigation().moveTo(path, 1.1);
        }

        @Override
        public void stop() {
            CloudDog.this.getNavigation().stop();
            this.vent = null;
        }

        @Override
        public void tick() {
            CloudDog dog = CloudDog.this;
            if (this.vent == null) {
                return;
            }
            this.ticks++;
            double d = Math.sqrt(dog.distanceToSqr(Vec3.atBottomCenterOf(this.vent.above())));
            if (!this.arrived && (d < 3.6 || dog.getNavigation().isDone())) {
                this.arrived = true;
                dog.getNavigation().stop();
                if (dog.level() instanceof ServerLevel level) {
                    dog.announce(level, this.vent);
                }
                this.ticks = Math.max(this.ticks, 140); // look at the owner for a few seconds, then go back to following
            }
            if (this.arrived && dog.getOwner() != null) {
                dog.getLookControl().setLookAt(dog.getOwner(), 30.0F, 30.0F);
            }
        }
    }

    /** A spot about 2.5 blocks from the vent's centre on the dog's side, outside the rising column. */
    public static Vec3 edgeSpot(LivingEntity dog, BlockPos vent) {
        Vec3 centre = Vec3.atBottomCenterOf(vent.above());
        Vec3 dir = dog.position().subtract(centre).multiply(1.0, 0.0, 1.0);
        dir = dir.lengthSqr() < 1.0E-3 ? new Vec3(1.0, 0.0, 0.0) : dir.normalize();
        return centre.add(dir.scale(2.6));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isTame()) {
            if (stack.is(Items.BONE)) {
                if (!this.level().isClientSide()) {
                    stack.consume(1, player);
                    if (this.random.nextInt(3) == 0 && !EventHooks.onAnimalTame(this, player)) {
                        this.tame(player);
                        this.navigation.stop();
                        this.setTarget(null);
                        this.setOrderedToSit(true);
                        this.level().broadcastEntityEvent(this, (byte) 7);
                    } else {
                        this.level().broadcastEntityEvent(this, (byte) 6);
                    }
                }
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }
        if (stack.is(Items.BRUSH)) {
            if (!this.level().isClientSide()) {
                if (!this.brush((ServerLevel) this.level())) {
                    return InteractionResult.PASS;
                }
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            return InteractionResult.SUCCESS;
        }
        if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide()) {
                stack.consume(1, player);
                this.heal(6.0F);
                this.playSound(SoundEvents.GENERIC_EAT.value(), 0.8F, 1.3F);
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = super.mobInteract(player, hand);
        if (!result.consumesAction() && this.isOwnedBy(player)) {
            if (!this.level().isClientSide()) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                this.setTarget(null);
            }
            return InteractionResult.SUCCESS;
        }
        return result;
    }

    /** Brushes the cords: drops 1–2 Cloud Fiber if they are full. Returns false if they are still growing back. */
    public boolean brush(ServerLevel level) {
        if (this.furLevel() < FUR_FULL) {
            return false;
        }
        int count = 1 + this.random.nextInt(2);
        this.spawnAtLocation(level, new ItemStack(ModItems.CLOUD_FIBER.get(), count));
        this.setFurLevel(0);
        this.regrowTimer = 0;
        this.playSound(SoundEvents.BRUSH_GENERIC, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.6, this.getZ(), 10, 0.35, 0.25, 0.35, 0.02);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel level && this.isAlive()) {
            // The cords grow back a little at a time; the full regrowth takes cloudDogBrushCooldown ticks.
            if (this.furLevel() < FUR_FULL) {
                int step = Math.max(1, RevivalConfig.CLOUD_DOG_BRUSH_COOLDOWN.get() / FUR_FULL);
                if (++this.regrowTimer >= step) {
                    this.regrowTimer = 0;
                    this.setFurLevel(this.furLevel() + 1);
                }
            }
            if (this.tickCount % 40 == 0) {
                this.entityData.set(DATA_CHARGED, level.isThundering() || nearChargedCloud(level, this.blockPosition()));
            }
            if (this.isTame() && this.getY() < level.getMinY() - 8 && this.getOwner() instanceof Player owner && owner.level() == level) {
                this.teleportTo(owner.getX(), owner.getY(), owner.getZ());
                this.resetFallDistance();
                this.setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    public static boolean nearChargedCloud(Level level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-6, -3, -6), pos.offset(6, 3, 6))) {
            if (level.getBlockState(p).is(ModBlocks.CHARGED_CLOUD.get())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.furO = this.fur;
            this.fur = Mth.approach(this.fur, this.furLevel() / (float) FUR_FULL, 0.05F);
            if (this.isCharged() && this.random.nextInt(8) == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(0.6), this.getY() + this.random.nextDouble() * 0.8,
                        this.getRandomZ(0.6), 0.0, 0.0, 0.0);
            }
            if (this.random.nextInt(30) == 0 && this.fur > 0.5F) {
                this.level().addParticle(ParticleTypes.WHITE_SMOKE, this.getRandomX(0.7), this.getY() + 0.1, this.getRandomZ(0.7), 0.0, 0.005, 0.0);
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.barkAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** The bark that points out an updraft. */
    @Override
    public AnimationState actionA() {
        return this.barkAnimation;
    }

    /** How long its cords are: 1 = full, 0 = just brushed. */
    @Override
    public float extra(float partialTick) {
        return Mth.lerp(partialTick, this.furO, this.fur);
    }

    @Override
    public boolean sitting() {
        return this.isInSittingPose();
    }

    /** 0 = white, 1 = storm grey. */
    @Override
    public int textureVariant() {
        return this.isCharged() ? 1 : 0;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.WOLF_FOOD);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        CloudDog puppy = ModEntities.CLOUD_DOG.get().create(level, EntitySpawnReason.BREEDING);
        if (puppy != null && this.isTame() && this.getOwner() instanceof Player owner) {
            puppy.tame(owner);
        }
        return puppy;
    }

    @Override
    public boolean canMate(Animal other) {
        return other != this && other instanceof CloudDog dog && this.isTame() && dog.isTame()
                && !this.isInSittingPose() && !dog.isInSittingPose() && this.isInLove() && dog.isInLove();
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof TamableAnimal pet && pet.isTame() && pet.getOwner() == owner) {
            return false;
        }
        return !(target instanceof Player victim && owner instanceof Player ownerPlayer && !ownerPlayer.canHarmPlayer(victim));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Fur", this.furLevel());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setFurLevel(input.getIntOr("Fur", FUR_FULL));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.CLOUD_DOG.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CLOUD_DOG.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CLOUD_DOG.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOOL_STEP, 0.15F, 1.3F);
    }
}
