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
 * antennas stand on. Only chunks generated after installation are affected. The ground below Techville becomes the
 * Scrap Caverns (config {@code scrapCavernsEnabled}).
 */
public class TechRegion extends Region {
    private static final Climate.Parameter SURFACE_DEPTH = Climate.Parameter.point(0.0F);
    private static final Climate.Parameter CAVE_DEPTH = Climate.Parameter.span(0.2F, 1.0F);
    /** Same small penalty as the Mushroom Depths: vanilla cave biomes still win where their climate matches. */
    private static final float UNDERGROUND_OFFSET = 0.1F;
    private final boolean caverns;

    public TechRegion(Identifier name, int weight, boolean caverns) {
        super(name, RegionType.OVERWORLD, weight);
        this.caverns = caverns;
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        this.addModifiedVanillaOverworldBiomes(pair -> {
            mapper.accept(pair);
            if (!this.caverns) {
                return;
            }
            // Like the Mushroom Depths: every surface point gets an underground twin at cave depth, the Scrap Caverns
            // under Techville and the same biome under everything else, so the caverns stay below Techville (1.0.0 part 2).
            ResourceKey<Biome> biome = pair.getSecond();
            Climate.ParameterPoint p = pair.getFirst();
            if (p.depth().equals(SURFACE_DEPTH)) {
                mapper.accept(Pair.of(Climate.parameters(p.temperature(), p.humidity(), p.continentalness(), p.erosion(),
                        CAVE_DEPTH, p.weirdness(), UNDERGROUND_OFFSET), biome == ModWorldgen.TECHVILLE ? ModWorldgen.SCRAP_CAVERNS : biome));
            }
        }, builder -> {
            builder.replaceBiome(Biomes.PLAINS, ModWorldgen.TECHVILLE);
            builder.replaceBiome(Biomes.SUNFLOWER_PLAINS, ModWorldgen.TECHVILLE);
            builder.replaceBiome(Biomes.BIRCH_FOREST, ModWorldgen.TECHVILLE);
            builder.replaceBiome(Biomes.MEADOW, ModWorldgen.TECHVILLE);
        });
    }
}
