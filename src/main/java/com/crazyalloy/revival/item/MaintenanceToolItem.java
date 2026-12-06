package com.crazyalloy.revival.item;

import com.crazyalloy.revival.CrazyAlloyRevival;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Maintenance Tool (1.0.0, Tech tab): a hand-held welder and wrench, the first piece of Techville equipment. Its
 * durability is its charge: each repair of a Maintenance Panel, Service Lamp or other maintenance block uses one.
 * It never breaks: at the last charge it stops working until it is recharged at a Charging Station.
 */
public class MaintenanceToolItem extends Item {
    public MaintenanceToolItem(Properties properties) {
        super(properties);
    }

    public static boolean hasCharge(ItemStack stack) {
        return stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    public static void useCharge(ItemStack stack, LivingEntity user, EquipmentSlot slot) {
        if (hasCharge(stack) && !(user instanceof net.minecraft.world.entity.player.Player p && p.getAbilities().instabuild)) {
            stack.setDamageValue(stack.getDamageValue() + 1);
        }
    }

    /** Grants one of the mod's code-driven advancements (criterion "done"). */
    public static void award(ServerPlayer player, String id) {
        var adv = player.level().getServer().getAdvancements().get(CrazyAlloyRevival.id(id));
        if (adv != null && !player.getAdvancements().getOrStartProgress(adv).isDone()) {
            player.getAdvancements().award(adv, "done");
        }
    }
}
