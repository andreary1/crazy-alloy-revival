package com.crazyalloy.revival.client.alloy;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.alloy.AlloyComposition;
import com.crazyalloy.revival.alloy.AlloyPiece;
import com.crazyalloy.revival.alloy.AlloyTextureComposer;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Worn Alloy Armor textures: the piece's index map painted with the section palettes, made once per
 * (piece, materials) combination and kept in a small least-recently-used cache. Nothing is generated per frame: a
 * texture is only built the first time a combination is drawn, and the oldest one is released when more than
 * {@link #MAX} are cached. The cache is emptied on resource reload and on logout.
 */
public final class AlloyArmorTextures {
    /** At most this many composed textures live at once (each is 128x128, 64 KB). */
    public static final int MAX = 64;
    private static final Map<AlloyPiece, int[]> INDEX = new EnumMap<>(AlloyPiece.class);
    private static final Map<AlloyPiece, int[]> SIZE = new EnumMap<>(AlloyPiece.class);
    private static final LinkedHashMap<String, Identifier> CACHE = new LinkedHashMap<>(16, 0.75F, true);
    private static int created;

    public static Identifier texture(AlloyPiece piece, @Nullable AlloyComposition composition) {
        String key = piece.id() + "|" + (composition == null ? "" : composition.cacheKey());
        Identifier id = CACHE.get(key);
        if (id != null) {
            return id;
        }
        int[] index = index(piece);
        int[] size = SIZE.get(piece);
        id = CrazyAlloyRevival.id("dynamic/alloy_armor/" + piece.id() + "_" + (created++));
        NativeImage image = new NativeImage(size[0], size[1], true);
        if (index.length > 0) {
            int[] pixels = composition == null
                    ? AlloyTextureComposer.compose(index, java.util.List.of())
                    : AlloyTextureComposer.compose(index, AlloyTextureComposer.materials(composition));
            for (int y = 0; y < size[1]; y++) {
                for (int x = 0; x < size[0]; x++) {
                    image.setPixel(x, y, pixels[y * size[0] + x]);
                }
            }
        }
        final Identifier label = id;
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(label::toString, image));
        CACHE.put(key, id);
        while (CACHE.size() > MAX) {
            var eldest = CACHE.entrySet().iterator().next();
            Minecraft.getInstance().getTextureManager().release(eldest.getValue());
            CACHE.remove(eldest.getKey());
        }
        return id;
    }

    private static int[] index(AlloyPiece piece) {
        int[] cached = INDEX.get(piece);
        if (cached != null) {
            return cached;
        }
        int[] pixels = new int[0];
        int w = 1, h = 1;
        Identifier file = CrazyAlloyRevival.id("textures/alloy_armor/" + piece.id() + "_index.png");
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(file); NativeImage img = NativeImage.read(in)) {
            w = img.getWidth();
            h = img.getHeight();
            pixels = new int[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    pixels[y * w + x] = img.getPixel(x, y);
                }
            }
        } catch (Exception e) {
            CrazyAlloyRevival.LOGGER.error("Could not read Alloy Armor index map {}", file, e);
        }
        INDEX.put(piece, pixels);
        SIZE.put(piece, new int[] {w, h});
        return pixels;
    }

    /** Releases every composed texture and forgets the index maps (resource reload, logout). */
    public static void clear() {
        Minecraft mc = Minecraft.getInstance();
        for (Identifier id : CACHE.values()) {
            mc.getTextureManager().release(id);
        }
        CACHE.clear();
        INDEX.clear();
        SIZE.clear();
    }

    public static int cached() {
        return CACHE.size();
    }

    private AlloyArmorTextures() {}
}
