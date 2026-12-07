package com.crazyalloy.revival.alloy;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Counts Alloy points: one per complete section, added up over the Alloy pieces an entity actually wears in their own
 * armor slot (a piece held in the hand or in the inventory counts for nothing).
 */
public final class AlloyPoints {
    public static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** Points of one stack (empty if it is not an Alloy piece). */
    public static Map<Identifier, Integer> of(ItemStack stack) {
        AlloyComposition c = AlloyArmorItem.composition(stack);
        return c == null ? Map.of() : c.points();
    }

    public static Map<Identifier, Integer> equipped(LivingEntity entity) {
        return equippedReplacing(entity, null, ItemStack.EMPTY);
    }

    /**
     * Points the entity would have if {@code replacement} were worn in {@code slot} instead of what is there now
     * ({@code slot == null}: as worn now). Used by the tooltip comparison.
     */
    public static Map<Identifier, Integer> equippedReplacing(LivingEntity entity, @Nullable EquipmentSlot slot, ItemStack replacement) {
        Map<Identifier, Integer> total = new LinkedHashMap<>();
        for (EquipmentSlot s : SLOTS) {
            ItemStack stack = s == slot ? replacement : entity.getItemBySlot(s);
            if (stack.getItem() instanceof AlloyArmorItem item && item.piece().slot() == s) {
                of(stack).forEach((k, v) -> total.merge(k, v, Integer::sum));
            }
        }
        return total;
    }

    private AlloyPoints() {}
}
