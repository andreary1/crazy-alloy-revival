package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.phys.BlockHitResult;

/**
 * Gateway Computer (1.0.0): the special terminal at the deepest point of the Abandoned Tech Company, an office
 * console with a light frame and blue details, wired to the server rooms and to Nexite supports, in front of a big
 * wall of Display Screens.
 * <p>
 * Restoration (revival proposal), in order ({@link Stage}):
 * <ol>
 *   <li>{@code limited}: it runs on a trickle; the screens show a broken image of the other side between glitches.</li>
 *   <li>An Interface Module installed: {@code module}.</li>
 *   <li>With stable power and cooling round it ({@link FacilityNetwork#status}, within {@link #REACH_H} blocks):
 *   {@code ready}. The screens clear up and show the green field under the blue sky.</li>
 *   <li>Starting the connection: {@code linked}. The picture fills the screens and gains depth, a shimmer surrounds
 *   the terminal.</li>
 * </ol>
 * It stays restored for good. Once linked, a Data Gateway field opens in front of the terminal (two blocks high);
 * walking into it crosses to the Aero Gardens (1.0.0 part 2, see {@link com.crazyalloy.revival.aero.AeroGardens}).
 * Pressing a linked terminal re-opens the field if something took its place.
 */
public class GatewayComputerBlock extends TechFacingBlock {
    public static final MapCodec<GatewayComputerBlock> CODEC = simpleCodec(GatewayComputerBlock::new);
    public static final EnumProperty<Stage> STAGE = EnumProperty.create("stage", Stage.class);
    public static final int REACH_H = 20;
    public static final int REACH_V = 12;
    /** How far round the terminal its wall screens are looked for. */
    public static final int SCREEN_H = 8;
    public static final int SCREEN_V = 6;

    public enum Stage implements StringRepresentable {
        LIMITED("limited"), MODULE("module"), READY("ready"), LINKED("linked");

        private final String name;

        Stage(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public GatewayComputerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(STAGE, Stage.LIMITED));
    }

    public static int light(BlockState state) {
        return switch (state.getValue(STAGE)) {
            case LIMITED -> 4;
            case MODULE -> 6;
            case READY -> 10;
            case LINKED -> 14;
        };
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(STAGE) == Stage.LIMITED && stack.is(ModItems.INTERFACE_MODULE.get())) {
            if (!level.isClientSide()) {
                stack.consume(1, player);
                level.setBlock(pos, state.setValue(STAGE, Stage.MODULE), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.3F);
                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.6F, 1.6F);
                player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.gateway.module"));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            use(server, pos, state, player);
        }
        return InteractionResult.SUCCESS;
    }

    /** One press of the terminal's key; returns the stage it is in afterwards. */
    public static Stage use(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        Stage stage = state.getValue(STAGE);
        switch (stage) {
            case LIMITED -> player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.gateway.limited"));
            case MODULE -> {
                FacilityNetwork.Status status = FacilityNetwork.status(level, pos, REACH_H, REACH_V);
                if (!status.powered()) {
                    player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.gateway.no_power"));
                } else if (!status.cooled()) {
                    player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.gateway.no_cooling"));
                } else {
                    stage = Stage.READY;
                    level.setBlock(pos, state.setValue(STAGE, stage), Block.UPDATE_ALL);
                    DisplayScreenBlock.setAll(level, pos, SCREEN_H, SCREEN_V, DisplayScreenBlock.Mode.AERO);
                    level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.9F);
                    player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.gateway.ready"));
                    if (player instanceof ServerPlayer sp) {
                        com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "gateway_restored");
                    }
                }
            }
            case READY -> {
                stage = Stage.LINKED;
                level.setBlock(pos, state.setValue(STAGE, stage), Block.UPDATE_ALL);
                DisplayScreenBlock.setAll(level, pos, SCREEN_H, SCREEN_V, DisplayScreenBlock.Mode.LINK);
                level.playSound(null, pos, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.6F, 1.4F);
                linkEffect(level, pos, state.getValue(FACING));
                com.crazyalloy.revival.aero.AeroGardens.openField(level, pos, state.getValue(FACING));
                player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.gateway.linked"));
            }
            case LINKED -> {
                linkEffect(level, pos, state.getValue(FACING));
                boolean open = com.crazyalloy.revival.aero.AeroGardens.openField(level, pos, state.getValue(FACING));
                player.sendSystemMessage(Component.translatable(open ? "message.crazyalloy_revival.gateway.open" : "message.crazyalloy_revival.gateway.blocked"));
            }
        }
        return stage;
    }

    private static void linkEffect(ServerLevel level, BlockPos pos, Direction facing) {
        double x = pos.getX() + 0.5 + facing.getStepX() * 1.2, z = pos.getZ() + 0.5 + facing.getStepZ() * 1.2;
        level.sendParticles(ParticleTypes.END_ROD, x, pos.getY() + 1.0, z, 40, 0.6, 0.8, 0.6, 0.02);
        level.sendParticles(ParticleTypes.GLOW, x, pos.getY() + 1.0, z, 20, 0.5, 0.8, 0.5, 0.0);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Stage stage = state.getValue(STAGE);
        if (stage == Stage.LINKED || stage == Stage.READY && random.nextInt(3) == 0) {
            Direction f = state.getValue(FACING);
            level.addParticle(stage == Stage.LINKED ? ParticleTypes.END_ROD : ParticleTypes.GLOW,
                    pos.getX() + 0.5 + f.getStepX() * 0.9 + (random.nextDouble() - 0.5), pos.getY() + 0.5 + random.nextDouble() * 1.5,
                    pos.getZ() + 0.5 + f.getStepZ() * 0.9 + (random.nextDouble() - 0.5), 0.0, 0.02, 0.0);
        } else if (stage == Stage.LIMITED && random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0.0, 0.05, 0.0);
        }
    }
}
