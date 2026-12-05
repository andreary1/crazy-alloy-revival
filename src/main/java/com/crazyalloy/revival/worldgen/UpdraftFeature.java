package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.block.entity.UpdraftBlockEntity;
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
 * A natural updraft of the Cloud Dimension (0.9.0): an Updraft Vent set into the top of a cloud mass, a clear column
 * of {@link #MIN_HEIGHT}–{@link #MAX_HEIGHT} blocks of air over it, and a ring of cloud at the top to land on (open in
 * the middle, where the column passes). The ring can be seen from the vent, so the destination is clear before
 * stepping in; the rising air stops half a block above the ring's floor, so stepping sideways lands on it.
 * <p>
 * It only generates where the whole column and the space over the ring are open air.
 */
public class UpdraftFeature extends Feature<NoneFeatureConfiguration> {
    public static final int MIN_HEIGHT = 12, MAX_HEIGHT = 26;
    public static final double RING_INNER = 1.75, RING_OUTER = 4.3;

    public UpdraftFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos vent = context.origin().below();
        if (!level.getBlockState(vent).is(ModBlocks.CLOUD_BLOCK.get())) {
            return false;
        }
        int height = MIN_HEIGHT + random.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1);
        if (vent.getY() + height + 5 > level.getMaxY()) {
            return false;
        }
        if (!clear(level, vent, height)) {
            return false;
        }
        build(level, vent, height);
        return true;
    }

    /** The column (3x3 core) up to the top, and the ring and 3 blocks over it, must be air. */
    public static boolean clear(WorldGenLevel level, BlockPos vent, int height) {
        int r = (int) Math.ceil(RING_OUTER);
        for (int dy = 1; dy <= height + 3; dy++) {
            boolean ringLayer = dy >= height - 1;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > (ringLayer ? RING_OUTER : 1.6)) {
                        continue;
                    }
                    if (!level.getBlockState(vent.offset(dx, dy, dz)).isAir()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** Places the vent (with its height) and the landing ring. */
    public static void build(WorldGenLevel level, BlockPos vent, int height) {
        level.setBlock(vent, ModBlocks.UPDRAFT_VENT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(vent) instanceof UpdraftBlockEntity be) {
            be.setHeight(height);
        }
        BlockState cloud = ModBlocks.CLOUD_BLOCK.get().defaultBlockState();
        int floorY = height - 1; // relative to the vent: the floor's top is at vent.y + height
        int r = (int) Math.ceil(RING_OUTER);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d >= RING_INNER && d <= RING_OUTER) {
                    level.setBlock(vent.offset(dx, floorY, dz), cloud, Block.UPDATE_CLIENTS);
                    // A softer, uneven underside so it reads as a cloud and not a plate.
                    if (d >= 2.4 && d <= 3.8 && ((dx * 31 + dz * 17) & 3) != 0) {
                        level.setBlock(vent.offset(dx, floorY - 1, dz), cloud, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }
}
