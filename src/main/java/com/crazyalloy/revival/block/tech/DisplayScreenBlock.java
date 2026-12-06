package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Display Screen (1.0.0): one tile of a big wall screen, 4 tiles wide and 2 high ({@link #PART} 0 to 7, left to
 * right, top row first, seen from the front). What it shows ({@link Mode}): nothing; a broken, glitching image; the
 * company's picture of the digital world (a green field under an intense blue sky, clear water, white buildings,
 * the place the Gateway Computer reaches); or the open link (the picture with depth and a bright shimmer).
 * A Maintenance Tool steps a tile to the next part, so players can build their own screens.
 */
public class DisplayScreenBlock extends TechFacingBlock {
    public static final MapCodec<DisplayScreenBlock> CODEC = simpleCodec(DisplayScreenBlock::new);
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 7);
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);

    public enum Mode implements StringRepresentable {
        OFF("off"), GLITCH("glitch"), AERO("aero"), LINK("link");

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public DisplayScreenBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(PART, 0).setValue(MODE, Mode.AERO));
    }

    public static int light(BlockState state) {
        return switch (state.getValue(MODE)) {
            case OFF -> 0;
            case GLITCH -> 4;
            case AERO -> 7;
            case LINK -> 11;
        };
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, MODE);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.MAINTENANCE_TOOL.get())) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(PART, (state.getValue(PART) + 1) % 8), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.6F, 1.3F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** Sets every Display Screen within the box round {@code center} to {@code mode}; returns how many changed. */
    public static int setAll(Level level, BlockPos center, int h, int v, Mode mode) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-h, -v, -h), center.offset(h, v, h))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof DisplayScreenBlock && s.getValue(MODE) != mode) {
                level.setBlock(p, s.setValue(MODE, mode), Block.UPDATE_ALL);
                n++;
            }
        }
        return n;
    }
}
