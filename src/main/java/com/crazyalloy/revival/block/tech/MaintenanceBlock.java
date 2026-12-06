package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Techville maintenance blocks (1.0.0): the Maintenance Panel and the Service Lamp. These are the ONLY blocks the
 * Maintenance Robot ever changes, and it only switches their {@link #CONDITION} back to working: player builds are
 * never touched.
 * <p>
 * Revival proposal: blocks generated in Techville structures carry {@link #WEAR} = true and, when the config allows
 * it ({@code maintenanceBreakdowns}), now and then break down on a random tick, so the robots always have something
 * to fix. Blocks a player places have no wear and never break down by themselves.
 * A player can repair one too: right click with a Maintenance Tool (1 charge) or a Circuit Board (used up).
 */
public interface MaintenanceBlock {
    EnumProperty<Condition> CONDITION = EnumProperty.create("condition", Condition.class);
    BooleanProperty WEAR = BooleanProperty.create("wear");

    static boolean needsRepair(BlockState state) {
        return state.getBlock() instanceof MaintenanceBlock && state.getValue(CONDITION).needsRepair();
    }

    /** Puts the block back in working order (keeps every other property). False if it was not a damaged maintenance block. */
    static boolean repair(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!needsRepair(state)) {
            return false;
        }
        level.setBlock(pos, state.setValue(CONDITION, Condition.WORKING), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.4F, 1.8F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.05);
        }
        return true;
    }

    /** Random-tick wear of generated blocks: working blocks start sparking, sparking blocks go dark. */
    static void wearTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(WEAR) || !RevivalConfig.MAINTENANCE_BREAKDOWNS.get()) {
            return;
        }
        if (random.nextDouble() >= RevivalConfig.MAINTENANCE_BREAKDOWN_CHANCE.get()) {
            return;
        }
        Condition next = switch (state.getValue(CONDITION)) {
            case WORKING -> Condition.SPARKING;
            case SPARKING, BROKEN -> Condition.BROKEN;
        };
        if (next != state.getValue(CONDITION)) {
            level.setBlock(pos, state.setValue(CONDITION, next), Block.UPDATE_ALL);
        }
    }

    /** A player's repair with a Maintenance Tool or a Circuit Board; TRY_WITH_EMPTY_HAND for anything else. */
    static InteractionResult playerRepair(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        boolean tool = stack.is(ModItems.MAINTENANCE_TOOL.get());
        if (!tool && !stack.is(ModItems.CIRCUIT_BOARD.get())) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!state.getValue(CONDITION).needsRepair()) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.maintenance.already_working"));
            }
            return InteractionResult.SUCCESS;
        }
        if (tool && !com.crazyalloy.revival.item.MaintenanceToolItem.hasCharge(stack)) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.maintenance_tool.empty"));
            }
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) {
            repair(level, pos);
            if (tool) {
                com.crazyalloy.revival.item.MaintenanceToolItem.useCharge(stack, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            } else {
                stack.consume(1, player);
            }
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "field_repair");
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Sparks and a crackle from a sparking block (client). */
    static void sparks(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.3 + random.nextDouble() * 0.5,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6, (random.nextDouble() - 0.5) * 0.2, 0.05, (random.nextDouble() - 0.5) * 0.2);
        }
        if (random.nextInt(24) == 0) {
            level.playLocalSound(pos, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.BLOCKS, 0.2F, 1.8F + random.nextFloat() * 0.2F, false);
        }
    }
}
