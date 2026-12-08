package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.block.tech.TechFacingBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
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
 * Restoration Station (1.0.0, Corrupted Sector): a maintenance post of the dimension, damaged by the corruption. Its
 * screen flickers red and shows the missing part. Fitting a Circuit Board restores it:
 * <ul>
 * <li>its light turns cyan and stays so;</li>
 * <li>every Quarantine Sentinel within {@link #CALM_RADIUS} blocks recognises the sector as stable (lights, a
 * stand-down animation) and from then on only fights corrupted creatures;</li>
 * <li>a Quarantine Gate within {@link QuarantineGateBlock#STATION_REACH_H} blocks counts it (three open the
 * Quarantine Spire).</li>
 * </ul>
 * A corrupted station calls one Quarantine Sentinel to guard it the first time it ticks near a player
 * ({@link #GUARDED}); config {@code quarantineSentinels} turns that off.
 */
public class RestorationStationBlock extends TechFacingBlock {
    public static final MapCodec<RestorationStationBlock> CODEC = simpleCodec(RestorationStationBlock::new);
    public static final BooleanProperty RESTORED = BooleanProperty.create("restored");
    public static final BooleanProperty GUARDED = BooleanProperty.create("guarded");
    public static final int CALM_RADIUS = 24;
    private static final DustParticleOptions RED = new DustParticleOptions(0xff3040, 0.8F);

    public RestorationStationBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(RESTORED, false).setValue(GUARDED, false));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RESTORED, GUARDED);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(RESTORED) && stack.is(ModItems.CIRCUIT_BOARD.get())) {
            if (level instanceof ServerLevel server) {
                stack.consume(1, player);
                int calmed = restore(server, pos, state);
                player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.station.restored"));
                if (calmed > 0) {
                    player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.station.sentinels", calmed));
                }
                CorruptedSector.award(player, "station_restored");
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(state.getValue(RESTORED)
                    ? "message.crazyalloy_revival.station.stable" : "message.crazyalloy_revival.station.corrupted"));
        }
        return InteractionResult.SUCCESS;
    }

    /** Restores the station, calms the sentinels round it and updates the gates; returns how many sentinels calmed. */
    public static int restore(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(RESTORED, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.2F);
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 20, 0.4, 0.6, 0.4, 0.02);
        int calmed = CorruptedSector.calmSentinels(level, pos, CALM_RADIUS);
        QuarantineGateBlock.recountAround(level, pos);
        return calmed;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(GUARDED) || state.getValue(RESTORED)) {
            return;
        }
        level.setBlock(pos, state.setValue(GUARDED, true), Block.UPDATE_CLIENTS);
        if (!RevivalConfig.QUARANTINE_SENTINELS.get()) {
            return;
        }
        BlockPos spot = pos.relative(state.getValue(FACING), 2);
        QuarantineSentinel sentinel = CorruptEntities.QUARANTINE_SENTINEL.get().create(level, null, spot, EntitySpawnReason.STRUCTURE, false, false);
        if (sentinel != null && level.noCollision(sentinel)) {
            sentinel.setHome(pos);
            sentinel.setPersistenceRequired();
            level.addFreshEntity(sentinel);
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(GUARDED) && !state.getValue(RESTORED);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(RESTORED)) {
            if (random.nextInt(10) == 0) {
                level.addParticle(ParticleTypes.GLOW, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0.0, 0.03, 0.0);
            }
        } else if (random.nextInt(4) == 0) {
            level.addParticle(RED, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
    }
}
