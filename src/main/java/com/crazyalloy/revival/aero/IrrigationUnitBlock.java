package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Irrigation Unit (1.0.0, Aero Gardens): the small automatic sprinkler of the Glass Gardens, a white post with a
 * blue nozzle head and a little status light. Bubble Bloom only grows within {@link #RADIUS} blocks of a working one.
 * <p>
 * Conditions, shown on the unit itself (revival proposal for "the missing component or the interrupted flow must be
 * clear"): {@code missing_part} (an empty socket with a red light: fit a Circuit Board), {@code dry} (a dry, cracked
 * tank with a yellow light: pour a Water Bucket in), {@code working} (blue light, a fine spray). Units made by
 * players are placed working; the ones found in Glass Gardens may need one of the two repairs.
 */
public class IrrigationUnitBlock extends Block {
    public static final MapCodec<IrrigationUnitBlock> CODEC = simpleCodec(IrrigationUnitBlock::new);
    public static final EnumProperty<Condition> CONDITION = EnumProperty.create("condition", Condition.class);
    public static final int RADIUS = 4;
    public static final int RADIUS_V = 2;

    public enum Condition implements StringRepresentable {
        MISSING_PART("missing_part"), DRY("dry"), WORKING("working");

        private final String name;

        Condition(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public IrrigationUnitBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CONDITION, Condition.WORKING));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONDITION);
    }

    public static int light(BlockState state) {
        return state.getValue(CONDITION) == Condition.WORKING ? 6 : 2;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Condition c = state.getValue(CONDITION);
        if (c == Condition.MISSING_PART && stack.is(ModItems.CIRCUIT_BOARD.get())) {
            if (!level.isClientSide()) {
                stack.consume(1, player);
                repair(level, pos, state, player);
            }
            return InteractionResult.SUCCESS;
        }
        if (c == Condition.DRY && stack.is(Items.WATER_BUCKET)) {
            if (!level.isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                repair(level, pos, state, player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.irrigation." + state.getValue(CONDITION).getSerializedName()));
        }
        return InteractionResult.SUCCESS;
    }

    private static void repair(Level level, BlockPos pos, BlockState state, Player player) {
        level.setBlock(pos, state.setValue(CONDITION, Condition.WORKING), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8F, 1.6F);
        player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.irrigation.restored"));
        AeroGardens.award(player, "irrigation_restored");
    }

    /** True if a working unit is close enough to water the plant at {@code pos}. */
    public static boolean watered(LevelReader level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-RADIUS, -RADIUS_V, -RADIUS), pos.offset(RADIUS, RADIUS_V, RADIUS))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof IrrigationUnitBlock && s.getValue(CONDITION) == Condition.WORKING) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CONDITION) == Condition.WORKING) {
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                level.addParticle(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        Math.cos(a) * 0.15, 0.15, Math.sin(a) * 0.15);
            }
        } else if (random.nextInt(12) == 0) {
            level.addParticle(state.getValue(CONDITION) == Condition.DRY ? ParticleTypes.WHITE_ASH : ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0.0, 0.02, 0.0);
        }
    }
}
