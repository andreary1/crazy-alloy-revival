package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.aero.AeroBarrierBlock;
import com.crazyalloy.revival.registry.ModBlocks;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Blocks of the Corrupted Sector (1.0.0 part 6), the second biome of the digital dimension: damaged versions of the
 * Aero Gardens' tiles, glass and plants, the Fault Platforms and the quarantine systems. Registered on the mod's block
 * register.
 */
public final class CorruptBlocks {
    private CorruptBlocks() {}

    public static void init() {
    }

    private static BlockBehaviour.Properties tile(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.CALCITE);
    }

    private static BlockBehaviour.Properties machine(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).strength(-1.0F, 3600000.0F).sound(SoundType.METAL).pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties glassy(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_PURPLE).strength(0.6F).sound(SoundType.GLASS).noOcclusion()
                .isValidSpawn((s, l, pos, t) -> false).isRedstoneConductor((s, l, pos) -> false)
                .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false);
    }

    private static BlockBehaviour.Properties plant(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_MAGENTA).noCollision().instabreak().sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY);
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> CORRUPTED_TREE = ResourceKey.create(Registries.CONFIGURED_FEATURE, CrazyAlloyRevival.id("corrupted_tree"));
    public static final TreeGrower CORRUPTED_GROWER = new TreeGrower(CrazyAlloyRevival.MOD_ID + ":corrupted", Optional.empty(), Optional.of(CORRUPTED_TREE), Optional.empty());

    // --- ground ------------------------------------------------------------------------
    /** Dark, flickering soil: the main surface of the sector. */
    public static final DeferredBlock<Block> CORRUPTED_TURF = ModBlocks.BLOCKS.registerSimpleBlock("corrupted_turf",
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.6F).sound(SoundType.GRASS));
    /** Patches of grass with its colour pushed far too high. */
    public static final DeferredBlock<Block> OVERSATURATED_GRASS = ModBlocks.BLOCKS.registerSimpleBlock("oversaturated_grass",
            p -> p.mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.6F).sound(SoundType.GRASS).lightLevel(s -> 3));
    /** A rigid grid of squares in a few flat colours, laid over the ground in squares and bands. */
    public static final DeferredBlock<Block> FAULT_GRID = ModBlocks.BLOCKS.registerSimpleBlock("fault_grid",
            p -> p.mapColor(MapColor.COLOR_MAGENTA).strength(0.8F).sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> 2));
    /** Erased data: a flat, light-swallowing black. */
    public static final DeferredBlock<Block> NULL_BLOCK = ModBlocks.BLOCKS.registerSimpleBlock("null_block",
            p -> p.mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(SoundType.DEEPSLATE));

    // --- building ----------------------------------------------------------------------
    /** Aero Tile that has turned grey and cracked. */
    public static final DeferredBlock<Block> CORRUPTED_TILE = ModBlocks.BLOCKS.registerSimpleBlock("corrupted_tile", CorruptBlocks::tile);
    /** Inlaid tile whose cyan detail now glows violet, magenta or red ({@link CorruptInlayBlock#HUE}). */
    public static final DeferredBlock<CorruptInlayBlock> CORRUPTED_INLAY = ModBlocks.BLOCKS.registerBlock("corrupted_inlay", CorruptInlayBlock::new,
            p -> tile(p).lightLevel(s -> 8));
    /** Glass split into clear and dark halves, like the divided reservoirs. */
    public static final DeferredBlock<TransparentBlock> CORRUPTED_GLASS = ModBlocks.BLOCKS.registerBlock("corrupted_glass", TransparentBlock::new, CorruptBlocks::glassy);
    /** A fountain column that stopped moving: water held still in the air. Decorative, no collision. */
    public static final DeferredBlock<HalfTransparentBlock> FROZEN_CURRENT = ModBlocks.BLOCKS.registerBlock("frozen_current", HalfTransparentBlock::new,
            p -> glassy(p).mapColor(MapColor.WATER).noCollision().lightLevel(s -> 5));

    // --- nature ------------------------------------------------------------------------
    public static final DeferredBlock<RotatedPillarBlock> CORRUPTED_LOG = ModBlocks.BLOCKS.registerBlock("corrupted_log", RotatedPillarBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(2.0F).sound(SoundType.WOOD).ignitedByLava());
    public static final DeferredBlock<UntintedParticleLeavesBlock> CORRUPTED_LEAVES = ModBlocks.BLOCKS.registerBlock("corrupted_leaves",
            p -> new UntintedParticleLeavesBlock(0.01F, net.minecraft.core.particles.ParticleTypes.PORTAL, p),
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion()
                    .isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false)
                    .ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((s, l, pos) -> false));
    public static final DeferredBlock<SaplingBlock> CORRUPTED_SAPLING = ModBlocks.BLOCKS.registerBlock("corrupted_sapling",
            p -> new SaplingBlock(CORRUPTED_GROWER, p),
            p -> p.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
    /** A flower whose petals jump between three colours. */
    public static final DeferredBlock<FlickerBloomBlock> FLICKER_BLOOM = ModBlocks.BLOCKS.registerBlock("flicker_bloom", FlickerBloomBlock::new,
            p -> plant(p).randomTicks().lightLevel(s -> 4));
    /** A tuft of grass broken into static. */
    public static final DeferredBlock<net.minecraft.world.level.block.BushBlock> STATIC_GRASS = ModBlocks.BLOCKS.registerBlock("static_grass", net.minecraft.world.level.block.BushBlock::new,
            p -> plant(p).replaceable().ignitedByLava());

    // --- systems -----------------------------------------------------------------------
    public static final DeferredBlock<FaultPlatformBlock> FAULT_PLATFORM = ModBlocks.BLOCKS.registerBlock("fault_platform", FaultPlatformBlock::new,
            p -> p.mapColor(MapColor.COLOR_MAGENTA).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.GLASS).noOcclusion()
                    .lightLevel(FaultPlatformBlock::light).isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false)
                    .isViewBlocking((s, l, pos) -> false).pushReaction(PushReaction.BLOCK).dynamicShape());
    public static final DeferredBlock<FaultStabilizerBlock> FAULT_STABILIZER = ModBlocks.BLOCKS.registerBlock("fault_stabilizer", FaultStabilizerBlock::new,
            p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).lightLevel(s -> s.getValue(FaultStabilizerBlock.ACTIVE) ? 11 : 4));
    /** A quarantine barrier: like the Aero Gardens' Light Barrier, in red and amber. Opened only by its system. */
    public static final DeferredBlock<AeroBarrierBlock> QUARANTINE_BARRIER = ModBlocks.BLOCKS.registerBlock("quarantine_barrier", AeroBarrierBlock::new,
            p -> p.mapColor(MapColor.COLOR_RED).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.GLASS).noOcclusion()
                    .lightLevel(AeroBarrierBlock::light).isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false)
                    .isViewBlocking((s, l, pos) -> false).pushReaction(PushReaction.BLOCK));
    /** The Quarantine Sentinel's short-lived barrier. Disappears by itself. */
    public static final DeferredBlock<QuarantineFieldBlock> QUARANTINE_FIELD = ModBlocks.BLOCKS.registerBlock("quarantine_field", QuarantineFieldBlock::new,
            p -> p.mapColor(MapColor.COLOR_ORANGE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.GLASS).noOcclusion()
                    .lightLevel(s -> 9).isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false)
                    .isViewBlocking((s, l, pos) -> false).pushReaction(PushReaction.DESTROY).randomTicks());
    public static final DeferredBlock<RestorationStationBlock> RESTORATION_STATION = ModBlocks.BLOCKS.registerBlock("restoration_station", RestorationStationBlock::new,
            p -> machine(p).randomTicks().lightLevel(s -> s.getValue(RestorationStationBlock.RESTORED) ? 12 : 5));
    public static final DeferredBlock<QuarantineGateBlock> QUARANTINE_GATE = ModBlocks.BLOCKS.registerBlock("quarantine_gate", QuarantineGateBlock::new,
            p -> machine(p).lightLevel(s -> 6 + s.getValue(QuarantineGateBlock.RESTORED) * 2));
    public static final DeferredBlock<ArchivePanelBlock> ARCHIVE_PANEL = ModBlocks.BLOCKS.registerBlock("archive_panel", ArchivePanelBlock::new,
            p -> machine(p).lightLevel(s -> 5 + s.getValue(ArchivePanelBlock.FRAGMENTS) * 3));
    public static final DeferredBlock<SpireRelayBlock> SPIRE_RELAY = ModBlocks.BLOCKS.registerBlock("spire_relay", SpireRelayBlock::new,
            p -> machine(p).lightLevel(s -> s.getValue(SpireRelayBlock.USED) ? 12 : 6));
    public static final DeferredBlock<AdminConsoleBlock> ADMIN_CONSOLE = ModBlocks.BLOCKS.registerBlock("admin_console", AdminConsoleBlock::new,
            p -> machine(p).lightLevel(s -> 10));
}
