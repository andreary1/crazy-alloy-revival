package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.block.tech.TechFacingBlock;
import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Administrator Console (1.0.0, Corrupted Sector): stands at the entrance of the Quarantine Spire's arena, facing the
 * door. The encounter starts only when a player uses it ({@link Status#READY}): the Administrator assembles above the
 * middle of the arena, {@link #CENTER_DISTANCE} blocks behind the console. While it fights the console shows
 * {@link Status#ACTIVE}. When it is defeated the quarantine protocol stops and the console stays in
 * {@link Status#MAINTENANCE} (maintenance lights; using it shows the system's last report). If every player leaves,
 * the Administrator withdraws after a while and the console is ready again.
 */
public class AdminConsoleBlock extends TechFacingBlock {
    public static final MapCodec<AdminConsoleBlock> CODEC = simpleCodec(AdminConsoleBlock::new);
    public static final EnumProperty<Status> STATUS = EnumProperty.create("status", Status.class);
    public static final int CENTER_DISTANCE = 11;
    public static final int HOVER = 5;
    private static final DustParticleOptions AMBER = new DustParticleOptions(0xffb020, 0.8F);

    public enum Status implements StringRepresentable {
        READY, ACTIVE, MAINTENANCE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public AdminConsoleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(STATUS, Status.READY));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATUS);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    /** The middle of the arena floor for a console at {@code pos}. */
    public static BlockPos arenaCenter(BlockPos pos, BlockState state) {
        return pos.relative(state.getValue(FACING).getOpposite(), CENTER_DISTANCE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            switch (state.getValue(STATUS)) {
                case READY -> {
                    if (start(server, pos, state) != null) {
                        player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.admin_console.start"));
                    }
                }
                case ACTIVE -> player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.admin_console.active"));
                case MAINTENANCE -> player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.admin_console.maintenance"));
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Assembles the Administrator over the arena; returns it, or null if that failed. */
    public static Administrator start(ServerLevel level, BlockPos pos, BlockState state) {
        BlockPos center = arenaCenter(pos, state);
        Administrator boss = CorruptEntities.ADMINISTRATOR.get().create(level, null, center.above(HOVER), EntitySpawnReason.TRIGGERED, false, false);
        if (boss == null) {
            return null;
        }
        boss.setArena(center, pos);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);
        level.setBlock(pos, state.setValue(STATUS, Status.ACTIVE), Block.UPDATE_ALL);
        level.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 0.5F);
        return boss;
    }

    /** Called by the Administrator: back to ready (it withdrew) or into maintenance (it was defeated). */
    public static void setStatus(ServerLevel level, BlockPos pos, Status status) {
        BlockState s = level.getBlockState(pos);
        if (s.getBlock() instanceof AdminConsoleBlock) {
            level.setBlock(pos, s.setValue(STATUS, status), Block.UPDATE_ALL);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATUS) == Status.MAINTENANCE && random.nextInt(5) == 0) {
            level.addParticle(AMBER, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
        }
    }
}
