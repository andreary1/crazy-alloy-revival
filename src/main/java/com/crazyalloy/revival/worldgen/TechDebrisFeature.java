package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.block.tech.Condition;
import com.crazyalloy.revival.block.tech.MaintenanceBlock;
import com.crazyalloy.revival.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Small pieces of Techville's infrastructure scattered between the structures (1.0.0). One of:
 * <ul>
 *   <li>a street lamp: a metal post with a Service Lamp (working, sparking or dark);</li>
 *   <li>a control box: a Maintenance Panel on a concrete pad;</li>
 *   <li>a half-buried panel, sunk into the ground with its screen still showing;</li>
 *   <li>a scrap heap: a small mound of Scrap Piles with loose cables;</li>
 *   <li>a robot garden: Planter Boxes with flowers round a lamp, the kind the Gardener Robots keep tidy.</li>
 * </ul>
 * Every maintenance block placed here has wear (it can break down; robots repair it). Only builds on natural ground.
 */
public class TechDebrisFeature extends Feature<NoneFeatureConfiguration> {
    public TechDebrisFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos o = context.origin();
        BlockPos ground = new BlockPos(o.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX(), o.getZ()) - 1, o.getZ());
        if (!solidGround(level.getBlockState(ground)) || !level.getFluidState(ground.above()).isEmpty()) {
            return false;
        }
        int kind = random.nextInt(10);
        if (kind < 3) {
            return lampPost(level, random, ground);
        } else if (kind < 5) {
            return controlBox(level, random, ground, false);
        } else if (kind < 6) {
            return controlBox(level, random, ground, true);
        } else if (kind < 8) {
            return scrapHeap(level, random, ground);
        }
        return garden(level, random, ground);
    }

    static boolean solidGround(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(ModBlocks.TECHVILLE_CONCRETE.get())
                || state.is(ModBlocks.CRACKED_TECHVILLE_CONCRETE.get()) || state.is(ModBlocks.METAL_FLOOR.get()) || state.is(ModBlocks.ASPHALT.get());
    }

    static Condition randomCondition(RandomSource random) {
        float r = random.nextFloat();
        return r < 0.55F ? Condition.WORKING : r < 0.8F ? Condition.SPARKING : Condition.BROKEN;
    }

    private static boolean free(WorldGenLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.isAir() || s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(BlockTags.FLOWERS);
    }

    private boolean lampPost(WorldGenLevel level, RandomSource random, BlockPos ground) {
        int height = 3 + random.nextInt(2);
        for (int y = 1; y <= height + 1; y++) {
            if (!free(level, ground.above(y))) {
                return false;
            }
        }
        BlockState post = Blocks.IRON_BARS.defaultBlockState();
        for (int y = 1; y <= height; y++) {
            level.setBlock(ground.above(y), post, Block.UPDATE_CLIENTS);
        }
        level.setBlock(ground.above(height + 1), ModBlocks.SERVICE_LAMP.get().defaultBlockState()
                .setValue(MaintenanceBlock.CONDITION, randomCondition(random)).setValue(MaintenanceBlock.WEAR, true), Block.UPDATE_CLIENTS);
        if (random.nextInt(3) == 0) {
            // A cable dangling from the lamp arm.
            BlockPos side = ground.above(height).relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
            if (free(level, side) && level.getBlockState(side.above()).isAir()) {
                level.setBlock(side.above(), post, Block.UPDATE_CLIENTS);
                level.setBlock(side, ModBlocks.HANGING_CABLES.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }

    private boolean controlBox(WorldGenLevel level, RandomSource random, BlockPos ground, boolean buried) {
        BlockPos at = buried ? ground : ground.above();
        if (!free(level, ground.above()) || !free(level, ground.above(2))) {
            return false;
        }
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        if (!buried) {
            level.setBlock(ground, ModBlocks.TECHVILLE_CONCRETE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            BlockPos front = ground.relative(facing);
            if (solidGround(level.getBlockState(front))) {
                level.setBlock(front, ModBlocks.HAZARD_FLOOR.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        level.setBlock(at, ModBlocks.MAINTENANCE_PANEL.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing)
                .setValue(MaintenanceBlock.CONDITION, buried ? Condition.SPARKING : randomCondition(random)).setValue(MaintenanceBlock.WEAR, true), Block.UPDATE_CLIENTS);
        if (buried && free(level, at.above())) {
            // Grass has crept over the top.
            level.setBlock(at.above(), Blocks.SHORT_GRASS.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        return true;
    }

    private boolean scrapHeap(WorldGenLevel level, RandomSource random, BlockPos ground) {
        int placed = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) == 2 && random.nextBoolean()) {
                    continue;
                }
                BlockPos col = ground.offset(dx, 0, dz);
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, col.getX(), col.getZ()) - 1;
                if (Math.abs(top - ground.getY()) > 1) {
                    continue;
                }
                BlockPos at = new BlockPos(col.getX(), top + 1, col.getZ());
                if (!free(level, at)) {
                    continue;
                }
                level.setBlock(at, ModBlocks.SCRAP_PILE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                placed++;
                if (dx == 0 && dz == 0 && free(level, at.above())) {
                    level.setBlock(at.above(), ModBlocks.SCRAP_PILE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        return placed > 0;
    }

    private boolean garden(WorldGenLevel level, RandomSource random, BlockPos ground) {
        // A 5x5 bed: planter boxes round a lamp post in the middle, all on one level.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos col = ground.offset(dx, 0, dz);
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, col.getX(), col.getZ()) - 1;
                if (top != ground.getY() || !solidGround(level.getBlockState(col))) {
                    return false;
                }
            }
        }
        BlockState[] flowers = {ModBlocks.SIGNAL_FLOWER.get().defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
                Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(), Blocks.ALLIUM.defaultBlockState()};
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos col = ground.offset(dx, 0, dz);
                boolean ring = Math.max(Math.abs(dx), Math.abs(dz)) == 2;
                boolean path = dx == 0 || dz == 0;
                if (!free(level, col.above())) {
                    continue;
                }
                if (ring && !path) {
                    level.setBlock(col, ModBlocks.PLANTER_BOX.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    level.setBlock(col.above(), flowers[random.nextInt(flowers.length)], Block.UPDATE_CLIENTS);
                } else if (path) {
                    level.setBlock(col, ModBlocks.TECHVILLE_CONCRETE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    level.setBlock(col.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                } else {
                    level.setBlock(col, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                    level.setBlock(col.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        lampPost(level, random, ground);
        return true;
    }
}
