package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Planter Box (1.0.0, Techville): a raised garden bed of soil in a metal frame. Flowers, saplings and grass grow on
 * it. The Gardener Robot tends the planter boxes of its garden: it waters them ({@link #WATERED}, darker soil).
 * Revival proposal: a watered box now and then helps the plant on it grow (like a weak bone meal on a random tick)
 * and slowly dries out again. The robot only ever changes this property; it never touches any other block.
 */
public class PlanterBoxBlock extends Block {
    public static final MapCodec<PlanterBoxBlock> CODEC = simpleCodec(PlanterBoxBlock::new);
    public static final BooleanProperty WATERED = BooleanProperty.create("watered");

    public PlanterBoxBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERED);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(WATERED);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos above = pos.above();
        BlockState plant = level.getBlockState(above);
        if (random.nextInt(4) == 0 && plant.getBlock() instanceof BonemealableBlock grow && grow.isValidBonemealTarget(level, above, plant)
                && !(plant.getBlock() instanceof net.minecraft.world.level.block.GrassBlock)) {
            grow.performBonemeal(level, random, above, plant);
        }
        if (random.nextInt(3) == 0) {
            level.setBlock(pos, state.setValue(WATERED, false), Block.UPDATE_ALL);
        }
    }

    /** Waters the box (and splashes a little); false if it is not a planter box. */
    public static boolean water(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PlanterBoxBlock)) {
            return false;
        }
        if (!state.getValue(WATERED)) {
            level.setBlock(pos, state.setValue(WATERED, true), Block.UPDATE_ALL);
        }
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.0);
        }
        return true;
    }
}
