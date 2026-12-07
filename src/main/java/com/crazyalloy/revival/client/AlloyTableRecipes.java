package com.crazyalloy.revival.client;

import com.crazyalloy.revival.recipe.AlloyTableRecipe;
import com.crazyalloy.revival.registry.ModRecipes;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

/**
 * The Alloy Table recipes the server sent to this client (it asks for them in OnDatapackSyncEvent), used by the
 * screen's recipe guide. Cleared on logout.
 */
public final class AlloyTableRecipes {
    private static List<RecipeHolder<AlloyTableRecipe>> recipes = List.of();
    private static List<RecipeHolder<com.crazyalloy.revival.recipe.AlloyArmorRecipe>> armor = List.of();

    public static void received(RecipeMap map) {
        recipes = map.byType(ModRecipes.ALLOY_TABLE_TYPE.get()).stream()
                .sorted(Comparator.comparing(h -> h.id().identifier().toString()))
                .toList();
        // Helmet, chestplate, leggings, boots: in armor-slot order, whatever the file names.
        armor = map.byType(ModRecipes.ALLOY_ARMOR_TYPE.get()).stream()
                .sorted(Comparator.comparingInt((RecipeHolder<com.crazyalloy.revival.recipe.AlloyArmorRecipe> h) ->
                                h.value().resultItem() instanceof com.crazyalloy.revival.alloy.AlloyArmorItem a ? a.piece().ordinal() : 99)
                        .thenComparing(h -> h.id().identifier().toString()))
                .toList();
    }

    public static void clear() {
        recipes = List.of();
        armor = List.of();
    }

    public static List<RecipeHolder<com.crazyalloy.revival.recipe.AlloyArmorRecipe>> armor() {
        return armor;
    }

    public static List<RecipeHolder<AlloyTableRecipe>> all() {
        return recipes;
    }

    private AlloyTableRecipes() {}
}
