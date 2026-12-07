package com.crazyalloy.revival.alloy;

import java.util.List;
import net.minecraft.resources.Identifier;

/**
 * Paints an Alloy Armor index map (textures/alloy_armor/&lt;piece&gt;_index.png) with the palettes of a composition.
 * Index pixels (ARGB): alpha 0 = transparent; blue &gt; 127 = seam; otherwise red / 32 = section and green / 48 = tone
 * (0 outline .. 4 highlight). Pure code with no client classes, so the game tests can check it; the client wraps it in
 * a texture (AlloyArmorTextures).
 */
public final class AlloyTextureComposer {
    public static final int SEAM = 0xFF221C26;

    public static int[] compose(int[] index, List<Identifier> materials) {
        int[][] palettes = new int[8][];
        int[] out = new int[index.length];
        for (int i = 0; i < index.length; i++) {
            int p = index[i];
            if ((p >>> 24) < 128) {
                continue;
            }
            int r = (p >> 16) & 0xFF;
            int g = (p >> 8) & 0xFF;
            int b = p & 0xFF;
            if (b > 127) {
                out[i] = SEAM;
                continue;
            }
            int section = Math.min(7, Math.round(r / 32.0F));
            int tone = Math.min(AlloyMaterial.TONES - 1, Math.round(g / 48.0F));
            if (palettes[section] == null) {
                palettes[section] = section < materials.size() ? AlloyMaterials.palette(materials.get(section)) : AlloyMaterials.UNKNOWN_PALETTE;
            }
            out[i] = palettes[section][tone];
        }
        return out;
    }

    public static List<Identifier> materials(AlloyComposition composition) {
        return composition.sections().stream().map(AlloyComposition.Section::material).toList();
    }

    private AlloyTextureComposer() {}
}
