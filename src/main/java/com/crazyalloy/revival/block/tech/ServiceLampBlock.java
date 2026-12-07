package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Service Lamp (1.0.0, Techville): the head of a street lamp, set on top of a post. Working: bright cyan light.
 * Sparking: weak orange light with sparks (a damaged fitting). Broken: dark. See {@link MaintenanceBlock}.
 */
public class ServiceLampBlock extends Block implements MaintenanceBlock {
    public static final MapCodec<ServiceLampBlock> CODEC = simpleCodec(ServiceLampBlock::new);
    private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 7.0, 13.0);

    public ServiceLampBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CONDITION, Condition.WORKING).setValue(WEAR, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONDITION, WEAR);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(WEAR) && state.getValue(CONDITION) != Condition.BROKEN;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        MaintenanceBlock.wearTick(state, level, pos, random);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return MaintenanceBlock.playerRepair(stack, state, level, pos, player, hand);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CONDITION) == Condition.SPARKING) {
            MaintenanceBlock.sparks(level, pos, random);
        }
    }

    public static int light(BlockState state) {
        return switch (state.getValue(CONDITION)) {
            case WORKING -> 14;
            case SPARKING -> 5;
            case BROKEN -> 0;
        };
    }
}
