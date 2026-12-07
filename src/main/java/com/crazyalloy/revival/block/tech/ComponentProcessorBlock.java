package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Component Processor (1.0.0, revival proposal): a small heat-treatment machine for salvaged parts. It runs hot, so it
 * needs coolant: a Coolant Bucket fills it with {@link ComponentProcessorBlockEntity#BUCKET_UNITS} units (up to
 * {@link ComponentProcessorBlockEntity#CAPACITY}), each item processed uses one. Use an item on it to load it; after
 * {@code componentProcessorTicks} ticks the result comes out of the front.
 * <ul>
 *   <li>Damaged Component → Circuit Board (the processing the brief asks for before advanced use).</li>
 *   <li>Raw Nexite → 2 Nexite Crystals (a furnace gives only one).</li>
 * </ul>
 * Its front shows the state ({@link Status}): idle, working (glowing coils and steam) or dry (red light, no coolant).
 */
public class ComponentProcessorBlock extends BaseEntityBlock {
    public static final MapCodec<ComponentProcessorBlock> CODEC = simpleCodec(ComponentProcessorBlock::new);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<Status> STATUS = EnumProperty.create("status", Status.class);

    public enum Status implements StringRepresentable {
        IDLE("idle"), WORKING("working"), DRY("dry");

        private final String name;

        Status(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public ComponentProcessorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STATUS, Status.DRY));
    }

    public static int light(BlockState state) {
        return state.getValue(STATUS) == Status.WORKING ? 9 : 2;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STATUS);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ComponentProcessorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(type, ModBlockEntities.COMPONENT_PROCESSOR.get(), (l, pos, s, be) -> be.serverTick(serverLevel, pos, s));
        }
        return null;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ComponentProcessorBlockEntity be)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (stack.is(ModItems.COOLANT_BUCKET.get())) {
            if (be.coolant() + ComponentProcessorBlockEntity.BUCKET_UNITS > ComponentProcessorBlockEntity.CAPACITY) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level.isClientSide()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                be.addCoolant(ComponentProcessorBlockEntity.BUCKET_UNITS);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 0.9F);
            }
            return InteractionResult.SUCCESS;
        }
        if (ComponentProcessorBlockEntity.recipe(stack) != null) {
            if (!level.isClientSide()) {
                if (be.busy()) {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.component_processor.busy"));
                } else if (be.coolant() <= 0) {
                    level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.4F);
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.component_processor.dry"));
                } else {
                    be.load(stack.split(1));
                    level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 1.5F);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ComponentProcessorBlockEntity be) {
            player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.component_processor.status", be.coolant(),
                    ComponentProcessorBlockEntity.CAPACITY));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATUS) == Status.WORKING) {
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 1.05, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.04, 0.0);
            if (random.nextInt(3) == 0) {
                Direction f = state.getValue(FACING);
                level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5 + f.getStepX() * 0.52, pos.getY() + 0.35, pos.getZ() + 0.5 + f.getStepZ() * 0.52, 0.0, 0.0, 0.0);
            }
        }
    }
}
