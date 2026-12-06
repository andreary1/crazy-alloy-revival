package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A decorative facing block with an optional smaller shape (given for the north-facing block and turned with it):
 * the Computer Carcass and the company logo panel are full blocks, the Broken Conveyor a low belt.
 */
public class DecorFacingBlock extends TechFacingBlock {
    public static final MapCodec<DecorFacingBlock> CODEC = simpleCodec(p -> new DecorFacingBlock(p, Shapes.block()));
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public DecorFacingBlock(Properties properties, VoxelShape north) {
        super(properties);
        this.registerDefaultState(this.northState());
        for (Direction d : Direction.Plane.HORIZONTAL) {
            this.shapes.put(d, rotate(north, d));
        }
    }

    public static DecorFacingBlock full(Properties properties) {
        return new DecorFacingBlock(properties, Shapes.block());
    }

    public static DecorFacingBlock conveyor(Properties properties) {
        return new DecorFacingBlock(properties, Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0));
    }

    /** Turns a shape drawn facing north to face {@code to} (around the block's vertical axis). */
    public static VoxelShape rotate(VoxelShape north, Direction to) {
        if (to == Direction.NORTH) {
            return north;
        }
        VoxelShape[] out = {Shapes.empty()};
        north.forAllBoxes((x0, y0, z0, x1, y1, z1) -> {
            VoxelShape box = switch (to) {
                case SOUTH -> Shapes.box(1 - x1, y0, 1 - z1, 1 - x0, y1, 1 - z0);
                case EAST -> Shapes.box(1 - z1, y0, x0, 1 - z0, y1, x1);
                default -> Shapes.box(z0, y0, 1 - x1, z1, y1, 1 - x0); // WEST
            };
            out[0] = Shapes.or(out[0], box);
        });
        return out[0].optimize();
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state.getValue(FACING));
    }
}
