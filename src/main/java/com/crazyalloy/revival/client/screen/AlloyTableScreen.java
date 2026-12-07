package com.crazyalloy.revival.client.screen;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.alloy.AlloyArmorItem;
import com.crazyalloy.revival.alloy.AlloyComposition;
import com.crazyalloy.revival.alloy.AlloyLayouts;
import com.crazyalloy.revival.alloy.AlloyMaterial;
import com.crazyalloy.revival.alloy.AlloyMaterials;
import com.crazyalloy.revival.client.AlloyTableRecipes;
import com.crazyalloy.revival.client.alloy.AlloyClient;
import com.crazyalloy.revival.menu.AlloyTableMenu;
import com.crazyalloy.revival.recipe.AlloyArmorRecipe;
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
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * "The Alloy Table": the 7x7 grid, an arrow, the golden result slot and the inventory below it. On the right, the
 * recipe guide: one button per Alloy Table recipe, three per page (the shaped recipes, then the four Alloy Armor
 * pieces). While the guide is shown, the selected recipe is drawn in the grid.
 * <ul>
 * <li>Shaped recipes: faded items where an ingredient is still missing, green where the right item is placed, red where
 * an item does not belong.</li>
 * <li>Alloy Armor: dark lines along the section borders, each section tinted with the material placed in it (a faded
 * material item in its empty cells, cycling through the materials while the section is empty), red over a section
 * with mixed or non-alloy items and over items outside the pattern; the result slot previews the piece as it is so
 * far (gray for unfinished sections) and the line under it gives the result's points or the first problem.</li>
 * </ul>
 * When the grid holds only Alloy materials, the guide follows the armor recipe the items fit best until a recipe is
 * clicked.
 */
public class AlloyTableScreen extends AbstractContainerScreen<AlloyTableMenu> {
    private static final Identifier TEXTURE = CrazyAlloyRevival.id("textures/gui/container/alloy_table.png");
    public static final int WIDTH = 312, HEIGHT = 176;
    private static final int RECIPES_X = 246, RECIPES_Y = 38, PER_PAGE = 3;
    private static final int STATUS_X = 142, STATUS_Y = 60, STATUS_W = 96;
    private static final int GHOST = 0x998B8B8B;
    private static final int RIGHT = 0x8038B048;
    private static final int WRONG = 0x90D03030;
    private static final int BORDER = 0xFF2A1F33;

    /** A guide entry: a shaped recipe or an Alloy Armor recipe. */
    private record Entry(Optional<AlloyTableRecipe> shaped, Optional<AlloyArmorRecipe> armor) {
        ItemStack icon() {
            if (shaped.isPresent()) {
                return shaped.get().resultPreview();
            }
            AlloyArmorRecipe r = armor.orElseThrow();
            return r.resultItem() instanceof AlloyArmorItem item
                    ? item.create(AlloyComposition.uniform(item.piece(), cycle())) : new ItemStack(r.resultItem());
        }
    }

    private boolean showGuide = true;
    private boolean manual;
    private int selected;
    private int page;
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

    /** One material per second, for the faded items of empty sections and the recipe icons. */
    private static AlloyMaterial cycle() {
        List<AlloyMaterial> all = new ArrayList<>(AlloyMaterials.all());
        return all.get((int) (System.currentTimeMillis() / 1000L % all.size()));
    }

    private static List<Entry> entries() {
        List<Entry> list = new ArrayList<>();
        AlloyTableRecipes.all().forEach(h -> list.add(new Entry(Optional.of(h.value()), Optional.empty())));
        AlloyTableRecipes.armor().forEach(h -> list.add(new Entry(Optional.empty(), Optional.of(h.value()))));
        return list;
    }

    private int pages(List<Entry> list) {
        return Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
    }

    private Optional<Entry> guide() {
        List<Entry> list = entries();
        if (!this.showGuide || list.isEmpty()) {
            return Optional.empty();
        }
        followGrid(list);
        return Optional.of(list.get(Math.min(this.selected, list.size() - 1)));
    }

    /** Follows the armor recipe the grid fits best while the grid holds only Alloy materials (until a click). */
    private void followGrid(List<Entry> list) {
        AlloyTableInput input = this.menu.input();
        boolean empty = true;
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (!s.isEmpty()) {
                empty = false;
                if (AlloyMaterials.byIngredient(s).isEmpty()) {
                    return;
                }
            }
        }
        if (empty) {
            this.manual = false;
            return;
        }
        if (this.manual) {
            return;
        }
        int best = -1;
        int bestScore = 0;
        for (int i = 0; i < list.size(); i++) {
            Optional<AlloyArmorRecipe> r = list.get(i).armor();
            if (r.isPresent()) {
                AlloyArmorRecipe.Check check = r.get().check(input);
                int score = check.filled(r.get(), input) * 2 - check.strayCells().size() * 3;
                if (score > bestScore) {
                    bestScore = score;
                    best = i;
                }
            }
        }
        if (best >= 0) {
            this.selected = best;
            this.page = best / PER_PAGE;
        }
    }

    /** Where a shaped pattern sits in the grid: the position with the most correctly placed items (top left if none). */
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

    private static Optional<Ingredient> wanted(AlloyTableRecipe recipe, int[] off, int col, int row) {
        int x = col - off[0];
        int y = row - off[1];
        return x >= 0 && y >= 0 && x < recipe.width() && y < recipe.height() ? recipe.cell(x, y) : Optional.empty();
    }

    private static ItemStack example(Ingredient ingredient) {
        List<Holder<Item>> items = ingredient.items().toList();
        if (items.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int i = (int) (System.currentTimeMillis() / 1000L % items.size());
        return new ItemStack(items.get(i));
    }

    private int slotX(int col) {
        return this.leftPos + AlloyTableMenu.GRID_X + col * 18;
    }

    private int slotY(int row) {
        return this.topPos + AlloyTableMenu.GRID_Y + row * 18;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x0 = this.leftPos;
        int y0 = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x0, y0, 0, 0, this.imageWidth, this.imageHeight, 512, 256);

        Optional<Entry> guide = guide();
        if (guide.isPresent() && guide.get().shaped().isPresent()) {
            drawShapedGuide(graphics, guide.get().shaped().get());
        } else if (guide.isPresent()) {
            drawArmorGuide(graphics, guide.get().armor().orElseThrow());
        }

        List<Entry> list = entries();
        this.page = Math.min(this.page, pages(list) - 1);
        for (int i = this.page * PER_PAGE; i < Math.min(list.size(), (this.page + 1) * PER_PAGE); i++) {
            int bx = x0 + RECIPES_X + (i % PER_PAGE) * 18;
            int by = y0 + RECIPES_Y;
            if (i == this.selected) {
                graphics.fill(bx - 1, by - 1, bx + 17, by + 17, this.showGuide ? 0xFF9A52E0 : 0xFF6E6E6E);
            }
            graphics.item(list.get(i).icon(), bx, by);
        }
    }

    private void drawShapedGuide(GuiGraphicsExtractor graphics, AlloyTableRecipe recipe) {
        AlloyTableInput input = this.menu.input();
        int[] off = offset(recipe, input);
        for (int row = 0; row < AlloyTableInput.SIZE; row++) {
            for (int col = 0; col < AlloyTableInput.SIZE; col++) {
                int sx = slotX(col);
                int sy = slotY(row);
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
            int rx = this.leftPos + AlloyTableMenu.RESULT_X;
            int ry = this.topPos + AlloyTableMenu.RESULT_Y;
            graphics.fakeItem(recipe.resultPreview(), rx, ry);
            graphics.fill(rx, ry, rx + 16, ry + 16, 0x99C9A028);
        }
    }

    private void drawArmorGuide(GuiGraphicsExtractor graphics, AlloyArmorRecipe recipe) {
        AlloyTableInput input = this.menu.input();
        AlloyArmorRecipe.Check check = recipe.check(input);
        AlloyMaterial idle = cycle();
        for (int row = 0; row < AlloyTableInput.SIZE; row++) {
            for (int col = 0; col < AlloyTableInput.SIZE; col++) {
                int sx = slotX(col);
                int sy = slotY(row);
                ItemStack placed = input.get(col, row);
                int s = recipe.sectionAt(col, row);
                if (s < 0) {
                    if (!placed.isEmpty()) {
                        graphics.fill(sx, sy, sx + 16, sy + 16, WRONG);
                    }
                    continue;
                }
                AlloyArmorRecipe.SectionCheck sc = check.sections().get(s);
                boolean bad = sc.state() == AlloyArmorRecipe.State.MIXED || sc.state() == AlloyArmorRecipe.State.INVALID;
                if (bad) {
                    graphics.fill(sx, sy, sx + 16, sy + 16, WRONG);
                } else if (placed.isEmpty()) {
                    AlloyMaterial m = sc.material().orElse(idle);
                    graphics.fakeItem(new ItemStack(m.ingredient().get()), sx, sy);
                    graphics.fill(sx, sy, sx + 16, sy + 16, GHOST);
                } else {
                    int color = sc.material().map(AlloyMaterial::color).orElse(0x808080);
                    graphics.fill(sx, sy, sx + 16, sy + 16, (color & 0xFFFFFF) | (sc.state() == AlloyArmorRecipe.State.COMPLETE ? 0x70000000 : 0x40000000));
                }
            }
        }
        // Section borders, drawn in the 2-pixel gaps between slots.
        for (int row = 0; row < AlloyTableInput.SIZE; row++) {
            for (int col = 0; col < AlloyTableInput.SIZE; col++) {
                int s = recipe.sectionAt(col, row);
                int sx = slotX(col);
                int sy = slotY(row);
                int right = col + 1 < AlloyTableInput.SIZE ? recipe.sectionAt(col + 1, row) : -1;
                int down = row + 1 < AlloyTableInput.SIZE ? recipe.sectionAt(col, row + 1) : -1;
                int left = col > 0 ? recipe.sectionAt(col - 1, row) : -1;
                int up = row > 0 ? recipe.sectionAt(col, row - 1) : -1;
                if (s < 0) {
                    continue;
                }
                if (right != s) {
                    graphics.fill(sx + 16, sy - 1, sx + 18, sy + 17, BORDER);
                }
                if (left != s) {
                    graphics.fill(sx - 2, sy - 1, sx, sy + 17, BORDER);
                }
                if (down != s) {
                    graphics.fill(sx - 1, sy + 16, sx + 17, sy + 18, BORDER);
                }
                if (up != s) {
                    graphics.fill(sx - 1, sy - 2, sx + 17, sy, BORDER);
                }
            }
        }
        // Preview of the piece as it is so far.
        if (!this.menu.getSlot(AlloyTableMenu.RESULT_SLOT).hasItem() && recipe.resultItem() instanceof AlloyArmorItem item) {
            List<AlloyComposition.Section> sections = new ArrayList<>();
            for (int s = 0; s < recipe.sections(); s++) {
                AlloyArmorRecipe.SectionCheck sc = check.sections().get(s);
                Identifier id = sc.state() == AlloyArmorRecipe.State.COMPLETE ? sc.material().orElseThrow().id() : AlloyLayouts.UNKNOWN;
                sections.add(new AlloyComposition.Section(id, recipe.cells().get(s)));
            }
            int rx = this.leftPos + AlloyTableMenu.RESULT_X;
            int ry = this.topPos + AlloyTableMenu.RESULT_Y;
            graphics.fakeItem(item.create(new AlloyComposition(sections)), rx, ry);
            graphics.fill(rx, ry, rx + 16, ry + 16, 0x55C9A028);
        }
    }

    /** The line under the result: the result's points, or the first problem of the armor guide. */
    private Optional<Component> status() {
        ItemStack result = this.menu.getSlot(AlloyTableMenu.RESULT_SLOT).getItem();
        AlloyComposition c = AlloyArmorItem.composition(result);
        if (c != null) {
            return Optional.of(Component.translatable("gui.crazyalloy_revival.alloy_table.result_points", AlloyClient.pointList(c.points())));
        }
        Optional<Entry> guide = guide();
        if (guide.isEmpty() || guide.get().armor().isEmpty()) {
            return Optional.empty();
        }
        AlloyArmorRecipe recipe = guide.get().armor().get();
        AlloyArmorRecipe.Check check = recipe.check(this.menu.input());
        if (!check.strayCells().isEmpty()) {
            return Optional.of(Component.translatable("gui.crazyalloy_revival.alloy_table.stray").withStyle(ChatFormatting.DARK_RED));
        }
        for (int s = 0; s < check.sections().size(); s++) {
            AlloyArmorRecipe.State state = check.sections().get(s).state();
            if (state == AlloyArmorRecipe.State.MIXED || state == AlloyArmorRecipe.State.INVALID) {
                return Optional.of(sectionLine(recipe, check, s).copy().withStyle(ChatFormatting.DARK_RED));
            }
        }
        return Optional.of(Component.translatable("gui.crazyalloy_revival.alloy_table.section_hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component regionName(AlloyArmorRecipe recipe, int s) {
        if (recipe.resultItem() instanceof AlloyArmorItem item && s < item.piece().sections()) {
            return Component.translatable("alloy_armor.crazyalloy_revival.region." + item.piece().region(s));
        }
        return Component.literal(String.valueOf((char) ('A' + s)));
    }

    private static Component sectionLine(AlloyArmorRecipe recipe, AlloyArmorRecipe.Check check, int s) {
        AlloyArmorRecipe.SectionCheck sc = check.sections().get(s);
        Component region = Component.literal((char) ('A' + s) + " · ").append(regionName(recipe, s));
        Component material = sc.material().map(m -> (Component) AlloyClient.materialName(m.id())).orElse(Component.literal("?"));
        String key = "gui.crazyalloy_revival.alloy_table.state." + sc.state().name().toLowerCase(java.util.Locale.ROOT);
        return switch (sc.state()) {
            case INCOMPLETE, COMPLETE -> Component.translatable(key, region, material);
            default -> Component.translatable(key, region);
        };
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        graphics.text(this.font, Component.translatable("gui.crazyalloy_revival.alloy_table.recipes"), RECIPES_X - 4, RECIPES_Y - 14, 0xFF404040, false);
        List<Entry> list = entries();
        if (list.isEmpty()) {
            graphics.text(this.font, Component.literal("-"), RECIPES_X + 2, RECIPES_Y + 4, 0xFF606060, false);
        }
        if (pages(list) > 1) {
            graphics.text(this.font, Component.literal("<"), RECIPES_X + 36, RECIPES_Y - 14, this.page > 0 ? 0xFF404040 : 0xFFA0A0A0, false);
            graphics.text(this.font, Component.literal((this.page + 1) + "/" + pages(list)), RECIPES_X + 43, RECIPES_Y - 14, 0xFF606060, false);
            graphics.text(this.font, Component.literal(">"), RECIPES_X + 58, RECIPES_Y - 14, this.page < pages(list) - 1 ? 0xFF404040 : 0xFFA0A0A0, false);
        }
        status().ifPresent(line -> {
            List<FormattedCharSequence> rows = this.font.split(line, STATUS_W);
            for (int i = 0; i < Math.min(2, rows.size()); i++) {
                graphics.text(this.font, rows.get(i), STATUS_X, STATUS_Y + i * 9, 0xFF404040, false);
            }
        });
    }

    private int hoveredRecipe(double mouseX, double mouseY) {
        int relX = (int) mouseX - this.leftPos - RECIPES_X;
        int relY = (int) mouseY - this.topPos - RECIPES_Y;
        if (relY < 0 || relY >= 16 || relX < 0) {
            return -1;
        }
        int i = relX / 18;
        int index = this.page * PER_PAGE + i;
        return relX % 18 < 16 && i < PER_PAGE && index < entries().size() ? index : -1;
    }

    /** -1 previous page, +1 next page, 0 none. */
    private int hoveredPageArrow(double mouseX, double mouseY) {
        int relX = (int) mouseX - this.leftPos - RECIPES_X;
        int relY = (int) mouseY - this.topPos - (RECIPES_Y - 14);
        if (relY < -2 || relY > 9 || pages(entries()) <= 1) {
            return 0;
        }
        if (relX >= 34 && relX < 42) {
            return -1;
        }
        return relX >= 56 && relX < 64 ? 1 : 0;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int arrow = hoveredPageArrow(event.x(), event.y());
        if (arrow != 0) {
            this.page = Math.max(0, Math.min(pages(entries()) - 1, this.page + arrow));
            return true;
        }
        int i = hoveredRecipe(event.x(), event.y());
        if (i >= 0) {
            if (i == this.selected) {
                this.showGuide = !this.showGuide;
            } else {
                this.selected = i;
                this.showGuide = true;
            }
            this.manual = true;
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
            Entry entry = entries().get(i);
            List<Component> lines = new ArrayList<>();
            if (entry.shaped().isPresent()) {
                AlloyTableRecipe recipe = entry.shaped().get();
                lines.add(recipe.resultPreview().getHoverName());
                for (Map.Entry<Character, Integer> e : recipe.ingredientCounts().entrySet()) {
                    Ingredient ingredient = recipe.key().get(e.getKey());
                    Component name = ingredient == null ? Component.literal("?") : example(ingredient).getHoverName();
                    lines.add(Component.translatable("gui.crazyalloy_revival.alloy_table.needs", e.getValue(), name).withStyle(ChatFormatting.GRAY));
                }
            } else {
                AlloyArmorRecipe recipe = entry.armor().get();
                lines.add(new ItemStack(recipe.resultItem()).getHoverName());
                lines.add(Component.translatable("gui.crazyalloy_revival.alloy_table.armor").withStyle(ChatFormatting.LIGHT_PURPLE));
                for (int s = 0; s < recipe.sections(); s++) {
                    lines.add(Component.literal((char) ('A' + s) + " · ").append(regionName(recipe, s))
                            .append(Component.literal(" (" + recipe.cells().get(s) + ")")).withStyle(ChatFormatting.GRAY));
                }
                lines.add(Component.translatable("gui.crazyalloy_revival.alloy_table.section_hint").withStyle(ChatFormatting.DARK_GRAY));
            }
            lines.add(Component.translatable("gui.crazyalloy_revival.alloy_table.click").withStyle(ChatFormatting.DARK_GRAY));
            graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
            return;
        }
        // The whole status line when hovering it (it is cut to two rows under the result).
        int sx = mouseX - this.leftPos - STATUS_X;
        int sy = mouseY - this.topPos - STATUS_Y;
        if (sx >= 0 && sx < STATUS_W && sy >= 0 && sy < 18) {
            status().ifPresent(line -> graphics.setTooltipForNextFrame(this.font, this.font.split(line, 200), mouseX, mouseY));
            return;
        }
        if (this.hoveredSlot == null || !this.menu.getCarried().isEmpty()) {
            return;
        }
        int index = this.hoveredSlot.index - AlloyTableMenu.GRID_START;
        if (index < 0 || index >= AlloyTableInput.SIZE * AlloyTableInput.SIZE) {
            return;
        }
        Optional<Entry> guide = guide();
        if (guide.isEmpty()) {
            return;
        }
        int col = index % AlloyTableInput.SIZE;
        int row = index / AlloyTableInput.SIZE;
        if (guide.get().armor().isPresent()) {
            AlloyArmorRecipe recipe = guide.get().armor().get();
            int s = recipe.sectionAt(col, row);
            if (s >= 0 && !this.hoveredSlot.hasItem()) {
                graphics.setTooltipForNextFrame(sectionLine(recipe, recipe.check(this.menu.input()), s), mouseX, mouseY);
            }
        } else if (!this.hoveredSlot.hasItem()) {
            AlloyTableRecipe recipe = guide.get().shaped().get();
            int[] off = offset(recipe, this.menu.input());
            wanted(recipe, off, col, row).ifPresent(ing -> graphics.setTooltipForNextFrame(example(ing).getHoverName(), mouseX, mouseY));
        }
    }
}
