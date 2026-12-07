package com.crazyalloy.revival.recipe;

import com.crazyalloy.revival.alloy.AlloyArmorItem;
import com.crazyalloy.revival.alloy.AlloyComposition;
import com.crazyalloy.revival.alloy.AlloyLayouts;
import com.crazyalloy.revival.alloy.AlloyMaterial;
import com.crazyalloy.revival.alloy.AlloyMaterials;
import com.crazyalloy.revival.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

/**
 * Alloy Armor recipe at the Alloy Table: a full 7x7 pattern where each letter is a section and each dot a cell that
 * must stay empty. Every cell of a section must hold the same Alloy material (Jade, Tourmaline, Nexite Crystal);
 * different sections may use different materials. The result is the armor piece with each section's material saved
 * on it. Taking the result uses one item from every cell, like any Alloy Table recipe.
 *
 * <pre>
 * { "type": "crazyalloy_revival:alloy_armor",
 *   "pattern": ["AABBBCC", "AABBBCC", "DD...EE", "DD...EE", "DD...EE", ".......", "......."],
 *   "result": "crazyalloy_revival:alloy_helmet",
 *   "materials": ["crazyalloy_revival:jade", ...]   (optional: limits the accepted materials) }
 * </pre>
 */
public class AlloyArmorRecipe implements Recipe<AlloyTableInput> {
    public static final int SIZE = AlloyTableInput.SIZE;

    public static final MapCodec<AlloyArmorRecipe> CODEC = RecordCodecBuilder.<AlloyArmorRecipe>mapCodec(inst -> inst.group(
            Codec.STRING.listOf(SIZE, SIZE).fieldOf("pattern").forGetter(r -> r.pattern),
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("result").forGetter(r -> r.result),
            Identifier.CODEC.listOf().optionalFieldOf("materials", List.of()).forGetter(r -> r.materials)
    ).apply(inst, AlloyArmorRecipe::new)).validate(AlloyArmorRecipe::validate);
    public static final StreamCodec<RegistryFriendlyByteBuf, AlloyArmorRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

    private final List<String> pattern;
    private final Holder<Item> result;
    private final List<Identifier> materials;
    /** Section of each grid cell (row * 7 + column), or -1 for a cell that must stay empty. */
    private final int[] sectionOf = new int[SIZE * SIZE];
    private final List<Integer> cells;

    public AlloyArmorRecipe(List<String> pattern, Holder<Item> result, List<Identifier> materials) {
        this.pattern = List.copyOf(pattern);
        this.result = result;
        this.materials = List.copyOf(materials);
        for (int y = 0; y < SIZE; y++) {
            String row = y < pattern.size() ? pattern.get(y) : "";
            for (int x = 0; x < SIZE; x++) {
                char c = x < row.length() ? row.charAt(x) : '.';
                sectionOf[y * SIZE + x] = c >= 'A' && c <= 'Z' ? c - 'A' : -1;
            }
        }
        this.cells = AlloyLayouts.cells(this.pattern);
    }

    private static DataResult<AlloyArmorRecipe> validate(AlloyArmorRecipe r) {
        for (String row : r.pattern) {
            if (row.length() != SIZE) {
                return DataResult.error(() -> "Alloy Armor patterns are 7 rows of exactly 7 cells: '" + row + "'");
            }
            for (char c : row.toCharArray()) {
                if (c != '.' && (c < 'A' || c > 'Z')) {
                    return DataResult.error(() -> "Alloy Armor pattern cells are letters (sections) or '.' (empty), not '" + c + "'");
                }
            }
        }
        if (r.cells.isEmpty() || r.cells.contains(0)) {
            return DataResult.error(() -> "Alloy Armor sections must be lettered A, B, C... without gaps");
        }
        return DataResult.success(r);
    }

    public List<String> pattern() {
        return pattern;
    }

    public Item resultItem() {
        return result.value();
    }

    public int sections() {
        return cells.size();
    }

    public List<Integer> cells() {
        return cells;
    }

    /** Section of a grid cell, or -1 if the cell must stay empty. */
    public int sectionAt(int column, int row) {
        return sectionOf[row * SIZE + column];
    }

    public boolean accepts(AlloyMaterial material) {
        return materials.isEmpty() || materials.contains(material.id());
    }

    /** State of a section in the grid. */
    public enum State {
        /** No item in any of its cells. */
        EMPTY,
        /** Some cells filled (all with the same accepted material), others empty. */
        INCOMPLETE,
        /** Two or more materials in it. */
        MIXED,
        /** Holds an item that is not an accepted Alloy material. */
        INVALID,
        /** Full, one accepted material. */
        COMPLETE
    }

    public record SectionCheck(State state, Optional<AlloyMaterial> material) {}

    /**
     * Full check of a grid: the state of each section and the cells outside the pattern that hold an item.
     * Used both to match the recipe and by the screen to show what is wrong.
     */
    public record Check(List<SectionCheck> sections, List<Integer> strayCells) {
        public boolean valid() {
            return strayCells.isEmpty() && sections.stream().allMatch(s -> s.state() == State.COMPLETE);
        }

        /** How many cells of the pattern already hold an item (used to pick which recipe the screen shows). */
        public int filled(AlloyArmorRecipe recipe, AlloyTableInput input) {
            int n = 0;
            for (int i = 0; i < SIZE * SIZE; i++) {
                if (recipe.sectionOf[i] >= 0 && !input.getItem(i).isEmpty()) {
                    n++;
                }
            }
            return n;
        }
    }

    public Check check(AlloyTableInput input) {
        int n = sections();
        AlloyMaterial[] seen = new AlloyMaterial[n];
        boolean[] mixed = new boolean[n];
        boolean[] invalid = new boolean[n];
        int[] filled = new int[n];
        List<Integer> stray = new ArrayList<>();
        for (int i = 0; i < SIZE * SIZE; i++) {
            ItemStack stack = input.getItem(i);
            int s = sectionOf[i];
            if (s < 0) {
                if (!stack.isEmpty()) {
                    stray.add(i);
                }
                continue;
            }
            if (stack.isEmpty()) {
                continue;
            }
            filled[s]++;
            Optional<AlloyMaterial> m = AlloyMaterials.byIngredient(stack).filter(this::accepts);
            if (m.isEmpty()) {
                invalid[s] = true;
            } else if (seen[s] == null) {
                seen[s] = m.get();
            } else if (seen[s] != m.get()) {
                mixed[s] = true;
            }
        }
        List<SectionCheck> list = new ArrayList<>(n);
        for (int s = 0; s < n; s++) {
            State state = invalid[s] ? State.INVALID : mixed[s] ? State.MIXED : filled[s] == 0 ? State.EMPTY
                    : filled[s] < cells.get(s) ? State.INCOMPLETE : State.COMPLETE;
            list.add(new SectionCheck(state, Optional.ofNullable(seen[s])));
        }
        return new Check(List.copyOf(list), List.copyOf(stray));
    }

    /** The piece this grid makes, or empty if the grid does not satisfy the recipe. */
    public ItemStack build(AlloyTableInput input) {
        Check check = check(input);
        if (!check.valid() || !(result.value() instanceof AlloyArmorItem item) || item.piece().sections() != sections()) {
            return ItemStack.EMPTY;
        }
        List<AlloyComposition.Section> list = new ArrayList<>();
        for (int s = 0; s < sections(); s++) {
            list.add(new AlloyComposition.Section(check.sections().get(s).material().orElseThrow().id(), cells.get(s)));
        }
        return item.create(new AlloyComposition(list));
    }

    @Override
    public boolean matches(AlloyTableInput input, Level level) {
        return check(input).valid();
    }

    @Override
    public ItemStack assemble(AlloyTableInput input) {
        return build(input);
    }

    @Override
    public RecipeSerializer<AlloyArmorRecipe> getSerializer() {
        return ModRecipes.ALLOY_ARMOR_SERIALIZER.get();
    }

    @Override
    public RecipeType<AlloyArmorRecipe> getType() {
        return ModRecipes.ALLOY_ARMOR_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return ModRecipes.ALLOY_TABLE_CATEGORY.get();
    }
}
