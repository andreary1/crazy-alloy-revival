package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Stretches of old road in Techville (1.0.0): a three-wide strip of asphalt with a dashed centre line, up to
 * {@link #HALF_LENGTH} blocks each way from the origin along x or z. It follows the ground (it only replaces the top
 * block of the terrain: grass, dirt or concrete), stops where the ground jumps more than one block, and has gaps and
 * cracked bits where soil and grass have taken it back, so some roads read clearly and others fade out.
 */
public class TechvilleRoadFeature extends Feature<NoneFeatureConfiguration> {
    public static final int HALF_LENGTH = 13;

    public TechvilleRoadFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction across = along.getClockWise();
        BlockState asphalt = ModBlocks.ASPHALT.get().defaultBlockState();
        BlockState line = ModBlocks.ASPHALT_LINE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis());
        BlockState cracked = ModBlocks.CRACKED_TECHVILLE_CONCRETE.get().defaultBlockState();
        int placed = 0;
        for (int dirSign : new int[] {1, -1}) {
            int lastY = surface(level, origin);
            int length = HALF_LENGTH - random.nextInt(6);
            for (int i = dirSign == 1 ? 0 : 1; i <= length; i++) {
                BlockPos center = origin.relative(along, i * dirSign);
                int y = surface(level, center);
                if (Math.abs(y - lastY) > 1) {
                    break;
                }
                lastY = y;
                for (int w = -1; w <= 1; w++) {
                    BlockPos col = center.relative(across, w);
                    int cy = surface(level, col);
                    if (Math.abs(cy - y) > 1) {
                        continue;
                    }
                    BlockPos top = new BlockPos(col.getX(), cy, col.getZ());
                    BlockState ground = level.getBlockState(top);
                    if (!replaceable(ground)) {
                        continue;
                    }
                    float r = random.nextFloat();
                    if (r < 0.1F) {
                        continue;                       // grass has taken this bit back
                    }
                    BlockState put = r < 0.18F ? cracked : w == 0 && Math.floorMod(i, 4) < 2 ? line : asphalt;
                    level.setBlock(top, put, Block.UPDATE_CLIENTS);
                    BlockState above = level.getBlockState(top.above());
                    if (above.is(BlockTags.REPLACEABLE_BY_TREES) || above.is(BlockTags.FLOWERS)) {
                        level.setBlock(top.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                    placed++;
                }
            }
        }
        return placed > 0;
    }

    private static int surface(WorldGenLevel level, BlockPos pos) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, pos.getX(), pos.getZ()) - 1;
    }

    private static boolean replaceable(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(ModBlocks.TECHVILLE_CONCRETE.get()) || state.is(ModBlocks.CRACKED_TECHVILLE_CONCRETE.get())
                || state.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
    }
}
