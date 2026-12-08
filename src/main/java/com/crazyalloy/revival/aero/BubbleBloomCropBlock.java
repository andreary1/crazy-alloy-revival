package com.crazyalloy.revival.aero;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bubble Bloom (1.0.0, Aero Gardens): the special plant of the Glass Gardens, broad pale leaves round a stem that ends
 * in a round, translucent blue bud. It is planted on farmland from Bubble Bloom Seeds and grows only near a working
 * Irrigation Unit ({@link IrrigationUnitBlock#watered}); there it grows a little faster than wheat. Four looks
 * ({@link #AGE} 0-3). Ripe: 1-2 Bubble Blooms and 1-2 seeds (revival numbers).
 */
public class BubbleBloomCropBlock extends CropBlock {
    public static final MapCodec<BubbleBloomCropBlock> CODEC = simpleCodec(BubbleBloomCropBlock::new);
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);
    private static final VoxelShape[] SHAPES = {Block.box(0, 0, 0, 16, 4, 16), Block.box(0, 0, 0, 16, 7, 16),
            Block.box(0, 0, 0, 16, 11, 16), Block.box(0, 0, 0, 16, 14, 16)};

    public BubbleBloomCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return 3;
    }

    /** Only needs its farmland: the glass gardens' irrigation, not the light level, decides whether it grows. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return this.mayPlaceOn(level.getBlockState(below), level, below);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return AeroItems.BUBBLE_BLOOM_SEEDS.get();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[this.getAge(state)];
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!IrrigationUnitBlock.watered(level, pos)) {
            return; // without irrigation it just waits
        }
        int age = this.getAge(state);
        if (age < this.getMaxAge() && level.getRawBrightness(pos, 0) >= 9 && random.nextInt(3) == 0) {
            level.setBlock(pos, this.getStateForAge(age + 1), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return !this.isMaxAge(state) && IrrigationUnitBlock.watered(level, pos);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, this.getStateForAge(Math.min(this.getMaxAge(), this.getAge(state) + 1)), Block.UPDATE_CLIENTS);
    }

    /** Ages one step if watered (tests and the irrigation helper). */
    public boolean tryGrow(Level level, BlockPos pos, BlockState state) {
        if (!IrrigationUnitBlock.watered(level, pos) || this.isMaxAge(state)) {
            return false;
        }
        level.setBlock(pos, this.getStateForAge(this.getAge(state) + 1), Block.UPDATE_CLIENTS);
        return true;
    }
}
