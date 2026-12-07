package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Circuit Breaker (1.0.0): a wall box with a big lever. Switched off ({@link #ON} false), it disconnects the Battery
 * Modules within {@link BatteryModuleBlock#BREAKER_RANGE} blocks: they stop discharging and can be collected safely.
 * Found near the unstable banks, sometimes a little out of the way, so looking round pays off.
 */
public class CircuitBreakerBlock extends TechFacingBlock {
    public static final MapCodec<CircuitBreakerBlock> CODEC = simpleCodec(CircuitBreakerBlock::new);
    public static final BooleanProperty ON = BooleanProperty.create("on");
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        // Mounted on the wall behind it (the wall is on the south side when it faces north).
        VoxelShape north = Block.box(3.0, 2.0, 11.0, 13.0, 14.0, 16.0);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            SHAPES.put(d, DecorFacingBlock.rotate(north, d));
        }
    }

    public CircuitBreakerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(ON, true));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ON);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            boolean on = !state.getValue(ON);
            level.setBlock(pos, state.setValue(ON, on), Block.UPDATE_ALL);
            level.playSound(null, pos, on ? SoundEvents.COPPER_BULB_TURN_ON : SoundEvents.COPPER_BULB_TURN_OFF, SoundSource.BLOCKS, 0.9F, on ? 0.8F : 0.6F);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, on ? 0.7F : 0.5F);
            player.sendOverlayMessage(Component.translatable(on ? "message.crazyalloy_revival.circuit_breaker.on" : "message.crazyalloy_revival.circuit_breaker.off"));
            if (!on && player instanceof ServerPlayer sp && unstableNearby(level, pos)) {
                com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "breaker_tripped");
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean unstableNearby(Level level, BlockPos pos) {
        int r = BatteryModuleBlock.BREAKER_RANGE;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -r, -r), pos.offset(r, r, r))) {
            BlockState s = level.getBlockState(p);
            if (s.is(ModBlocks.BATTERY_MODULE.get()) && s.getValue(BatteryModuleBlock.CHARGE) == BatteryModuleBlock.Charge.UNSTABLE) {
                return true;
            }
        }
        return false;
    }
}
