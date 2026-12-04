package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.registry.ModPlacementModifiers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/**
 * Adds the Alloy System ores to the biomes listed in the config (ids or {@code #tags}). The features go to the front
 * of the underground ores step, so they are placed before the biomes' own rock blobs (the Candy Cave's candy rock,
 * the Mushroom Depths' tuff and mud bands), which then cannot cover them.
 *
 * <pre>
 * { "type": "crazyalloy_revival:alloy_ores", "ores": [ { "ore": "cobalt", "features": ["crazyalloy_revival:ore_cobalt", ...] } ] }
 * </pre>
 */
public record AlloyOresBiomeModifier(List<Entry> ores) implements BiomeModifier {
    public record Entry(AlloyOre ore, List<Holder<PlacedFeature>> features) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                AlloyOre.CODEC.fieldOf("ore").forGetter(Entry::ore),
                PlacedFeature.CODEC.listOf().fieldOf("features").forGetter(Entry::features)
        ).apply(inst, Entry::new));
    }

    public static final MapCodec<AlloyOresBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Entry.CODEC.listOf().fieldOf("ores").forGetter(AlloyOresBiomeModifier::ores)
    ).apply(inst, AlloyOresBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) {
            return;
        }
        List<Holder<PlacedFeature>> step = builder.getGenerationSettings().getFeatures(GenerationStep.Decoration.UNDERGROUND_ORES);
        int insertAt = 0;
        for (Entry entry : ores) {
            if (!entry.ore().settings().enabled.getAsBoolean() || !matches(biome, entry.ore().settings().biomes.get())) {
                continue;
            }
            for (Holder<PlacedFeature> feature : entry.features()) {
                step.add(insertAt++, feature);
            }
        }
    }

    /** True if the biome is one of the entries: a biome id, or a biome tag written as {@code #namespace:path}. */
    public static boolean matches(Holder<Biome> biome, List<? extends String> entries) {
        for (String entry : entries) {
            String s = entry.trim();
            if (s.startsWith("#")) {
                Identifier id = Identifier.tryParse(s.substring(1));
                if (id != null && biome.is(TagKey.create(Registries.BIOME, id))) {
                    return true;
                }
            } else {
                Identifier id = Identifier.tryParse(s);
                if (id != null && biome.unwrapKey().map(k -> k.identifier().equals(id)).orElse(false)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ModPlacementModifiers.ALLOY_ORES_MODIFIER.get();
    }
}
