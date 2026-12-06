package com.crazyalloy.revival.block.classic;

import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Miner's Hat lamp (1.0.0): an invisible, intangible light placed in the air at the wearer's head and moved along
 * as the wearer walks (see ClassicsEvents). It looks after itself: every half second it checks that someone wearing the
 * hat is still right there, and goes away otherwise, so no light is ever left behind (a crash, a logout, a teleport).
 * It has no item and drops nothing; anything can replace it.
 */
public class MinerLightBlock extends Block {
    public static final MapCodec<MinerLightBlock> CODEC = simpleCodec(MinerLightBlock::new);
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 15);
    public static final int CHECK_TICKS = 10;

    public MinerLightBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 12));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    public static int light(BlockState state) {
        return state.getValue(LEVEL);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected void onPlace(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        level.scheduleTick(pos, this, CHECK_TICKS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (hasWearerAt(level, pos)) {
            level.scheduleTick(pos, this, CHECK_TICKS);
        } else {
            level.removeBlock(pos, false);
        }
    }

    /** True if a player wearing the Miner's Hat has their head (or feet) in or right next to this block. */
    public static boolean hasWearerAt(ServerLevel level, BlockPos pos) {
        for (Player p : level.players()) {
            if (p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.MINER_HAT.get()) && p.isAlive() && !p.isSpectator()
                    && p.getEyePosition().distanceToSqr(pos.getCenter()) < 2.0 * 2.0) {
                return true;
            }
        }
        return false;
    }
}
