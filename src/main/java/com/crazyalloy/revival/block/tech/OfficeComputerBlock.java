package com.crazyalloy.revival.block.tech;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Office Computer (1.0.0): a desk computer of the Abandoned Tech Company, still on standby. Using it shows one short,
 * optional log (revival proposal, {@link #LOGS} of them): practical notes on dead sectors, restricted rooms and
 * equipment moved downstairs, and now and then the excitement about the digital project. Each computer always shows
 * the same log.
 */
public class OfficeComputerBlock extends TechFacingBlock {
    public static final MapCodec<OfficeComputerBlock> CODEC = simpleCodec(OfficeComputerBlock::new);
    public static final int LOGS = 10;
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        VoxelShape north = Block.box(2.0, 0.0, 3.0, 14.0, 12.0, 14.0);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            SHAPES.put(d, DecorFacingBlock.rotate(north, d));
        }
    }

    public OfficeComputerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState());
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    /** Which log a computer at {@code pos} shows (0 to LOGS - 1). */
    public static int logIndex(BlockPos pos) {
        return Math.floorMod((int) Mth.getSeed(pos.getX(), pos.getY(), pos.getZ()), LOGS);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.3F, 1.8F);
            player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.office_log." + logIndex(pos)));
        }
        return InteractionResult.SUCCESS;
    }
}
