package com.crazyalloy.revival.corrupt;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Flicker Bloom (1.0.0, Corrupted Sector): an Aero flower that can no longer hold its colour. Its petals jump between
 * three states (violet, magenta, sickly green, {@link #HUE}) on random ticks, always in the same order.
 */
public class FlickerBloomBlock extends FlowerBlock {
    public static final MapCodec<FlickerBloomBlock> CODEC = simpleCodec(FlickerBloomBlock::new);
    public static final IntegerProperty HUE = IntegerProperty.create("hue", 0, 2);

    public FlickerBloomBlock(Properties properties) {
        super(MobEffects.NAUSEA, 4.0F, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HUE, 0));
    }

    @Override
    public MapCodec<? extends FlowerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HUE);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || state.is(CorruptBlocks.FAULT_GRID.get());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(HUE, (state.getValue(HUE) + 1) % 3), Block.UPDATE_CLIENTS);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) == 0) {
            level.addParticle(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
        }
    }
}
