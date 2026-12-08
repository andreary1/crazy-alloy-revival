package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Transit Bubble Pad (1.0.0, Aero Gardens): a round white base with a shallow pool of light. Step on it and a big
 * transparent bubble closes round you and carries you, slowly and on a straight line, to the other pad of its pair:
 * an {@code up} pad looks for the nearest pad above it (within {@link #RANGE_H} blocks to the side and
 * {@link #RANGE_V} up), a {@code down} pad for the nearest below. Press it with an empty hand to switch the direction.
 * On arrival the bubble rests on the receiving pad and bursts, leaving you on solid ground; leaving the bubble early
 * (sneaking) or a blocked path makes it burst too, with Slow Falling so nobody gets hurt.
 */
public class TransitPadBlock extends Block {
    public static final MapCodec<TransitPadBlock> CODEC = simpleCodec(TransitPadBlock::new);
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);
    public static final int RANGE_H = 6;
    public static final int RANGE_V = 48;
    /** Ticks after an arrival during which pads ignore the traveller (so they can step off). */
    public static final int COOLDOWN = 60;
    public static final String COOLDOWN_KEY = CrazyAlloyRevival.MOD_ID + ":transit_cooldown";
    /** The pad a traveller just landed on: it does not launch them again until they have stepped off it. */
    public static final String LANDED_KEY = CrazyAlloyRevival.MOD_ID + ":transit_landed";
    public static final String LANDED_SEEN_KEY = CrazyAlloyRevival.MOD_ID + ":transit_landed_seen";
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0);

    public enum Mode implements StringRepresentable {
        UP("up"), DOWN("down");

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public TransitPadBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MODE, Mode.UP));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            Mode next = state.getValue(MODE) == Mode.UP ? Mode.DOWN : Mode.UP;
            level.setBlock(pos, state.setValue(MODE, next), Block.UPDATE_ALL);
            player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.transit_pad." + next.getSerializedName()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel server) {
            tryBoard(server, pos, state, entity);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (level instanceof ServerLevel server) {
            tryBoard(server, pos, state, entity);
        }
    }

    /** Starts a trip from the pad at {@code pos} if the entity can travel and a target pad exists; returns the bubble. */
    public static TransitBubble tryBoard(ServerLevel level, BlockPos pos, BlockState state, Entity entity) {
        if (!(entity instanceof LivingEntity living) || entity.isPassenger() || entity.isVehicle() || entity.isSpectator()
                || entity.isShiftKeyDown() || living.isSleeping() || entity.getBbWidth() > 1.5F) {
            return null;
        }
        var data = entity.getPersistentData();
        if (data.getLongOr(LANDED_KEY, Long.MIN_VALUE) == pos.asLong()) {
            long seen = data.getLongOr(LANDED_SEEN_KEY, 0L);
            data.putLong(LANDED_SEEN_KEY, level.getGameTime());
            if (level.getGameTime() - seen <= 5) {
                return null; // still standing on the pad it arrived on
            }
            data.remove(LANDED_KEY);
        }
        long until = data.getLongOr(COOLDOWN_KEY, 0L);
        if (level.getGameTime() < until) {
            return null;
        }
        Optional<BlockPos> target = findTarget(level, pos, state.getValue(MODE));
        if (target.isEmpty()) {
            if (entity instanceof Player player && level.getGameTime() % 20 == 0) {
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.transit_pad.no_target"));
            }
            return null;
        }
        TransitBubble bubble = TransitBubble.launch(level, pos, target.get(), entity);
        entity.getPersistentData().putLong(COOLDOWN_KEY, level.getGameTime() + COOLDOWN);
        return bubble;
    }

    public static Optional<BlockPos> findTarget(Level level, BlockPos from, Mode mode) {
        int sign = mode == Mode.UP ? 1 : -1;
        for (int dy = 3; dy <= RANGE_V; dy++) {
            int y = from.getY() + dy * sign;
            if (y < level.getMinY() || y > level.getMaxY()) {
                break;
            }
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -RANGE_H; dx <= RANGE_H; dx++) {
                for (int dz = -RANGE_H; dz <= RANGE_H; dz++) {
                    BlockPos p = new BlockPos(from.getX() + dx, y, from.getZ() + dz);
                    if (level.getBlockState(p).getBlock() instanceof TransitPadBlock) {
                        double d = dx * dx + dz * dz;
                        if (d < bestD) {
                            bestD = d;
                            best = p;
                        }
                    }
                }
            }
            if (best != null) {
                return Optional.of(best);
            }
        }
        return Optional.empty();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2) == 0) {
            double a = random.nextDouble() * Math.PI * 2;
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.BUBBLE_POP : ParticleTypes.GLOW,
                    pos.getX() + 0.5 + Math.cos(a) * 0.35, pos.getY() + 0.3, pos.getZ() + 0.5 + Math.sin(a) * 0.35,
                    0.0, state.getValue(MODE) == Mode.UP ? 0.06 : -0.01, 0.0);
        }
        if (random.nextInt(100) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT,
                    SoundSource.BLOCKS, 0.4F, 1.2F, false);
        }
    }
}
