package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModPoiTypes;
import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Blocks of the Aero Gardens (1.0.0 part 2), registered on the mod's block register. */
public final class AeroBlocks {
    private AeroBlocks() {}

    public static void init() {
    }

    private static BlockBehaviour.Properties tile(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.SNOW).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.CALCITE);
    }

    private static BlockBehaviour.Properties glassy(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.6F).sound(SoundType.GLASS).noOcclusion()
                .isValidSpawn((s, l, pos, t) -> false).isRedstoneConductor((s, l, pos) -> false)
                .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false);
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> AERO_TREE = ResourceKey.create(Registries.CONFIGURED_FEATURE, CrazyAlloyRevival.id("aero_tree"));
    public static final TreeGrower AERO_GROWER = new TreeGrower(CrazyAlloyRevival.MOD_ID + ":aero", Optional.empty(), Optional.of(AERO_TREE), Optional.empty());

    // --- building ------------------------------------------------------------------------
    /** Smooth white tile, the main surface of the gardens' buildings and paths. */
    public static final DeferredBlock<Block> AERO_TILE = ModBlocks.BLOCKS.registerSimpleBlock("aero_tile", AeroBlocks::tile);
    /** White tile with a cyan inlay round the edge: paths, plaza rings, terrace borders. */
    public static final DeferredBlock<Block> AERO_TILE_INLAY = ModBlocks.BLOCKS.registerSimpleBlock("aero_tile_inlay", p -> tile(p).mapColor(MapColor.COLOR_CYAN));
    /** Light brushed metal for frames, rails and details. */
    public static final DeferredBlock<Block> AERO_METAL = ModBlocks.BLOCKS.registerSimpleBlock("aero_metal",
            p -> p.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.METAL));
    /** Bluish glass with a thin white frame (facades, domes, aquariums). */
    public static final DeferredBlock<TransparentBlock> AERO_GLASS = ModBlocks.BLOCKS.registerBlock("aero_glass", TransparentBlock::new, AeroBlocks::glassy);
    /** A round ceiling and wall light. */
    public static final DeferredBlock<Block> AERO_LAMP = ModBlocks.BLOCKS.registerSimpleBlock("aero_lamp",
            p -> p.mapColor(MapColor.SNOW).strength(0.8F).sound(SoundType.GLASS).lightLevel(s -> 15));
    /** A lamp of Bubble Gel in a glass shell: a soft blue light. */
    public static final DeferredBlock<TransparentBlock> BUBBLE_LAMP = ModBlocks.BLOCKS.registerBlock("bubble_lamp", TransparentBlock::new,
            p -> glassy(p).lightLevel(s -> 13));

    // --- nature --------------------------------------------------------------------------
    public static final DeferredBlock<RotatedPillarBlock> AERO_LOG = ModBlocks.BLOCKS.registerBlock("aero_log", RotatedPillarBlock::new,
            p -> p.mapColor(MapColor.QUARTZ).strength(2.0F).sound(SoundType.WOOD).ignitedByLava());
    public static final DeferredBlock<UntintedParticleLeavesBlock> AERO_LEAVES = ModBlocks.BLOCKS.registerBlock("aero_leaves",
            p -> new UntintedParticleLeavesBlock(0.01F, net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES, p),
            p -> p.mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion()
                    .isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false)
                    .ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((s, l, pos) -> false));
    public static final DeferredBlock<SaplingBlock> AERO_SAPLING = ModBlocks.BLOCKS.registerBlock("aero_sapling",
            p -> new SaplingBlock(AERO_GROWER, p),
            p -> p.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
    /** Pale bloom: a white flower with a cyan heart, in the fields and by the water. */
    public static final DeferredBlock<FlowerBlock> PALE_BLOOM = ModBlocks.BLOCKS.registerBlock("pale_bloom",
            p -> new FlowerBlock(MobEffects.WATER_BREATHING, 5.0F, p),
            p -> p.mapColor(MapColor.SNOW).noCollision().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    /** Broadleaf: a tuft of large, glossy leaves that grows near water. */
    public static final DeferredBlock<BushBlock> BROADLEAF = ModBlocks.BLOCKS.registerBlock("broadleaf", BushBlock::new,
            p -> p.mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<BubbleBloomCropBlock> BUBBLE_BLOOM_CROP = ModBlocks.BLOCKS.registerBlock("bubble_bloom_crop", BubbleBloomCropBlock::new,
            p -> p.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY));

    // --- systems -------------------------------------------------------------------------
    public static final DeferredBlock<AeroCurrentBlock> SUSPENDED_CURRENT = ModBlocks.BLOCKS.registerBlock("suspended_current", AeroCurrentBlock::new,
            p -> p.mapColor(MapColor.WATER).noCollision().strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.EMPTY).noOcclusion()
                    .lightLevel(s -> 4).isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false)
                    .pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<TransitPadBlock> TRANSIT_PAD = ModBlocks.BLOCKS.registerBlock("transit_pad", TransitPadBlock::new,
            p -> tile(p).noOcclusion().lightLevel(s -> 9));
    public static final DeferredBlock<IrrigationUnitBlock> IRRIGATION_UNIT = ModBlocks.BLOCKS.registerBlock("irrigation_unit", IrrigationUnitBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(1.5F, 3.0F).sound(SoundType.METAL).noOcclusion().lightLevel(IrrigationUnitBlock::light));
    public static final DeferredBlock<TowerControlPanelBlock> TOWER_CONTROL_PANEL = ModBlocks.BLOCKS.registerBlock("tower_control_panel", TowerControlPanelBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(25.0F, 1200.0F).sound(SoundType.METAL).lightLevel(s -> s.getValue(TowerControlPanelBlock.ONLINE) ? 10 : 3));
    public static final DeferredBlock<AeroBarrierBlock> AERO_BARRIER = ModBlocks.BLOCKS.registerBlock("aero_barrier", AeroBarrierBlock::new,
            p -> p.mapColor(MapColor.COLOR_CYAN).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.GLASS).noOcclusion()
                    .lightLevel(AeroBarrierBlock::light).isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false)
                    .isViewBlocking((s, l, pos) -> false).pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<ReturnTerminalBlock> RETURN_TERMINAL = ModBlocks.BLOCKS.registerBlock("return_terminal", ReturnTerminalBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(-1.0F, 3600000.0F).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 12).pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<DataGatewayBlock> DATA_GATEWAY = ModBlocks.BLOCKS.registerBlock("data_gateway", DataGatewayBlock::new,
            p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.GLASS)
                    .lightLevel(s -> 13).pushReaction(PushReaction.BLOCK).noOcclusion());

    /** Lets travellers find the Data Gateway fields (in Techville and at the Arrival Plazas). */
    public static final DeferredHolder<PoiType, PoiType> DATA_GATEWAY_POI = ModPoiTypes.POI_TYPES.register("data_gateway",
            () -> new PoiType(ImmutableSet.copyOf(DATA_GATEWAY.get().getStateDefinition().getPossibleStates()), 0, 1));
}
