package com.crazyalloy.revival.block;

import com.crazyalloy.revival.block.entity.CloudCondenserBlockEntity;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.registry.ModBlocks;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Cloud Condenser (0.9.0): a metal frame around a glass condensation chamber, with an intake on top and fins on the
 * sides. It gathers vapour and condenses it into water: one useful process, kept simple on purpose.
 * <ul>
 *   <li>In the Cloud Dimension it draws vapour from the air by itself.</li>
 *   <li>Anywhere else it needs vapour: right click it with a Cloud Block (it holds up to
 *   {@link CloudCondenserBlockEntity#MAX_VAPOR} blocks' worth).</li>
 *   <li>It condenses one bucket of water every {@code condenserTicksPerBucket} ticks (config) and stores up to
 *   {@link #MAX_WATER} buckets; right click with an empty bucket to take one.</li>
 * </ul>
 * Its look shows its state (blockstate {@code status}): idle (empty dark chamber), working (vapour swirling in the
 * chamber, particles drawn into the intake) or full (the chamber full of water). The {@code water} property (0 to 3)
 * shows the level in the chamber. Right click with an empty hand to read its state.
 */
public class CloudCondenserBlock extends BaseEntityBlock {
    public static final MapCodec<CloudCondenserBlock> CODEC = simpleCodec(CloudCondenserBlock::new);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<Status> STATUS = EnumProperty.create("status", Status.class);
    public static final int MAX_WATER = 3;
    public static final IntegerProperty WATER = IntegerProperty.create("water", 0, MAX_WATER);

    public enum Status implements StringRepresentable {
        IDLE("idle"), WORKING("working"), FULL("full");

        private final String name;

        Status(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public CloudCondenserBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STATUS, Status.IDLE).setValue(WATER, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STATUS, WATER);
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
        return new CloudCondenserBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(type, ModBlockEntities.CLOUD_CONDENSER.get(), (l, pos, s, be) -> CloudCondenserBlockEntity.serverTick(serverLevel, pos, s, be));
        }
        return null;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CloudCondenserBlockEntity be)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (stack.is(Items.BUCKET)) {
            if (state.getValue(WATER) <= 0) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level.isClientSide()) {
                be.takeWater();
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModBlocks.CLOUD_BLOCK.get().asItem())) {
            if (!level.isClientSide()) {
                if (!be.addVapor()) {
                    player.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.cloud_condenser.vapor_full"));
                    return InteractionResult.SUCCESS;
                }
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CloudCondenserBlockEntity be) {
            player.sendOverlayMessage(be.describe());
        }
        return InteractionResult.SUCCESS;
    }

    /** While working: vapour drawn into the intake on top, and a little mist in the chamber. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATUS) != Status.WORKING) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            double dx = (random.nextDouble() - 0.5) * 2.0, dy = 0.6 + random.nextDouble(), dz = (random.nextDouble() - 0.5) * 2.0;
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + dx, pos.getY() + 1.0 + dy, pos.getZ() + 0.5 + dz, -dx * 0.06, -dy * 0.08, -dz * 0.06);
        }
        if (random.nextInt(8) == 0) {
            level.addParticle(ParticleTypes.DRIPPING_WATER, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.1, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0, 0);
        }
    }
}
