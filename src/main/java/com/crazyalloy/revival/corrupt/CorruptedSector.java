package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.aero.AeroBarrierBlock;
import com.crazyalloy.revival.aero.AeroGardens;
import com.crazyalloy.revival.block.tech.SignalTowerControlBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/**
 * The Corrupted Sector (1.0.0 part 6): the second biome of the digital dimension, regions where the Aero Gardens lost
 * their stability. It shares the dimension with the Aero Gardens (a multi-noise biome source: large corrupted
 * regions among the gardens) and keeps their shapes in damaged form. Shared helpers of its blocks and creatures live
 * here.
 */
public final class CorruptedSector {
    public static final ResourceKey<Biome> BIOME = ResourceKey.create(Registries.BIOME, CrazyAlloyRevival.id("corrupted_sector"));
    /** Arrival Plazas are moved this far at most to stay out of the Corrupted Sector. */
    public static final int CALM_SEARCH = 256;

    private CorruptedSector() {}

    public static boolean isCorrupted(@Nullable Level level, BlockPos pos) {
        return level != null && AeroGardens.isAero(level) && level.getBiome(pos).is(BIOME);
    }

    /** The biome the generator puts at a block, without loading its chunk. */
    public static boolean corruptedAt(ServerLevel level, int x, int y, int z) {
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        return source.getNoiseBiome(x >> 2, y >> 2, z >> 2, level.getChunkSource().randomState().sampler()).is(BIOME);
    }

    /** The nearest spot to {@code near} outside the Corrupted Sector (searched on rings 16 blocks apart), or {@code near}. */
    public static BlockPos nearestCalm(ServerLevel level, BlockPos near) {
        int y = near.getY();
        if (!corruptedAt(level, near.getX(), y, near.getZ()) && !corruptedAt(level, near.getX() + 24, y, near.getZ())
                && !corruptedAt(level, near.getX() - 24, y, near.getZ()) && !corruptedAt(level, near.getX(), y, near.getZ() - 60)) {
            return near;
        }
        for (int r = 16; r <= CALM_SEARCH; r += 16) {
            int steps = Math.max(8, r / 4);
            for (int i = 0; i < steps; i++) {
                double a = Math.PI * 2.0 * i / steps;
                int x = near.getX() + (int) Math.round(Math.cos(a) * r), z = near.getZ() + (int) Math.round(Math.sin(a) * r);
                // The plaza, its tower to the north and a margin must all be calm.
                if (!corruptedAt(level, x, y, z) && !corruptedAt(level, x + 24, y, z) && !corruptedAt(level, x - 24, y, z)
                        && !corruptedAt(level, x, y, z + 24) && !corruptedAt(level, x, y, z - 60)) {
                    return new BlockPos(x, y, z);
                }
            }
        }
        return near;
    }

    public static void award(Player player, String id) {
        if (player instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, id);
        }
    }

    public static boolean isCorruptedCreature(@Nullable Entity e) {
        return e instanceof ParasiticVirus || e instanceof Glitch || e instanceof Duplicator || e instanceof HungryArchive;
    }

    /** Opens the Quarantine Barriers in a box round {@code center}; returns how many opened. */
    public static int openBarriers(ServerLevel level, BlockPos center, int h, int down, int up) {
        int opened = 0;
        Block barrier = CorruptBlocks.QUARANTINE_BARRIER.get();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-h, -down, -h), center.offset(h, up, h))) {
            if (!level.isLoaded(p)) {
                continue;
            }
            BlockState s = level.getBlockState(p);
            if (s.is(barrier) && !s.getValue(AeroBarrierBlock.OPEN)) {
                level.setBlock(p, s.setValue(AeroBarrierBlock.OPEN, true), Block.UPDATE_ALL);
                opened++;
            }
        }
        return opened;
    }

    /** Every Quarantine Sentinel within {@code radius} recognises the sector as stable; returns how many changed. */
    public static int calmSentinels(ServerLevel level, BlockPos pos, int radius) {
        int n = 0;
        for (QuarantineSentinel s : level.getEntitiesOfClass(QuarantineSentinel.class, new AABB(pos).inflate(radius))) {
            if (s.calm()) {
                n++;
            }
        }
        return n;
    }

    /** Infected creatures (carrying a Parasitic Virus) within 48 blocks of {@code pos}. */
    public static int infectionsNear(Level level, BlockPos pos) {
        int n = 0;
        for (ParasiticVirus v : level.getEntitiesOfClass(ParasiticVirus.class, new AABB(pos).inflate(48.0))) {
            if (v.host() != null) {
                n++;
            }
        }
        return n;
    }

    /** "Nearest Quarantine Spire: about 350 blocks north-east", or that none was found. */
    public static Component locate(ServerLevel level, BlockPos pos, String id) {
        var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE, CrazyAlloyRevival.id(id)));
        if (holder.isPresent()) {
            var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder.get()), pos, 64, false);
            if (found != null) {
                BlockPos target = found.getFirst();
                int dist = (int) Math.sqrt(target.distToCenterSqr(pos.getX(), target.getY(), pos.getZ()));
                int rounded = Math.max(50, Math.round(dist / 50.0F) * 50);
                return Component.translatable("message.crazyalloy_revival.archive.locate", Component.translatable("structure.crazyalloy_revival." + id), rounded,
                        Component.translatable("message.crazyalloy_revival.direction." + SignalTowerControlBlock.direction(pos, target)));
            }
        }
        return Component.translatable("message.crazyalloy_revival.archive.locate_none", Component.translatable("structure.crazyalloy_revival." + id));
    }

    /**
     * Distant flashes: now and then a harmless, visual-only lightning strikes 48 to 96 blocks from a player in the
     * sector, lighting up the structures out there for a moment (config {@code corruptedDistantFlashes}).
     */
    public static void tickPlayer(ServerPlayer player) {
        if (player.tickCount % 20 != 0 || !(player.level() instanceof ServerLevel level) || !AeroGardens.isAero(level)
                || !isCorrupted(level, player.blockPosition())) {
            return;
        }
        if (player.tickCount % 100 == 0) {
            award(player, "enter_corrupted_sector");
        }
        if (!RevivalConfig.CORRUPTED_DISTANT_FLASHES.get() || player.getRandom().nextInt(30) != 0) {
            return;
        }
        double a = player.getRandom().nextDouble() * Math.PI * 2.0;
        double d = 48.0 + player.getRandom().nextDouble() * 48.0;
        int x = (int) (player.getX() + Math.cos(a) * d), z = (int) (player.getZ() + Math.sin(a) * d);
        if (!level.isLoaded(new BlockPos(x, 0, z))) {
            return;
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.setVisualOnly(true);
            bolt.snapTo(x + 0.5, y, z + 0.5);
            level.addFreshEntity(bolt);
        }
    }
}
