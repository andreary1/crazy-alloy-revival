package com.crazyalloy.revival.block;

import com.crazyalloy.revival.menu.AlloyTableMenu;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Alloy Table: the crafting station of the mod's ores. An open table (a dark 3-pixel top on four legs, open on every
 * side) whose top carries the purple and magenta ring pattern. Like the crafting table it keeps no items: the 7x7
 * grid is handed back to the player when the screen closes.
 */
public class AlloyTableBlock extends Block {
    public static final MapCodec<AlloyTableBlock> CODEC = simpleCodec(AlloyTableBlock::new);
    public static final Component CONTAINER_TITLE = Component.translatable("container.crazyalloy_revival.alloy_table");
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 13, 0, 16, 16, 16),
            Block.box(1, 0, 1, 4, 13, 4), Block.box(12, 0, 1, 15, 13, 4),
            Block.box(1, 0, 12, 4, 13, 15), Block.box(12, 0, 12, 15, 13, 15));

    public AlloyTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.openMenu(state.getMenuProvider(level, pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((id, inventory, player) -> new AlloyTableMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                CONTAINER_TITLE);
    }
}
