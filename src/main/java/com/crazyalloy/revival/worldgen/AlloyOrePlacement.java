package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModPlacementModifiers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * Count, spread in the chunk and uniform height of one Alloy System ore variant, all read from the config: the
 * equivalent of {@code count + in_square + height_range}, adjustable without data packs.
 *
 * <pre>
 * { "type": "crazyalloy_revival:alloy_ore", "ore": "cobalt", "variant": "deepslate" }
 * </pre>
 */
public class AlloyOrePlacement extends PlacementModifier {
    public static final MapCodec<AlloyOrePlacement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            AlloyOre.CODEC.fieldOf("ore").forGetter(p -> p.ore),
            AlloyOre.Variant.CODEC.fieldOf("variant").forGetter(p -> p.variant)
    ).apply(inst, AlloyOrePlacement::new));

    private final AlloyOre ore;
    private final AlloyOre.Variant variant;

    public AlloyOrePlacement(AlloyOre ore, AlloyOre.Variant variant) {
        this.ore = ore;
        this.variant = variant;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos origin) {
        RevivalConfig.OreSettings s = ore.settings();
        if (!s.enabled.getAsBoolean()) {
            return Stream.empty();
        }
        boolean stone = variant == AlloyOre.Variant.STONE;
        int count = stone ? s.stoneVeins.getAsInt() : s.deepslateVeins.getAsInt();
        int a = stone ? s.stoneMinY.getAsInt() : s.deepslateMinY.getAsInt();
        int b = stone ? s.stoneMaxY.getAsInt() : s.deepslateMaxY.getAsInt();
        int minY = Math.max(Math.min(a, b), context.getMinY());
        int maxY = Math.min(Math.max(a, b), context.getLevel().getMaxY());
        if (count <= 0 || minY > maxY) {
            return Stream.empty();
        }
        return IntStream.range(0, count).mapToObj(i -> new BlockPos(
                origin.getX() + random.nextInt(16),
                minY + random.nextInt(maxY - minY + 1),
                origin.getZ() + random.nextInt(16)));
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModPlacementModifiers.ALLOY_ORE.get();
    }
}
