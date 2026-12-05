package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A small Charged Cloud region (0.9.0): part of a cloud mass turned into dark storm cloud (a rounded patch about 9 to
 * 13 blocks across and a few deep), with a few dark mounds on top and 2 or 3 Storm Nodes set into its surface. The edge
 * of the patch is ragged, so the change from white to storm cloud is gradual rather than a hard line.
 */
public class ChargedCloudFeature extends Feature<NoneFeatureConfiguration> {
    public ChargedCloudFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos top = context.origin().below();
        if (!level.getBlockState(top).is(ModBlocks.CLOUD_BLOCK.get())) {
            return false;
        }
        BlockState charged = ModBlocks.CHARGED_CLOUD.get().defaultBlockState();
        double rx = 4.5 + random.nextDouble() * 2.0, rz = 4.5 + random.nextDouble() * 2.0, ry = 3.0;
        int r = (int) Math.ceil(Math.max(rx, rz)) + 1;
        int changed = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -4; dy <= 2; dy++) {
                    double e = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz) + (dy * dy) / (ry * ry);
                    // Ragged edge: the outer shell is only partly converted.
                    if (e > 1.0 || (e > 0.7 && random.nextFloat() < 0.45)) {
                        continue;
                    }
                    BlockPos p = top.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(ModBlocks.CLOUD_BLOCK.get())) {
                        level.setBlock(p, charged, Block.UPDATE_CLIENTS);
                        changed++;
                    }
                }
            }
        }
        if (changed < 30) {
            return changed > 0;
        }
        // Dark mounds on top.
        for (int i = 0; i < 3; i++) {
            BlockPos surface = surface(level, top.offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3));
            if (surface != null) {
                int mr = 1 + random.nextInt(2);
                for (int dx = -mr; dx <= mr; dx++) {
                    for (int dz = -mr; dz <= mr; dz++) {
                        for (int dy = 1; dy <= mr; dy++) {
                            if (dx * dx + dz * dz + dy * dy * 2 <= mr * mr + 1 && level.getBlockState(surface.offset(dx, dy, dz)).isAir()) {
                                level.setBlock(surface.offset(dx, dy, dz), charged, Block.UPDATE_CLIENTS);
                            }
                        }
                    }
                }
            }
        }
        // The Storm Nodes: on the open surface, apart from each other.
        int nodes = 2 + random.nextInt(2);
        for (int i = 0, placed = 0; i < 12 && placed < nodes; i++) {
            BlockPos surface = surface(level, top.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4));
            if (surface != null && level.getBlockState(surface.above()).isAir() && level.getBlockState(surface.above(2)).isAir()) {
                level.setBlock(surface, ModBlocks.STORM_NODE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                placed++;
            }
        }
        return true;
    }

    /** The highest Charged Cloud block of the column near {@code around}, with air over it. */
    private static BlockPos surface(WorldGenLevel level, BlockPos around) {
        for (int dy = 4; dy >= -5; dy--) {
            BlockPos p = around.above(dy);
            if (level.getBlockState(p).is(ModBlocks.CHARGED_CLOUD.get()) && level.getBlockState(p.above()).isAir()) {
                return p;
            }
        }
        return null;
    }
}
