package com.crazyalloy.revival.block.classic;

import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Onion crop (1.0.0, Mystic tab): planted from Onion Seeds on farmland. It grows like wheat (8 ages, random ticks) but
 * shows four looks: short green shoots, longer leaves, tall leaves, and at the last age the top of the pale bulb
 * peeking out of the soil, so ripe onions can be told apart at a glance. Ripe: 1 to 3 Onions and 1 to 2 Seeds
 * (revival numbers); unripe: the seed back.
 */
public class OnionCropBlock extends CropBlock {
    public static final MapCodec<OnionCropBlock> CODEC = simpleCodec(OnionCropBlock::new);
    private static final VoxelShape[] SHAPES = {
            Block.box(0, 0, 0, 16, 3, 16), Block.box(0, 0, 0, 16, 4, 16), Block.box(0, 0, 0, 16, 6, 16), Block.box(0, 0, 0, 16, 7, 16),
            Block.box(0, 0, 0, 16, 9, 16), Block.box(0, 0, 0, 16, 10, 16), Block.box(0, 0, 0, 16, 11, 16), Block.box(0, 0, 0, 16, 12, 16)};

    public OnionCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.ONION_SEEDS.get();
    }

    /** The look shown at an age: 0 shoots (ages 0-1), 1 leaves (2-3), 2 tall leaves (4-6), 3 ripe with the bulb (7). */
    public static int stage(int age) {
        return age >= 7 ? 3 : age >= 4 ? 2 : age >= 2 ? 1 : 0;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[this.getAge(state)];
    }
}
