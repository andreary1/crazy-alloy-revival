package com.crazyalloy.revival.alloy;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

/**
 * A material that can fill a section of an Alloy Armor recipe.
 *
 * @param id         stable id saved in the items (never rename it)
 * @param ingredient the item placed in the Alloy Table grid
 * @param stats      the stats of this material's own armor piece; Alloy Armor averages them (see {@link AlloyStats})
 * @param palette    five ARGB tones used to paint its regions: outline, shadow, base, light, highlight
 */
public record AlloyMaterial(Identifier id, Supplier<? extends Item> ingredient, ArmorMaterial stats, int[] palette) {
    public static final int TONES = 5;

    public int defense(ArmorType type) {
        return stats.defense().getOrDefault(type, 0);
    }

    public int durability(ArmorType type) {
        return type.getDurability(stats.durability());
    }

    public String translationKey() {
        return "alloy_material." + id.getNamespace() + "." + id.getPath();
    }

    public Component displayName() {
        return Component.translatable(translationKey());
    }

    /** The colour used for this material in text and in the Alloy Table overlay (its base tone). */
    public int color() {
        return palette[2];
    }
}
