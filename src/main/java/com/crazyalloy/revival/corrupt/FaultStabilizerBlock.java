package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.block.tech.TechFacingBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
 * Fault Stabilizer (1.0.0, Corrupted Sector): a switch with a distortion module inside. Pressed once, it makes every
 * cycling Fault Platform within {@link #REACH_H} blocks to the side and {@link #REACH_V} up or down permanently solid,
 * turning a hard crossing into a path that can be used again. Structures have them at the start of some crossings;
 * players can craft one from a Distortion Module. It works only once (the platforms stay stable).
 */
public class FaultStabilizerBlock extends TechFacingBlock {
    public static final MapCodec<FaultStabilizerBlock> CODEC = simpleCodec(FaultStabilizerBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final int REACH_H = 8, REACH_V = 4;

    public FaultStabilizerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(ACTIVE, false));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            if (state.getValue(ACTIVE)) {
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.fault_stabilizer.active"));
            } else {
                int n = activate(server, pos, state);
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.fault_stabilizer.done", n));
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Stabilizes the cycling platforms in reach; returns how many. */
    public static int activate(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(ACTIVE, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.6F);
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-REACH_H, -REACH_V, -REACH_H), pos.offset(REACH_H, REACH_V, REACH_H))) {
            BlockState s = level.getBlockState(p);
            if (s.is(CorruptBlocks.FAULT_PLATFORM.get()) && s.getValue(FaultPlatformBlock.MODE).cycles()) {
                level.setBlock(p, s.setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.STABLE).setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.SOLID), Block.UPDATE_ALL);
                level.sendParticles(ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 2, 0.3, 0.05, 0.3, 0.0);
                n++;
            }
        }
        return n;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE) && random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0.0, 0.05, 0.0);
        }
    }
}
