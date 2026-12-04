package com.crazyalloy.revival.recipe;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** The 7x7 grid of an Alloy Table, row by row (slot = row * 7 + column). */
public record AlloyTableInput(List<ItemStack> items) implements RecipeInput {
    public static final int SIZE = 7;

    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    public ItemStack get(int column, int row) {
        return items.get(row * SIZE + column);
    }

    @Override
    public int size() {
        return SIZE * SIZE;
    }
}
