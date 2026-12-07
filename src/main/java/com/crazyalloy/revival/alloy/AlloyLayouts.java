package com.crazyalloy.revival.alloy;

import com.crazyalloy.revival.CrazyAlloyRevival;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;

/**
 * The standard section layouts of the four pieces (the same patterns as the recipe files under
 * {@code data/crazyalloy_revival/recipe/alloy_table/alloy_*.json}): letters are sections, dots are cells that must stay
 * empty. Used for uniform creative-tab pieces and checked against the recipe files by the game tests.
 */
public final class AlloyLayouts {
    public static final Identifier UNKNOWN = CrazyAlloyRevival.id("unknown");

    public static final List<String> HELMET = List.of(
            "AABBBCC",
            "AABBBCC",
            "DD...EE",
            "DD...EE",
            "DD...EE",
            ".......",
            ".......");
    public static final List<String> CHESTPLATE = List.of(
            "AA...BB",
            "AACCCBB",
            "AACCCBB",
            ".DDDDD.",
            ".DDDDD.",
            ".EEEEE.",
            ".EEEEE.");
    public static final List<String> LEGGINGS = List.of(
            "AABBBCC",
            "AABBBCC",
            "AA...CC",
            "AA...CC",
            "DD...EE",
            "DD...EE",
            "DD...EE");
    public static final List<String> BOOTS = List.of(
            ".......",
            ".......",
            ".AA.BB.",
            ".AA.BB.",
            ".AA.BB.",
            "CCC.DDD",
            "CCC.DDD");

    public static List<String> pattern(AlloyPiece piece) {
        return switch (piece) {
            case HELMET -> HELMET;
            case CHESTPLATE -> CHESTPLATE;
            case LEGGINGS -> LEGGINGS;
            case BOOTS -> BOOTS;
        };
    }

    /** Cells of each section of a pattern, in section order. */
    public static List<Integer> cells(List<String> pattern) {
        List<Integer> counts = new ArrayList<>();
        for (String row : pattern) {
            for (char c : row.toCharArray()) {
                if (c >= 'A' && c <= 'Z') {
                    int i = c - 'A';
                    while (counts.size() <= i) {
                        counts.add(0);
                    }
                    counts.set(i, counts.get(i) + 1);
                }
            }
        }
        return counts;
    }

    public static List<Integer> cells(AlloyPiece piece) {
        return cells(pattern(piece));
    }

    private AlloyLayouts() {}
}
