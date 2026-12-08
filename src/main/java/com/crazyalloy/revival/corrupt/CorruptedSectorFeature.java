package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.aero.AeroBlocks;
import com.crazyalloy.revival.config.RevivalConfig;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The dressing of the Corrupted Sector (1.0.0 part 6): pieces of the Aero Gardens that the corruption damaged.
 * <ul>
 *   <li>{@link Kind#FRAGMENTS}: floating fragments of ground and tiles, slabs of terrain hanging still in the air
 *   (always above head height, so they never block a path).</li>
 *   <li>{@link Kind#ECHO_TREES}: the same tree repeated three times at an almost identical interval, the repetition of
 *   a broken copy; the trunk segments are shifted sideways, as if parts were misaligned.</li>
 *   <li>{@link Kind#GRID}: a rigid square or stripe of Fault Grid cut into the ground, with Null Block holes.</li>
 *   <li>{@link Kind#WATERWAY}: a suspended current that ends abruptly in mid-air on white pillars, with a frozen fountain
 *   column and a reservoir split into a clear and a dark half below.</li>
 * </ul>
 * Only on dry ground; config {@code corruptedFeatures} turns them off.
 */
public class CorruptedSectorFeature extends Feature<NoneFeatureConfiguration> {
    public enum Kind { FRAGMENTS, ECHO_TREES, GRID, WATERWAY }

    private final Kind kind;

    public CorruptedSectorFeature(Codec<NoneFeatureConfiguration> codec, Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!RevivalConfig.CORRUPTED_FEATURES.get()) {
            return false;
        }
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos o = context.origin();
        int gy = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, o.getX(), o.getZ());
        if (level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX(), o.getZ()) != gy) {
            return false;
        }
        BlockPos ground = new BlockPos(o.getX(), gy, o.getZ());
        return switch (this.kind) {
            case FRAGMENTS -> fragments(level, random, ground);
            case ECHO_TREES -> echoTrees(level, random, ground);
            case GRID -> grid(level, random, ground);
            case WATERWAY -> waterway(level, random, ground);
        };
    }

    private static boolean replaceable(WorldGenLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.isAir() || s.canBeReplaced();
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    // --- floating fragments --------------------------------------------------------------------
    private boolean fragments(WorldGenLevel level, RandomSource random, BlockPos ground) {
        int count = 2 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            BlockPos c = ground.offset(random.nextInt(9) - 4, 5 + random.nextInt(8), random.nextInt(9) - 4);
            int r = 1 + random.nextInt(2);
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz > r * r + 1) {
                        continue;
                    }
                    BlockPos top = c.offset(dx, 0, dz);
                    if (!replaceable(level, top)) {
                        continue;
                    }
                    boolean tiled = (i & 1) == 1;
                    set(level, top, tiled ? CorruptBlocks.CORRUPTED_TILE.get().defaultBlockState() : CorruptBlocks.CORRUPTED_TURF.get().defaultBlockState());
                    // A rough underside, deeper toward the middle.
                    int depth = r - Math.max(Math.abs(dx), Math.abs(dz)) + random.nextInt(2);
                    for (int d = 1; d <= depth; d++) {
                        BlockPos p = top.below(d);
                        if (replaceable(level, p)) {
                            set(level, p, (d == depth && random.nextInt(3) == 0 ? CorruptBlocks.NULL_BLOCK : CorruptBlocks.FAULT_GRID).get().defaultBlockState());
                        }
                    }
                    if (!tiled && random.nextInt(4) == 0 && replaceable(level, top.above())) {
                        set(level, top.above(), CorruptBlocks.STATIC_GRASS.get().defaultBlockState());
                    }
                }
            }
        }
        return true;
    }

    // --- echo trees ----------------------------------------------------------------------------
    private boolean echoTrees(WorldGenLevel level, RandomSource random, BlockPos ground) {
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int spacing = 5 + random.nextInt(2);
        int height = 4 + random.nextInt(2);
        int shift = random.nextBoolean() ? 1 : -1;
        Direction side = dir.getClockWise();
        boolean placed = false;
        for (int n = 0; n < 3; n++) {
            BlockPos at = ground.relative(dir, n * spacing + (n == 2 ? 1 : 0)); // "almost" identical interval
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, at.getX(), at.getZ());
            BlockPos base = new BlockPos(at.getX(), y, at.getZ());
            if (!level.getBlockState(base.below()).is(CorruptBlocks.CORRUPTED_TURF.get()) && !level.getBlockState(base.below()).is(CorruptBlocks.OVERSATURATED_GRASS.get())) {
                continue;
            }
            placed |= tree(level, base, height, side, shift);
        }
        return placed;
    }

    /** One misaligned tree: the upper half of the trunk and the crown are shifted one block sideways. */
    static boolean tree(WorldGenLevel level, BlockPos base, int height, Direction side, int shift) {
        for (int i = 0; i < height + 3; i++) {
            if (!replaceable(level, base.above(i)) || !replaceable(level, base.above(i).relative(side, shift))) {
                return false;
            }
        }
        BlockState log = CorruptBlocks.CORRUPTED_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        int split = height / 2;
        for (int i = 0; i < height; i++) {
            BlockPos p = i < split ? base.above(i) : base.above(i).relative(side, shift);
            set(level, p, log);
        }
        BlockPos top = base.above(height).relative(side, shift);
        BlockState leaves = CorruptBlocks.CORRUPTED_LEAVES.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
        for (int dy = -2; dy <= 1; dy++) {
            int r = dy >= 0 ? 1 : 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    // Square, blocky crowns: corners cut only on the top layer.
                    if (dy == 1 && Math.abs(dx) == r && Math.abs(dz) == r) {
                        continue;
                    }
                    BlockPos p = top.offset(dx, dy, dz);
                    if (replaceable(level, p)) {
                        set(level, p, leaves);
                    }
                }
            }
        }
        return true;
    }

    // --- grid patch ----------------------------------------------------------------------------
    private boolean grid(WorldGenLevel level, RandomSource random, BlockPos ground) {
        boolean stripe = random.nextBoolean();
        int w = stripe ? 2 : 3 + random.nextInt(3);
        int l = stripe ? 9 + random.nextInt(6) : w;
        boolean alongX = random.nextBoolean();
        for (int a = 0; a < l; a++) {
            for (int b = 0; b < w; b++) {
                int dx = alongX ? a - l / 2 : b - w / 2;
                int dz = alongX ? b - w / 2 : a - l / 2;
                int x = ground.getX() + dx, z = ground.getZ() + dz;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                BlockPos p = new BlockPos(x, y, z);
                BlockState s = level.getBlockState(p);
                if (!s.is(CorruptBlocks.CORRUPTED_TURF.get()) && !s.is(CorruptBlocks.OVERSATURATED_GRASS.get())) {
                    continue;
                }
                boolean hole = !stripe && random.nextInt(9) == 0;
                set(level, p, (hole ? CorruptBlocks.NULL_BLOCK : CorruptBlocks.FAULT_GRID).get().defaultBlockState());
                if (replaceable(level, p.above()) && !level.getBlockState(p.above()).isAir()) {
                    set(level, p.above(), Blocks.AIR.defaultBlockState());
                }
            }
        }
        return true;
    }

    // --- broken waterway ---------------------------------------------------------------------------
    private boolean waterway(WorldGenLevel level, RandomSource random, BlockPos ground) {
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = dir.getClockWise();
        int height = 8 + random.nextInt(4);
        int length = 7 + random.nextInt(5);
        BlockState current = AeroBlocks.SUSPENDED_CURRENT.get().defaultBlockState();
        BlockState rim = CorruptBlocks.CORRUPTED_TILE.get().defaultBlockState();
        BlockState frozen = CorruptBlocks.FROZEN_CURRENT.get().defaultBlockState();
        // Check the space first.
        for (int i = 0; i <= length; i++) {
            for (int w = -2; w <= 2; w++) {
                if (!replaceable(level, ground.relative(dir, i).relative(side, w).above(height))) {
                    return false;
                }
            }
        }
        // Channel: a tile trough of current running along dir, cut off abruptly at the far end.
        for (int i = 0; i <= length; i++) {
            BlockPos c = ground.relative(dir, i).above(height);
            for (int w = -2; w <= 2; w++) {
                BlockPos p = c.relative(side, w);
                set(level, p.below(), rim);
                if (Math.abs(w) == 2) {
                    set(level, p, rim);
                } else if (i < length) {
                    set(level, p, current);
                }
            }
            if (i % 4 == 0 && i < length - 1) {
                // White pillars, greyed by the corruption, under part of the channel.
                for (int y = 1; y < height; y++) {
                    BlockPos p = c.below(y);
                    if (!replaceable(level, p)) {
                        break;
                    }
                    set(level, p, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                }
            }
        }
        // Frozen fountain column with a split reservoir at the base, beside the start of the channel.
        BlockPos f = ground.relative(side, 5);
        int fy = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, f.getX(), f.getZ());
        BlockPos base = new BlockPos(f.getX(), fy - 1, f.getZ());
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos p = base.offset(dx, 0, dz);
                boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                if (edge) {
                    set(level, p, rim);
                    set(level, p.below(), rim);
                } else {
                    set(level, p.below(), rim);
                    // One half clear water, the other dark (Null Block floor under frozen current).
                    set(level, p, dx < 0 ? Blocks.WATER.defaultBlockState() : frozen);
                    if (dx >= 0) {
                        set(level, p.below(), CorruptBlocks.NULL_BLOCK.get().defaultBlockState());
                    }
                }
            }
        }
        int column = 4 + random.nextInt(3);
        for (int y = 1; y <= column; y++) {
            BlockPos p = base.above(y);
            if (replaceable(level, p)) {
                set(level, p, frozen);
            }
        }
        return true;
    }
}
