package com.crazyalloy.revival.event;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.classic.MinerLightBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 1.0.0 additions to the earlier sagas that need a game event: the Miner's Hat lamp. While a player wears the hat, an
 * invisible light block follows their head (placed only in air, moved when they move); the light block removes itself
 * when nobody wearing the hat is next to it (see {@link MinerLightBlock}), so it works on servers and leaves nothing
 * behind.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class ClassicsEvents {
    private static final Map<UUID, BlockPos> LAMPS = new HashMap<>();

    private ClassicsEvents() {}

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level() instanceof ServerLevel level && player.tickCount % 2 == 0) {
            updateLamp(level, player);
        }
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        BlockPos old = LAMPS.remove(event.getEntity().getUUID());
        // (cleared below unless someone else's lamp is on the same block)
        if (old != null && event.getEntity().level() instanceof ServerLevel level) {
            clear(level, old);
        }
    }

    /** Places, moves or removes the player's hat lamp. Returns where the lamp is now (null if none). */
    public static BlockPos updateLamp(ServerLevel level, Player player) {
        UUID id = player.getUUID();
        BlockPos old = LAMPS.get(id);
        boolean wearing = RevivalConfig.MINER_HAT_LIGHT.get() && player.isAlive() && !player.isSpectator()
                && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.MINER_HAT.get());
        BlockPos target = wearing ? spot(level, player) : null;
        if (old != null && !old.equals(target)) {
            LAMPS.remove(id);
            clear(level, old);
        }
        if (target == null) {
            return null;
        }
        BlockState want = ModBlocks.MINER_LIGHT.get().defaultBlockState().setValue(MinerLightBlock.LEVEL, RevivalConfig.MINER_HAT_LIGHT_LEVEL.get());
        if (!level.getBlockState(target).equals(want)) {
            level.setBlock(target, want, Block.UPDATE_ALL);
        }
        LAMPS.put(id, target.immutable());
        return target;
    }

    /** The head block if it is air (or already a lamp), else the feet block; null if neither is free (under water...). */
    private static BlockPos spot(ServerLevel level, Player player) {
        BlockPos head = BlockPos.containing(player.getEyePosition());
        if (free(level, head)) {
            return head;
        }
        BlockPos feet = player.blockPosition();
        return free(level, feet) ? feet : null;
    }

    private static boolean free(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return (s.isAir() || s.is(ModBlocks.MINER_LIGHT.get())) && level.getFluidState(pos).isEmpty();
    }

    private static void clear(ServerLevel level, BlockPos pos) {
        // Another wearer may share the spot; otherwise the old lamp goes at once (no trail of lights).
        if (level.isLoaded(pos) && level.getBlockState(pos).is(ModBlocks.MINER_LIGHT.get()) && !LAMPS.containsValue(pos)) {
            level.removeBlock(pos, false);
        }
    }
}
