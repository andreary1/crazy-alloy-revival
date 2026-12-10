package com.crazyalloy.revival.royal;

import com.crazyalloy.revival.config.RevivalConfig;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Royal Cloud Scepter (1.0.0 part 7): the Cloud King's scepter at the player's size, aged gold with blue details and a
 * stone of condensed cloud inside its crowned head. As a weapon it hits hard and slowly (11 damage, 0.8 attacks per
 * second). Its special use is a pressure wave: hold right click for {@link #CHARGE_TICKS} ticks while the stone
 * brightens and vapour gathers, then release. A short arc of pressure runs along the floor in front of you
 * ({@link #WAVE_RANGE} blocks, {@link #WAVE_ARC} degrees): moderate damage ({@code scepterWaveDamage}) and a strong
 * push away from you. Each wave costs {@link #WAVE_DURABILITY} durability and starts a cooldown
 * ({@code scepterWaveCooldown}); the stone stays dim until it recharges. The wave never breaks blocks, so it can be
 * used inside buildings. It does not hurt your own pets.
 */
public class RoyalCloudScepterItem extends Item {
    public static final int CHARGE_TICKS = 12;
    public static final double WAVE_RANGE = 6.5, WAVE_ARC = 100.0;
    public static final int WAVE_DURABILITY = 3;

    public RoyalCloudScepterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        int used = this.getUseDuration(stack, user) - ticksRemaining;
        if (level instanceof ServerLevel server) {
            Vec3 tip = user.getEyePosition().add(user.getLookAngle().scale(0.8)).add(0.0, 0.3, 0.0);
            if (used < CHARGE_TICKS && used % 2 == 0) {
                // Vapour gathering round the stone.
                server.sendParticles(ParticleTypes.CLOUD, tip.x, tip.y, tip.z, 2, 0.35, 0.35, 0.35, -0.02);
            } else if (used == CHARGE_TICKS) {
                server.playSound(null, user.getX(), user.getY(), user.getZ(), RoyalSounds.SCEPTER_CHARGE.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
                server.sendParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, 6, 0.15, 0.15, 0.15, 0.01);
            }
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int ticksRemaining) {
        int used = this.getUseDuration(stack, user) - ticksRemaining;
        if (used < CHARGE_TICKS || !(user instanceof Player player) || player.getCooldowns().isOnCooldown(stack)) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            wave(server, player);
            EquipmentSlot slot = player.getUsedItemHand() == InteractionHand.OFF_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
            stack.hurtAndBreak(WAVE_DURABILITY, player, slot);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        player.getCooldowns().addCooldown(stack, RevivalConfig.SCEPTER_WAVE_COOLDOWN.get());
        return true;
    }

    /** True if {@code pos} is inside the wave of someone at {@code origin} looking along yaw {@code yaw}. */
    public static boolean inWave(Vec3 origin, float yaw, Vec3 pos) {
        double dx = pos.x - origin.x, dz = pos.z - origin.z;
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d > WAVE_RANGE || d < 0.3 || pos.y < origin.y - 1.5 || pos.y > origin.y + 2.5) {
            return false;
        }
        Vec3 f = Vec3.directionFromRotation(0.0F, yaw);
        return (dx * f.x + dz * f.z) / d >= Math.cos(Math.toRadians(WAVE_ARC / 2));
    }

    /** Sends the pressure wave from {@code user}; returns the creatures it hurt. */
    public static List<LivingEntity> wave(ServerLevel level, LivingEntity user) {
        float damage = RevivalConfig.SCEPTER_WAVE_DAMAGE.get().floatValue();
        float yaw = user.getYRot();
        Vec3 origin = user.position();
        Vec3 f = Vec3.directionFromRotation(0.0F, yaw);
        level.playSound(null, user.getX(), user.getY(), user.getZ(), RoyalSounds.SCEPTER_WAVE.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
        // An arc of light particles running along the floor, so its reach and direction can be read.
        for (double r = 1.0; r <= WAVE_RANGE; r += 0.8) {
            for (int i = -5; i <= 5; i++) {
                double a = Math.toRadians(i * WAVE_ARC / 10.0);
                double x = f.x * Math.cos(a) - f.z * Math.sin(a), z = f.x * Math.sin(a) + f.z * Math.cos(a);
                level.sendParticles(r > WAVE_RANGE - 1.0 ? ParticleTypes.CLOUD : ParticleTypes.WHITE_SMOKE,
                        origin.x + x * r, origin.y + 0.2, origin.z + z * r, 1, 0.05, 0.02, 0.05, 0.01);
            }
        }
        level.sendParticles(ParticleTypes.GUST, origin.x + f.x * 2.0, origin.y + 0.8, origin.z + f.z * 2.0, 1, 0.0, 0.0, 0.0, 0.0);
        List<LivingEntity> hit = new java.util.ArrayList<>();
        AABB box = user.getBoundingBox().inflate(WAVE_RANGE + 1.0, 2.0, WAVE_RANGE + 1.0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != user && e.isAlive() && !ownPet(user, e) && !(e instanceof ArmorStand))) {
            if (!inWave(origin, yaw, e.position())) {
                continue;
            }
            DamageSourcePick pick = new DamageSourcePick(user);
            if (e.hurtServer(level, pick.source(level), damage)) {
                hit.add(e);
            }
            Vec3 away = new Vec3(e.getX() - origin.x, 0.0, e.getZ() - origin.z).normalize();
            double resist = 1.0 - Math.min(1.0, e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
            e.push(away.x * 1.1 * resist, 0.3 * resist, away.z * 1.1 * resist);
            e.hurtMarked = true;
        }
        return hit;
    }

    private static boolean ownPet(LivingEntity user, Entity e) {
        return e instanceof OwnableEntity pet && pet.getOwner() == user;
    }

    /** Player attack damage for players, mob attack otherwise. */
    private record DamageSourcePick(LivingEntity user) {
        net.minecraft.world.damagesource.DamageSource source(ServerLevel level) {
            return user instanceof Player p ? level.damageSources().playerAttack(p) : level.damageSources().mobAttack(user);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        // A little vapour escapes from the stone while the wave is ready.
        if (slot == EquipmentSlot.MAINHAND && owner instanceof Player p && !p.getCooldowns().isOnCooldown(stack) && owner.tickCount % 16 == 0 && !p.isUsingItem()) {
            Vec3 f = Vec3.directionFromRotation(0.0F, p.yBodyRot);
            Vec3 right = new Vec3(-f.z, 0.0, f.x);
            level.sendParticles(ParticleTypes.CLOUD, p.getX() + right.x * 0.45 + f.x * 0.4, p.getY() + 1.55, p.getZ() + right.z * 0.45 + f.z * 0.4, 1, 0.03, 0.03, 0.03, 0.005);
        }
    }
}
