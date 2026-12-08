package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.block.tech.TechFacingBlock;
import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Tower Control Panel (1.0.0, Aero Gardens): the local system of an Aquarium Tower, in its maintenance room. Offline,
 * its screen shows a red outline of the missing part (a Circuit Board). With the board fitted it comes online and
 * lowers every Aero Barrier of the tower ({@link #REACH_H} blocks round, {@link #REACH_V} up and down), freeing the
 * way to the upper floors and the terrace for good. Offline panels never come back on by themselves.
 */
public class TowerControlPanelBlock extends TechFacingBlock {
    public static final MapCodec<TowerControlPanelBlock> CODEC = simpleCodec(TowerControlPanelBlock::new);
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final int REACH_H = 12;
    public static final int REACH_V = 40;

    public TowerControlPanelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(ONLINE, false));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ONLINE);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(ONLINE) && stack.is(ModItems.CIRCUIT_BOARD.get())) {
            if (level instanceof ServerLevel server) {
                stack.consume(1, player);
                restore(server, pos, state);
                player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.tower_panel.restored"));
                AeroGardens.award(player, "tower_restored");
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(state.getValue(ONLINE)
                    ? "message.crazyalloy_revival.tower_panel.online" : "message.crazyalloy_revival.tower_panel.offline"));
        }
        return InteractionResult.SUCCESS;
    }

    /** Brings the panel online and opens the barriers round it; returns how many barriers opened. */
    public static int restore(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(ONLINE, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.3F);
        int opened = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-REACH_H, -REACH_V, -REACH_H), pos.offset(REACH_H, REACH_V, REACH_H))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof AeroBarrierBlock && !s.getValue(AeroBarrierBlock.OPEN)) {
                level.setBlock(p, s.setValue(AeroBarrierBlock.OPEN, true), Block.UPDATE_ALL);
                opened++;
            }
        }
        return opened;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ONLINE) && random.nextInt(8) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 0.0, 0.05, 0.0);
        }
    }
}
