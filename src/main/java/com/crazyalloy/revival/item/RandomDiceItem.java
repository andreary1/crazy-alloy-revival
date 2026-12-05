package com.crazyalloy.revival.item;

import com.crazyalloy.revival.entity.RandomDiceEntity;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Random Die: dropped by Living Dice. Thrown on the ground in front of the player, it bounces and rolls, slows down
 * and stops on one of its six faces; each face always means the same thing (see {@link RandomDiceEntity.Face}).
 * The die is used up by the throw.
 */
public class RandomDiceItem extends Item {
    public static final int COOLDOWN = 30;

    public RandomDiceItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.RANDOM_DICE_THROW.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            RandomDiceEntity.throwFrom(serverLevel, player);
        }
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
