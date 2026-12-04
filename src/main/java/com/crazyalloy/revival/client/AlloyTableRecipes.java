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

    public static void received(RecipeMap map) {
        recipes = map.byType(ModRecipes.ALLOY_TABLE_TYPE.get()).stream()
                .sorted(Comparator.comparing(h -> h.id().identifier().toString()))
                .toList();
    }

    public static void clear() {
        recipes = List.of();
    }

    public static List<RecipeHolder<AlloyTableRecipe>> all() {
        return recipes;
    }

    private AlloyTableRecipes() {}
}
