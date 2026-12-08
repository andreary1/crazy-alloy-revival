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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Quarantine Gate (1.0.0, Corrupted Sector): the lock on the Quarantine Spire's entrance. Its face shows three lamps,
 * one per restored station ({@link #RESTORED} 0 to 3, the visible requirement). Restored Restoration Stations within
 * {@link #STATION_REACH_H} blocks to the side (and {@link #STATION_REACH_V} up or down) count; with
 * {@link #REQUIRED} of them the gate opens the Quarantine Barriers of the entrance for good ({@link #OPEN}).
 */
public class QuarantineGateBlock extends TechFacingBlock {
    public static final MapCodec<QuarantineGateBlock> CODEC = simpleCodec(QuarantineGateBlock::new);
    public static final IntegerProperty RESTORED = IntegerProperty.create("restored", 0, 3);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final int REQUIRED = 3;
    public static final int STATION_REACH_H = 40, STATION_REACH_V = 16;
    public static final int DOOR_REACH = 6;

    public QuarantineGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(RESTORED, 0).setValue(OPEN, false));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RESTORED, OPEN);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            int n = recount(server, pos, state);
            BlockState now = server.getBlockState(pos);
            if (now.is(this) && now.getValue(OPEN)) {
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.quarantine_gate.open"));
                CorruptedSector.award(player, "spire_opened");
            } else {
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.quarantine_gate.locked", n, REQUIRED));
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Counts the restored stations round the gate, updates its lamps and opens it at {@link #REQUIRED}; returns the count. */
    public static int recount(ServerLevel level, BlockPos pos, BlockState state) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-STATION_REACH_H, -STATION_REACH_V, -STATION_REACH_H),
                pos.offset(STATION_REACH_H, STATION_REACH_V, STATION_REACH_H))) {
            if (!level.isLoaded(p)) {
                continue;
            }
            BlockState s = level.getBlockState(p);
            if (s.is(CorruptBlocks.RESTORATION_STATION.get()) && s.getValue(RestorationStationBlock.RESTORED)) {
                n++;
            }
        }
        boolean open = state.getValue(OPEN) || n >= REQUIRED;
        BlockState updated = state.setValue(RESTORED, Math.min(REQUIRED, n)).setValue(OPEN, open);
        if (updated != state) {
            level.setBlock(pos, updated, Block.UPDATE_ALL);
        }
        if (open && !state.getValue(OPEN)) {
            CorruptedSector.openBarriers(level, pos, DOOR_REACH, DOOR_REACH, DOOR_REACH);
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.5F, 0.8F);
        }
        return n;
    }

    /** Updates every gate that can count a station at {@code station}. */
    public static void recountAround(ServerLevel level, BlockPos station) {
        for (BlockPos p : BlockPos.betweenClosed(station.offset(-STATION_REACH_H, -STATION_REACH_V, -STATION_REACH_H),
                station.offset(STATION_REACH_H, STATION_REACH_V, STATION_REACH_H))) {
            if (!level.isLoaded(p)) {
                continue;
            }
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof QuarantineGateBlock) {
                recount(level, p.immutable(), s);
            }
        }
    }
}
