package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Guide Light (1.0.0): a floor tile with an arrow strip. In the company's server rooms the guide lights come on in a
 * line toward the final sector once the room is powered and cooled ({@link FacilityNetwork}).
 */
public class GuideLightBlock extends Block {
    public static final MapCodec<GuideLightBlock> CODEC = simpleCodec(GuideLightBlock::new);
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public GuideLightBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}
