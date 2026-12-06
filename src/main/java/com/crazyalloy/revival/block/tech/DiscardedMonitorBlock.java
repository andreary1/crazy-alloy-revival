package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Discarded Monitor (1.0.0, Scrap Caverns): a broken boxy monitor thrown on the heaps. Some still have power
 * ({@link #LIT}): their screen flickers and gives off a little light, the isolated lit screens of the caverns.
 */
public class DiscardedMonitorBlock extends TechFacingBlock {
    public static final MapCodec<DiscardedMonitorBlock> CODEC = simpleCodec(DiscardedMonitorBlock::new);
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        VoxelShape north = Block.box(1.0, 0.0, 2.0, 15.0, 13.0, 15.0);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            SHAPES.put(d, DecorFacingBlock.rotate(north, d));
        }
    }

    public DiscardedMonitorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(LIT, false));
    }

    public static int light(BlockState state) {
        return state.getValue(LIT) ? 6 : 0;
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(12) == 0) {
            Direction f = state.getValue(FACING);
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5 + f.getStepX() * 0.45, pos.getY() + 0.5 + random.nextDouble() * 0.3,
                    pos.getZ() + 0.5 + f.getStepZ() * 0.45, 0.0, 0.02, 0.0);
        }
    }
}
