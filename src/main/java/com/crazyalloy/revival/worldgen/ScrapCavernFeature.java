package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.block.tech.BatteryModuleBlock;
import com.crazyalloy.revival.block.tech.CircuitBreakerBlock;
import com.crazyalloy.revival.block.tech.DiscardedMonitorBlock;
import com.crazyalloy.revival.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The dressing of the Scrap Caverns (1.0.0), placed on cave floors (one feature type per {@link Kind}):
 * <ul>
 *   <li>{@link Kind#MOUND}: an irregular mound of scrap heaps (scrap, circuit boards, cables) with bigger pieces stuck in
 *   it (computer carcasses, monitors, a few still lit): the screens and colours that break up the heaps.</li>
 *   <li>{@link Kind#CABLES}: thick cable bundles running along the ceiling, loose cables hanging from them, sometimes
 *   dropping down the rock into a small heap.</li>
 *   <li>{@link Kind#BATTERIES}: an abandoned battery bank on a metal pad, modules charged, unstable or dead, with its
 *   Circuit Breaker on a post a few blocks away.</li>
 *   <li>{@link Kind#COOLANT}: a contained pool of coolant in a metal basin under a broken pipe, or a small leak.</li>
 *   <li>{@link Kind#CONVEYOR}: a stretch of broken conveyor on a raised grating, ending in a heap where it broke off.</li>
 *   <li>{@link Kind#PROSPECT}: an old prospecting tunnel dug into the rock, with timber supports and a rail, ending at
 *   exposed Nexite.</li>
 * </ul>
 * The mix keeps the caverns readable: dense spots between clear passages, resources recognisable by their look
 * (cable heaps for cables, green heaps for components). Only builds in open cave air over solid floor.
 */
public class ScrapCavernFeature extends Feature<NoneFeatureConfiguration> {
    public enum Kind { MOUND, CABLES, BATTERIES, COOLANT, CONVEYOR, PROSPECT }

    private final Kind kind;

    public ScrapCavernFeature(Codec<NoneFeatureConfiguration> codec, Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos o = context.origin();
        if (!open(level, o) || !floor(level, o.below())) {
            return false;
        }
        return switch (this.kind) {
            case MOUND -> mound(level, random, o);
            case CABLES -> cables(level, random, o);
            case BATTERIES -> batteries(level, random, o);
            case COOLANT -> coolant(level, random, o);
            case CONVEYOR -> conveyor(level, random, o);
            case PROSPECT -> prospect(level, random, o);
        };
    }

    static boolean open(WorldGenLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return (s.isAir() || s.is(Blocks.CAVE_AIR)) && level.getFluidState(pos).isEmpty();
    }

    static boolean floor(WorldGenLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.isFaceSturdy(level, pos, Direction.UP) && !s.is(BlockTags.LEAVES) && level.getFluidState(pos).isEmpty();
    }

    static boolean rock(BlockState s) {
        return s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(Blocks.DIRT) || s.is(Blocks.GRAVEL) || s.is(ModBlocks.RUSTY_METAL_FLOOR.get())
                || s.is(Blocks.WAXED_OXIDIZED_CUT_COPPER);
    }

    private static BlockState heap(RandomSource random) {
        int r = random.nextInt(100);
        if (r < 44) {
            return ModBlocks.SCRAP_PILE.get().defaultBlockState();
        } else if (r < 68) {
            return ModBlocks.CIRCUIT_SCRAP.get().defaultBlockState();
        } else if (r < 88) {
            return ModBlocks.CABLE_SCRAP.get().defaultBlockState();
        } else if (r < 93) {
            return ModBlocks.COMPACTED_SCRAP.get().defaultBlockState();
        }
        return ModBlocks.COMPUTER_CARCASS.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
    }

    private static BlockState monitor(RandomSource random, float litChance) {
        return ModBlocks.DISCARDED_MONITOR.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random))
                .setValue(DiscardedMonitorBlock.LIT, random.nextFloat() < litChance);
    }

    private boolean mound(WorldGenLevel level, RandomSource random, BlockPos o) {
        int r = 2 + random.nextInt(3);
        int peak = 2 + random.nextInt(3);
        int placed = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + random.nextDouble() * 0.8;
                if (d > r + 0.3) {
                    continue;
                }
                BlockPos base = o.offset(dx, 0, dz);
                int down = 0;
                while (down < 3 && open(level, base) && open(level, base.below()) ) {
                    base = base.below();
                    down++;
                }
                if (!open(level, base) || !floor(level, base.below())) {
                    continue;
                }
                int h = Math.max(1, (int) Math.round((1.0 - d / (r + 1.0)) * peak + random.nextDouble() * 0.9));
                for (int y = 0; y < h; y++) {
                    BlockPos p = base.above(y);
                    if (!open(level, p)) {
                        break;
                    }
                    this.setBlock(level, p, heap(random));
                    placed++;
                }
                BlockPos top = base.above(h);
                if (random.nextInt(9) == 0 && open(level, top)) {
                    this.setBlock(level, top, monitor(random, 0.45F));
                }
            }
        }
        return placed > 0;
    }

    /** First solid block above {@code from} within {@code max} blocks, or null. */
    private static BlockPos ceiling(WorldGenLevel level, BlockPos from, int max) {
        BlockPos.MutableBlockPos p = from.mutable();
        for (int i = 0; i < max; i++) {
            p.move(Direction.UP);
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && !s.is(Blocks.CAVE_AIR)) {
                return s.isFaceSturdy(level, p, Direction.DOWN) ? p.immutable() : null;
            }
        }
        return null;
    }

    private boolean cables(WorldGenLevel level, RandomSource random, BlockPos o) {
        BlockPos top = ceiling(level, o, 14);
        if (top == null) {
            return false;
        }
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState bundle = ModBlocks.CABLE_BUNDLE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, dir.getAxis());
        int length = 5 + random.nextInt(8);
        int placed = 0;
        BlockPos last = null;
        for (int i = 0; i < length; i++) {
            BlockPos col = o.relative(dir, i);
            BlockPos ceil = null;
            for (int dy = -3; dy <= 3 && ceil == null; dy++) {
                BlockPos c = new BlockPos(col.getX(), top.getY() + dy, col.getZ());
                if (!open(level, c) && open(level, c.below()) && level.getBlockState(c).isFaceSturdy(level, c, Direction.DOWN)) {
                    ceil = c;
                }
            }
            if (ceil == null) {
                break;
            }
            BlockPos p = ceil.below();
            this.setBlock(level, p, bundle);
            placed++;
            last = p;
            if (random.nextInt(3) == 0 && open(level, p.below())) {
                this.setBlock(level, p.below(), ModBlocks.HANGING_CABLES.get().defaultBlockState());
            }
        }
        if (last != null && random.nextInt(3) == 0) {
            // The bundle drops down the rock and disappears into a little heap.
            BlockState down = ModBlocks.CABLE_BUNDLE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            BlockPos p = last.below();
            int n = 0;
            while (n < 10 && open(level, p) && !floor(level, p.below())) {
                this.setBlock(level, p, down);
                p = p.below();
                n++;
            }
            if (open(level, p) && floor(level, p.below())) {
                this.setBlock(level, p, ModBlocks.CABLE_SCRAP.get().defaultBlockState());
            }
        }
        return placed > 0;
    }

    private boolean batteries(WorldGenLevel level, RandomSource random, BlockPos o) {
        Direction along = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = along.getClockWise();
        // Cave floors are rarely flat: the row runs as far as the floor stays level (2 to 5 modules).
        int count = 0, want = 3 + random.nextInt(3);
        while (count < want) {
            BlockPos p = o.relative(along, count);
            if (!open(level, p) || !open(level, p.above()) || !floor(level, p.below())) {
                break;
            }
            count++;
        }
        if (count < 2) {
            return false;
        }
        // The metal pad under and round the row, wherever there is ground to lay it on.
        for (int i = -1; i <= count; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockPos p = o.relative(along, i).relative(side, j).below();
                BlockState under = level.getBlockState(p);
                if ((rock(under) || floor(level, p)) && open(level, p.above()) || i >= 0 && i < count && j == 0) {
                    this.setBlock(level, p, (i + j) % 3 == 0 ? ModBlocks.METAL_FLOOR.get().defaultBlockState() : ModBlocks.RUSTY_METAL_FLOOR.get().defaultBlockState());
                }
            }
        }
        boolean anyUnstable = false;
        for (int i = 0; i < count; i++) {
            float r = random.nextFloat();
            BatteryModuleBlock.Charge c = r < 0.4F ? BatteryModuleBlock.Charge.UNSTABLE : r < 0.75F ? BatteryModuleBlock.Charge.CHARGED : BatteryModuleBlock.Charge.DEPLETED;
            if (i == count - 1 && !anyUnstable && random.nextInt(10) < 7) {
                c = BatteryModuleBlock.Charge.UNSTABLE;
            }
            anyUnstable |= c == BatteryModuleBlock.Charge.UNSTABLE;
            BlockPos p = o.relative(along, i);
            this.setBlock(level, p, ModBlocks.BATTERY_MODULE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, side)
                    .setValue(BatteryModuleBlock.CHARGE, c));
            if (c == BatteryModuleBlock.Charge.UNSTABLE) {
                level.scheduleTick(p, ModBlocks.BATTERY_MODULE.get(), 20 + random.nextInt(60));
            }
        }
        // Cables on the floor between the modules' terminals.
        for (int i = 0; i < count; i++) {
            BlockPos p = o.relative(along, i).relative(side.getOpposite());
            if (open(level, p) && random.nextBoolean()) {
                this.setBlock(level, p, ModBlocks.CABLE_SCRAP.get().defaultBlockState());
            }
        }
        // The breaker: on a post 3 to 5 blocks to the side, facing the bank.
        int off = 3 + random.nextInt(3);
        Direction toBank = random.nextBoolean() ? side.getOpposite() : side;
        BlockPos post = o.relative(along, count / 2).relative(toBank.getOpposite(), off);
        int lift = 0;
        while (lift < 3 && open(level, post.below()) ) {
            post = post.below();
            lift++;
        }
        if (open(level, post) && open(level, post.above()) && open(level, post.relative(toBank)) && floor(level, post.below())) {
            this.setBlock(level, post, ModBlocks.COMPACTED_SCRAP.get().defaultBlockState());
            this.setBlock(level, post.above(), ModBlocks.COMPACTED_SCRAP.get().defaultBlockState());
            this.setBlock(level, post.above().relative(toBank), ModBlocks.CIRCUIT_BREAKER.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, toBank).setValue(CircuitBreakerBlock.ON, true));
        }
        return true;
    }

    private boolean coolant(WorldGenLevel level, RandomSource random, BlockPos o) {
        BlockState fluid = ModBlocks.COOLANT.get().defaultBlockState();
        if (random.nextInt(4) == 0) {
            // A small leak: one source in a dip of the floor, with a rusty rim.
            BlockPos dip = o.below();
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (!rock(level.getBlockState(dip.relative(d))) && !level.getBlockState(dip.relative(d)).isFaceSturdy(level, dip.relative(d), Direction.UP)) {
                    return false;
                }
            }
            if (!level.getBlockState(dip.below()).isFaceSturdy(level, dip.below(), Direction.UP)) {
                return false;
            }
            this.setBlock(level, dip, fluid);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                this.setBlock(level, dip.relative(d), ModBlocks.RUSTY_METAL_FLOOR.get().defaultBlockState());
            }
            return true;
        }
        int w = 1 + random.nextInt(2), d = 1 + random.nextInt(2);
        // The basin goes into solid floor with open air above it.
        for (int x = -w - 1; x <= w + 1; x++) {
            for (int z = -d - 1; z <= d + 1; z++) {
                BlockPos f = o.offset(x, -1, z);
                boolean rim = Math.abs(x) == w + 1 || Math.abs(z) == d + 1;
                // The rim is rebuilt in metal anyway (it may stand against a wall); the basin itself must be dug into
                // solid floor, open above.
                if (!rim && (!rock(level.getBlockState(f)) && !floor(level, f) || !open(level, f.above()))) {
                    return false;
                }
                if (rim && !level.getFluidState(f).isEmpty()) {
                    return false;
                }
                // (No check below: the basin gets a metal bottom.)
            }
        }
        for (int x = -w - 1; x <= w + 1; x++) {
            for (int z = -d - 1; z <= d + 1; z++) {
                BlockPos f = o.offset(x, -1, z);
                boolean rim = Math.abs(x) == w + 1 || Math.abs(z) == d + 1;
                if (rim) {
                    this.setBlock(level, f, random.nextInt(4) == 0 ? ModBlocks.METAL_FLOOR.get().defaultBlockState() : ModBlocks.RUSTY_METAL_FLOOR.get().defaultBlockState());
                } else {
                    this.setBlock(level, f.below(), ModBlocks.METAL_FLOOR.get().defaultBlockState());
                    this.setBlock(level, f, fluid);
                }
            }
        }
        // The broken pipe it leaked from, hanging from the ceiling above.
        BlockPos top = ceiling(level, o, 12);
        if (top != null) {
            int n = 1 + random.nextInt(3);
            for (int i = 1; i <= n && open(level, top.below(i)); i++) {
                this.setBlock(level, top.below(i), Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState());
            }
        }
        return true;
    }

    private boolean conveyor(WorldGenLevel level, RandomSource random, BlockPos o) {
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int length = 4 + random.nextInt(5);
        int h = 1 + random.nextInt(2);
        // The belt is raised on its grating: it runs on while there is room, whatever the floor does below.
        int room = 0;
        while (room < length) {
            BlockPos col = o.relative(dir, room);
            boolean clear = true;
            for (int y = 0; y <= h + 1 && clear; y++) {
                clear = open(level, col.above(y));
            }
            if (!clear) {
                break;
            }
            room++;
        }
        if (room < 3) {
            return false;
        }
        length = room;
        BlockState belt = ModBlocks.BROKEN_CONVEYOR.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir);
        int broken = length - 1 - random.nextInt(2);
        for (int i = 0; i < length; i++) {
            BlockPos col = o.relative(dir, i);
            if (i % 3 == 0 && floor(level, col.below())) {
                for (int y = 0; y < h - 1; y++) {
                    this.setBlock(level, col.above(y), Blocks.IRON_BARS.defaultBlockState());
                }
            }
            if (i >= broken) {
                continue;
            }
            this.setBlock(level, col.above(h - 1), ModBlocks.METAL_GRATING.get().defaultBlockState());
            this.setBlock(level, col.above(h), belt);
        }
        // Where it broke off, its load spilled into a heap.
        BlockPos end = o.relative(dir, broken);
        for (int y = 0; y < 2; y++) {
            if (open(level, end.above(y))) {
                this.setBlock(level, end.above(y), heap(random));
            }
        }
        return true;
    }

    private boolean prospect(WorldGenLevel level, RandomSource random, BlockPos o) {
        for (Direction dir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            BlockPos face = null;
            for (int i = 1; i <= 3; i++) {
                BlockPos p = o.relative(dir, i);
                if (rock(level.getBlockState(p)) && rock(level.getBlockState(p.above())) && rock(level.getBlockState(p.above(2)))) {
                    face = p;
                    break;
                }
                if (!open(level, p)) {
                    break;
                }
            }
            if (face == null) {
                continue;
            }
            int length = 5 + random.nextInt(5);
            Direction side = dir.getClockWise();
            for (int i = 0; i < length; i++) {
                BlockPos c = face.relative(dir, i);
                for (int s = -1; s <= 1; s++) {
                    for (int y = 0; y <= 2; y++) {
                        BlockPos p = c.relative(side, s).above(y);
                        if (rock(level.getBlockState(p))) {
                            boolean support = i % 3 == 1 && (Math.abs(s) == 1 && y <= 1 || y == 2);
                            this.setBlock(level, p, support ? (y == 2 ? Blocks.OAK_PLANKS.defaultBlockState() : Blocks.STRIPPED_OAK_LOG.defaultBlockState())
                                    : Blocks.CAVE_AIR.defaultBlockState());
                        }
                    }
                }
                if (floor(level, c.below())) {
                    this.setBlock(level, c, Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE,
                            dir.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH));
                }
            }
            // The face they were working: exposed Nexite in the end wall.
            BlockPos end = face.relative(dir, length);
            BlockState ore = end.getY() < 0 ? ModBlocks.DEEPSLATE_NEXITE_ORE.get().defaultBlockState() : ModBlocks.NEXITE_ORE.get().defaultBlockState();
            int ores = 0;
            for (int s = -1; s <= 1; s++) {
                for (int y = 0; y <= 2; y++) {
                    BlockPos p = end.relative(side, s).above(y);
                    if (rock(level.getBlockState(p)) && random.nextInt(3) != 0) {
                        this.setBlock(level, p, ore);
                        ores++;
                    }
                }
            }
            BlockPos last = face.relative(dir, length - 1).relative(side, random.nextBoolean() ? 1 : -1);
            if (open(level, last) && floor(level, last.below())) {
                this.setBlock(level, last, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
            }
            return ores > 0;
        }
        return false;
    }
}
