package com.crazyalloy.revival.block;

import com.crazyalloy.revival.block.entity.StormNodeBlockEntity;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jspecify.annotations.Nullable;

/**
 * Storm Node (0.9.0): a knot of charged cloud where the storm gathers before it strikes. It works in a visible cycle
 * (see {@link StormNodeBlockEntity}): quiet, then charging (charge 1 to 3: it brightens, sparks converge on it and a
 * rising hum plays), then a discharge that hurts whatever is within a few blocks of it, then quiet again. Nothing
 * strikes without that warning. Broken, it drops Storm Shards.
 */
public class StormNodeBlock extends BaseEntityBlock {
    public static final MapCodec<StormNodeBlock> CODEC = simpleCodec(StormNodeBlock::new);
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 3);

    public StormNodeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StormNodeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(type, ModBlockEntities.STORM_NODE.get(), (l, pos, s, be) -> StormNodeBlockEntity.serverTick(serverLevel, pos, s, be));
        }
        return null;
    }

    /** Sparks converging on the node while it charges, more as the charge grows. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int charge = state.getValue(CHARGE);
        for (int i = 0; i < charge * 2; i++) {
            double dx = (random.nextDouble() - 0.5) * 4.0, dy = random.nextDouble() * 2.5, dz = (random.nextDouble() - 0.5) * 4.0;
            double cx = pos.getX() + 0.5, cy = pos.getY() + 1.1, cz = pos.getZ() + 0.5;
            level.addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, cx + dx, cy + dy, cz + dz, -dx * 0.15, -dy * 0.15, -dz * 0.15);
        }
        if (charge == 0 && random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
    }
}
