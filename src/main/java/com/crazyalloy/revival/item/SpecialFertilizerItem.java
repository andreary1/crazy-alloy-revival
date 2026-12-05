package com.crazyalloy.revival.item;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.entity.GiantBeanstalkBlockEntity;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.worldgen.GiantBeanstalk;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Special Fertilizer (0.9.0): used on a planted Mysterious Bean, it grows the Giant Beanstalk. In the original the
 * fertilizer was never used up; in the revival one is used up, but only when the beanstalk really starts to grow.
 * If something is in the way (or the top of the world is too close), the player is told and keeps the fertilizer.
 * On anything other than the bean it does nothing.
 */
public class SpecialFertilizerItem extends Item {
    public SpecialFertilizerItem(Item.Properties properties) {
        super(properties);
    }

    /** What happened when the fertilizer was used on a bean. */
    public enum Result { GREW, NO_ROOM, DISABLED, NOT_A_BEAN }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(ModBlocks.MYSTERIOUS_BEAN.get())) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        Player player = context.getPlayer();
        Result result = grow(server, pos, context.getItemInHand(), player);
        return result == Result.GREW ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
    }

    /**
     * Tries to grow the beanstalk from the bean at {@code pos}. Uses up one fertilizer from {@code stack} only on
     * success (never for players in Creative mode).
     */
    public static Result grow(ServerLevel level, BlockPos pos, ItemStack stack, Player player) {
        return grow(level, pos, stack, player, GiantBeanstalk.configuredHeight());
    }

    /** As {@link #grow(ServerLevel, BlockPos, ItemStack, Player)} with a given beanstalk height. */
    public static Result grow(ServerLevel level, BlockPos pos, ItemStack stack, Player player, int height) {
        if (!level.getBlockState(pos).is(ModBlocks.MYSTERIOUS_BEAN.get())) {
            return Result.NOT_A_BEAN;
        }
        if (!RevivalConfig.BEANSTALK_ENABLED.get()) {
            tell(player, Component.translatable("message.crazyalloy_revival.beanstalk.disabled"));
            return Result.DISABLED;
        }
        BlockPos blocked = GiantBeanstalk.checkSpace(level, pos, height);
        if (blocked != null) {
            tell(player, Component.translatable("message.crazyalloy_revival.beanstalk.no_room",
                    blocked.getX(), blocked.getY(), blocked.getZ(), height));
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.01);
            level.playSound(null, pos, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 1.0F, 0.6F);
            return Result.NO_ROOM;
        }
        level.setBlock(pos, ModBlocks.GIANT_BEANSTALK_ROOT.get().defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof GiantBeanstalkBlockEntity be) {
            be.start(height);
        }
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        level.playSound(null, pos, SoundEvents.COMPOSTER_READY, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.6, 0.6, 0.6, 0.0);
        if (player instanceof ServerPlayer serverPlayer) {
            AdvancementHolder adv = level.getServer().getAdvancements().get(CrazyAlloyRevival.id("up_the_beanstalk"));
            if (adv != null) {
                serverPlayer.getAdvancements().award(adv, "grew");
            }
        }
        return Result.GREW;
    }

    private static void tell(Player player, Component message) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendOverlayMessage(message);
        }
    }
}
