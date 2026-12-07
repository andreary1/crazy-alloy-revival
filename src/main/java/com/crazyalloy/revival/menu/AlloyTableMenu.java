package com.crazyalloy.revival.menu;

import com.crazyalloy.revival.recipe.AlloyTableInput;
import com.crazyalloy.revival.recipe.AlloyTableRecipe;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModMenus;
import com.crazyalloy.revival.registry.ModRecipes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;

/**
 * The Alloy Table's screen: a 7x7 grid (49 input slots) on the left, an arrow to the golden result slot on the right
 * and the player's inventory under the result. Taking the result uses one item from every filled grid slot.
 * Layout (in pixels, from the top left of the 312x176 window) is shared with the screen and the GUI texture.
 */
public class AlloyTableMenu extends AbstractContainerMenu {
    public static final int GRID = AlloyTableInput.SIZE;
    public static final int GRID_X = 8, GRID_Y = 18;
    public static final int RESULT_X = 206, RESULT_Y = 38;
    public static final int INV_X = 142, INV_Y = 94;
    public static final int RESULT_SLOT = 0;
    public static final int GRID_START = 1, GRID_END = GRID_START + GRID * GRID;
    public static final int INV_START = GRID_END, INV_END = INV_START + 27, HOTBAR_END = INV_END + 9;

    private final ContainerLevelAccess access;
    private final Player player;
    private final TransientCraftingContainer grid;
    private final ResultContainer result = new ResultContainer();

    public static AlloyTableMenu clientSide(int id, Inventory inventory, @Nullable RegistryFriendlyByteBuf extra) {
        return new AlloyTableMenu(id, inventory, ContainerLevelAccess.NULL);
    }

    public AlloyTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.ALLOY_TABLE.get(), id);
        this.access = access;
        this.player = inventory.player;
        this.grid = new TransientCraftingContainer(this, GRID, GRID);
        this.addSlot(new ResultSlot(RESULT_X, RESULT_Y));
        for (int row = 0; row < GRID; row++) {
            for (int col = 0; col < GRID; col++) {
                this.addSlot(new Slot(grid, row * GRID + col, GRID_X + col * 18, GRID_Y + row * 18));
            }
        }
        this.addStandardInventorySlots(inventory, INV_X, INV_Y);
    }

    public AlloyTableInput input() {
        List<ItemStack> items = new ArrayList<>(GRID * GRID);
        for (int i = 0; i < GRID * GRID; i++) {
            items.add(grid.getItem(i));
        }
        return new AlloyTableInput(items);
    }

    public static Optional<RecipeHolder<AlloyTableRecipe>> findRecipe(ServerLevel level, AlloyTableInput input) {
        return level.getServer().getRecipeManager().getRecipeFor(ModRecipes.ALLOY_TABLE_TYPE.get(), input, level);
    }

    public static Optional<RecipeHolder<com.crazyalloy.revival.recipe.AlloyArmorRecipe>> findArmorRecipe(ServerLevel level, AlloyTableInput input) {
        return level.getServer().getRecipeManager().getRecipeFor(ModRecipes.ALLOY_ARMOR_TYPE.get(), input, level);
    }

    /** What the grid makes: a shaped Alloy Table recipe, else an Alloy Armor piece, else nothing. */
    public static ItemStack craft(ServerLevel level, AlloyTableInput input) {
        Optional<RecipeHolder<AlloyTableRecipe>> shaped = findRecipe(level, input);
        if (shaped.isPresent()) {
            return shaped.get().value().assemble(input);
        }
        return findArmorRecipe(level, input).map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
    }

    @Override
    public void slotsChanged(Container container) {
        this.access.execute((level, pos) -> {
            if (level instanceof ServerLevel serverLevel) {
                ItemStack out = craft(serverLevel, input());
                this.result.setItem(0, out);
                this.broadcastChanges();
            }
        });
    }

    /** Uses one item from every filled grid slot (after the result was taken). */
    private void consumeGrid() {
        for (int i = 0; i < GRID * GRID; i++) {
            if (!grid.getItem(i).isEmpty()) {
                grid.removeItem(i, 1);
            }
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.grid));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.ALLOY_TABLE.get());
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return target.container != this.result && super.canTakeItemForPickAll(carried, target);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == RESULT_SLOT) {
            if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, copy);
        } else if (index >= INV_START) {
            if (!this.moveItemStackTo(stack, GRID_START, GRID_END, false)) {
                boolean moved = index < INV_END ? this.moveItemStackTo(stack, INV_END, HOTBAR_END, false)
                        : this.moveItemStackTo(stack, INV_START, INV_END, false);
                if (!moved) {
                    return ItemStack.EMPTY;
                }
            }
        } else if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    /** The golden result slot: read-only; taking from it crafts. */
    private class ResultSlot extends Slot {
        private int removeCount;

        ResultSlot(int x, int y) {
            super(result, 0, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public ItemStack remove(int amount) {
            if (this.hasItem()) {
                this.removeCount += Math.min(amount, this.getItem().getCount());
            }
            return super.remove(amount);
        }

        @Override
        protected void onQuickCraft(ItemStack picked, int count) {
            this.removeCount += count;
            this.checkTakeAchievements(picked);
        }

        @Override
        protected void checkTakeAchievements(ItemStack carried) {
            if (this.removeCount > 0) {
                carried.onCraftedBy(player, this.removeCount);
            }
            this.removeCount = 0;
        }

        @Override
        public void onTake(Player taker, ItemStack carried) {
            this.checkTakeAchievements(carried);
            consumeGrid();
            access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
        }
    }
}
