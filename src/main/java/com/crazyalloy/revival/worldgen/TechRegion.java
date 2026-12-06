package com.crazyalloy.revival.worldgen;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

/**
 * A TerraBlender region identical to vanilla except that Plains, Sunflower Plains, Birch Forests and Meadows become
 * Techville (1.0.0). Plains give it open, paved stretches; birch forests the overgrown parts; meadows the rises the
 * antennas stand on. Only chunks generated after installation are affected. The ground below stays vanilla for now
 * (the scrap caves come in a later part).
 */
public class TechRegion extends Region {
    public TechRegion(Identifier name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        this.addModifiedVanillaOverworldBiomes(mapper, builder -> {
            builder.replaceBiome(Biomes.PLAINS, ModWorldgen.TECHVILLE);
            builder.replaceBiome(Biomes.SUNFLOWER_PLAINS, ModWorldgen.TECHVILLE);
            builder.replaceBiome(Biomes.BIRCH_FOREST, ModWorldgen.TECHVILLE);
            builder.replaceBiome(Biomes.MEADOW, ModWorldgen.TECHVILLE);
        });
    }
}
