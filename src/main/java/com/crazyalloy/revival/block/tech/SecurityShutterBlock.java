package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Security Shutter (1.0.0): a heavy slatted shutter that seals the restricted sectors of the Abandoned Tech
 * Company. It cannot be opened by hand: power from the sector's circuit opens it ({@link FacilityNetwork}), and
 * once open it stays open (it rolls up into its frame). Shutters with {@link #COOLING} need the sector powered and
 * cooled. Very tough, but not unbreakable.
 */
public class SecurityShutterBlock extends Block {
    public static final MapCodec<SecurityShutterBlock> CODEC = simpleCodec(SecurityShutterBlock::new);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final BooleanProperty COOLING = BooleanProperty.create("cooling");
    private static final VoxelShape ROLLED = Block.box(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);

    public SecurityShutterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(OPEN, false).setValue(COOLING, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, COOLING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? ROLLED : Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && !state.getValue(OPEN)) {
            player.sendOverlayMessage(Component.translatable(state.getValue(COOLING) ? "message.crazyalloy_revival.security_shutter.cooling"
                    : "message.crazyalloy_revival.security_shutter.locked"));
        }
        return InteractionResult.SUCCESS;
    }
}
