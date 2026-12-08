package com.crazyalloy.revival.corrupt;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Quarantine Field (1.0.0, Corrupted Sector): the short amber wall a Quarantine Sentinel raises. Solid, it cannot be
 * broken, but it fades in four visible steps ({@link #AGE} 0 to 3) and disappears by itself after the sentinel's
 * barrier time (config {@code sentinelBarrierTicks}). It is only ever put in empty space and never stays: if its
 * tick is lost, a random tick removes it.
 */
public class QuarantineFieldBlock extends Block {
    public static final MapCodec<QuarantineFieldBlock> CODEC = simpleCodec(QuarantineFieldBlock::new);
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);

    public QuarantineFieldBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    public static int stepTicks() {
        return Math.max(1, com.crazyalloy.revival.config.RevivalConfig.SENTINEL_BARRIER_TICKS.get() / 4);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean movedByPiston) {
        if (!old.is(this)) {
            level.scheduleTick(pos, this, stepTicks());
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age >= 3) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        } else {
            level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_ALL);
            level.scheduleTick(pos, this, stepTicks());
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction direction) {
        return neighbor.is(this) || super.skipRendering(state, neighbor, direction);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }
}
