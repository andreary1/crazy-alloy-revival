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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Archive Panel (1.0.0, Corrupted Sector): the local panel of a Fragmented Archive, one objective per structure.
 * It needs {@link #REQUIRED} Record Fragments, found in the archive's side rooms; its screen fills one bar per
 * fragment ({@link #FRAGMENTS}). With the last one the record is restored:
 * <ul>
 * <li>it shows a useful line (where the nearest Quarantine Spire is, direction and distance rounded to 50 blocks)
 * and one short log entry of the maintenance system;</li>
 * <li>the Quarantine Barriers within {@link #REACH_H} blocks open: the vault with the components and the direct
 * exit.</li>
 * </ul>
 */
public class ArchivePanelBlock extends TechFacingBlock {
    public static final MapCodec<ArchivePanelBlock> CODEC = simpleCodec(ArchivePanelBlock::new);
    public static final int REQUIRED = 3;
    public static final IntegerProperty FRAGMENTS = IntegerProperty.create("fragments", 0, REQUIRED);
    public static final int REACH_H = 12, REACH_V = 8;
    public static final int LOG_ENTRIES = 6;

    public ArchivePanelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(FRAGMENTS, 0));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FRAGMENTS);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int n = state.getValue(FRAGMENTS);
        if (n < REQUIRED && stack.is(CorruptItems.RECORD_FRAGMENT.get())) {
            if (level instanceof ServerLevel server) {
                stack.consume(1, player);
                n++;
                server.setBlock(pos, state.setValue(FRAGMENTS, n), Block.UPDATE_ALL);
                server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.6F + n * 0.25F);
                if (n >= REQUIRED) {
                    complete(server, pos, player);
                } else {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.archive.progress", n, REQUIRED));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            int n = state.getValue(FRAGMENTS);
            player.sendOverlayMessage(n >= REQUIRED ? Component.translatable("message.crazyalloy_revival.archive.done")
                    : Component.translatable("message.crazyalloy_revival.archive.needs", n, REQUIRED));
        }
        return InteractionResult.SUCCESS;
    }

    /** The record is whole: show what it says and open the vault and the exit. */
    public static void complete(ServerLevel level, BlockPos pos, Player player) {
        int opened = CorruptedSector.openBarriers(level, pos, REACH_H, REACH_V, REACH_V);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30, 0.5, 0.5, 0.5, 0.5);
        player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.archive.restored"));
        player.sendSystemMessage(CorruptedSector.locate(level, pos, "quarantine_spire"));
        int entry = Math.floorMod(pos.getX() * 31 + pos.getZ() * 17, LOG_ENTRIES);
        player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.archive.log." + entry));
        CorruptedSector.award(player, "archive_restored");
        if (opened == 0) {
            com.crazyalloy.revival.CrazyAlloyRevival.LOGGER.debug("Archive panel at {} had no barriers to open", pos);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FRAGMENTS) < REQUIRED && random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0.0, 0.05, 0.0);
        }
    }
}
