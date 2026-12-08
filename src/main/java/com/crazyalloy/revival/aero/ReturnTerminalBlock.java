package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.block.tech.TechFacingBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Return Terminal (1.0.0, Aero Gardens): the way home, behind the arrival point of every Arrival Plaza. A light frame
 * like the Gateway Computer's whose screen shows the underground room of Techville; a Data Gateway field stands in
 * front of it at all times. Pressing it re-opens the field if something took its place. It cannot be broken in
 * Survival, so the return is always there (revival proposal).
 */
public class ReturnTerminalBlock extends TechFacingBlock {
    public static final MapCodec<ReturnTerminalBlock> CODEC = simpleCodec(ReturnTerminalBlock::new);

    public ReturnTerminalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState());
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            AeroGardens.openField(level, pos, state.getValue(FACING));
            player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.aero.terminal"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            Direction f = state.getValue(FACING);
            level.addParticle(ParticleTypes.GLOW, pos.getX() + 0.5 + f.getStepX() * 0.6 + (random.nextDouble() - 0.5) * 0.6,
                    pos.getY() + 0.3 + random.nextDouble() * 0.6, pos.getZ() + 0.5 + f.getStepZ() * 0.6 + (random.nextDouble() - 0.5) * 0.6,
                    0.0, 0.01, 0.0);
        }
    }
}
