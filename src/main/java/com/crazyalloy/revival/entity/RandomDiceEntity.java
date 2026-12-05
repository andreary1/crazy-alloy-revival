package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModSounds;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A thrown Random Die. It bounces (each knock quieter than the last) and rolls to a stop, then the face on top is
 * picked, a small flash marks the moment and the die rests there showing it; a moment later the face's effect
 * happens and the thrower is told what came up. Personal effects (good or bad) go to the thrower, with particles
 * around them; things that happen in the world happen where the die stopped. Nothing it does breaks blocks, takes
 * items away or can kill without warning.
 */
public class RandomDiceEntity extends Entity implements ItemSupplier {
    /** The six faces: one fixed effect each. */
    public enum Face {
        /** 1: Slowness II for 6 s (bad luck). */
        SLOWNESS,
        /** 2: a harmless cloud of smoke where the die stopped. */
        SMOKE,
        /** 3: one weak Living Card where the die stopped, after a short warning (config: smoke instead). */
        CARD,
        /** 4: Speed II for 10 s. */
        SPEED,
        /** 5: Resistance I for 10 s. */
        RESISTANCE,
        /** 6: a quick heal (4 health) and Regeneration I for 5 s. */
        HEAL;

        public int number() {
            return this.ordinal() + 1;
        }

        public static Face byNumber(int n) {
            return values()[Mth.clamp(n, 1, 6) - 1];
        }
    }

    /** Ticks the result is shown before its effect; ticks it stays after. */
    public static final int EFFECT_DELAY = 12, LINGER = 30, MAX_ROLL_TICKS = 60;

    private static final EntityDataAccessor<Byte> DATA_FACE = SynchedEntityData.defineId(RandomDiceEntity.class, EntityDataSerializers.BYTE);

    private @Nullable UUID owner;
    private int settledAt = -1;
    private int bounces;
    /** For game tests: the face this die will land on. */
    private @Nullable Face forced;

    public RandomDiceEntity(EntityType<? extends RandomDiceEntity> type, Level level) {
        super(type, level);
    }

    /** Throws a die from the player's hand onto the ground in front of them. */
    public static RandomDiceEntity throwFrom(ServerLevel level, Player player) {
        RandomDiceEntity die = new RandomDiceEntity(ModEntities.RANDOM_DICE.get(), level);
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        flat = flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize();
        die.setPos(player.getX() + flat.x * 0.5, player.getEyeY() - 0.4, player.getZ() + flat.z * 0.5);
        die.setDeltaMovement(flat.x * 0.42, 0.22, flat.z * 0.42);
        die.setYRot(level.getRandom().nextFloat() * 360.0F);
        die.owner = player.getUUID();
        level.addFreshEntity(die);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            var adv = level.getServer().getAdvancements().get(CrazyAlloyRevival.id("roll_the_dice"));
            if (adv != null && !sp.getAdvancements().getOrStartProgress(adv).isDone()) {
                sp.getAdvancements().award(adv, "throw");
            }
        }
        return die;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
    }

    public void forceFace(Face face) {
        this.forced = face;
    }

    /** The face that came up, or null while it still rolls. */
    public @Nullable Face face() {
        int f = this.entityData.get(DATA_FACE);
        return f == 0 ? null : Face.byNumber(f);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FACE, (byte) 0);
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.RANDOM_DICE.get());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.face() == null) {
            this.roll();
        } else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0).add(0.0, this.onGround() ? 0.0 : -0.06, 0.0));
            this.move(MoverType.SELF, this.getDeltaMovement());
        }
        if (this.level() instanceof ServerLevel level) {
            if (this.settledAt >= 0) {
                int since = this.tickCount - this.settledAt;
                if (since == EFFECT_DELAY) {
                    this.apply(level, this.face());
                }
                if (since >= EFFECT_DELAY + LINGER) {
                    level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2, this.getZ(), 5, 0.1, 0.1, 0.1, 0.01);
                    this.discard();
                }
            }
            if (this.getY() < level.getMinY() - 16) {
                this.discard();
            }
        }
    }

    /** Bounce, roll, slow down; then settle on a face. */
    private void roll() {
        Vec3 before = this.getDeltaMovement().add(0.0, -0.06, 0.0);
        this.setDeltaMovement(before);
        this.move(MoverType.SELF, before);
        Vec3 v = before;
        if (this.verticalCollision && before.y < 0.0) {
            double up = -before.y * 0.45;
            v = new Vec3(before.x * 0.7, up < 0.06 ? 0.0 : up, before.z * 0.7);
            if (!this.level().isClientSide() && up > 0.02) {
                this.bounces++;
                this.playSound(ModSounds.RANDOM_DICE_BOUNCE.get(), Math.max(0.15F, 0.8F - this.bounces * 0.18F), 1.0F + this.bounces * 0.08F);
            }
        }
        if (this.horizontalCollision) {
            v = new Vec3(-v.x * 0.5, v.y, -v.z * 0.5);
        }
        if (this.onGround()) {
            v = v.multiply(0.85, 1.0, 0.85);
        }
        this.setDeltaMovement(v.multiply(0.98, 0.98, 0.98));
        boolean slow = this.onGround() && v.horizontalDistanceSqr() < 0.0009 && Math.abs(v.y) < 0.05;
        if (!this.level().isClientSide() && (slow || this.tickCount >= MAX_ROLL_TICKS)) {
            this.settle();
        }
    }

    private void settle() {
        Face face = this.forced != null ? this.forced : Face.values()[this.random.nextInt(6)];
        this.entityData.set(DATA_FACE, (byte) face.number());
        this.settledAt = this.tickCount;
        this.setDeltaMovement(Vec3.ZERO);
        this.playSound(ModSounds.RANDOM_DICE_RESULT.get(), 1.0F, 0.8F + face.number() * 0.08F);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.45, this.getZ(), 6, 0.08, 0.05, 0.08, 0.02);
            if (face == Face.CARD && RevivalConfig.RANDOM_DICE_SUMMONS.get()) {
                // The warning: something is about to come out of the die.
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 0.6, this.getZ(), 2, 0.1, 0.1, 0.1, 0.0);
                this.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 1.0F, 0.6F);
            }
        }
    }

    /** Runs a face's effect (public for game tests). */
    public void apply(ServerLevel level, Face face) {
        Player thrower = this.owner != null ? level.getPlayerByUUID(this.owner) : null;
        boolean personal = face == Face.SLOWNESS || face == Face.SPEED || face == Face.RESISTANCE || face == Face.HEAL;
        if (personal && thrower != null && thrower.isAlive()) {
            switch (face) {
                case SLOWNESS -> thrower.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 120, 1));
                case SPEED -> thrower.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
                case RESISTANCE -> thrower.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 0));
                case HEAL -> {
                    thrower.heal(4.0F);
                    thrower.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
                }
                default -> {
                }
            }
            var particle = face == Face.SLOWNESS ? ParticleTypes.SMOKE : face == Face.HEAL ? ParticleTypes.HEART : ParticleTypes.HAPPY_VILLAGER;
            level.sendParticles(particle, thrower.getX(), thrower.getY(0.6), thrower.getZ(), 10, 0.4, 0.5, 0.4, 0.01);
        } else if (face == Face.CARD && RevivalConfig.RANDOM_DICE_SUMMONS.get()) {
            LivingCard card = ModEntities.LIVING_CARD.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (card != null) {
                card.snapTo(this.getX(), this.getY(), this.getZ(), this.random.nextFloat() * 360.0F, 0.0F);
                card.finalizeSpawn(level, level.getCurrentDifficultyAt(this.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
                // A weak one: half the health of a Casino card.
                var health = card.getAttribute(Attributes.MAX_HEALTH);
                if (health != null) {
                    health.setBaseValue(7.0);
                }
                card.setHealth(7.0F);
                level.addFreshEntity(card);
                level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.2, 0.2, 0.2, 0.02);
            }
        } else if (face == Face.SMOKE || face == Face.CARD) {
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.3, this.getZ(), 12, 0.6, 0.3, 0.6, 0.01);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.3, this.getZ(), 30, 0.8, 0.4, 0.8, 0.02);
            this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.8F, 0.8F);
        }
        if (thrower != null) {
            String key = face == Face.CARD && !RevivalConfig.RANDOM_DICE_SUMMONS.get() ? "smoke" : face.name().toLowerCase(java.util.Locale.ROOT);
            thrower.sendOverlayMessage(Component.translatable("message." + CrazyAlloyRevival.MOD_ID + ".random_dice", face.number(),
                    Component.translatable("message." + CrazyAlloyRevival.MOD_ID + ".random_dice." + key)));
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putByte("Face", this.entityData.get(DATA_FACE));
        output.putInt("SettledAt", this.settledAt < 0 ? -1 : this.tickCount - this.settledAt);
        if (this.owner != null) {
            output.putString("Owner", this.owner.toString());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.entityData.set(DATA_FACE, input.getByteOr("Face", (byte) 0));
        int since = input.getIntOr("SettledAt", -1);
        // A die saved after its effect ran just finishes lingering.
        this.settledAt = since < 0 ? -1 : this.tickCount - Math.max(since, EFFECT_DELAY + 1);
        this.owner = input.getString("Owner").map(UUID::fromString).orElse(null);
    }
}
