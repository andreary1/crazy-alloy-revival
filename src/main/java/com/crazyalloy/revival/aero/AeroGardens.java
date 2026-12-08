package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModBlocks;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Aero Gardens (1.0.0 part 2): the bright digital dimension reached through the restored Gateway Computer of the
 * Abandoned Tech Company.
 * <p>
 * Travel (revival design): a linked Gateway Computer opens a Data Gateway field in front of itself. Positions are kept
 * 1:1 with the world the traveller comes from.
 * <ul>
 * <li>Into the gardens: the traveller arrives in front of the Return Terminal of the nearest Arrival Plaza within
 * {@link #SEARCH_RADIUS} blocks. If there is none yet, the plaza is built on the nearest open dry ground (see
 * {@link #buildArrival}), together with a glass Aquarium Tower and a suspended current in view, the scene the
 * computer's screens show before the crossing.</li>
 * <li>Back: through the Return Terminal's field, to the gateway the traveller came from (remembered on the traveller);
 * if it is gone, to the nearest gateway around the same position, or else to the ground there.</li>
 * </ul>
 */
public final class AeroGardens {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, CrazyAlloyRevival.id("aero_gardens"));
    public static final ResourceKey<Biome> BIOME = ResourceKey.create(Registries.BIOME, CrazyAlloyRevival.id("aero_gardens"));
    public static final int SEARCH_RADIUS = 96;
    private static final String RETURN_KEY = CrazyAlloyRevival.MOD_ID + ":aero_return";

    /** Template of the Arrival Plaza (see tools/gen_aero_structures.py): 25 x 13 x 33, front (the open field) to the north. */
    public static final net.minecraft.resources.Identifier PLAZA = CrazyAlloyRevival.id("arrival_plaza");
    public static final int PLAZA_W = 25, PLAZA_D = 33;
    /** Where the traveller stands on arrival, in template coordinates (template y 2 is the ground level). */
    public static final BlockPos PLAZA_ARRIVAL = new BlockPos(12, 3, 27);
    /** The landmark tower stands this far north of the plaza's middle. */
    public static final int LANDMARK_DISTANCE = 46;

    private AeroGardens() {}

    public static boolean isAero(@Nullable Level level) {
        return level != null && level.dimension() == DIMENSION;
    }

    public static void award(Player player, String id) {
        if (player instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, id);
        }
    }

    // ============================================================ travel
    public static @Nullable TeleportTransition destination(ServerLevel current, Entity entity, BlockPos entryPos) {
        boolean leaving = current.dimension() == DIMENSION;
        Vec3 arrival;
        ServerLevel target;
        if (leaving) {
            target = returnLevel(current, entity);
            if (target == null) {
                return null;
            }
            arrival = returnSpot(target, entity);
        } else {
            target = current.getServer().getLevel(DIMENSION);
            if (target == null) {
                return null;
            }
            remember(entity, current.dimension(), entryPos);
            BlockPos approx = target.getWorldBorder().clampToBounds(entity.getX(), entity.getY(), entity.getZ());
            Optional<BlockPos> found = findGateway(target, approx, SEARCH_RADIUS);
            arrival = found.map(p -> exitSpot(target, p)).orElseGet(() -> buildArrival(target, approx));
        }
        String message = leaving ? "message.crazyalloy_revival.aero.back" : "message.crazyalloy_revival.aero.arrived";
        TeleportTransition.PostTeleportTransition post = e -> {
            e.level().playSound(null, e.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.5F);
            if (e instanceof ServerPlayer player) {
                player.sendOverlayMessage(Component.translatable(message));
            }
            TeleportTransition.PLACE_PORTAL_TICKET.onTransition(e);
        };
        float yaw = leaving ? entity.getYRot() : 180.0F; // the plaza faces north (yaw 180)
        return new TeleportTransition(target, arrival, Vec3.ZERO, yaw, 0.0F, Relative.union(Relative.DELTA), post);
    }

    private static void remember(Entity entity, ResourceKey<Level> dim, BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putString("dim", dim.identifier().toString());
        tag.putInt("x", pos.getX());
        tag.putInt("y", pos.getY());
        tag.putInt("z", pos.getZ());
        entity.getPersistentData().put(RETURN_KEY, tag);
    }

    private static @Nullable ServerLevel returnLevel(ServerLevel current, Entity entity) {
        CompoundTag tag = entity.getPersistentData().getCompoundOrEmpty(RETURN_KEY);
        Optional<String> dim = tag.getString("dim");
        if (dim.isPresent()) {
            net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(dim.get());
            if (id != null) {
                ServerLevel level = current.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
                if (level != null && level.dimension() != DIMENSION) {
                    return level;
                }
            }
        }
        return current.getServer().getLevel(Level.OVERWORLD);
    }

    private static Vec3 returnSpot(ServerLevel target, Entity entity) {
        CompoundTag tag = entity.getPersistentData().getCompoundOrEmpty(RETURN_KEY);
        if (tag.contains("x")) {
            BlockPos remembered = new BlockPos(tag.getIntOr("x", 0), tag.getIntOr("y", 0), tag.getIntOr("z", 0));
            if (target.dimension().identifier().toString().equals(tag.getStringOr("dim", "")) && target.getBlockState(remembered).is(AeroBlocks.DATA_GATEWAY.get())) {
                return exitSpot(target, remembered);
            }
        }
        BlockPos approx = target.getWorldBorder().clampToBounds(entity.getX(), entity.getY(), entity.getZ());
        Optional<BlockPos> found = findGateway(target, approx, 128);
        if (found.isPresent()) {
            return exitSpot(target, found.get());
        }
        target.getChunk(approx.getX() >> 4, approx.getZ() >> 4);
        int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, approx.getX(), approx.getZ());
        return new Vec3(approx.getX() + 0.5, Math.max(y, target.getMinY() + 1), approx.getZ() + 0.5);
    }

    public static Optional<BlockPos> findGateway(ServerLevel level, BlockPos around, int radius) {
        PoiManager poi = level.getPoiManager();
        poi.ensureLoadedAndValid(level, around, radius);
        return poi.getInSquare(type -> type.is(AeroBlocks.DATA_GATEWAY_POI.getKey()), around, radius, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(level.getWorldBorder()::isWithinBounds)
                .filter(p -> level.getBlockState(p).is(AeroBlocks.DATA_GATEWAY.get()))
                .min(Comparator.<BlockPos>comparingDouble(p -> horizontalDistSqr(p, around)).thenComparingInt(BlockPos::getY));
    }

    private static double horizontalDistSqr(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    /** Where to stand after coming out of the field at {@code field}: in front of it, away from its terminal. */
    public static Vec3 exitSpot(Level level, BlockPos field) {
        BlockPos bottom = field;
        while (level.getBlockState(bottom.below()).is(AeroBlocks.DATA_GATEWAY.get())) {
            bottom = bottom.below();
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState s = level.getBlockState(bottom.relative(d));
            if (s.is(ModBlocks.GATEWAY_COMPUTER.get()) || s.is(AeroBlocks.RETURN_TERMINAL.get())) {
                BlockPos out = bottom.relative(d.getOpposite());
                return new Vec3(out.getX() + 0.5, out.getY(), out.getZ() + 0.5);
            }
        }
        return new Vec3(bottom.getX() + 0.5, bottom.getY(), bottom.getZ() + 0.5);
    }

    /** Opens (or re-opens) a two-block field in front of a terminal facing {@code facing}; returns true if any part is there. */
    public static boolean openField(Level level, BlockPos terminal, Direction facing) {
        BlockState field = AeroBlocks.DATA_GATEWAY.get().defaultBlockState();
        boolean any = false;
        for (int h = 0; h < 2; h++) {
            BlockPos p = terminal.relative(facing).above(h);
            BlockState s = level.getBlockState(p);
            if (s.is(AeroBlocks.DATA_GATEWAY.get())) {
                any = true;
            } else if (s.canBeReplaced() && s.getFluidState().isEmpty()) {
                level.setBlock(p, field, Block.UPDATE_ALL);
                any = true;
            }
        }
        return any;
    }

    // ============================================================ the Arrival Plaza
    /** Finds open dry ground near {@code near}, builds the Arrival Plaza and its landmarks there; returns the arrival spot. */
    public static Vec3 buildArrival(ServerLevel level, BlockPos near) {
        // The plaza is always a calm, readable place: it moves out of the Corrupted Sector if needed.
        BlockPos origin = plazaOrigin(level, com.crazyalloy.revival.corrupt.CorruptedSector.nearestCalm(level, near));
        placePlaza(level, origin);
        BlockPos stand = origin.offset(PLAZA_ARRIVAL);
        CrazyAlloyRevival.LOGGER.debug("Arrival Plaza built at {}", origin);
        return new Vec3(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
    }

    /** The north-west corner (template origin) of a plaza near {@code near}: the flattest dry spot within 32 blocks. */
    public static BlockPos plazaOrigin(ServerLevel level, BlockPos near) {
        BlockPos best = null;
        int bestScore = Integer.MAX_VALUE;
        // Heightmaps of chunks that are not loaded read as the bottom of the world, so every chunk looked at is loaded
        // (generated if needed) first; the search stays within 32 blocks to keep that short.
        for (int dx = -32; dx <= 32; dx += 16) {
            for (int dz = -32; dz <= 32; dz += 16) {
                int x0 = near.getX() + dx - PLAZA_W / 2, z0 = near.getZ() + dz - PLAZA_D / 2;
                int[] h = new int[5];
                int dry = 0;
                int[][] pts = {{0, 0}, {PLAZA_W - 1, 0}, {0, PLAZA_D - 1}, {PLAZA_W - 1, PLAZA_D - 1}, {PLAZA_W / 2, PLAZA_D / 2}};
                for (int i = 0; i < 5; i++) {
                    int x = x0 + pts[i][0], z = z0 + pts[i][1];
                    level.getChunk(x >> 4, z >> 4);
                    h[i] = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                    if (level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) == h[i]) {
                        dry++;
                    }
                }
                int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
                for (int v : h) {
                    min = Math.min(min, v);
                    max = Math.max(max, v);
                }
                int score = (max - min) * 4 + (5 - dry) * 20 + (Math.abs(dx) + Math.abs(dz)) / 8;
                if (score < bestScore) {
                    bestScore = score;
                    best = new BlockPos(x0, h[4], z0);
                }
            }
        }
        // Template y 2 is the ground level (the plaza floor replaces the top of the ground; the pond is two deep below
        // it): the origin is three blocks below the first free block in the middle.
        return best.below(3);
    }

    public static void placePlaza(ServerLevel level, BlockPos origin) {
        RandomSource random = level.getRandom();
        placeTemplate(level, PLAZA, origin, PLAZA_W, PLAZA_D, 12);
        BlockPos centre = origin.offset(PLAZA_W / 2, 1, PLAZA_D / 2);
        // The landmarks in view: an Aquarium Tower to the north and a suspended current to its west.
        BlockPos towerNear = centre.north(LANDMARK_DISTANCE);
        int tx = towerNear.getX() - 9, tz = towerNear.getZ() - 9;
        level.getChunk(towerNear.getX() >> 4, towerNear.getZ() >> 4);
        int ty = level.getHeight(Heightmap.Types.OCEAN_FLOOR, towerNear.getX(), towerNear.getZ());
        placeTemplate(level, CrazyAlloyRevival.id("aquarium_tower_restorable"), new BlockPos(tx, ty - 1, tz), 19, 19, 40);
        BlockPos wayStart = centre.offset(-16, 0, -6);
        level.getChunk(wayStart.getX() >> 4, wayStart.getZ() >> 4);
        int wy = level.getHeight(Heightmap.Types.OCEAN_FLOOR, wayStart.getX(), wayStart.getZ());
        SuspendedWaterwayFeature.build(level, new BlockPos(wayStart.getX(), wy, wayStart.getZ()), Direction.NORTH, 22, 12, random);
        // The digital assistant waits by the terminal; two dolphins play in the pond.
        spawn(level, AeroEntities.AERO_ASSISTANT.get(), origin.offset(14, 4, 27));
        for (int i = 0; i < 2; i++) {
            spawn(level, AeroEntities.AERO_DOLPHIN.get(), origin.offset(6 + i * 3, 2, 5));
        }
    }

    private static void spawn(ServerLevel level, net.minecraft.world.entity.EntityType<?> type, BlockPos pos) {
        Entity e = type.create(level, null, pos, EntitySpawnReason.STRUCTURE, false, false);
        if (e != null) {
            if (e instanceof net.minecraft.world.entity.Mob mob) {
                mob.setPersistenceRequired();
                if (mob instanceof AeroAssistant assistant) {
                    assistant.setHome(pos);
                }
            }
            level.addFreshEntity(e);
        }
    }

    /**
     * Places a template with its origin at {@code origin} (template y 1 on the ground), first filling every column of
     * its footprint with earth down to the terrain (so it never floats) and clearing {@code clear} blocks above.
     */
    public static void placeTemplate(ServerLevel level, net.minecraft.resources.Identifier id, BlockPos origin, int w, int d, int clear) {
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        for (int x = 0; x < w; x++) {
            for (int z = 0; z < d; z++) {
                BlockPos column = origin.offset(x, 0, z);
                for (int y = column.getY() - 1; y > level.getMinY() && y > column.getY() - 24; y--) {
                    BlockPos p = new BlockPos(column.getX(), y, column.getZ());
                    BlockState s = level.getBlockState(p);
                    if (!s.canBeReplaced() && s.getFluidState().isEmpty()) {
                        break;
                    }
                    level.setBlock(p, column.getY() - y > 3 ? stone : dirt, Block.UPDATE_CLIENTS);
                }
                for (int y = 1; y <= clear; y++) {
                    BlockPos p = column.above(y);
                    if (!level.getBlockState(p).isAir()) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        Optional<StructureTemplate> template = level.getStructureManager().get(id);
        if (template.isEmpty()) {
            CrazyAlloyRevival.LOGGER.warn("Missing structure template {}", id);
            return;
        }
        template.get().placeInWorld(level, origin, origin, new StructurePlaceSettings().setFinalizeEntities(true), level.getRandom(), Block.UPDATE_CLIENTS);
    }

    /** True if {@code level} has the block at {@code pos} as part of a placed plaza (used by tests). */
    public static boolean isPlazaTerminal(LevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos).is(AeroBlocks.RETURN_TERMINAL.get());
    }
}
