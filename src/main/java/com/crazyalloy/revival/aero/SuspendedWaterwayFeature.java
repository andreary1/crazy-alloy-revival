package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.config.RevivalConfig;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Suspended Waterway (1.0.0, Aero Gardens): one stretch of the network of currents that crosses the sky of the
 * gardens. Built from Suspended Current blocks (never ordinary water, so the shape is fixed and the direction always
 * readable), three wide so a ridden Aero Dolphin fits:
 * <ol>
 *   <li>an entry basin on the ground: a white rim round a shallow pool;</li>
 *   <li>a shaft of up-current lifting from the basin to the channel height;</li>
 *   <li>a level channel along one direction, on white pillars for part of its length and hanging free for the rest;</li>
 *   <li>a landing terrace at the end (white tiles with a cyan border, corner pillars): the safe exit where riders slow
 *   down and step off;</li>
 *   <li>a down-current waterfall from the terrace's far edge into a pool on the ground.</li>
 * </ol>
 * Placed by the biome (rarely) and next to every new Arrival Plaza. Stays within 20 blocks of its middle.
 */
public class SuspendedWaterwayFeature extends Feature<NoneFeatureConfiguration> {
    public SuspendedWaterwayFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!RevivalConfig.AERO_WATERWAYS.get()) {
            return false;
        }
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int length = 12 + random.nextInt(8);
        int height = 9 + random.nextInt(6);
        BlockPos o = context.origin();
        BlockPos start = o.relative(dir, -(length / 2 + 5));
        int gy = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, start.getX(), start.getZ());
        if (level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, start.getX(), start.getZ()) != gy) {
            return false; // the basin needs dry ground
        }
        build(level, new BlockPos(start.getX(), gy, start.getZ()), dir, length, height, random);
        return true;
    }

    /**
     * Builds a waterway. {@code ground} is the first air block above the terrain at the basin's middle; the channel runs
     * {@code length} blocks toward {@code dir} at {@code height} blocks above it.
     */
    public static void build(WorldGenLevel level, BlockPos ground, Direction dir, int length, int height, RandomSource random) {
        Direction side = dir.getClockWise();
        BlockState tile = AeroBlocks.AERO_TILE.get().defaultBlockState();
        BlockState inlay = AeroBlocks.AERO_TILE_INLAY.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState up = current(Direction.UP), along = current(dir), down = current(Direction.DOWN);
        int top = ground.getY() + height;
        // 1. Entry basin.
        for (int a = -2; a <= 2; a++) {
            for (int s = -2; s <= 2; s++) {
                BlockPos p = at(ground, dir, side, a, s).below();
                boolean rim = Math.abs(a) == 2 || Math.abs(s) == 2;
                set(level, p, rim ? inlay : water);
                set(level, p.below(), tile);
                if (rim) {
                    set(level, p.above(), Blocks.AIR.defaultBlockState());
                }
            }
        }
        // 2. Up shaft (its top layer already turns along the channel).
        for (int y = ground.getY(); y <= top; y++) {
            for (int a = -1; a <= 1; a++) {
                for (int s = -1; s <= 1; s++) {
                    BlockPos p = at(ground, dir, side, a, s).atY(y);
                    set(level, p, y == top ? along : up);
                }
            }
        }
        // 3. Channel, with pillars under part of it.
        boolean pillars = true;
        for (int a = 2; a <= length; a++) {
            for (int s = -1; s <= 1; s++) {
                set(level, at(ground, dir, side, a, s).atY(top), along);
            }
            if (a % 6 == 0) {
                pillars = random.nextInt(3) != 0;
                if (pillars) {
                    pillar(level, at(ground, dir, side, a, 0).atY(top - 1), tile);
                }
            }
        }
        // 4. Landing terrace.
        int t0 = length + 1, t1 = length + 7;
        for (int a = t0; a <= t1; a++) {
            for (int s = -3; s <= 3; s++) {
                BlockPos p = at(ground, dir, side, a, s).atY(top - 1);
                boolean edge = a == t0 || a == t1 || Math.abs(s) == 3;
                set(level, p, edge ? inlay : tile);
                for (int h = 1; h <= 3; h++) {
                    set(level, p.above(h), Blocks.AIR.defaultBlockState());
                }
                if ((a == t0 || a == t1) && Math.abs(s) == 3) {
                    pillar(level, p.below(), tile);
                }
            }
        }
        // 5. Waterfall into a ground pool, just past the terrace's far edge.
        BlockPos fall = at(ground, dir, side, t1 + 1, 0);
        int fy = floor(level, fall.getX(), fall.getZ());
        for (int y = top + 1; y >= fy; y--) {
            set(level, fall.atY(y), down);
        }
        for (int a = -1; a <= 1; a++) {
            for (int s = -1; s <= 1; s++) {
                BlockPos p = at(fall, dir, side, a, s);
                int py = floor(level, p.getX(), p.getZ());
                BlockPos poolPos = p.atY(Math.min(py, fy) - 1);
                set(level, poolPos, water);
                set(level, poolPos.below(), Blocks.SAND.defaultBlockState());
            }
        }
    }

    /** Height of the terrain (ignoring water): worldgen heightmap while generating, the live one in a running world. */
    private static int floor(WorldGenLevel level, int x, int z) {
        return level.getHeight(level instanceof net.minecraft.server.level.ServerLevel ? Heightmap.Types.OCEAN_FLOOR : Heightmap.Types.OCEAN_FLOOR_WG, x, z);
    }

    private static BlockState current(Direction d) {
        return AeroBlocks.SUSPENDED_CURRENT.get().defaultBlockState().setValue(AeroCurrentBlock.FACING, d);
    }

    private static BlockPos at(BlockPos origin, Direction dir, Direction side, int a, int s) {
        return origin.relative(dir, a).relative(side, s);
    }

    private static void pillar(WorldGenLevel level, BlockPos from, BlockState state) {
        for (BlockPos p = from; p.getY() > level.getMinY(); p = p.below()) {
            BlockState s = level.getBlockState(p);
            if (!s.canBeReplaced() && s.getFluidState().isEmpty()) {
                break;
            }
            level.setBlock(p, state, Block.UPDATE_CLIENTS);
        }
    }

    private static void set(WorldGenLevel level, BlockPos p, BlockState state) {
        if (level.isOutsideBuildHeight(p)) {
            return;
        }
        level.setBlock(p, state, Block.UPDATE_CLIENTS);
    }
}
