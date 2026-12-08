package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.config.RevivalConfig;
import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Fault Platform (1.0.0, Corrupted Sector): a lit frame round a translucent floor that switches between solid and
 * switched off on a fixed cycle. The cycle is the same for every platform of a {@link Mode} and depends only on the
 * world time (config {@code faultCycleTicks}, default 120 ticks = 6 s):
 * <ul>
 * <li>{@link State#SOLID} for the first 60 % of the cycle: bright edges and a complete surface;</li>
 * <li>{@link State#FADING} for the next 20 %: still solid, but lines run across it and the light drops (the warning);</li>
 * <li>{@link State#OFF} for the last 20 %: no collision, only the outline stays visible where it will come back.</li>
 * </ul>
 * {@link Mode#CYCLE_B} runs half a cycle later than {@link Mode#CYCLE_A}, so two rows can alternate. A Fault
 * Stabilizer turns platforms {@link Mode#STABLE} (always solid) for good. The arena platforms of the Quarantine Spire
 * ({@link Mode#ARENA_A}, {@link Mode#ARENA_B}) do not cycle by themselves: the Administrator switches them, showing
 * the ones about to appear as {@link State#INCOMING} first. The signs are textures and light levels, so they stay
 * readable with reduced graphics. Other blocks are never affected.
 */
public class FaultPlatformBlock extends BaseEntityBlock {
    public static final MapCodec<FaultPlatformBlock> CODEC = simpleCodec(FaultPlatformBlock::new);
    public static final EnumProperty<State> STATE = EnumProperty.create("state", State.class);
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);
    private static final DustParticleOptions SPARK = new DustParticleOptions(0xff3fd2, 0.6F);

    public enum State implements StringRepresentable {
        SOLID, FADING, OFF, INCOMING;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public boolean solid() {
            return this == SOLID || this == FADING;
        }
    }

    public enum Mode implements StringRepresentable {
        CYCLE_A, CYCLE_B, STABLE, ARENA_A, ARENA_B;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public boolean cycles() {
            return this == CYCLE_A || this == CYCLE_B;
        }

        public boolean arena() {
            return this == ARENA_A || this == ARENA_B;
        }
    }

    public FaultPlatformBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(STATE, State.SOLID).setValue(MODE, Mode.CYCLE_A));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATE, MODE);
    }

    public static int cycleTicks() {
        return RevivalConfig.FAULT_CYCLE_TICKS.get();
    }

    /** The state a cycling platform of {@code mode} has at world time {@code time}. */
    public static State stateAt(Mode mode, long time) {
        if (!mode.cycles()) {
            return mode == Mode.STABLE ? State.SOLID : null;
        }
        int period = cycleTicks();
        long t = Math.floorMod(time + (mode == Mode.CYCLE_B ? period / 2 : 0), period);
        if (t < period * 6L / 10) {
            return State.SOLID;
        }
        return t < period * 8L / 10 ? State.FADING : State.OFF;
    }

    public static int light(BlockState state) {
        return switch (state.getValue(STATE)) {
            case SOLID -> 9;
            case FADING -> 5;
            case INCOMING -> 6;
            case OFF -> 2;
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(STATE).solid() ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction direction) {
        return neighbor.is(this) && neighbor.getValue(STATE) == state.getValue(STATE) || super.skipRendering(state, neighbor, direction);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATE) == State.FADING && random.nextInt(3) == 0) {
            level.addParticle(SPARK, pos.getX() + random.nextDouble(), pos.getY() + 1.02, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
    }

    /** Brings a cycling platform up to date with the world time. */
    public static void sync(ServerLevel level, BlockPos pos, BlockState state) {
        Mode mode = state.getValue(MODE);
        State wanted = stateAt(mode, level.getGameTime());
        if (wanted != null && wanted != state.getValue(STATE)) {
            level.setBlock(pos, state.setValue(STATE, wanted), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Ticker(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel server) {
            return createTickerHelper(type, CorruptBlockEntities.FAULT_PLATFORM.get(), (l, pos, s, be) -> {
                if ((server.getGameTime() + pos.asLong()) % 4 == 0) {
                    sync(server, pos, s);
                }
            });
        }
        return null;
    }

    /** Only drives the cycle (platforms placed by structures start cycling as soon as their chunk ticks). */
    public static class Ticker extends BlockEntity {
        public Ticker(BlockPos pos, BlockState state) {
            super(CorruptBlockEntities.FAULT_PLATFORM.get(), pos, state);
        }
    }
}
