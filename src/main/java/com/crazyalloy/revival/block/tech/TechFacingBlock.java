package com.crazyalloy.revival.block.tech;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jspecify.annotations.Nullable;

/**
 * Shared base of the 1.0.0 part 2 blocks that face a direction (monitors, carcasses, conveyors, the company's
 * machines): FACING points toward the player who placed it, and rotates and mirrors with structures. Subclasses add
 * their own properties in {@link #addProperties}.
 */
public abstract class TechFacingBlock extends HorizontalDirectionalBlock {
    protected TechFacingBlock(Properties properties) {
        super(properties);
    }

    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
    }

    @Override
    protected final void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
        this.addProperties(builder);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    /** The default state facing north. */
    protected BlockState northState() {
        return this.stateDefinition.any().setValue(FACING, Direction.NORTH);
    }
}
