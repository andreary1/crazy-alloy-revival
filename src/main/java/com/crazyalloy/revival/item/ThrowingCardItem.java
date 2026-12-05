package com.crazyalloy.revival.item;

import com.crazyalloy.revival.entity.CardSuit;
import com.crazyalloy.revival.entity.projectile.ThrowingCardEntity;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Throwing Card: dropped by Living Cards, one item per suit (same damage and flight for all four for now). Each throw
 * uses one card: it flies fast and straight, drops slowly over the distance and spins as it goes.
 */
public class ThrowingCardItem extends Item {
    public static final float SPEED = 2.0F, INACCURACY = 0.6F;
    public static final int COOLDOWN = 5;
    private final CardSuit suit;

    public ThrowingCardItem(CardSuit suit, Properties properties) {
        super(properties);
        this.suit = suit;
    }

    public CardSuit suit() {
        return this.suit;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.THROWING_CARD_THROW.get(), SoundSource.PLAYERS, 0.8F,
                0.9F + level.getRandom().nextFloat() * 0.3F);
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(ThrowingCardEntity::new, serverLevel, stack, player, 0.0F, SPEED, INACCURACY);
        }
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
