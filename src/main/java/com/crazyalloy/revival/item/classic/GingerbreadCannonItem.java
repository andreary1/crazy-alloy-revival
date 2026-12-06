package com.crazyalloy.revival.item.classic;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.projectile.GingerbreadShell;
import com.crazyalloy.revival.registry.ModItems;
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
 * Gingerbread Cannon (1.0.0, Gingerbread King drop): fires one Gingerbread from your inventory; where the shot lands it
 * calls Gingerbread Minions that fight for you (see {@link GingerbreadShell}). Revival numbers: a 2 s cooldown
 * (config), 300 uses.
 */
public class GingerbreadCannonItem extends Item {
    public GingerbreadCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack cannon = player.getItemInHand(hand);
        ItemStack ammo = findAmmo(player);
        if (ammo.isEmpty() && !player.hasInfiniteMaterials()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6F, 1.2F);
            return InteractionResult.FAIL;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.35F, 1.6F);
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(GingerbreadShell::new, serverLevel, new ItemStack(ModItems.GINGERBREAD.get()), player, 0.0F, 1.6F, 1.0F);
            cannon.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        if (!player.hasInfiniteMaterials()) {
            ammo.shrink(1);
        }
        player.getCooldowns().addCooldown(cannon, RevivalConfig.GINGERBREAD_CANNON_COOLDOWN.get());
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    /** The Gingerbread it will fire: off hand first, then the inventory. */
    public static ItemStack findAmmo(Player player) {
        if (player.getOffhandItem().is(ModItems.GINGERBREAD.get())) {
            return player.getOffhandItem();
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.GINGERBREAD.get())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
