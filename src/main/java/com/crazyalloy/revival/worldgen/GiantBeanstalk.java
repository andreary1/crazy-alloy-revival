package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jspecify.annotations.Nullable;

/**
 * The shape of a Giant Beanstalk (0.9.0), built layer by layer from the root (the block where the bean was).
 * <ul>
 * <li>A twisted lime-green stalk: its centre sways in a slow spiral as it rises, wide at the base (where the tops of
 * the blocks show their concentric rings) and thinner towards the top.</li>
 * <li>A spiral staircase of flat leaves around it: half-block steps (leaf slabs), each half a block above the one before,
 * so the whole climb can be walked without jumping. A turn takes 26 steps (13 blocks), so there is plenty of headroom.
 * Every 13 steps a step is a wide leaf landing to rest on, and big flat leaves stick out between the turns.</li>
 * <li>At the top, a white platform of Cloud Blocks (radius 6) with an opening where the staircase comes up, and a 3 x 3
 * Cloud Teleport in its middle.</li>
 * </ul>
 * The stalk and the staircase need free space (air, plants, leaves or snow): {@link #checkSpace} finds anything in the
 * way before the Special Fertilizer is used up. Big leaves and landings are only placed where nothing else stands.
 */
public final class GiantBeanstalk {
    /** Steps in one turn of the staircase. */
    public static final int STEPS_PER_TURN = 26;
    private static final double STEP_ANGLE = Mth.TWO_PI / STEPS_PER_TURN;
    private static final double SWAY = 2.0;
    private static final double PLATFORM_RADIUS = 6.5;
    private static final double STAIR_WIDTH = 2.4;
    private static final int SCAN = 11;

    private GiantBeanstalk() {}

    public static int configuredHeight() {
        return RevivalConfig.BEANSTALK_HEIGHT.get();
    }

    /** Layers to place: the stalk, the platform layer (height - 1) and the teleport layer (height). */
    public static int layerCount(int height) {
        return height + 1;
    }

    // --- geometry ---------------------------------------------------------------------------

    private static double cx(int layer) {
        return SWAY * Math.sin(layer / 9.0);
    }

    private static double cz(int layer) {
        return SWAY * (Math.cos(layer / 13.0) - 1.0);
    }

    /** The block at the centre of the stalk in the given layer. */
    public static BlockPos centre(BlockPos root, int layer) {
        return root.offset((int) Math.round(cx(layer)), layer, (int) Math.round(cz(layer)));
    }

    private static double stalkRadius(int layer, int height) {
        if (layer < 3) {
            return 3.0;
        }
        if (layer < 6) {
            return 2.5;
        }
        return Mth.lerp(Math.min(1.0, layer / (double) height), 2.3, 1.6);
    }

    private static double stairInner(int layer, int height) {
        return Math.max(2.9, stalkRadius(layer, height) + 0.9);
    }

    /** Angle of step k (the steps go anticlockwise seen from above). */
    private static double stepAngle(int k) {
        return k * STEP_ANGLE;
    }

    private static boolean inBin(double angle, double centre, double width) {
        double d = Mth.wrapDegrees(Math.toDegrees(angle - centre));
        double half = Math.toDegrees(width) / 2.0;
        return d >= -half && d < half;
    }

    /** The highest step: its top is half a block under the platform. */
    private static int lastStep(int height) {
        return 2 * height - 2;
    }

    /** What goes at offset (dx, dz) from the root in the given layer, or null for nothing. */
    private static @Nullable BlockState shape(int layer, int height, double dx, double dz, boolean[] free) {
        free[0] = false;
        double rx = dx - cx(layer), rz = dz - cz(layer);
        double d = Math.sqrt(rx * rx + rz * rz);
        double angle = Math.atan2(rz, rx);
        int platform = height - 1;
        if (layer == height) {
            return Math.abs(rx) <= 1.5 && Math.abs(rz) <= 1.5 ? ModBlocks.CLOUD_TELEPORT.get().defaultBlockState() : null;
        }
        double inner = stairInner(layer, height), outer = inner + STAIR_WIDTH;
        if (layer == platform) {
            if (d > PLATFORM_RADIUS) {
                return null;
            }
            if (d >= inner - 0.2 && d <= outer) {
                if (inBin(angle, stepAngle(lastStep(height)), STEP_ANGLE)) {
                    return leaf(SlabType.BOTTOM);
                }
                // The opening the staircase comes up through.
                for (int k = lastStep(height) - 7; k < lastStep(height); k++) {
                    if (inBin(angle, stepAngle(k), STEP_ANGLE)) {
                        free[0] = true;
                        return null;
                    }
                }
            }
            // Headroom over the two layers of steps below (their centres sway, so check them cell by cell).
            for (int below = 1; below <= 2; below++) {
                BlockState under = shape(platform - below, height, dx, dz, new boolean[1]);
                if (under != null && under.is(ModBlocks.BEANSTALK_LEAF.get())) {
                    free[0] = true;
                    return null;
                }
            }
            return ModBlocks.CLOUD_BLOCK.get().defaultBlockState();
        }
        if (d <= stalkRadius(layer, height)) {
            return ModBlocks.GIANT_BEANSTALK.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        // Steps 2*layer (bottom half) and 2*layer + 1 (top half) live in this layer.
        for (int k = 2 * layer; k <= 2 * layer + 1 && k <= lastStep(height); k++) {
            boolean landing = k % 13 == 6;
            if (d >= inner && d <= (landing ? outer + 3.0 : outer) && inBin(angle, stepAngle(k), STEP_ANGLE)) {
                return leaf(k % 2 == 0 ? SlabType.BOTTOM : SlabType.TOP);
            }
        }
        // Big flat leaves sticking out between the turns, opposite the step of this layer.
        if (layer % 9 == 4 && layer < platform - 3 && d >= inner && d <= outer + 1.5
                && inBin(angle, stepAngle(2 * layer) + Math.PI, STEP_ANGLE * 1.6)) {
            return leaf(SlabType.BOTTOM);
        }
        return null;
    }

    private static BlockState leaf(SlabType type) {
        return ModBlocks.BEANSTALK_LEAF.get().defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    /** True for the stalk and the staircase (they must have room); false for big leaves, landings and the platform. */
    private static boolean essential(int layer, int height, double dx, double dz) {
        double rx = dx - cx(layer), rz = dz - cz(layer);
        double d = Math.sqrt(rx * rx + rz * rz);
        if (layer >= height - 1) {
            return d <= PLATFORM_RADIUS;
        }
        return d <= stairInner(layer, height) + STAIR_WIDTH;
    }

    // --- placing ----------------------------------------------------------------------------

    /** Blocks the beanstalk may grow through. */
    public static boolean canReplace(BlockState state) {
        return state.isAir() || state.canBeReplaced() || state.is(BlockTags.LEAVES) || state.is(BlockTags.REPLACEABLE_BY_TREES)
                || state.is(ModBlocks.MYSTERIOUS_BEAN.get());
    }

    /**
     * The first block in the way of the stalk, the staircase, the platform or the space just over it, or null if the
     * beanstalk has room. Also null-safe against the top of the world: returns the root itself when it would not fit.
     */
    public static @Nullable BlockPos checkSpace(LevelReader level, BlockPos root, int height) {
        if (root.getY() + height + 4 > level.getMaxY()) {
            return root.above(height);
        }
        boolean[] free = new boolean[1];
        for (int layer = 1; layer <= height + 3; layer++) {
            int shapeLayer = Math.min(layer, height - 1);
            for (int dx = -SCAN; dx <= SCAN; dx++) {
                for (int dz = -SCAN; dz <= SCAN; dz++) {
                    if (!essential(shapeLayer, height, dx, dz)) {
                        continue;
                    }
                    if (layer < height - 1 && shape(layer, height, dx, dz, free) == null) {
                        continue; // only the cells the stalk and the steps really use, and the platform area above
                    }
                    BlockPos pos = root.offset(dx, layer, dz);
                    if (!canReplace(level.getBlockState(pos))) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    /** Places one layer (0 = the ground layer around the root). */
    public static void placeLayer(LevelAccessor level, BlockPos root, int height, int layer) {
        boolean[] free = new boolean[1];
        for (int dx = -SCAN; dx <= SCAN; dx++) {
            for (int dz = -SCAN; dz <= SCAN; dz++) {
                if (layer == 0 && dx == 0 && dz == 0) {
                    continue; // the root itself
                }
                BlockState state = shape(layer, height, dx, dz, free);
                BlockPos pos = root.offset(dx, layer, dz);
                BlockState current = level.getBlockState(pos);
                if (state == null) {
                    if (free[0] && canReplace(current) && !current.isAir()) {
                        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                    }
                    continue;
                }
                if (canReplace(current)) {
                    level.setBlock(pos, state, 3);
                }
            }
        }
    }

    /** Places the whole beanstalk at once (used by tests and when the growth speed is 0). */
    public static void growAll(LevelAccessor level, BlockPos root, int height) {
        for (int layer = 0; layer < layerCount(height); layer++) {
            placeLayer(level, root, height, layer);
        }
    }

    /** The middle of the Cloud Teleport on top of a beanstalk. */
    public static BlockPos teleportCentre(BlockPos root, int height) {
        BlockPos c = centre(root, height - 1);
        return new BlockPos(c.getX(), root.getY() + height, c.getZ());
    }

    /** Called when the last layer is in place. */
    public static void finished(ServerLevel level, BlockPos root, int height) {
        BlockPos top = teleportCentre(root, height);
        level.playSound(null, top, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.5F, 1.2F);
        level.sendParticles(ParticleTypes.END_ROD, top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5, 30, 1.5, 0.5, 1.5, 0.02);
    }
}
