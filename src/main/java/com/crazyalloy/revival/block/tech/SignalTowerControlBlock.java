package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Signal Tower Control Box (1.0.0): the cabinet at the foot of a Signal Tower. Generated towers have it broken.
 * Revival proposal: repairing it takes two steps, so it uses parts found on the surface: a Circuit Board
 * ({@link Stage#BROKEN} to {@link Stage#WIRED}), then a charged Energy Cell ({@link Stage#WIRED} to
 * {@link Stage#ACTIVE}). When it comes on it switches on every Signal Light of its tower (up to
 * {@link #TOWER_HEIGHT} blocks above and {@link #TOWER_RADIUS} around) and from then on a right click shows the
 * schematic map: the nearest Service Outpost and the nearest Utility Access within {@code signalTowerMapRadius}
 * chunks, as a direction and a rough distance (never exact coordinates), at most {@code signalTowerMapEntries} lines.
 */
public class SignalTowerControlBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SignalTowerControlBlock> CODEC = simpleCodec(SignalTowerControlBlock::new);
    public static final EnumProperty<Stage> STAGE = EnumProperty.create("stage", Stage.class);
    public static final int TOWER_HEIGHT = 48;
    public static final int TOWER_RADIUS = 4;
    /** Points of interest the map can show, in order. */
    public static final List<String> MAP_TARGETS = List.of("service_outpost", "utility_access");

    public enum Stage implements StringRepresentable {
        BROKEN("broken"), WIRED("wired"), ACTIVE("active");

        private final String name;

        Stage(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public SignalTowerControlBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STAGE, Stage.ACTIVE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STAGE);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Stage stage = state.getValue(STAGE);
        if (stage == Stage.BROKEN && stack.is(ModItems.CIRCUIT_BOARD.get())) {
            if (!level.isClientSide()) {
                stack.consume(1, player);
                level.setBlock(pos, state.setValue(STAGE, Stage.WIRED), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.4F);
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.signal_tower.wired"));
            }
            return InteractionResult.SUCCESS;
        }
        if (stage == Stage.WIRED && stack.is(ModItems.ENERGY_CELL.get())) {
            if (!level.isClientSide()) {
                stack.consume(1, player);
                int lights = activate(level, pos, state);
                if (player instanceof ServerPlayer sp) {
                    com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "restore_signal_tower");
                    player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.signal_tower.activated", lights));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** Switches the box on and lights its tower; returns the number of Signal Lights switched on. */
    public static int activate(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(STAGE, Stage.ACTIVE), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.2F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 16, 0.4, 0.4, 0.4, 0.1);
        }
        int lit = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-TOWER_RADIUS, 0, -TOWER_RADIUS), pos.offset(TOWER_RADIUS, TOWER_HEIGHT, TOWER_RADIUS))) {
            BlockState s = level.getBlockState(p);
            if (s.is(ModBlocks.SIGNAL_LIGHT.get()) && !s.getValue(SignalLightBlock.LIT)) {
                level.setBlock(p, s.setValue(SignalLightBlock.LIT, true), Block.UPDATE_ALL);
                lit++;
            }
        }
        return lit;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            switch (state.getValue(STAGE)) {
                case BROKEN -> player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.signal_tower.broken"));
                case WIRED -> player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.signal_tower.needs_cell"));
                case ACTIVE -> {
                    level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 0.8F, 1.2F);
                    for (Component line : map(server, pos)) {
                        player.sendSystemMessage(line);
                    }
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** The schematic map: a header and one line per nearby point of interest (direction and rough distance). */
    public static List<Component> map(ServerLevel level, BlockPos pos) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("message.crazyalloy_revival.signal_tower.map_header"));
        int max = RevivalConfig.SIGNAL_TOWER_MAP_ENTRIES.get();
        int radius = RevivalConfig.SIGNAL_TOWER_MAP_RADIUS.get();
        var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (String id : MAP_TARGETS) {
            if (lines.size() > max) {
                break;
            }
            var key = ResourceKey.create(Registries.STRUCTURE, com.crazyalloy.revival.CrazyAlloyRevival.id(id));
            var holder = structures.get(key);
            if (holder.isEmpty()) {
                continue;
            }
            var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder.get()), pos, radius, false);
            if (found == null) {
                continue;
            }
            BlockPos target = found.getFirst();
            int dist = (int) Math.sqrt(target.distToCenterSqr(pos.getX(), target.getY(), pos.getZ()));
            int rounded = Math.max(50, Math.round(dist / 50.0F) * 50);
            lines.add(Component.translatable("message.crazyalloy_revival.signal_tower.map_line",
                    Component.translatable("structure.crazyalloy_revival." + id), rounded,
                    Component.translatable("message.crazyalloy_revival.direction." + direction(pos, target))));
        }
        if (lines.size() == 1) {
            lines.add(Component.translatable("message.crazyalloy_revival.signal_tower.map_empty"));
        }
        return lines;
    }

    /** One of n, ne, e, se, s, sw, w, nw from {@code from} to {@code to}. */
    public static String direction(BlockPos from, BlockPos to) {
        double angle = Math.toDegrees(Math.atan2(to.getX() - from.getX(), from.getZ() - to.getZ()));
        int octant = Mth.positiveModulo(Math.round((float) angle / 45.0F), 8);
        return new String[] {"n", "ne", "e", "se", "s", "sw", "w", "nw"}[octant];
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) == Stage.BROKEN) {
            MaintenanceBlock.sparks(level, pos, random);
        }
    }

    public static int light(BlockState state) {
        return switch (state.getValue(STAGE)) {
            case BROKEN -> 0;
            case WIRED -> 3;
            case ACTIVE -> 8;
        };
    }
}
