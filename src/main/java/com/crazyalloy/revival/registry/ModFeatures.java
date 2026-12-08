package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.worldgen.IceCreamNestStructure;
import com.crazyalloy.revival.worldgen.IceCreamPinnacleFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, CrazyAlloyRevival.MOD_ID);

    /** Tall three-flavour ice cream pinnacles of the Ice Cream Plains (stage 6). */
    public static final DeferredHolder<Feature<?>, IceCreamPinnacleFeature> ICE_CREAM_PINNACLE = FEATURES.register("ice_cream_pinnacle",
            () -> new IceCreamPinnacleFeature(NoneFeatureConfiguration.CODEC));

    /** Giant red mushrooms with stepped caps of the Mystic Grove (stage 8). */
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.GiantMushroomFeature> GIANT_MUSHROOM = FEATURES.register("giant_mushroom",
            () -> new com.crazyalloy.revival.worldgen.GiantMushroomFeature(NoneFeatureConfiguration.CODEC));

    /** Stepped red mushroom shelves on the cave walls of the Mushroom Depths (0.8.0). */
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.WallMushroomFeature> WALL_MUSHROOM = FEATURES.register("wall_mushroom",
            () -> new com.crazyalloy.revival.worldgen.WallMushroomFeature(NoneFeatureConfiguration.CODEC));

    /** Updraft vents with a landing ring of cloud in the Cloud Dimension (0.9.0). */
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.UpdraftFeature> UPDRAFT = FEATURES.register("updraft",
            () -> new com.crazyalloy.revival.worldgen.UpdraftFeature(NoneFeatureConfiguration.CODEC));

    /** Small Charged Cloud regions with Storm Nodes in the Cloud Dimension (0.9.0). */
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.ChargedCloudFeature> CHARGED_CLOUD = FEATURES.register("charged_cloud",
            () -> new com.crazyalloy.revival.worldgen.ChargedCloudFeature(NoneFeatureConfiguration.CODEC));

    /** Stretches of old road in Techville (1.0.0). */
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.TechvilleRoadFeature> TECHVILLE_ROAD = FEATURES.register("techville_road",
            () -> new com.crazyalloy.revival.worldgen.TechvilleRoadFeature(NoneFeatureConfiguration.CODEC));

    /** Lamps, control boxes, scrap heaps and robot gardens scattered over Techville (1.0.0). */
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.TechDebrisFeature> TECH_DEBRIS = FEATURES.register("tech_debris",
            () -> new com.crazyalloy.revival.worldgen.TechDebrisFeature(NoneFeatureConfiguration.CODEC));

    /** Suspended currents with their basin, shaft, channel, terrace and waterfall (1.0.0 Aero Gardens). */
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.aero.SuspendedWaterwayFeature> SUSPENDED_WATERWAY = FEATURES.register("suspended_waterway",
            () -> new com.crazyalloy.revival.aero.SuspendedWaterwayFeature(NoneFeatureConfiguration.CODEC));

    // Scrap Caverns dressing (1.0.0 part 2).
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.ScrapCavernFeature> SCRAP_MOUND = FEATURES.register("scrap_mound",
            () -> new com.crazyalloy.revival.worldgen.ScrapCavernFeature(NoneFeatureConfiguration.CODEC, com.crazyalloy.revival.worldgen.ScrapCavernFeature.Kind.MOUND));
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.ScrapCavernFeature> CABLE_RUNS = FEATURES.register("cable_runs",
            () -> new com.crazyalloy.revival.worldgen.ScrapCavernFeature(NoneFeatureConfiguration.CODEC, com.crazyalloy.revival.worldgen.ScrapCavernFeature.Kind.CABLES));
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.ScrapCavernFeature> BATTERY_BANK = FEATURES.register("battery_bank",
            () -> new com.crazyalloy.revival.worldgen.ScrapCavernFeature(NoneFeatureConfiguration.CODEC, com.crazyalloy.revival.worldgen.ScrapCavernFeature.Kind.BATTERIES));
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.ScrapCavernFeature> COOLANT_POOL = FEATURES.register("coolant_pool",
            () -> new com.crazyalloy.revival.worldgen.ScrapCavernFeature(NoneFeatureConfiguration.CODEC, com.crazyalloy.revival.worldgen.ScrapCavernFeature.Kind.COOLANT));
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.ScrapCavernFeature> CONVEYOR_RUIN = FEATURES.register("conveyor_ruin",
            () -> new com.crazyalloy.revival.worldgen.ScrapCavernFeature(NoneFeatureConfiguration.CODEC, com.crazyalloy.revival.worldgen.ScrapCavernFeature.Kind.CONVEYOR));
    public static final DeferredHolder<Feature<?>, com.crazyalloy.revival.worldgen.ScrapCavernFeature> PROSPECT_TUNNEL = FEATURES.register("prospect_tunnel",
            () -> new com.crazyalloy.revival.worldgen.ScrapCavernFeature(NoneFeatureConfiguration.CODEC, com.crazyalloy.revival.worldgen.ScrapCavernFeature.Kind.PROSPECT));

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, CrazyAlloyRevival.MOD_ID);

    /** The Ice Cream Nest: placed on the lowest point of a not-too-steep footprint (stage 6). */
    public static final DeferredHolder<StructureType<?>, StructureType<IceCreamNestStructure>> ICE_CREAM_NEST = STRUCTURE_TYPES.register("ice_cream_nest",
            () -> () -> IceCreamNestStructure.CODEC);

    /** Mushroom Outpost and Mushroom Base: a template standing on a cave floor in the Mushroom Depths (0.8.0). */
    public static final DeferredHolder<StructureType<?>, StructureType<com.crazyalloy.revival.worldgen.MushroomCaveStructure>> MUSHROOM_CAVE_STRUCTURE =
            STRUCTURE_TYPES.register("mushroom_cave_structure", () -> () -> com.crazyalloy.revival.worldgen.MushroomCaveStructure.CODEC);

    /** Cloud Arena and Champion's Arena: a template with its own platform, on cloud terrain or floating (0.9.0). */
    public static final DeferredHolder<StructureType<?>, StructureType<com.crazyalloy.revival.worldgen.CloudArenaStructure>> CLOUD_ARENA =
            STRUCTURE_TYPES.register("cloud_arena", () -> () -> com.crazyalloy.revival.worldgen.CloudArenaStructure.CODEC);

    private ModFeatures() {}
}
