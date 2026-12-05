package com.crazyalloy.revival.block;

import com.crazyalloy.revival.block.entity.UpdraftBlockEntity;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Updraft Vent (0.9.0): the base of an updraft, a cloud block with a swirling opening on top. Above it a column of
 * rising air lifts creatures and players (see {@link UpdraftBlockEntity}). Natural ones in the Cloud Dimension have a
 * fixed height and a landing ring of cloud at the top; one crafted from a Gale Core rises a configurable height.
 */
public class UpdraftBlock extends BaseEntityBlock {
    public static final MapCodec<UpdraftBlock> CODEC = simpleCodec(UpdraftBlock::new);

    public UpdraftBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new UpdraftBlockEntity(pos, state);
    }

    /** Ticks on both sides: the server lifts creatures and items, the client lifts its own player and draws the column. */
    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.UPDRAFT.get(), UpdraftBlockEntity::tick);
    }
}
