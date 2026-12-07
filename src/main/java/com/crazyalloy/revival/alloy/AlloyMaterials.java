package com.crazyalloy.revival.alloy;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.item.ModMaterials;
import com.crazyalloy.revival.registry.ModItems;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * The materials accepted by Alloy Armor recipes, in display order. Jade and Tourmaline use the stats of their existing
 * armor; Nexite has no armor of its own, so {@link ModMaterials#NEXITE_ARMOR} holds proposed numbers.
 * Adding a material: one {@code register} line here (id, ingredient item, stats, five palette tones), translations for
 * {@code alloy_material.<namespace>.<path>} and a config entry in {@code RevivalConfig} (alloyArmor.&lt;path&gt;).
 */
public final class AlloyMaterials {
    private static final Map<Identifier, AlloyMaterial> BY_ID = new LinkedHashMap<>();

    public static final AlloyMaterial JADE = register("jade", new AlloyMaterial(CrazyAlloyRevival.id("jade"), ModItems.JADE,
            ModMaterials.JADE_ARMOR, new int[] {0xFF06301E, 0xFF0F5A3A, 0xFF1F8A58, 0xFF3CBA78, 0xFF9EF0C0}));
    public static final AlloyMaterial TOURMALINE = register("tourmaline", new AlloyMaterial(CrazyAlloyRevival.id("tourmaline"), ModItems.TOURMALINE,
            ModMaterials.TOURMALINE_ARMOR, new int[] {0xFF4E0E2A, 0xFF8F2449, 0xFFB8305F, 0xFFE0487F, 0xFFFF9CC0}));
    public static final AlloyMaterial NEXITE = register("nexite", new AlloyMaterial(CrazyAlloyRevival.id("nexite"), ModItems.NEXITE_CRYSTAL,
            ModMaterials.NEXITE_ARMOR, new int[] {0xFF082A30, 0xFF0F4A52, 0xFF178F9C, 0xFF39E2E8, 0xFFB6FBFF}));

    /** Tones drawn for a section whose saved material is not known any more (removed by a future update). */
    public static final int[] UNKNOWN_PALETTE = {0xFF2A2A2A, 0xFF4A4A4A, 0xFF6E6E6E, 0xFF8E8E8E, 0xFFB4B4B4};

    private static AlloyMaterial register(String path, AlloyMaterial material) {
        BY_ID.put(material.id(), material);
        return material;
    }

    public static Optional<AlloyMaterial> byId(Identifier id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    /** The material whose ingredient this stack is, if any. */
    public static Optional<AlloyMaterial> byIngredient(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        for (AlloyMaterial material : BY_ID.values()) {
            if (stack.is(material.ingredient().get())) {
                return Optional.of(material);
            }
        }
        return Optional.empty();
    }

    public static Collection<AlloyMaterial> all() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public static int[] palette(Identifier id) {
        return byId(id).map(AlloyMaterial::palette).orElse(UNKNOWN_PALETTE);
    }

    private AlloyMaterials() {}
}
