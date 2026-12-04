package com.crazyalloy.revival.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The planted Mysterious Bean (0.9.0): a small, vivid green sprout with a thin, curled stem. It grows on dirt, grass
 * and farmland and does nothing on its own; bone meal does not affect it. Using a Special Fertilizer on it grows the
 * Giant Beanstalk (see {@link com.crazyalloy.revival.item.SpecialFertilizerItem}). Broken, it drops the bean again.
 */
public class MysteriousBeanBlock extends VegetationBlock {
    public static final MapCodec<MysteriousBeanBlock> CODEC = simpleCodec(MysteriousBeanBlock::new);
    private static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 10.0, 11.0);

    public MysteriousBeanBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.GRASS_BLOCKS) || state.is(Blocks.FARMLAND);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
