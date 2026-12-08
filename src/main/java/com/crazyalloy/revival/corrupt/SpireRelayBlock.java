package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.block.tech.TechFacingBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Spire Relay (1.0.0, Corrupted Sector): the switch in the stable preparation room near the top of the Quarantine
 * Spire. Pressed once, it opens the Quarantine Barriers of the shortcut shaft below it (so the Transit Pads link the
 * room to the entrance hall, and a defeat does not mean climbing the whole tower again) and of the arena door above.
 * Reach: {@link #REACH_H} blocks to the side, {@link #REACH_DOWN} down and {@link #REACH_UP} up.
 */
public class SpireRelayBlock extends TechFacingBlock {
    public static final MapCodec<SpireRelayBlock> CODEC = simpleCodec(SpireRelayBlock::new);
    public static final BooleanProperty USED = BooleanProperty.create("used");
    public static final int REACH_H = 6, REACH_DOWN = 64, REACH_UP = 10;

    public SpireRelayBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(USED, false));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(USED);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            if (!state.getValue(USED)) {
                activate(server, pos, state);
                player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.spire_relay.done"));
            } else {
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.spire_relay.used"));
            }
        }
        return InteractionResult.SUCCESS;
    }

    public static int activate(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(USED, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.4F);
        return CorruptedSector.openBarriers(level, pos, REACH_H, REACH_DOWN, REACH_UP);
    }
}
