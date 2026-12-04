package com.crazyalloy.revival.recipe;

import com.crazyalloy.revival.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

/**
 * Alloy Table recipe: a shaped pattern of up to 7x7 cells. Spaces (or {@code ·} / {@code .}) are empty cells, other
 * characters are looked up in the key. A pattern smaller than 7x7 may sit anywhere in the grid; it is not mirrored.
 *
 * <pre>
 * { "type": "crazyalloy_revival:alloy_table",
 *   "pattern": [" XCCCCC", "XXLLLLC", "   GGLC", "  GGGLC", " GGG LC", "GGG  XX", "GG   X "],
 *   "key": { "C": "crazyalloy_revival:cobalt_ingot", ... },
 *   "result": { "id": "crazyalloy_revival:alloy_picker" } }
 * </pre>
 */
public class AlloyTableRecipe implements Recipe<AlloyTableInput> {
    private static final Codec<Character> SYMBOL = Codec.STRING.comapFlatMap(
            s -> s.length() == 1 && !isEmptySymbol(s.charAt(0)) ? DataResult.success(s.charAt(0)) : DataResult.error(() -> "Invalid key symbol '" + s + "'"),
            String::valueOf);

    public static final MapCodec<AlloyTableRecipe> CODEC = RecordCodecBuilder.<AlloyTableRecipe>mapCodec(inst -> inst.group(
            Codec.STRING.listOf(1, AlloyTableInput.SIZE).fieldOf("pattern").forGetter(r -> r.pattern),
            Codec.unboundedMap(SYMBOL, Ingredient.CODEC).fieldOf("key").forGetter(r -> r.key),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result)
    ).apply(inst, AlloyTableRecipe::new)).validate(AlloyTableRecipe::validate);
    public static final StreamCodec<RegistryFriendlyByteBuf, AlloyTableRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

    private final List<String> pattern;
    private final Map<Character, Ingredient> key;
    private final ItemStackTemplate result;
    private final int width;
    private final int height;
    /** The ingredient of each cell of the pattern, row by row; empty for an empty cell. */
    private final List<Optional<Ingredient>> cells;

    public AlloyTableRecipe(List<String> pattern, Map<Character, Ingredient> key, ItemStackTemplate result) {
        this.pattern = List.copyOf(pattern);
        this.key = Map.copyOf(key);
        this.result = result;
        this.height = pattern.size();
        this.width = pattern.stream().mapToInt(String::length).max().orElse(0);
        List<Optional<Ingredient>> list = new ArrayList<>();
        for (String row : pattern) {
            for (int x = 0; x < width; x++) {
                char c = x < row.length() ? row.charAt(x) : ' ';
                list.add(isEmptySymbol(c) ? Optional.empty() : Optional.ofNullable(key.get(c)));
            }
        }
        this.cells = List.copyOf(list);
    }

    private static boolean isEmptySymbol(char c) {
        return c == ' ' || c == '.' || c == '·';
    }

    private static DataResult<AlloyTableRecipe> validate(AlloyTableRecipe recipe) {
        if (recipe.width > AlloyTableInput.SIZE) {
            return DataResult.error(() -> "Alloy Table patterns are at most 7 wide");
        }
        for (String row : recipe.pattern) {
            for (char c : row.toCharArray()) {
                if (!isEmptySymbol(c) && !recipe.key.containsKey(c)) {
                    return DataResult.error(() -> "Pattern symbol '" + c + "' is not in the key");
                }
            }
        }
        return recipe.cells.stream().anyMatch(Optional::isPresent) ? DataResult.success(recipe) : DataResult.error(() -> "Empty pattern");
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** The ingredient of a pattern cell (column x, row y of the pattern), if the cell is not empty. */
    public Optional<Ingredient> cell(int x, int y) {
        return cells.get(y * width + x);
    }

    /** The column and row where the pattern sits in the grid, or null if it does not match. */
    public int[] matchOffset(AlloyTableInput input) {
        for (int oy = 0; oy <= AlloyTableInput.SIZE - height; oy++) {
            for (int ox = 0; ox <= AlloyTableInput.SIZE - width; ox++) {
                if (matchesAt(input, ox, oy)) {
                    return new int[] {ox, oy};
                }
            }
        }
        return null;
    }

    private boolean matchesAt(AlloyTableInput input, int ox, int oy) {
        for (int y = 0; y < AlloyTableInput.SIZE; y++) {
            for (int x = 0; x < AlloyTableInput.SIZE; x++) {
                ItemStack stack = input.get(x, y);
                int px = x - ox;
                int py = y - oy;
                Optional<Ingredient> want = px >= 0 && py >= 0 && px < width && py < height ? cell(px, py) : Optional.empty();
                if (want.isPresent() ? !want.get().test(stack) : !stack.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** How many units of each kind of ingredient the recipe takes, by key symbol. */
    public Map<Character, Integer> ingredientCounts() {
        Map<Character, Integer> counts = new java.util.TreeMap<>();
        for (String row : pattern) {
            for (char c : row.toCharArray()) {
                if (!isEmptySymbol(c)) {
                    counts.merge(c, 1, Integer::sum);
                }
            }
        }
        return counts;
    }

    public Map<Character, Ingredient> key() {
        return key;
    }

    @Override
    public boolean matches(AlloyTableInput input, Level level) {
        return matchOffset(input) != null;
    }

    @Override
    public ItemStack assemble(AlloyTableInput input) {
        return result.create();
    }

    public ItemStack resultPreview() {
        return result.create();
    }

    @Override
    public RecipeSerializer<AlloyTableRecipe> getSerializer() {
        return ModRecipes.ALLOY_TABLE_SERIALIZER.get();
    }

    @Override
    public RecipeType<AlloyTableRecipe> getType() {
        return ModRecipes.ALLOY_TABLE_TYPE.get();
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
