package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Coolant Valve (1.0.0): a rusty wheel valve on a pipe joint. It only turns if there is coolant in its circuit: a
 * coolant block within {@link #REACH} blocks (a reservoir it sits on), or coolant poured in with a bucket
 * ({@link #PRIMED}). Open ({@link #OPEN}), it lets the coolant circulate again: it gives a redstone signal (so the
 * lamps and machines wired to it come back on) and it counts as working cooling for the company's facilities
 * ({@link FacilityNetwork}).
 */
public class CoolantValveBlock extends TechFacingBlock {
    public static final MapCodec<CoolantValveBlock> CODEC = simpleCodec(CoolantValveBlock::new);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final BooleanProperty PRIMED = BooleanProperty.create("primed");
    public static final int REACH = 3;

    public CoolantValveBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(OPEN, false).setValue(PRIMED, false));
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, PRIMED);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    /** True if coolant can reach this valve: primed with a bucket, or a coolant block within {@link #REACH} blocks. */
    public static boolean hasCoolant(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.getValue(PRIMED)) {
            return true;
        }
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-REACH, -REACH, -REACH), pos.offset(REACH, REACH, REACH))) {
            if (level.getFluidState(p).is(ModTags.Fluids.COOLANT)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.COOLANT_BUCKET.get()) && !state.getValue(PRIMED)) {
            if (!level.isClientSide()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                level.setBlock(pos, state.setValue(PRIMED, true), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 0.8F);
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.coolant_valve.primed"));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (!state.getValue(OPEN) && !hasCoolant(state, level, pos)) {
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 0.6F);
                player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.coolant_valve.dry"));
                return InteractionResult.SUCCESS;
            }
            boolean open = !state.getValue(OPEN);
            level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.6F, open ? 0.7F : 0.5F);
            if (open) {
                level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            player.sendOverlayMessage(Component.translatable(open ? "message.crazyalloy_revival.coolant_valve.open" : "message.crazyalloy_revival.coolant_valve.closed"));
            if (level instanceof ServerLevel server) {
                FacilityNetwork.update(server, pos, player);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(OPEN) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(OPEN) ? 15 : 0;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN) && random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.GLOW, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.9, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.02, 0.0);
        }
    }
}
