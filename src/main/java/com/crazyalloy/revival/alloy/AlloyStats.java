package com.crazyalloy.revival.alloy;

import java.util.Optional;
import net.minecraft.world.item.equipment.ArmorType;

/**
 * Alloy Armor stats: the average of the materials' own armor pieces, weighted by how many grid cells each section
 * takes. For a piece of type T with sections s (cells n_s, material m_s):
 *
 * <pre>
 *   armor      = round_to_0.5( Σ n_s · defense(m_s, T)    / Σ n_s )
 *   toughness  = round_to_0.1( Σ n_s · toughness(m_s)     / Σ n_s )
 *   durability = round       ( Σ n_s · durability(m_s, T) / Σ n_s )
 * </pre>
 *
 * A uniform piece has exactly its material's stats (all-Jade helmet = Jade Helmet) and a mix always lies between its
 * weakest and strongest material, so Alloy Armor never beats the materials it is made of. A section whose material is no
 * longer known counts as 0 armor, 0 toughness and 1/4 of the piece's average durability.
 */
public final class AlloyStats {
    public static double armor(AlloyComposition c, ArmorType type) {
        return Math.round(weighted(c, m -> (double) m.defense(type), 0.0) * 2.0) / 2.0;
    }

    public static double toughness(AlloyComposition c) {
        return Math.round(weighted(c, m -> (double) m.stats().toughness(), 0.0) * 10.0) / 10.0;
    }

    public static double knockbackResistance(AlloyComposition c) {
        return Math.round(weighted(c, m -> (double) m.stats().knockbackResistance(), 0.0) * 100.0) / 100.0;
    }

    public static int durability(AlloyComposition c, ArmorType type) {
        double known = weighted(c, m -> (double) m.durability(type), -1.0);
        return Math.max(1, (int) Math.round(known));
    }

    public static int enchantability(AlloyComposition c) {
        return (int) Math.round(weighted(c, m -> (double) m.stats().enchantmentValue(), 0.0));
    }

    /** Cell-weighted average; unknown sections count as {@code unknownValue} (negative: a quarter of the known average). */
    private static double weighted(AlloyComposition c, java.util.function.ToDoubleFunction<AlloyMaterial> value, double unknownValue) {
        double sum = 0.0;
        int cells = 0;
        int unknownCells = 0;
        double knownSum = 0.0;
        int knownCells = 0;
        for (AlloyComposition.Section s : c.sections()) {
            Optional<AlloyMaterial> m = AlloyMaterials.byId(s.material());
            cells += s.cells();
            if (m.isPresent()) {
                double v = value.applyAsDouble(m.get()) * s.cells();
                sum += v;
                knownSum += v;
                knownCells += s.cells();
            } else {
                unknownCells += s.cells();
            }
        }
        if (cells == 0) {
            return 0.0;
        }
        if (unknownCells > 0) {
            double u = unknownValue >= 0 ? unknownValue : (knownCells > 0 ? knownSum / knownCells / 4.0 : 1.0);
            sum += u * unknownCells;
        }
        return sum / cells;
    }

    private AlloyStats() {}
}
