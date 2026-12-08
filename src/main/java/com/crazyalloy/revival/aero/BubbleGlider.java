package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.SpawnRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Bubble Glider (1.0.0, Aero Gardens): a translucent, peaceful jellyfish of water and light that drifts over lakes and
 * gardens. A dome like a soap bubble (soft blue and green, clear rim), a small pulsing core and trailing filaments.
 * <p>
 * It moves by slow contractions: the dome squeezes, it glides a little, the dome opens again ({@link #PULSE} ticks per
 * beat). It keeps {@link #MIN_HEIGHT}-{@link #MAX_HEIGHT} blocks above the ground or the water, near where it was
 * born. Someone coming close makes it draw its filaments in and rise a couple of blocks; after a while without threat
 * it goes back down. Its glow (core and filaments, drawn bright on their own layer) is gentle.
 * <p>
 * Use a Glass Bottle on it to gather Bubble Gel; afterwards its core is dim until the gel has formed again
 * ({@link RevivalConfig#BUBBLE_GEL_COOLDOWN} ticks). Outside the Aero Gardens it can only float in water.
 */
public class BubbleGlider extends PathfinderMob implements AnimatedMob {
    private static final EntityDataAccessor<Integer> DATA_GEL_COOLDOWN = SynchedEntityData.defineId(BubbleGlider.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_STARTLED = SynchedEntityData.defineId(BubbleGlider.class, EntityDataSerializers.BOOLEAN);
    public static final int PULSE = 50;
    public static final int MIN_HEIGHT = 2, MAX_HEIGHT = 7;
    private static final DustParticleOptions SPARK = new DustParticleOptions(0x9FFFE8, 0.5F);
    private final AnimationState unused = new AnimationState();
    private final boolean sky;
    private @Nullable BlockPos home;
    private Vec3 heading = Vec3.ZERO;
    private int calm;

    public BubbleGlider(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.sky = AeroGardens.isAero(level);
        this.setNoGravity(this.sky);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    public static boolean checkSpawnRules(EntityType<BubbleGlider> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return SpawnRules.chance(reason, random, RevivalConfig.BUBBLE_GLIDER_SPAWN_CHANCE)
                && (level.getBlockState(pos).isAir() || level.getFluidState(pos).isSource());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GEL_COOLDOWN, 0);
        builder.define(DATA_STARTLED, false);
    }

    public int gelCooldown() {
        return this.entityData.get(DATA_GEL_COOLDOWN);
    }

    public boolean startled() {
        return this.entityData.get(DATA_STARTLED);
    }

    /** Takes the gel if it is there: returns true and starts the cooldown. */
    public boolean harvestGel() {
        if (this.gelCooldown() > 0) {
            return false;
        }
        this.entityData.set(DATA_GEL_COOLDOWN, RevivalConfig.BUBBLE_GEL_COOLDOWN.get());
        this.playSound(AeroSounds.BUBBLE_GLIDER_GEL.get(), 1.0F, 1.0F);
        return true;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (!this.level().isClientSide()) {
                if (this.harvestGel()) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(AeroItems.BUBBLE_GEL.get())));
                    AeroGardens.award(player, "bubble_gel");
                } else {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.bubble_glider.empty"));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        int cd = this.gelCooldown();
        if (cd > 0) {
            this.entityData.set(DATA_GEL_COOLDOWN, cd - 1);
        }
        boolean free = this.sky || this.isInWater();
        if (!free) {
            return;
        }
        Player near = level.getNearestPlayer(this, 4.0);
        if (near != null && !near.isSpectator() && !near.isShiftKeyDown()) {
            this.entityData.set(DATA_STARTLED, true);
            this.calm = 60;
        } else if (this.calm > 0 && --this.calm == 0) {
            this.entityData.set(DATA_STARTLED, false);
        }
        int beat = this.tickCount % PULSE;
        if (beat == 0) {
            if (this.random.nextInt(3) == 0 || this.heading == Vec3.ZERO) {
                double a = this.random.nextDouble() * Math.PI * 2;
                this.heading = new Vec3(Math.cos(a), 0.0, Math.sin(a));
                if (this.home.distSqr(this.blockPosition()) > 14 * 14) {
                    this.heading = Vec3.atCenterOf(this.home).subtract(this.position()).multiply(1, 0, 1).normalize();
                }
            }
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, this.getBlockX(), this.getBlockZ());
            double floor = this.sky ? ground : this.getY();
            double want = floor + MIN_HEIGHT + (this.getId() % (MAX_HEIGHT - MIN_HEIGHT)) + (this.startled() ? 2.5 : 0.0);
            double dy = Mth.clamp((want - this.getY()) * 0.08, -0.08, 0.12);
            if (!this.sky) {
                dy = Mth.clamp(dy, -0.04, level.getFluidState(this.blockPosition().above()).isSource() ? 0.04 : 0.0);
            }
            // The contraction: one soft push forward (and up or down toward its height).
            this.setDeltaMovement(this.heading.scale(this.startled() ? 0.05 : 0.11).add(0.0, dy + 0.03, 0.0));
        }
    }

    @Override
    public void travel(Vec3 input) {
        if (this.sky || this.isInWater()) {
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95));
        } else {
            super.travel(input);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.gelCooldown() == 0 && this.random.nextInt(8) == 0) {
            this.level().addParticle(SPARK, this.getX() + (this.random.nextDouble() - 0.5) * 0.6, this.getY() - 0.1,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.6, 0.0, -0.01, 0.0);
        }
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

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("GelCooldown", this.gelCooldown());
        if (this.home != null) {
            output.store("Home", BlockPos.CODEC, this.home);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_GEL_COOLDOWN, input.getIntOr("GelCooldown", 0));
        this.home = input.read("Home", BlockPos.CODEC).orElse(null);
    }

    @Override
    public AnimationState actionA() {
        return this.unused;
    }

    /** 0 to 1: how drawn-in the filaments are (startled). */
    @Override
    public float stance(float partialTick) {
        return this.startled() ? 1.0F : 0.0F;
    }

    /** Core brightness: 1 with gel, 0.25 after it was taken. */
    @Override
    public float extra(float partialTick) {
        return this.gelCooldown() > 0 ? 0.25F : 1.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AeroSounds.BUBBLE_GLIDER.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return AeroSounds.BUBBLE_GLIDER.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AeroSounds.BUBBLE_GLIDER.death().get();
    }
}
