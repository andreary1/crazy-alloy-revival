package com.crazyalloy.revival.client.screen;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.client.AlloyTableRecipes;
import com.crazyalloy.revival.menu.AlloyTableMenu;
import com.crazyalloy.revival.recipe.AlloyTableInput;
import com.crazyalloy.revival.recipe.AlloyTableRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * "The Alloy Table": the 7x7 grid, an arrow, the golden result slot and the inventory below it. On the right, the
 * recipe guide: one button per Alloy Table recipe (today only the Alloy Picker). While the guide is shown, the
 * selected recipe is drawn in the grid: faded items where an ingredient is still missing, a green slot where the right
 * item is placed and a red slot where an item does not belong. Hovering the recipe button lists how many of each
 * material it needs.
 */
public class AlloyTableScreen extends AbstractContainerScreen<AlloyTableMenu> {
    private static final Identifier TEXTURE = CrazyAlloyRevival.id("textures/gui/container/alloy_table.png");
    public static final int WIDTH = 312, HEIGHT = 176;
    private static final int RECIPES_X = 246, RECIPES_Y = 38, MAX_RECIPES = 3;
    private static final int GHOST = 0x998B8B8B;
    private static final int RIGHT = 0x8038B048;
    private static final int WRONG = 0x90D03030;

    private boolean showGuide = true;
    private int selected;
    private Button guideButton;

    public AlloyTableScreen(AlloyTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        this.inventoryLabelX = AlloyTableMenu.INV_X;
        this.inventoryLabelY = AlloyTableMenu.INV_Y - 11;
    }

    @Override
    protected void init() {
        super.init();
        this.guideButton = this.addRenderableWidget(Button.builder(guideLabel(), b -> {
                    this.showGuide = !this.showGuide;
                    b.setMessage(guideLabel());
                })
                .bounds(this.leftPos + RECIPES_X - 4, this.topPos + RECIPES_Y + 26, 62, 16).build());
    }

    private Component guideLabel() {
        return Component.translatable(this.showGuide ? "gui.crazyalloy_revival.alloy_table.hide_guide" : "gui.crazyalloy_revival.alloy_table.show_guide");
    }

    private List<RecipeHolder<AlloyTableRecipe>> recipes() {
        List<RecipeHolder<AlloyTableRecipe>> all = AlloyTableRecipes.all();
        return all.size() > MAX_RECIPES ? all.subList(0, MAX_RECIPES) : all;
    }

    private Optional<AlloyTableRecipe> guide() {
        List<RecipeHolder<AlloyTableRecipe>> list = recipes();
        if (!this.showGuide || list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(list.get(Math.min(this.selected, list.size() - 1)).value());
    }

    /** Where the pattern sits in the grid: the position with the most correctly placed items (top left if none). */
    private static int[] offset(AlloyTableRecipe recipe, AlloyTableInput input) {
        int[] best = {0, 0};
        int bestScore = -1;
        for (int oy = 0; oy <= AlloyTableInput.SIZE - recipe.height(); oy++) {
            for (int ox = 0; ox <= AlloyTableInput.SIZE - recipe.width(); ox++) {
                int score = 0;
                for (int y = 0; y < recipe.height(); y++) {
                    for (int x = 0; x < recipe.width(); x++) {
                        Optional<Ingredient> want = recipe.cell(x, y);
                        if (want.isPresent() && want.get().test(input.get(ox + x, oy + y))) {
                            score++;
                        }
                    }
                }
                if (score > bestScore) {
                    bestScore = score;
                    best = new int[] {ox, oy};
                }
            }
        }
        return best;
    }

    /** What the guide wants in a grid cell (empty if nothing). */
    private static Optional<Ingredient> wanted(AlloyTableRecipe recipe, int[] off, int col, int row) {
        int x = col - off[0];
        int y = row - off[1];
        return x >= 0 && y >= 0 && x < recipe.width() && y < recipe.height() ? recipe.cell(x, y) : Optional.empty();
    }

    /** An example item for an ingredient; cycles through tag contents once a second. */
    private static ItemStack example(Ingredient ingredient) {
        List<Holder<Item>> items = ingredient.items().toList();
        if (items.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int i = (int) (System.currentTimeMillis() / 1000L % items.size());
        return new ItemStack(items.get(i));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x0 = this.leftPos;
        int y0 = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x0, y0, 0, 0, this.imageWidth, this.imageHeight, 512, 256);

        Optional<AlloyTableRecipe> guide = guide();
        if (guide.isPresent()) {
            AlloyTableRecipe recipe = guide.get();
            AlloyTableInput input = this.menu.input();
            int[] off = offset(recipe, input);
            for (int row = 0; row < AlloyTableInput.SIZE; row++) {
                for (int col = 0; col < AlloyTableInput.SIZE; col++) {
                    int sx = x0 + AlloyTableMenu.GRID_X + col * 18;
                    int sy = y0 + AlloyTableMenu.GRID_Y + row * 18;
                    ItemStack placed = input.get(col, row);
                    Optional<Ingredient> want = wanted(recipe, off, col, row);
                    if (placed.isEmpty()) {
                        if (want.isPresent()) {
                            graphics.fakeItem(example(want.get()), sx, sy);
                            graphics.fill(sx, sy, sx + 16, sy + 16, GHOST);
                        }
                    } else {
                        boolean right = want.isPresent() && want.get().test(placed);
                        graphics.fill(sx, sy, sx + 16, sy + 16, right ? RIGHT : WRONG);
                    }
                }
            }
            if (!this.menu.getSlot(AlloyTableMenu.RESULT_SLOT).hasItem()) {
                int rx = x0 + AlloyTableMenu.RESULT_X;
                int ry = y0 + AlloyTableMenu.RESULT_Y;
                graphics.fakeItem(recipe.resultPreview(), rx, ry);
                graphics.fill(rx, ry, rx + 16, ry + 16, 0x99C9A028);
            }
        }

        List<RecipeHolder<AlloyTableRecipe>> list = recipes();
        for (int i = 0; i < list.size(); i++) {
            int bx = x0 + RECIPES_X + i * 18;
            int by = y0 + RECIPES_Y;
            if (i == this.selected) {
                graphics.fill(bx - 1, by - 1, bx + 17, by + 17, this.showGuide ? 0xFF9A52E0 : 0xFF6E6E6E);
            }
            graphics.item(list.get(i).value().resultPreview(), bx, by);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        graphics.text(this.font, Component.translatable("gui.crazyalloy_revival.alloy_table.recipes"), RECIPES_X - 4, RECIPES_Y - 14, 0xFF404040, false);
        if (recipes().isEmpty()) {
            graphics.text(this.font, Component.literal("-"), RECIPES_X + 2, RECIPES_Y + 4, 0xFF606060, false);
        }
    }

    private int hoveredRecipe(double mouseX, double mouseY) {
        int relX = (int) mouseX - this.leftPos - RECIPES_X;
        int relY = (int) mouseY - this.topPos - RECIPES_Y;
        if (relY < 0 || relY >= 16 || relX < 0) {
            return -1;
        }
        int i = relX / 18;
        return relX % 18 < 16 && i < recipes().size() ? i : -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int i = hoveredRecipe(event.x(), event.y());
        if (i >= 0) {
            if (i == this.selected) {
                this.showGuide = !this.showGuide;
            } else {
                this.selected = i;
                this.showGuide = true;
            }
            this.guideButton.setMessage(guideLabel());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int i = hoveredRecipe(mouseX, mouseY);
        if (i >= 0) {
            AlloyTableRecipe recipe = recipes().get(i).value();
            List<Component> lines = new ArrayList<>();
            lines.add(recipe.resultPreview().getHoverName());
            for (Map.Entry<Character, Integer> e : recipe.ingredientCounts().entrySet()) {
                Ingredient ingredient = recipe.key().get(e.getKey());
                Component name = ingredient == null ? Component.literal("?") : example(ingredient).getHoverName();
                lines.add(Component.translatable("gui.crazyalloy_revival.alloy_table.needs", e.getValue(), name).withStyle(ChatFormatting.GRAY));
            }
            lines.add(Component.translatable("gui.crazyalloy_revival.alloy_table.click").withStyle(ChatFormatting.DARK_GRAY));
            graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
            return;
        }
        // Name of the missing ingredient under the mouse.
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.menu.getCarried().isEmpty()) {
            int index = this.hoveredSlot.index - AlloyTableMenu.GRID_START;
            Optional<AlloyTableRecipe> guide = guide();
            if (guide.isPresent() && index >= 0 && index < AlloyTableInput.SIZE * AlloyTableInput.SIZE) {
                int[] off = offset(guide.get(), this.menu.input());
                wanted(guide.get(), off, index % AlloyTableInput.SIZE, index / AlloyTableInput.SIZE).ifPresent(ing ->
                        graphics.setTooltipForNextFrame(example(ing).getHoverName(), mouseX, mouseY));
            }
        }
    }
}
