package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Service Exit (1.0.0): a maintenance door that only opens from the inside, from the side it faces. Once opened it
 * stays open: the shortcut from the depths of the Abandoned Tech Company back to the surface, for later visits to the
 * terminal. From the outside it is locked.
 */
public class ServiceExitBlock extends TechFacingBlock {
    public static final MapCodec<ServiceExitBlock> CODEC = simpleCodec(ServiceExitBlock::new);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    private static final VoxelShape FRAME = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);

    public ServiceExitBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(OPEN, false));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? FRAME : Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
    }

    /** True if {@code from} is on the side the door faces (its inside). */
    public static boolean insideSide(BlockState state, BlockPos pos, Vec3 from) {
        Direction f = state.getValue(FACING);
        Vec3 rel = from.subtract(Vec3.atCenterOf(pos));
        return rel.x * f.getStepX() + rel.z * f.getStepZ() > 0.0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide() || state.getValue(OPEN)) {
            return InteractionResult.SUCCESS;
        }
        if (!insideSide(state, pos, player.position())) {
            level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 0.6F);
            player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.service_exit.locked"));
            return InteractionResult.SUCCESS;
        }
        open(level, pos, state);
        player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.service_exit.opened"));
        if (player instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "shortcut");
        }
        return InteractionResult.SUCCESS;
    }

    /** Opens this door and the exit blocks stacked with it. */
    public static void open(Level level, BlockPos pos, BlockState state) {
        for (int dy = -2; dy <= 2; dy++) {
            BlockPos p = pos.above(dy);
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof ServiceExitBlock && !s.getValue(OPEN)) {
                level.setBlock(p, s.setValue(OPEN, true), Block.UPDATE_ALL);
            }
        }
        level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.9F, 0.8F);
    }
}
