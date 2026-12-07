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
 * A TerraBlender region where Techville (1.0.0) is a biome of its own next to the vanilla ones. Inside this region,
 * the climate slots of Plains, Sunflower Plains, Birch Forests and Meadows are split in two along weirdness: one half
 * stays the vanilla biome, the other half is Techville. So those vanilla biomes still appear here too, and everywhere
 * outside the region they are untouched; Techville takes only a small share of their area (about half of their slots
 * in a region of weight 3 against vanilla's 10). Plains give it open, paved stretches; birch forests the overgrown
 * parts; meadows the rises the antennas stand on. Only chunks generated after installation are affected. The ground
 * below Techville becomes the Scrap Caverns (config {@code scrapCavernsEnabled}).
 */
public class TechRegion extends Region {
    private static final Climate.Parameter SURFACE_DEPTH = Climate.Parameter.point(0.0F);
    private static final Climate.Parameter CAVE_DEPTH = Climate.Parameter.span(0.2F, 1.0F);
    /** Same small penalty as the Mushroom Depths: vanilla cave biomes still win where their climate matches. */
    private static final float UNDERGROUND_OFFSET = 0.1F;
    /** The vanilla biomes whose climate slots Techville shares (half each). */
    public static final java.util.Set<ResourceKey<Biome>> SHARED = java.util.Set.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.BIRCH_FOREST, Biomes.MEADOW);
    private final boolean caverns;

    public TechRegion(Identifier name, int weight, boolean caverns) {
        super(name, RegionType.OVERWORLD, weight);
        this.caverns = caverns;
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        this.addModifiedVanillaOverworldBiomes(pair -> {
            for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> part : split(pair)) {
                mapper.accept(part);
                if (this.caverns) {
                    // Like the Mushroom Depths: every surface point gets an underground twin at cave depth, the Scrap
                    // Caverns under Techville and the same biome under everything else (1.0.0 part 2).
                    ResourceKey<Biome> biome = part.getSecond();
                    Climate.ParameterPoint p = part.getFirst();
                    if (p.depth().equals(SURFACE_DEPTH)) {
                        mapper.accept(Pair.of(Climate.parameters(p.temperature(), p.humidity(), p.continentalness(), p.erosion(),
                                CAVE_DEPTH, p.weirdness(), UNDERGROUND_OFFSET), biome == ModWorldgen.TECHVILLE ? ModWorldgen.SCRAP_CAVERNS : biome));
                    }
                }
            }
        }, builder -> {});
    }

    /** A shared vanilla slot becomes two: the lower half of its weirdness span stays vanilla, the upper half is Techville. */
    static java.util.List<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> split(Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair) {
        Climate.ParameterPoint p = pair.getFirst();
        Climate.Parameter w = p.weirdness();
        if (!SHARED.contains(pair.getSecond()) || !p.depth().equals(SURFACE_DEPTH) || w.max() - w.min() < 2) {
            return java.util.List.of(pair);
        }
        long mid = (w.min() + w.max()) / 2;
        Climate.ParameterPoint low = new Climate.ParameterPoint(p.temperature(), p.humidity(), p.continentalness(), p.erosion(), p.depth(),
                new Climate.Parameter(w.min(), mid), p.offset());
        Climate.ParameterPoint high = new Climate.ParameterPoint(p.temperature(), p.humidity(), p.continentalness(), p.erosion(), p.depth(),
                new Climate.Parameter(mid, w.max()), p.offset());
        return java.util.List.of(Pair.of(low, pair.getSecond()), Pair.of(high, ModWorldgen.TECHVILLE));
    }
}
