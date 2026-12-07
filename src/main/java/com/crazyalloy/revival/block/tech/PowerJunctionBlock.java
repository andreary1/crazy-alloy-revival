package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Power Junction (1.0.0): the distribution panel of a sector of the Abandoned Tech Company. Dead when found; a charged
 * Energy Cell in its socket brings it {@link #ONLINE} (the empty cell comes back). Online, it powers its part of the
 * facility ({@link FacilityNetwork}: opens the shutters of its own circuit and, with working cooling, wakes the
 * server racks) and gives a redstone signal.
 */
public class PowerJunctionBlock extends TechFacingBlock {
    public static final MapCodec<PowerJunctionBlock> CODEC = simpleCodec(PowerJunctionBlock::new);
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");

    public PowerJunctionBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(ONLINE, false));
    }

    public static int light(BlockState state) {
        return state.getValue(ONLINE) ? 7 : 1;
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
        if (!state.getValue(ONLINE) && stack.is(ModItems.ENERGY_CELL.get())) {
            if (level instanceof ServerLevel server) {
                stack.consume(1, player);
                ItemStack empty = new ItemStack(ModItems.EMPTY_ENERGY_CELL.get());
                if (!player.getInventory().add(empty)) {
                    player.drop(empty, false);
                }
                bringOnline(server, pos, state, player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** Switches the junction on and re-checks its facility. */
    public static void bringOnline(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        level.setBlock(pos, state.setValue(ONLINE, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 1.4F);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 14, 0.4, 0.4, 0.4, 0.1);
        player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.power_junction.online"));
        if (player instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "power_restored");
        }
        FacilityNetwork.update(level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(state.getValue(ONLINE) ? "message.crazyalloy_revival.power_junction.online"
                    : "message.crazyalloy_revival.power_junction.offline"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ONLINE) ? 15 : 0;
    }
}
