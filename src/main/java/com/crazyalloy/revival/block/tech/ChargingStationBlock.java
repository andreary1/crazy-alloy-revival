package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Charging Station (1.0.0, Techville): a metal base, a control terminal with a column of charge bars and a
 * connector on its front. It stores a limited amount of energy (config {@code chargingStationCapacity} units) and
 * slowly regenerates it ({@code chargingStationRegenTicks} per unit). The bars ({@link #CHARGE}, 0 to 4) show how much
 * is left; an empty station is dark.
 * <ul>
 *   <li>Service robots that run low walk up to the connector, stand in front of it for a while (their visor dims, the
 *   station pulses) and take one unit.</li>
 *   <li>Players: a worn Maintenance Tool takes one unit and gets back {@link #TOOL_CHARGE_PER_UNIT} charges; an Empty
 *   Energy Cell takes {@link #CELL_COST} units and comes back charged; a charged Energy Cell refills
 *   {@link #CELL_REFILL} units (the cell comes back empty). Empty hand: read the station.</li>
 *   <li>Broken stations ({@link #BROKEN}, generated in some structures) are dark and spark; a Circuit Board repairs them.</li>
 * </ul>
 */
public class ChargingStationBlock extends BaseEntityBlock {
    public static final MapCodec<ChargingStationBlock> CODEC = simpleCodec(ChargingStationBlock::new);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 4);
    public static final BooleanProperty BROKEN = BooleanProperty.create("broken");
    public static final int TOOL_CHARGE_PER_UNIT = 32;
    public static final int CELL_COST = 2;
    public static final int CELL_REFILL = 4;
    private static final VoxelShape BASE = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    private static final java.util.Map<Direction, VoxelShape> SHAPES = new java.util.EnumMap<>(Direction.class);

    static {
        // The terminal stands at the back half; the front of the base is where a robot docks.
        SHAPES.put(Direction.NORTH, Shapes.or(BASE, Block.box(2.0, 2.0, 7.0, 14.0, 16.0, 15.0)));
        SHAPES.put(Direction.SOUTH, Shapes.or(BASE, Block.box(2.0, 2.0, 1.0, 14.0, 16.0, 9.0)));
        SHAPES.put(Direction.WEST, Shapes.or(BASE, Block.box(7.0, 2.0, 2.0, 15.0, 16.0, 14.0)));
        SHAPES.put(Direction.EAST, Shapes.or(BASE, Block.box(1.0, 2.0, 2.0, 9.0, 16.0, 14.0)));
    }

    public ChargingStationBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CHARGE, 4).setValue(BROKEN, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CHARGE, BROKEN);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChargingStationBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(type, ModBlockEntities.CHARGING_STATION.get(), (l, pos, s, be) -> ChargingStationBlockEntity.serverTick(serverLevel, pos, s, be));
        }
        return null;
    }

    /** Where a robot stands to dock: the block in front of the connector. */
    public static BlockPos dockPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ChargingStationBlockEntity be)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        boolean client = level.isClientSide();
        if (state.getValue(BROKEN)) {
            if (stack.is(ModItems.CIRCUIT_BOARD.get())) {
                if (!client) {
                    be.repair();
                    stack.consume(1, player);
                    level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.6F, 1.6F);
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.charging_station.repaired"));
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (stack.is(ModItems.MAINTENANCE_TOOL.get())) {
            if (!stack.isDamaged()) {
                if (!client) {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.charging_station.tool_full"));
                }
                return InteractionResult.SUCCESS;
            }
            if (!client) {
                if (be.draw(1)) {
                    stack.setDamageValue(Math.max(0, stack.getDamageValue() - TOOL_CHARGE_PER_UNIT));
                    chargeEffects(level, pos);
                } else {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.charging_station.no_energy"));
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModItems.EMPTY_ENERGY_CELL.get())) {
            if (!client) {
                if (be.draw(CELL_COST)) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.ENERGY_CELL.get())));
                    chargeEffects(level, pos);
                } else {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.charging_station.no_energy"));
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModItems.ENERGY_CELL.get())) {
            if (!client) {
                if (be.energy() >= be.capacity()) {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.charging_station.full"));
                } else {
                    be.add(CELL_REFILL);
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.EMPTY_ENERGY_CELL.get())));
                    level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.6F, 1.5F);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    private static void chargeEffects(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.5F, 1.9F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 10, 0.25, 0.3, 0.25, 0.05);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ChargingStationBlockEntity be) {
            player.sendOverlayMessage(be.describe());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BROKEN)) {
            MaintenanceBlock.sparks(level, pos, random);
        }
    }

    public static int light(BlockState state) {
        return state.getValue(BROKEN) ? 0 : 2 + state.getValue(CHARGE) * 2;
    }
}
