package com.crazyalloy.revival.item.classic;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.projectile.CottonCandyHook;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Cotton Candy Hook (1.0.0): the cotton candy wound up from a weakened Cotton Candy Tornado. Right-click throws a thread
 * of cotton candy where you look; it sticks to the first block it touches and pulls you there. Right-click again (or
 * sneak) to let go. Revival numbers: 128 uses (one per throw), half a second between throws, range in the config.
 */
public class CottonCandyHookItem extends Item {
    public static final int COOLDOWN = 10;

    public CottonCandyHookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            double r = RevivalConfig.COTTON_CANDY_HOOK_RANGE.get() + 16.0;
            List<CottonCandyHook> mine = serverLevel.getEntitiesOfClass(CottonCandyHook.class, player.getBoundingBox().inflate(r), h -> h.ownedBy(player));
            if (!mine.isEmpty()) {
                // Second use: let go.
                for (CottonCandyHook hook : mine) {
                    if (hook.anchored()) {
                        hook.release(player);
                    } else {
                        hook.discard();
                    }
                }
                return InteractionResult.SUCCESS;
            }
            Projectile.spawnProjectileFromRotation(CottonCandyHook::new, serverLevel, stack.copyWithCount(1), player, 0.0F, 2.2F, 0.2F);
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.6F, 1.3F);
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
