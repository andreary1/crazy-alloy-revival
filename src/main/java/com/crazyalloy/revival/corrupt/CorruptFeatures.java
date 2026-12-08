package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.registry.ModFeatures;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Worldgen features of the Corrupted Sector (1.0.0 part 6), one feature type per {@link CorruptedSectorFeature.Kind}. */
public final class CorruptFeatures {
    public static final DeferredHolder<Feature<?>, CorruptedSectorFeature> FLOATING_FRAGMENTS = kind("floating_fragments", CorruptedSectorFeature.Kind.FRAGMENTS);
    public static final DeferredHolder<Feature<?>, CorruptedSectorFeature> ECHO_TREES = kind("echo_trees", CorruptedSectorFeature.Kind.ECHO_TREES);
    public static final DeferredHolder<Feature<?>, CorruptedSectorFeature> GRID_PATCH = kind("grid_patch", CorruptedSectorFeature.Kind.GRID);
    public static final DeferredHolder<Feature<?>, CorruptedSectorFeature> BROKEN_WATERWAY = kind("broken_waterway", CorruptedSectorFeature.Kind.WATERWAY);

    private CorruptFeatures() {
    }

    private static DeferredHolder<Feature<?>, CorruptedSectorFeature> kind(String name, CorruptedSectorFeature.Kind kind) {
        return ModFeatures.FEATURES.register(name, () -> new CorruptedSectorFeature(NoneFeatureConfiguration.CODEC, kind));
    }

    public static void init() {
    }
}
