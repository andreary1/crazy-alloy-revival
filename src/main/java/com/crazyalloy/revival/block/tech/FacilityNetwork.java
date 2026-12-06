package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The circuits of the Abandoned Tech Company (1.0.0, revival proposal): no wiring to follow, just areas. When a Power
 * Junction comes online or a Coolant Valve turns, the facility within {@link #REACH_H} blocks around it (and
 * {@link #REACH_V} up and down) is checked:
 * <ul>
 *   <li><b>Powered</b>: an online Power Junction in the area. <b>Cooled</b>: an open Coolant Valve in the area.</li>
 *   <li>Security Shutters open for good once a junction within {@link #LOCAL_CIRCUIT} blocks is online (a lab's own
 *   circuit); shutters marked {@code cooling} (the way to the terminal) only when the area is powered and cooled.</li>
 *   <li>Server Racks and Guide Lights come on while the area is powered and cooled: the racks light up and the guide
 *   lights trace the way to the final sector.</li>
 * </ul>
 * The Gateway Computer reads the same status ({@link #status}) when it is switched on.
 */
public final class FacilityNetwork {
    public static final int REACH_H = 16;
    public static final int REACH_V = 10;
    public static final int LOCAL_CIRCUIT = 8;

    public record Status(boolean powered, boolean cooled) {
        public boolean running() {
            return this.powered && this.cooled;
        }
    }

    private FacilityNetwork() {}

    public static Status status(Level level, BlockPos center, int h, int v) {
        boolean powered = false, cooled = false;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-h, -v, -h), center.offset(h, v, h))) {
            BlockState s = level.getBlockState(p);
            if (!powered && s.is(ModBlocks.POWER_JUNCTION.get()) && s.getValue(PowerJunctionBlock.ONLINE)) {
                powered = true;
            } else if (!cooled && s.is(ModBlocks.COOLANT_VALVE.get()) && s.getValue(CoolantValveBlock.OPEN)) {
                cooled = true;
            }
            if (powered && cooled) {
                break;
            }
        }
        return new Status(powered, cooled);
    }

    /** Re-checks the facility round {@code origin}; returns how many blocks changed. */
    public static int update(ServerLevel level, BlockPos origin, @Nullable Player player) {
        Status status = status(level, origin, REACH_H, REACH_V);
        List<BlockPos> junctions = new ArrayList<>();
        List<BlockPos> others = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-REACH_H, -REACH_V, -REACH_H), origin.offset(REACH_H, REACH_V, REACH_H))) {
            BlockState s = level.getBlockState(p);
            if (s.is(ModBlocks.POWER_JUNCTION.get())) {
                if (s.getValue(PowerJunctionBlock.ONLINE)) {
                    junctions.add(p.immutable());
                }
            } else if (s.is(ModBlocks.SECURITY_SHUTTER.get()) || s.is(ModBlocks.SERVER_RACK.get()) || s.is(ModBlocks.GUIDE_LIGHT.get())) {
                others.add(p.immutable());
            }
        }
        int changed = 0;
        boolean racksBefore = false;
        for (BlockPos p : others) {
            BlockState s = level.getBlockState(p);
            BlockState next = s;
            if (s.is(ModBlocks.SECURITY_SHUTTER.get())) {
                if (!s.getValue(SecurityShutterBlock.OPEN)) {
                    boolean open = s.getValue(SecurityShutterBlock.COOLING) ? status.running() : near(junctions, p);
                    if (open) {
                        next = s.setValue(SecurityShutterBlock.OPEN, true);
                    }
                }
            } else if (s.is(ModBlocks.SERVER_RACK.get())) {
                racksBefore |= s.getValue(ServerRackBlock.ACTIVE);
                next = s.setValue(ServerRackBlock.ACTIVE, status.running());
            } else {
                next = s.setValue(GuideLightBlock.LIT, status.running());
            }
            if (next != s) {
                level.setBlock(p, next, Block.UPDATE_ALL);
                changed++;
                if (next.is(ModBlocks.SECURITY_SHUTTER.get())) {
                    level.playSound(null, p, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.7F, 0.6F);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.4, 0.4, 0.4, 0.05);
                }
            }
        }
        if (status.running() && !racksBefore && others.stream().anyMatch(p -> level.getBlockState(p).is(ModBlocks.SERVER_RACK.get()))) {
            level.playSound(null, origin, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 0.7F);
            if (player instanceof ServerPlayer sp) {
                com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "server_room_restored");
            }
        }
        return changed;
    }

    private static boolean near(List<BlockPos> junctions, BlockPos p) {
        for (BlockPos j : junctions) {
            if (j.distSqr(p) <= LOCAL_CIRCUIT * LOCAL_CIRCUIT) {
                return true;
            }
        }
        return false;
    }
}
