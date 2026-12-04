package com.crazyalloy.revival.block;

import com.crazyalloy.revival.block.entity.GiantBeanstalkBlockEntity;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The root of a Giant Beanstalk (0.9.0): the block where the Mysterious Bean was. It looks like the stalk and keeps
 * the growth going segment by segment (see {@link GiantBeanstalkBlockEntity}); once the beanstalk is complete it is
 * an ordinary part of the stalk. It drops a Giant Beanstalk block.
 */
public class GiantBeanstalkRootBlock extends BaseEntityBlock {
    public static final MapCodec<GiantBeanstalkRootBlock> CODEC = simpleCodec(GiantBeanstalkRootBlock::new);

    public GiantBeanstalkRootBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GiantBeanstalkBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(type, ModBlockEntities.GIANT_BEANSTALK.get(),
                    (l, pos, s, be) -> GiantBeanstalkBlockEntity.serverTick(serverLevel, pos, s, be));
        }
        return null;
    }
}
