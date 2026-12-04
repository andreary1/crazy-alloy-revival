package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModPoiTypes;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Travel through the Cloud Teleport (0.9.0). Positions are kept 1:1 between the Overworld and the Cloud Dimension.
 * <ul>
 * <li>Overworld to clouds: the traveller arrives beside the nearest Cloud Teleport in the Cloud Dimension within 64
 * blocks. If there is none, an arrival platform is made: a 7 x 7 Cloud Block floor on the nearest cloud mass (or
 * floating at Y 150 if there is no cloud nearby) with a 3 x 3 Cloud Teleport in its middle, so the way back is always
 * right there.</li>
 * <li>Clouds to Overworld: back beside the Cloud Teleport on top of the beanstalk within 64 blocks; if that beanstalk is
 * gone, onto the ground below.</li>
 * </ul>
 * Players get a short message on arrival saying where they are and how to go back.
 */
public final class CloudTeleports {
    public static final ResourceKey<Level> CLOUD_DIMENSION = ModWorldgen.CLOUD_DIMENSION;
    private static final int SEARCH_RADIUS = 64;
    public static final int FLOATING_PLATFORM_Y = 150;

    private CloudTeleports() {}

    public static @Nullable TeleportTransition destination(ServerLevel current, Entity entity, BlockPos entryPos) {
        boolean leaving = current.dimension() == CLOUD_DIMENSION;
        ServerLevel target = current.getServer().getLevel(leaving ? Level.OVERWORLD : CLOUD_DIMENSION);
        if (target == null) {
            return null;
        }
        BlockPos approx = target.getWorldBorder().clampToBounds(entity.getX(), entity.getY(), entity.getZ());
        Optional<BlockPos> found = findTeleport(target, approx);
        Vec3 arrival;
        if (found.isPresent()) {
            arrival = standingSpot(target, found.get());
        } else if (leaving) {
            int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, approx.getX(), approx.getZ());
            arrival = new Vec3(approx.getX() + 0.5, Math.max(y, target.getMinY() + 1), approx.getZ() + 0.5);
        } else {
            arrival = buildArrival(target, approx);
        }
        String message = leaving ? "message.crazyalloy_revival.cloud_teleport.back" : "message.crazyalloy_revival.cloud_teleport.arrived";
        TeleportTransition.PostTeleportTransition post = e -> {
            e.level().playSound(null, e.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.4F);
            if (e instanceof ServerPlayer player) {
                player.sendOverlayMessage(Component.translatable(message));
            }
            TeleportTransition.PLACE_PORTAL_TICKET.onTransition(e);
        };
        return new TeleportTransition(target, arrival, Vec3.ZERO, entity.getYRot(), entity.getXRot(), Relative.union(Relative.DELTA), post);
    }

    public static Optional<BlockPos> findTeleport(ServerLevel level, BlockPos around) {
        PoiManager poi = level.getPoiManager();
        poi.ensureLoadedAndValid(level, around, SEARCH_RADIUS);
        return poi.getInSquare(type -> type.is(ModPoiTypes.CLOUD_TELEPORT.getKey()), around, SEARCH_RADIUS, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(level.getWorldBorder()::isWithinBounds)
                .filter(p -> level.getBlockState(p).is(ModBlocks.CLOUD_TELEPORT.get()))
                .min(Comparator.<BlockPos>comparingDouble(p -> horizontalDistSqr(p, around)).thenComparingInt(BlockPos::getY));
    }

    private static double horizontalDistSqr(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    /** A free spot to stand on next to (not on) the teleport pad that contains {@code pad}. */
    public static Vec3 standingSpot(ServerLevel level, BlockPos pad) {
        for (int r = 1; r <= 4; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    BlockPos p = pad.offset(dx, 0, dz);
                    BlockState here = level.getBlockState(p);
                    if (here.is(ModBlocks.CLOUD_TELEPORT.get()) || !here.getCollisionShape(level, p).isEmpty()) {
                        continue;
                    }
                    if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)
                            && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                            && !level.getBlockState(p.below()).is(ModBlocks.CLOUD_TELEPORT.get())) {
                        // Prefer a spot touching the pad, but any free one in the ring will do.
                        return new Vec3(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                    }
                }
            }
        }
        return new Vec3(pad.getX() + 0.5, pad.getY() + 1, pad.getZ() + 0.5);
    }

    /** Finds a cloud mass near {@code near} and makes the arrival platform; returns where to stand. */
    public static Vec3 buildArrival(ServerLevel level, BlockPos near) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -32; dx <= 32; dx += 8) {
            for (int dz = -32; dz <= 32; dz += 8) {
                int x = near.getX() + dx, z = near.getZ() + dz;
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                if (top > level.getMinY() + 8 && top < level.getMaxY() - 8) {
                    double dist = dx * dx + dz * dz;
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = new BlockPos(x, top, z);
                    }
                }
            }
        }
        BlockPos centre = best != null ? best : new BlockPos(near.getX(), FLOATING_PLATFORM_Y, near.getZ());
        buildPlatform(level, centre);
        CrazyAlloyRevival.LOGGER.debug("Cloud Teleport arrival platform made at {}", centre);
        return new Vec3(centre.getX() + 0.5, centre.getY(), centre.getZ() + 2.5);
    }

    /** A 7 x 7 Cloud Block floor whose top is at {@code centre.y}, cleared 4 blocks above, with a 3 x 3 pad in the middle. */
    public static void buildPlatform(ServerLevel level, BlockPos centre) {
        BlockState cloud = ModBlocks.CLOUD_BLOCK.get().defaultBlockState();
        BlockState pad = ModBlocks.CLOUD_TELEPORT.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos column = centre.offset(dx, 0, dz);
                level.setBlockAndUpdate(column.below(), cloud);
                for (int h = 0; h < 4; h++) {
                    level.setBlockAndUpdate(column.above(h), h == 0 && Math.abs(dx) <= 1 && Math.abs(dz) <= 1 ? pad : Blocks.AIR.defaultBlockState());
                }
            }
        }
    }
}
