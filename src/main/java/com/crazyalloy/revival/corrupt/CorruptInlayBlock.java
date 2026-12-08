package com.crazyalloy.revival.corrupt;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jspecify.annotations.Nullable;

/**
 * Corrupted Inlay (1.0.0, Corrupted Sector): Aero tile whose cyan detail now glows another colour: violet (0),
 * magenta (1) or red (2). Placed by hand it takes a colour from its position, so a row of them is never uniform.
 */
public class CorruptInlayBlock extends Block {
    public static final MapCodec<CorruptInlayBlock> CODEC = simpleCodec(CorruptInlayBlock::new);
    public static final IntegerProperty HUE = IntegerProperty.create("hue", 0, 2);

    public CorruptInlayBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HUE, 1));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HUE);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var p = context.getClickedPos();
        return this.defaultBlockState().setValue(HUE, Math.floorMod(p.getX() * 3 + p.getY() * 7 + p.getZ() * 5, 3));
    }
}
