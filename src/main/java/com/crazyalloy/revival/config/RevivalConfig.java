package com.crazyalloy.revival.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config (shared by client and dedicated server, loaded before world data packs so that
 * world generation conditions can read it).
 */
public final class RevivalConfig {
    public static final ModConfigSpec SPEC;

    // World generation
    public static final ModConfigSpec.IntValue CANDY_REGION_WEIGHT;
    public static final ModConfigSpec.BooleanValue SWEET_FOREST_ENABLED;
    public static final ModConfigSpec.BooleanValue JELLY_BEAN_FIELDS_ENABLED;
    public static final ModConfigSpec.BooleanValue CANDY_CAVE_ENABLED;
    public static final ModConfigSpec.EnumValue<StructureFrequency> GINGERBREAD_TOWER_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> COOKIE_HUT_FREQUENCY;
    public static final ModConfigSpec.BooleanValue GINGERBREAD_KING_IN_TOWERS;
    public static final ModConfigSpec.EnumValue<StructureFrequency> GINGERBREAD_FORTRESS_FREQUENCY;
    public static final ModConfigSpec.BooleanValue GINGERBREAD_KING_IN_FORTRESSES;
    public static final ModConfigSpec.EnumValue<StructureFrequency> ICE_CREAM_TRUCK_FREQUENCY;
    public static final ModConfigSpec.BooleanValue ICE_CREAM_PORTAL_ENABLED;
    public static final ModConfigSpec.EnumValue<StructureFrequency> ICE_CREAM_NEST_FREQUENCY;
    public static final ModConfigSpec.IntValue ICE_CREAM_PINNACLES;
    public static final ModConfigSpec.EnumValue<StructureFrequency> BANK_FREQUENCY;
    public static final ModConfigSpec.BooleanValue BANK_GUARDS;
    public static final ModConfigSpec.EnumValue<StructureFrequency> WIZARD_TOWER_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> DWARF_HUT_FREQUENCY;
    public static final ModConfigSpec.IntValue MYSTIC_REGION_WEIGHT;
    public static final ModConfigSpec.BooleanValue MYSTIC_GROVE_ENABLED;
    public static final ModConfigSpec.IntValue GIANT_MUSHROOMS;
    public static final ModConfigSpec.BooleanValue MUSHROOM_DEPTHS_ENABLED;
    public static final ModConfigSpec.EnumValue<StructureFrequency> MUSHROOM_OUTPOST_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> MUSHROOM_BASE_FREQUENCY;

    // Ores of the Alloy System (0.8.0): biomes, veins per chunk and height ranges, one section per ore
    public static final OreSettings COBALT_ORE;
    public static final OreSettings CHROMITE_ORE;
    public static final OreSettings LEAD_ORE;
    public static final OreSettings TOURMALINE_ORE;
    public static final OreSettings JADE_ORE;

    // Creature spawning
    public static final ModConfigSpec.DoubleValue CANDY_TUBE_DOG_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue LOLLIPOP_GUY_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue BROWN_SUGAR_RHINO_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue COTTON_CANDY_TORNADO_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue BUBBLEGUM_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue JELLY_BUNNY_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue JELLY_SNAKE_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue JELLY_SHARK_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue ROLL_CAKE_MONSTER_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue BUBBALOO_CREEPER_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue IMPOSTOR_CAKE_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue ICE_CREAM_ZOMBIE_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue ICE_CREAM_BEAST_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue ICE_CREAM_GARGOYLE_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue LIVING_ICE_CREAM_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue ANGRY_ICE_CREAM_CONE_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue TROLL_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue FAIRY_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue EVIL_FAIRY_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue SHADOW_EYE_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue SHADOW_WANDERER_SPAWN_CHANCE;
    public static final ModConfigSpec.BooleanValue SHADOW_EYE_GAZE;
    public static final ModConfigSpec.DoubleValue ENT_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue MUSHROOM_MAN_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue MUSHROOM_CYCLOPS_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue MUSHROOMCOPTER_SPAWN_CHANCE;
    public static final ModConfigSpec.BooleanValue MUSHROOM_CYCLOPS_SLAM;

    // Difficulty
    // Cloud Dimension (0.9.0)
    public static final ModConfigSpec.BooleanValue BEANSTALK_ENABLED;
    public static final ModConfigSpec.IntValue BEANSTALK_HEIGHT;
    public static final ModConfigSpec.IntValue BEANSTALK_GROWTH_TICKS;
    public static final ModConfigSpec.BooleanValue CLOUD_TELEPORT_ENABLED;
    public static final ModConfigSpec.IntValue CLOUD_TELEPORT_DELAY;
    public static final ModConfigSpec.BooleanValue CLOUD_FALL_RETURN;
    public static final ModConfigSpec.BooleanValue UPDRAFTS_ENABLED;
    public static final ModConfigSpec.IntValue UPDRAFTS;
    public static final ModConfigSpec.IntValue UPDRAFT_CRAFTED_HEIGHT;
    public static final ModConfigSpec.IntValue CHARGED_CLOUDS;
    public static final ModConfigSpec.BooleanValue STORM_NODES_ACTIVE;
    public static final ModConfigSpec.DoubleValue STORM_NODE_DAMAGE;
    public static final ModConfigSpec.IntValue CONDENSER_TICKS_PER_BUCKET;
    public static final ModConfigSpec.IntValue CLOUD_DOG_BRUSH_COOLDOWN;
    public static final ModConfigSpec.BooleanValue CLOUD_FIGHTER_GALE_PUNCH;
    public static final ModConfigSpec.EnumValue<StructureFrequency> CLOUD_ARENA_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> CHAMPION_ARENA_FREQUENCY;
    // 1.0.0 part 7: the Cloud King, his castle, the Royal Giants and the Royal Cloud Scepter.
    public static final ModConfigSpec.EnumValue<StructureFrequency> CLOUD_KING_CASTLE_FREQUENCY;
    public static final ModConfigSpec.DoubleValue CLOUD_KING_HEALTH;
    public static final ModConfigSpec.DoubleValue CLOUD_KING_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.IntValue CLOUD_KING_WAKE_RADIUS;
    public static final ModConfigSpec.IntValue CLOUD_KING_MAX_GUARDS;
    public static final ModConfigSpec.BooleanValue CLOUD_KING_SUMMONS;
    public static final ModConfigSpec.DoubleValue ROYAL_GIANT_HEALTH;
    public static final ModConfigSpec.DoubleValue ROYAL_GIANT_DAMAGE;
    public static final ModConfigSpec.DoubleValue SCEPTER_WAVE_DAMAGE;
    public static final ModConfigSpec.IntValue SCEPTER_WAVE_COOLDOWN;
    // 0.9.0: the Casino (Overworld tab)
    public static final ModConfigSpec.EnumValue<StructureFrequency> CASINO_FREQUENCY;
    public static final ModConfigSpec.BooleanValue CASINO_MOBS;
    public static final ModConfigSpec.BooleanValue SLOT_MACHINE_DRAW;
    public static final ModConfigSpec.BooleanValue SLOT_MACHINE_THREATS;
    public static final ModConfigSpec.BooleanValue RANDOM_DICE_SUMMONS;
    // 1.0.0: Techville (Tech tab)
    public static final ModConfigSpec.BooleanValue TECHVILLE_ENABLED;
    public static final ModConfigSpec.IntValue TECH_REGION_WEIGHT;
    public static final ModConfigSpec.EnumValue<StructureFrequency> SERVICE_OUTPOST_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> SIGNAL_TOWER_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> UTILITY_ACCESS_FREQUENCY;
    public static final ModConfigSpec.BooleanValue SECURITY_DRONES;
    public static final ModConfigSpec.BooleanValue ROBOT_REPAIRS;
    public static final ModConfigSpec.BooleanValue MAINTENANCE_BREAKDOWNS;
    public static final ModConfigSpec.DoubleValue MAINTENANCE_BREAKDOWN_CHANCE;
    public static final ModConfigSpec.IntValue SECURITY_DRONE_ZONE_RADIUS;
    public static final ModConfigSpec.IntValue SECURITY_DRONE_WARN_TICKS;
    public static final ModConfigSpec.IntValue SECURITY_DRONE_CHASE_RANGE;
    public static final ModConfigSpec.DoubleValue SECURITY_DRONE_DAMAGE;
    public static final ModConfigSpec.IntValue CHARGING_STATION_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGING_STATION_REGEN_TICKS;
    public static final ModConfigSpec.IntValue SIGNAL_TOWER_MAP_ENTRIES;
    public static final ModConfigSpec.IntValue SIGNAL_TOWER_MAP_RADIUS;
    public static final ModConfigSpec.BooleanValue SCRAP_CAVERNS_ENABLED;
    public static final ModConfigSpec.EnumValue<StructureFrequency> SCRAP_DEPOT_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> COOLANT_RESERVOIR_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> BURIED_SECTION_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> ABANDONED_COMPANY_FREQUENCY;
    public static final ModConfigSpec.BooleanValue CABLE_WORM_DISCHARGE;
    public static final ModConfigSpec.BooleanValue SCRAP_COMPACTOR_COLLECTS;
    public static final ModConfigSpec.DoubleValue BATTERY_DISCHARGE_DAMAGE;
    public static final ModConfigSpec.BooleanValue COOLANT_CHILL;
    // 1.0.0 part 6: the Corrupted Sector.
    public static final ModConfigSpec.BooleanValue CORRUPTED_DISTANT_FLASHES;
    public static final ModConfigSpec.BooleanValue CORRUPTED_FEATURES;
    public static final ModConfigSpec.EnumValue<StructureFrequency> FRAGMENTED_ARCHIVE_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> QUARANTINE_SPIRE_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> CORRUPTED_RUIN_FREQUENCY;
    public static final ModConfigSpec.IntValue FAULT_CYCLE_TICKS;
    public static final ModConfigSpec.IntValue VIRUS_MAX_INFECTIONS;
    public static final ModConfigSpec.IntValue GLITCH_BLINK_COOLDOWN;
    public static final ModConfigSpec.IntValue GLITCH_BLINK_RANGE;
    public static final ModConfigSpec.IntValue DUPLICATOR_MAX_COPIES;
    public static final ModConfigSpec.DoubleValue HUNGRY_ARCHIVE_BOLT_DAMAGE;
    public static final ModConfigSpec.IntValue HUNGRY_ARCHIVE_MAX_BOLTS;
    public static final ModConfigSpec.BooleanValue QUARANTINE_SENTINELS;
    public static final ModConfigSpec.DoubleValue SENTINEL_BOLT_DAMAGE;
    public static final ModConfigSpec.IntValue SENTINEL_BARRIER_TICKS;
    public static final ModConfigSpec.DoubleValue ADMINISTRATOR_HEALTH;
    public static final ModConfigSpec.DoubleValue ADMINISTRATOR_SWEEP_DAMAGE;
    public static final ModConfigSpec.IntValue ADMINISTRATOR_MAX_SENTINELS;
    public static final ModConfigSpec.DoubleValue PARASITIC_VIRUS_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue GLITCH_SPAWN_CHANCE;
    // 1.0.0 part 2: the Aero Gardens.
    public static final ModConfigSpec.BooleanValue AERO_GARDENS_ENABLED;
    public static final ModConfigSpec.BooleanValue AERO_WATERWAYS;
    public static final ModConfigSpec.EnumValue<StructureFrequency> GLASS_GARDEN_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> AQUARIUM_TOWER_FREQUENCY;
    public static final ModConfigSpec.IntValue AERO_DOLPHIN_STAMINA;
    public static final ModConfigSpec.IntValue AERO_DOLPHIN_BOND_TREATS;
    public static final ModConfigSpec.IntValue AERO_SHOAL_CAP;
    public static final ModConfigSpec.IntValue BUBBLE_GEL_COOLDOWN;
    public static final ModConfigSpec.DoubleValue AERO_DOLPHIN_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue AERO_FISH_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue BUBBLE_GLIDER_SPAWN_CHANCE;
    public static final ModConfigSpec.IntValue COMPONENT_PROCESSOR_TICKS;
    public static final ModConfigSpec.DoubleValue CABLE_WORM_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue SCRAP_COMPACTOR_SPAWN_CHANCE;
    public static final OreSettings NEXITE_ORE;
    // 1.0.0 additions to the earlier sagas (Mystic and Candy tabs)
    public static final ModConfigSpec.EnumValue<StructureFrequency> OGRE_HOUSE_FREQUENCY;
    public static final ModConfigSpec.EnumValue<StructureFrequency> DWARVEN_BASE_FREQUENCY;
    public static final ModConfigSpec.BooleanValue MINER_HAT_LIGHT;
    public static final ModConfigSpec.IntValue MINER_HAT_LIGHT_LEVEL;
    public static final ModConfigSpec.IntValue GINGERBREAD_CANNON_MINIONS;
    public static final ModConfigSpec.IntValue GINGERBREAD_MINION_LIFETIME;
    public static final ModConfigSpec.IntValue GINGERBREAD_MINION_MAX;
    public static final ModConfigSpec.BooleanValue ALLOY_ARMOR_EFFECTS;
    /** Alloy Armor effect settings by material path (jade, tourmaline, nexite). */
    public static final java.util.Map<String, AlloyEffectConfig> ALLOY_EFFECTS = new java.util.LinkedHashMap<>();

    /** One material's point conversion: effect type, points needed, value per point and maximum. */
    public record AlloyEffectConfig(ModConfigSpec.EnumValue<com.crazyalloy.revival.alloy.AlloyEffectType> type, ModConfigSpec.IntValue minPoints,
                                    ModConfigSpec.DoubleValue perPoint, ModConfigSpec.DoubleValue max) {
        public com.crazyalloy.revival.alloy.AlloyEffectRule rule() {
            return new com.crazyalloy.revival.alloy.AlloyEffectRule(type.get(), minPoints.get(), perPoint.get(), max.get());
        }
    }

    /** The conversion rule for a material (NONE if effects are off or the material has no config). */
    public static com.crazyalloy.revival.alloy.AlloyEffectRule alloyRule(net.minecraft.resources.Identifier material) {
        AlloyEffectConfig c = ALLOY_EFFECTS.get(material.getPath());
        if (c == null || !SPEC.isLoaded() || !ALLOY_ARMOR_EFFECTS.get()) {
            return com.crazyalloy.revival.alloy.AlloyEffectRule.NONE;
        }
        return c.rule();
    }

    private static void alloyMaterial(ModConfigSpec.Builder b, String path, String name, com.crazyalloy.revival.alloy.AlloyEffectType type,
                                      int minPoints, double perPoint, double max, String note) {
        b.comment(name + " sections in worn Alloy Armor. " + note).translation("crazyalloy_revival.configuration.alloy_" + path).push(path);
        ALLOY_EFFECTS.put(path, new AlloyEffectConfig(
                b.comment("What " + name + " points give. NONE, MOVEMENT_SPEED (fraction of base speed), REGENERATION (health per minute), "
                                + "MAX_HEALTH, ARMOR, ARMOR_TOUGHNESS, ATTACK_DAMAGE, KNOCKBACK_RESISTANCE, MINING_SPEED (fraction), LUCK.")
                        .translation("crazyalloy_revival.configuration.alloyEffect")
                        .defineEnum("effect", type),
                b.comment("Points needed before the effect starts (one point per complete section; a full set has 19 sections).")
                        .translation("crazyalloy_revival.configuration.alloyMinPoints")
                        .defineInRange("minPoints", minPoints, 1, 19),
                b.comment("Effect value for each point (unit depends on the effect).")
                        .translation("crazyalloy_revival.configuration.alloyPerPoint")
                        .defineInRange("perPoint", perPoint, 0.0, 100.0),
                b.comment("Highest effect value, however many points.")
                        .translation("crazyalloy_revival.configuration.alloyMax")
                        .defineInRange("max", max, 0.0, 1000.0)));
        b.pop();
    }
    public static final ModConfigSpec.IntValue GINGERBREAD_CANNON_COOLDOWN;
    public static final ModConfigSpec.IntValue COTTON_CANDY_HOOK_RANGE;
    public static final ModConfigSpec.DoubleValue MAINTENANCE_ROBOT_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue GARDENER_ROBOT_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue SCRAP_CRAB_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue CLOUD_FIGHTER_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue CLOUD_DOG_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue GIANT_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue MOB_HEALTH_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue MOB_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.IntValue GRAPE_SPIDER_POISON_SECONDS;
    public static final ModConfigSpec.IntValue JELLY_SNAKE_POISON_SECONDS;
    public static final ModConfigSpec.DoubleValue BUBBLEGUM_EXPLOSION_POWER;
    public static final ModConfigSpec.DoubleValue ORANGE_JELLY_EXPLOSION_POWER;
    public static final ModConfigSpec.IntValue GINGERBREAD_KING_HEALTH;
    public static final ModConfigSpec.IntValue GINGERBREAD_KING_MAX_GUARDS;
    public static final ModConfigSpec.BooleanValue GRAPE_SPIDER_POUNCE;
    public static final ModConfigSpec.BooleanValue BROWN_SUGAR_RHINO_CHARGE;
    public static final ModConfigSpec.DoubleValue BROWN_SUGAR_RHINO_CHARGE_DAMAGE;
    public static final ModConfigSpec.BooleanValue IMPOSTOR_CAKE_DISGUISE;
    public static final ModConfigSpec.DoubleValue IMPOSTOR_CAKE_REVEAL_DISTANCE;
    public static final ModConfigSpec.BooleanValue ICE_CREAM_BEAST_BUFFS;
    public static final ModConfigSpec.IntValue ICE_CREAM_DRAGON_HEALTH;
    public static final ModConfigSpec.IntValue ICE_CREAM_DRAGON_FIREBALL_POWER;
    public static final ModConfigSpec.IntValue ICE_CREAM_DRAGON_MAX_CONES;
    public static final ModConfigSpec.BooleanValue GUARD_DINOSAUR_ALERT;
    public static final ModConfigSpec.IntValue GUARD_DINOSAUR_ALERT_RADIUS;
    public static final ModConfigSpec.DoubleValue AK47_BULLET_DAMAGE;
    public static final ModConfigSpec.BooleanValue ENT_ROOTING;

    // Machines
    public static final ModConfigSpec.DoubleValue CHOCOLATE_FACTORY_SPEED;
    public static final ModConfigSpec.DoubleValue ICE_CREAM_MACHINE_SPEED;
    public static final ModConfigSpec.IntValue ICE_CREAM_MACHINE_SERVINGS_PER_BUCKET;
    public static final ModConfigSpec.BooleanValue MINERAL_CONVERTER_ENABLED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("World generation. Changes only affect chunks generated after the change.").translation("crazyalloy_revival.configuration.worldgen").push("worldgen");
        CANDY_REGION_WEIGHT = b
                .comment("Weight of the Crazy Alloy TerraBlender region. Inside it, forests become Sweet Forests and plains become Jelly Bean Fields. 0 disables both biomes in new worlds. Vanilla regions use 10.")
                .translation("crazyalloy_revival.configuration.candyRegionWeight")
                .worldRestart()
                .defineInRange("candyRegionWeight", 3, 0, 20);
        SWEET_FOREST_ENABLED = b
                .comment("Generate Sweet Forests in the candy region.")
                .translation("crazyalloy_revival.configuration.sweetForestEnabled")
                .worldRestart()
                .define("sweetForestEnabled", true);
        JELLY_BEAN_FIELDS_ENABLED = b
                .comment("Generate Jelly Bean Fields in the candy region.")
                .translation("crazyalloy_revival.configuration.jellyBeanFieldsEnabled")
                .worldRestart()
                .define("jellyBeanFieldsEnabled", true);
        CANDY_CAVE_ENABLED = b
                .comment("Generate Candy Caves underground, below Sweet Forests and Jelly Bean Fields.")
                .translation("crazyalloy_revival.configuration.candyCaveEnabled")
                .worldRestart()
                .define("candyCaveEnabled", true);
        COOKIE_HUT_FREQUENCY = b
                .comment("How often Cookie Huts appear in Sweet Forests. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.cookieHutFrequency")
                .worldRestart()
                .defineEnum("cookieHutFrequency", StructureFrequency.NORMAL);
        GINGERBREAD_TOWER_FREQUENCY = b
                .comment("How often Gingerbread Towers appear in Sweet Forests. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.gingerbreadTowerFrequency")
                .worldRestart()
                .defineEnum("gingerbreadTowerFrequency", StructureFrequency.NORMAL);
        GINGERBREAD_KING_IN_TOWERS = b
                .comment("Each newly generated Gingerbread Tower also has a Gingerbread King on its roof. Off by default since 0.4.0, when the King moved to his throne in the Gingerbread Fortress. If false, kings placed by towers vanish when first loaded; the spawn egg and /summon still work.")
                .translation("crazyalloy_revival.configuration.gingerbreadKingInTowers")
                .define("gingerbreadKingInTowers", false);
        GINGERBREAD_FORTRESS_FREQUENCY = b
                .comment("How often Gingerbread Fortresses appear in Sweet Forests. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.gingerbreadFortressFrequency")
                .worldRestart()
                .defineEnum("gingerbreadFortressFrequency", StructureFrequency.NORMAL);
        GINGERBREAD_KING_IN_FORTRESSES = b
                .comment("Each newly generated Gingerbread Fortress has the Gingerbread King on his throne. If false, kings placed by fortresses vanish when first loaded.")
                .translation("crazyalloy_revival.configuration.gingerbreadKingInFortresses")
                .define("gingerbreadKingInFortresses", true);
        ICE_CREAM_TRUCK_FREQUENCY = b
                .comment("How often Ice Cream Trucks (with an Ice Cream Vendor inside) appear in Sweet Forests (only there since 0.5.0). DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.iceCreamTruckFrequency")
                .worldRestart()
                .defineEnum("iceCreamTruckFrequency", StructureFrequency.NORMAL);
        ICE_CREAM_PORTAL_ENABLED = b
                .comment("The Ice Cream Amulet can light Ice Cream Dimension portals (frames of Chocolate Ice Cream Blocks). If false the amulet does nothing and existing portals stop teleporting.")
                .translation("crazyalloy_revival.configuration.iceCreamPortalEnabled")
                .define("iceCreamPortalEnabled", true);
        ICE_CREAM_NEST_FREQUENCY = b
                .comment("How often Ice Cream Nests (the Ice Cream Dragon's arena, with its egg) appear in the Ice Cream Plains. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.iceCreamNestFrequency")
                .worldRestart()
                .defineEnum("iceCreamNestFrequency", StructureFrequency.NORMAL);
        ICE_CREAM_PINNACLES = b
                .comment("Attempts per chunk to grow a three-flavour ice cream pinnacle in the Ice Cream Plains (each attempt succeeds about one time in three). 0 disables them.")
                .translation("crazyalloy_revival.configuration.iceCreamPinnacles")
                .defineInRange("iceCreamPinnacles", 1, 0, 8);
        BANK_FREQUENCY = b
                .comment("How often Banks appear in Plains. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.bankFrequency")
                .worldRestart()
                .defineEnum("bankFrequency", StructureFrequency.NORMAL);
        BANK_GUARDS = b
                .comment("Each newly generated Bank has Guard Dinosaurs and a Segway placed in its security rooms (the spawners are separate and always generate). If false, guards placed by banks vanish when first loaded.")
                .translation("crazyalloy_revival.configuration.bankGuards")
                .define("bankGuards", true);
        WIZARD_TOWER_FREQUENCY = b
                .comment("How often Wizard Towers appear in the Mystic Grove. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.wizardTowerFrequency")
                .worldRestart()
                .defineEnum("wizardTowerFrequency", StructureFrequency.NORMAL);
        DWARF_HUT_FREQUENCY = b
                .comment("How often Dwarf Huts appear in the Mystic Grove. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.dwarfHutFrequency")
                .worldRestart()
                .defineEnum("dwarfHutFrequency", StructureFrequency.NORMAL);
        MYSTIC_REGION_WEIGHT = b
                .comment("Weight of the Crazy Alloy mystic TerraBlender region. Inside it, dark forests and windswept forests become Mystic Groves. 0 disables the Mystic Grove in new worlds. Vanilla regions use 10.")
                .translation("crazyalloy_revival.configuration.mysticRegionWeight")
                .worldRestart()
                .defineInRange("mysticRegionWeight", 3, 0, 20);
        MYSTIC_GROVE_ENABLED = b
                .comment("Generate Mystic Groves in the mystic region.")
                .translation("crazyalloy_revival.configuration.mysticGroveEnabled")
                .worldRestart()
                .define("mysticGroveEnabled", true);
        GIANT_MUSHROOMS = b
                .comment("Attempts per chunk to grow a giant red mushroom in the Mystic Grove (about one in two chunks is tried; each try needs dirt or grass and open space). 0 disables them.")
                .translation("crazyalloy_revival.configuration.giantMushrooms")
                .defineInRange("giantMushrooms", 1, 0, 8);
        MUSHROOM_DEPTHS_ENABLED = b
                .comment("Generate the Mushroom Depths: mushroom caves underground, below the Mystic Groves (needs the mystic region).")
                .translation("crazyalloy_revival.configuration.mushroomDepthsEnabled")
                .worldRestart()
                .define("mushroomDepthsEnabled", true);
        MUSHROOM_OUTPOST_FREQUENCY = b
                .comment("How often Mushroom Outposts appear in the Mushroom Depths. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.mushroomOutpostFrequency")
                .worldRestart()
                .defineEnum("mushroomOutpostFrequency", StructureFrequency.NORMAL);
        MUSHROOM_BASE_FREQUENCY = b
                .comment("How often Mushroom Bases appear in the Mushroom Depths. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.mushroomBaseFrequency")
                .worldRestart()
                .defineEnum("mushroomBaseFrequency", StructureFrequency.NORMAL);
        b.pop();

        b.comment("Ores of the Alloy System. Each ore has a stone and a deepslate variant, generated only in the listed biomes",
                        "(biome ids, or biome tags written as #namespace:path) between the given heights. Changes only affect chunks",
                        "generated after the change; the biome lists are read when the world starts.")
                .translation("crazyalloy_revival.configuration.ores").push("ores");
        // Biomes and heights of the original mod's ore configuration; vein counts and sizes are revival choices.
        COBALT_ORE = new OreSettings(b, "cobalt", "Cobalt", List.of("minecraft:forest", "minecraft:meadow", "minecraft:plains"), 8, 6, -20, 16, -50, 8);
        CHROMITE_ORE = new OreSettings(b, "chromite", "Chromite", List.of("minecraft:desert", "minecraft:badlands"), 8, 6, -20, 16, -50, 8);
        LEAD_ORE = new OreSettings(b, "lead", "Lead", List.of("minecraft:taiga", "minecraft:snowy_taiga", "minecraft:snowy_plains"), 8, 6, -20, 16, -50, 8);
        TOURMALINE_ORE = new OreSettings(b, "tourmaline", "Tourmaline", List.of("crazyalloy_revival:candy_cave"), 10, 8, -25, 15, -25, 15);
        JADE_ORE = new OreSettings(b, "jade", "Jade", List.of("crazyalloy_revival:mushroom_depths"), 8, 8, -45, 5, -45, 5);
        NEXITE_ORE = new OreSettings(b, "nexite", "Nexite", List.of("crazyalloy_revival:scrap_caverns"), 7, 6, -30, 30, -60, 0);
        b.pop();

        b.comment("The Cloud Dimension: the Giant Beanstalk grown from a Mysterious Bean with the Special Fertilizer, and the Cloud Teleport on top of it.")
                .translation("crazyalloy_revival.configuration.clouds").push("clouds");
        BEANSTALK_ENABLED = b
                .comment("The Special Fertilizer grows a Giant Beanstalk from a planted Mysterious Bean. If false it does nothing (and is not used up).")
                .translation("crazyalloy_revival.configuration.beanstalkEnabled")
                .define("beanstalkEnabled", true);
        BEANSTALK_HEIGHT = b
                .comment("Height in blocks of a newly grown Giant Beanstalk, from the bean to the top of its white platform.")
                .translation("crazyalloy_revival.configuration.beanstalkHeight")
                .defineInRange("beanstalkHeight", 64, 24, 160);
        BEANSTALK_GROWTH_TICKS = b
                .comment("Ticks between the growth of two segments (one layer of blocks) of a Giant Beanstalk (20 ticks = 1 second). 0 makes the whole beanstalk appear at once.")
                .translation("crazyalloy_revival.configuration.beanstalkGrowthTicks")
                .defineInRange("beanstalkGrowthTicks", 2, 0, 40);
        CLOUD_TELEPORT_ENABLED = b
                .comment("Cloud Teleports carry players and creatures between the Overworld and the Cloud Dimension. If false they only glow.")
                .translation("crazyalloy_revival.configuration.cloudTeleportEnabled")
                .define("cloudTeleportEnabled", true);
        CLOUD_TELEPORT_DELAY = b
                .comment("Ticks a player (not in Creative mode) must stand on a Cloud Teleport before travelling (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.cloudTeleportDelay")
                .defineInRange("cloudTeleportDelay", 40, 1, 200);
        CLOUD_FALL_RETURN = b
                .comment("Revival proposal: a player who falls off the clouds into the void is not killed but falls back to the Overworld, high above the same spot, with Slow Falling. If false the void kills as usual.")
                .translation("crazyalloy_revival.configuration.cloudFallReturn")
                .define("cloudFallReturn", true);
        UPDRAFTS_ENABLED = b
                .comment("Updrafts lift players and creatures. If false the vents only show their particles.")
                .translation("crazyalloy_revival.configuration.updraftsEnabled")
                .define("updraftsEnabled", true);
        UPDRAFTS = b
                .comment("Updrafts (a vent with a landing ring of cloud at the top) tried in each group of 3 chunks of the Cloud Dimension. Only new chunks.")
                .translation("crazyalloy_revival.configuration.updrafts")
                .worldRestart()
                .defineInRange("updrafts", 1, 0, 4);
        UPDRAFT_CRAFTED_HEIGHT = b
                .comment("How many blocks high the updraft of a crafted Updraft Vent rises (natural ones have their own height).")
                .translation("crazyalloy_revival.configuration.updraftCraftedHeight")
                .defineInRange("updraftCraftedHeight", 16, 4, 48);
        CHARGED_CLOUDS = b
                .comment("Charged Cloud regions (dark storm cloud with Storm Nodes) tried in each group of 6 chunks of the Cloud Dimension. Only new chunks.")
                .translation("crazyalloy_revival.configuration.chargedClouds")
                .worldRestart()
                .defineInRange("chargedClouds", 1, 0, 4);
        STORM_NODES_ACTIVE = b
                .comment("Storm Nodes charge and discharge. If false they stay quiet.")
                .translation("crazyalloy_revival.configuration.stormNodesActive")
                .define("stormNodesActive", true);
        STORM_NODE_DAMAGE = b
                .comment("Damage of a Storm Node discharge (2 = one heart) to everything within 3 blocks of it.")
                .translation("crazyalloy_revival.configuration.stormNodeDamage")
                .defineInRange("stormNodeDamage", 6.0, 0.0, 40.0);
        CONDENSER_TICKS_PER_BUCKET = b
                .comment("Ticks a Cloud Condenser needs to condense one bucket of water (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.condenserTicksPerBucket")
                .defineInRange("condenserTicksPerBucket", 600, 20, 24000);
        CLOUD_DOG_BRUSH_COOLDOWN = b
                .comment("Ticks a brushed Cloud Dog's cords take to grow back fully, before it can be brushed again (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.cloudDogBrushCooldown")
                .defineInRange("cloudDogBrushCooldown", 6000, 200, 48000);
        CLOUD_FIGHTER_GALE_PUNCH = b
                .comment("Cloud Fighters (and the Champion) use the gale punch: a telegraphed gust that hurts and pushes. If false they only punch.")
                .translation("crazyalloy_revival.configuration.cloudFighterGalePunch")
                .define("cloudFighterGalePunch", true);
        CLOUD_ARENA_FREQUENCY = b
                .comment("How often Cloud Arenas (ruins guarded by Cloud Fighters) appear in the Cloud Dimension. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.cloudArenaFrequency")
                .worldRestart()
                .defineEnum("cloudArenaFrequency", StructureFrequency.NORMAL);
        CHAMPION_ARENA_FREQUENCY = b
                .comment("How often the Champion's Arena (with a Cloud Fighter Champion) appears in the Cloud Dimension. DISABLED removes it from new chunks.")
                .translation("crazyalloy_revival.configuration.championArenaFrequency")
                .worldRestart()
                .defineEnum("championArenaFrequency", StructureFrequency.NORMAL);

        b.comment("The Cloud King (1.0.0): his castle, the boss fight, the Royal Giants and the Royal Cloud Scepter. Numbers are revival proposals.")
                .translation("crazyalloy_revival.configuration.cloudKing").push("cloudKing");
        CLOUD_KING_CASTLE_FREQUENCY = b
                .comment("How often the Cloud King's Castle (the main dungeon of the Cloud Dimension) appears. DISABLED removes it from new chunks.")
                .translation("crazyalloy_revival.configuration.cloudKingCastleFrequency")
                .worldRestart()
                .defineEnum("cloudKingCastleFrequency", StructureFrequency.NORMAL);
        CLOUD_KING_HEALTH = b
                .comment("Health of the Cloud King.")
                .translation("crazyalloy_revival.configuration.cloudKingHealth")
                .defineInRange("cloudKingHealth", 400.0, 20.0, 2048.0);
        CLOUD_KING_DAMAGE_MULTIPLIER = b
                .comment("Multiplies the damage of every Cloud King attack (scepter slam 12, stomp 8, cloud mass 6, sweep 10 at 1.0).")
                .translation("crazyalloy_revival.configuration.cloudKingDamageMultiplier")
                .defineInRange("cloudKingDamageMultiplier", 1.0, 0.0, 10.0);
        CLOUD_KING_WAKE_RADIUS = b
                .comment("How close (in blocks) a player must come in front of the throne before the Cloud King rises.")
                .translation("crazyalloy_revival.configuration.cloudKingWakeRadius")
                .defineInRange("cloudKingWakeRadius", 12, 3, 32);
        CLOUD_KING_SUMMONS = b
                .comment("Below 60 % health the Cloud King calls Cloud Fighters through the side passages. If false he never calls guards.")
                .translation("crazyalloy_revival.configuration.cloudKingSummons")
                .define("cloudKingSummons", true);
        CLOUD_KING_MAX_GUARDS = b
                .comment("Most guards called by the Cloud King that may be alive at the same time.")
                .translation("crazyalloy_revival.configuration.cloudKingMaxGuards")
                .defineInRange("cloudKingMaxGuards", 2, 0, 6);
        ROYAL_GIANT_HEALTH = b
                .comment("Health of a Royal Giant (castle giants).")
                .translation("crazyalloy_revival.configuration.royalGiantHealth")
                .defineInRange("royalGiantHealth", 90.0, 10.0, 1024.0);
        ROYAL_GIANT_DAMAGE = b
                .comment("Damage of a Royal Giant's spoon blow.")
                .translation("crazyalloy_revival.configuration.royalGiantDamage")
                .defineInRange("royalGiantDamage", 11.0, 0.0, 60.0);
        SCEPTER_WAVE_DAMAGE = b
                .comment("Damage of the Royal Cloud Scepter's pressure wave.")
                .translation("crazyalloy_revival.configuration.scepterWaveDamage")
                .defineInRange("scepterWaveDamage", 6.0, 0.0, 40.0);
        SCEPTER_WAVE_COOLDOWN = b
                .comment("Ticks before the Royal Cloud Scepter's pressure wave can be used again (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.scepterWaveCooldown")
                .defineInRange("scepterWaveCooldown", 100, 10, 2400);
        b.pop();
        b.pop();

        b.comment("The Casino, a dungeon in deserts and badlands, and its creatures.")
                .translation("crazyalloy_revival.configuration.casino").push("casino");
        CASINO_FREQUENCY = b
                .comment("How often Casinos appear in Deserts and Badlands. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.casinoFrequency")
                .worldRestart()
                .defineEnum("casinoFrequency", StructureFrequency.NORMAL);
        CASINO_MOBS = b
                .comment("Each newly generated Casino has Living Cards, Living Dice and Slot Machines placed in its halls (its two spawners are separate and always generate). If false, creatures placed by casinos vanish when first loaded.")
                .translation("crazyalloy_revival.configuration.casinoMobs")
                .define("casinoMobs", true);
        SLOT_MACHINE_DRAW = b
                .comment("Revival proposal: a defeated Slot Machine spins its reels once and the result triggers an event (reward, buff, threat, confetti, nothing, or a rare jackpot). If false it just breaks apart with its normal drops.")
                .translation("crazyalloy_revival.configuration.slotMachineDraw")
                .define("slotMachineDraw", true);
        SLOT_MACHINE_THREATS = b
                .comment("The Slot Machine draw can come up skulls: a warned short-range discharge or one Living Card or Living Die released next to the machine. If false skulls only puff smoke.")
                .translation("crazyalloy_revival.configuration.slotMachineThreats")
                .define("slotMachineThreats", true);
        RANDOM_DICE_SUMMONS = b
                .comment("Face 3 of the Random Die summons one weak Living Card where the die stopped (after a short warning). If false face 3 makes a cloud of smoke instead.")
                .translation("crazyalloy_revival.configuration.randomDiceSummons")
                .define("randomDiceSummons", true);
        b.pop();

        b.comment("Techville, the technological Overworld biome (1.0.0), its robots, drones, machines and structures.")
                .translation("crazyalloy_revival.configuration.techville").push("techville");
        TECHVILLE_ENABLED = b
                .comment("Generate Techville in new chunks (it replaces part of the Plains, Sunflower Plains, Birch Forests and Meadows of its own region).")
                .translation("crazyalloy_revival.configuration.techvilleEnabled").worldRestart()
                .define("techvilleEnabled", true);
        TECH_REGION_WEIGHT = b
                .comment("Weight of the Techville region among TerraBlender Overworld regions (vanilla has 10). 0 disables Techville.")
                .translation("crazyalloy_revival.configuration.techRegionWeight").worldRestart()
                .defineInRange("techRegionWeight", 3, 0, 50);
        SERVICE_OUTPOST_FREQUENCY = b
                .comment("How often Service Outposts appear in Techville. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.serviceOutpostFrequency").worldRestart()
                .defineEnum("serviceOutpostFrequency", StructureFrequency.NORMAL);
        SIGNAL_TOWER_FREQUENCY = b
                .comment("How often Signal Towers appear in Techville. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.signalTowerFrequency").worldRestart()
                .defineEnum("signalTowerFrequency", StructureFrequency.NORMAL);
        UTILITY_ACCESS_FREQUENCY = b
                .comment("How often Utility Accesses (service entrances to the ground below) appear in Techville. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.utilityAccessFrequency").worldRestart()
                .defineEnum("utilityAccessFrequency", StructureFrequency.NORMAL);
        SECURITY_DRONES = b
                .comment("Guarded Service Outposts and restricted Signal Towers have Security Drones. If false, drones placed by structures vanish when first loaded.")
                .translation("crazyalloy_revival.configuration.securityDrones")
                .define("securityDrones", true);
        ROBOT_REPAIRS = b
                .comment("Maintenance Robots repair damaged maintenance blocks (Maintenance Panels and Service Lamps; never any other block). If false they only inspect.")
                .translation("crazyalloy_revival.configuration.robotRepairs")
                .define("robotRepairs", true);
        MAINTENANCE_BREAKDOWNS = b
                .comment("Revival proposal: maintenance blocks generated in Techville structures now and then break down, so the robots have work. Blocks placed by players never break down.")
                .translation("crazyalloy_revival.configuration.maintenanceBreakdowns")
                .define("maintenanceBreakdowns", true);
        MAINTENANCE_BREAKDOWN_CHANCE = b
                .comment("Chance per random tick that a generated maintenance block gets worse (working to sparking, sparking to dark).")
                .translation("crazyalloy_revival.configuration.maintenanceBreakdownChance")
                .defineInRange("maintenanceBreakdownChance", 0.01, 0.0, 1.0);
        SECURITY_DRONE_ZONE_RADIUS = b
                .comment("Radius in blocks of a Security Drone's restricted zone around its post.")
                .translation("crazyalloy_revival.configuration.securityDroneZoneRadius")
                .defineInRange("securityDroneZoneRadius", 9, 3, 32);
        SECURITY_DRONE_WARN_TICKS = b
                .comment("Ticks a player may stay in a restricted zone after the warning before the drone attacks (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.securityDroneWarnTicks")
                .defineInRange("securityDroneWarnTicks", 60, 0, 400);
        SECURITY_DRONE_CHASE_RANGE = b
                .comment("How far from its post (blocks) a Security Drone follows a target before it searches briefly and returns.")
                .translation("crazyalloy_revival.configuration.securityDroneChaseRange")
                .defineInRange("securityDroneChaseRange", 18, 4, 64);
        SECURITY_DRONE_DAMAGE = b
                .comment("Damage of a Security Drone's energy pulse (2 = one heart).")
                .translation("crazyalloy_revival.configuration.securityDroneDamage")
                .defineInRange("securityDroneDamage", 4.0, 0.0, 40.0);
        CHARGING_STATION_CAPACITY = b
                .comment("Energy units a Charging Station holds (one robot recharge or one tool recharge uses 1, an Empty Energy Cell uses 2).")
                .translation("crazyalloy_revival.configuration.chargingStationCapacity")
                .defineInRange("chargingStationCapacity", 8, 1, 64);
        CHARGING_STATION_REGEN_TICKS = b
                .comment("Ticks a working Charging Station needs to regain one energy unit (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.chargingStationRegenTicks")
                .defineInRange("chargingStationRegenTicks", 1200, 20, 72000);
        SIGNAL_TOWER_MAP_ENTRIES = b
                .comment("How many nearby points of interest a restored Signal Tower's map shows (it can show the nearest Service Outpost and the nearest Utility Access).")
                .translation("crazyalloy_revival.configuration.signalTowerMapEntries")
                .defineInRange("signalTowerMapEntries", 2, 1, 2);
        SIGNAL_TOWER_MAP_RADIUS = b
                .comment("How far (in chunks) a restored Signal Tower searches for points of interest.")
                .translation("crazyalloy_revival.configuration.signalTowerMapRadius")
                .defineInRange("signalTowerMapRadius", 32, 4, 100);
        SCRAP_CAVERNS_ENABLED = b
                .comment("Generate the Scrap Caverns (1.0.0) under Techville in new chunks.")
                .translation("crazyalloy_revival.configuration.scrapCavernsEnabled").worldRestart()
                .define("scrapCavernsEnabled", true);
        SCRAP_DEPOT_FREQUENCY = b
                .comment("How often Scrap Depots (organized dumps with conveyors and a compactor) appear in the Scrap Caverns.")
                .translation("crazyalloy_revival.configuration.scrapDepotFrequency").worldRestart()
                .defineEnum("scrapDepotFrequency", StructureFrequency.NORMAL);
        COOLANT_RESERVOIR_FREQUENCY = b
                .comment("How often Coolant Reservoirs (a tank, channels and a valve) appear in the Scrap Caverns.")
                .translation("crazyalloy_revival.configuration.coolantReservoirFrequency").worldRestart()
                .defineEnum("coolantReservoirFrequency", StructureFrequency.NORMAL);
        BURIED_SECTION_FREQUENCY = b
                .comment("How often buried sections of the tech company appear in the Scrap Caverns.")
                .translation("crazyalloy_revival.configuration.buriedSectionFrequency").worldRestart()
                .defineEnum("buriedSectionFrequency", StructureFrequency.NORMAL);
        ABANDONED_COMPANY_FREQUENCY = b
                .comment("How often the Abandoned Tech Company (offices, labs, server rooms and the Gateway Computer) appears in Techville.")
                .translation("crazyalloy_revival.configuration.abandonedCompanyFrequency").worldRestart()
                .defineEnum("abandonedCompanyFrequency", StructureFrequency.NORMAL);
        CABLE_WORM_DISCHARGE = b
                .comment("Cable Worms sometimes build up an electric discharge (lights run along the body first) and are left stunned after it.")
                .translation("crazyalloy_revival.configuration.cableWormDischarge")
                .define("cableWormDischarge", true);
        SCRAP_COMPACTOR_COLLECTS = b
                .comment("Scrap Compactors take scrap heap blocks (only the mod's scrap heaps) and leave Compacted Scrap at their dump. If false they only inspect the heaps.")
                .translation("crazyalloy_revival.configuration.scrapCompactorCollects")
                .define("scrapCompactorCollects", true);
        BATTERY_DISCHARGE_DAMAGE = b
                .comment("Damage of an unstable Battery Module's discharge (2 = one heart).")
                .translation("crazyalloy_revival.configuration.batteryDischargeDamage")
                .defineInRange("batteryDischargeDamage", 4.0, 0.0, 40.0);
        COOLANT_CHILL = b
                .comment("Staying in coolant slows and chills (frost) the player.")
                .translation("crazyalloy_revival.configuration.coolantChill")
                .define("coolantChill", true);
        COMPONENT_PROCESSOR_TICKS = b
                .comment("Ticks the Component Processor needs per item (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.componentProcessorTicks")
                .defineInRange("componentProcessorTicks", 100, 10, 2400);
        b.pop();

        b.comment("1.0.0 additions to the earlier sagas: the Ogre House and Dwarven Base, the Miner's Hat, the Gingerbread Cannon",
                        "and the Cotton Candy Hook.").translation("crazyalloy_revival.configuration.classics").push("classics");
        OGRE_HOUSE_FREQUENCY = b
                .comment("How often Ogre Houses (with their Ogre and donkey) appear in the Mystic Grove. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.ogreHouseFrequency")
                .worldRestart()
                .defineEnum("ogreHouseFrequency", StructureFrequency.NORMAL);
        DWARVEN_BASE_FREQUENCY = b
                .comment("How often Dwarven Bases (small settlements with the Miner's Hat) appear in the Mushroom Depths. DISABLED removes them from new chunks.")
                .translation("crazyalloy_revival.configuration.dwarvenBaseFrequency")
                .worldRestart()
                .defineEnum("dwarvenBaseFrequency", StructureFrequency.NORMAL);
        MINER_HAT_LIGHT = b
                .comment("The Miner's Hat lights up the blocks around its wearer while worn (a moving light, no shaders needed).")
                .translation("crazyalloy_revival.configuration.minerHatLight")
                .define("minerHatLight", true);
        MINER_HAT_LIGHT_LEVEL = b
                .comment("Light level of the Miner's Hat lamp at the wearer's head (it fades with distance like any light).")
                .translation("crazyalloy_revival.configuration.minerHatLightLevel")
                .defineInRange("minerHatLightLevel", 12, 1, 15);
        GINGERBREAD_CANNON_MINIONS = b
                .comment("Gingerbread Minions called by one Gingerbread Cannon shot where it lands.")
                .translation("crazyalloy_revival.configuration.gingerbreadCannonMinions")
                .defineInRange("gingerbreadCannonMinions", 2, 1, 6);
        GINGERBREAD_MINION_LIFETIME = b
                .comment("Ticks a Gingerbread Minion fights before it crumbles (20 ticks = 1 second).")
                .translation("crazyalloy_revival.configuration.gingerbreadMinionLifetime")
                .defineInRange("gingerbreadMinionLifetime", 600, 100, 6000);
        GINGERBREAD_MINION_MAX = b
                .comment("Most Gingerbread Minions one player can have at once; the oldest crumbles when a new one would go over.")
                .translation("crazyalloy_revival.configuration.gingerbreadMinionMax")
                .defineInRange("gingerbreadMinionMax", 6, 1, 20);
        GINGERBREAD_CANNON_COOLDOWN = b
                .comment("Ticks between two Gingerbread Cannon shots.")
                .translation("crazyalloy_revival.configuration.gingerbreadCannonCooldown")
                .defineInRange("gingerbreadCannonCooldown", 40, 0, 1200);
        COTTON_CANDY_HOOK_RANGE = b
                .comment("How far (blocks) the Cotton Candy Hook's thread flies before it falls slack.")
                .translation("crazyalloy_revival.configuration.cottonCandyHookRange")
                .defineInRange("cottonCandyHookRange", 24, 6, 48);
        b.pop();

        b.comment("The Aero Gardens (1.0.0 part 2): the digital dimension behind the restored Gateway Computer.")
                .translation("crazyalloy_revival.configuration.aeroGardens").push("aeroGardens");
        AERO_GARDENS_ENABLED = b
                .comment("A linked Gateway Computer opens a Data Gateway to the Aero Gardens. If false the gateways do nothing (the dimension still exists).")
                .translation("crazyalloy_revival.configuration.aeroGardensEnabled")
                .define("aeroGardensEnabled", true);
        AERO_WATERWAYS = b
                .comment("Suspended Waterways (currents in the sky with a basin, a terrace and a waterfall) generate in the Aero Gardens.")
                .translation("crazyalloy_revival.configuration.aeroWaterways").worldRestart()
                .define("aeroWaterways", true);
        GLASS_GARDEN_FREQUENCY = b
                .comment("How often Glass Gardens (domes with plants, some with an irrigation unit to repair) appear in the Aero Gardens.")
                .translation("crazyalloy_revival.configuration.glassGardenFrequency").worldRestart()
                .defineEnum("glassGardenFrequency", StructureFrequency.NORMAL);
        AQUARIUM_TOWER_FREQUENCY = b
                .comment("How often Aquarium Towers appear in the Aero Gardens (one is always built in view of each Arrival Plaza).")
                .translation("crazyalloy_revival.configuration.aquariumTowerFrequency").worldRestart()
                .defineEnum("aquariumTowerFrequency", StructureFrequency.NORMAL);
        AERO_DOLPHIN_STAMINA = b
                .comment("Ticks an Aero Dolphin can fly with a rider before it is exhausted (20 ticks = 1 second). Water and currents refill it.")
                .translation("crazyalloy_revival.configuration.aeroDolphinStamina")
                .defineInRange("aeroDolphinStamina", 1200, 100, 72000);
        AERO_DOLPHIN_BOND_TREATS = b
                .comment("Treats (fish or Bubble Bloom) an Aero Dolphin needs before it bonds with a player and can be ridden.")
                .translation("crazyalloy_revival.configuration.aeroDolphinBondTreats")
                .defineInRange("aeroDolphinBondTreats", 3, 1, 64);
        AERO_SHOAL_CAP = b
                .comment("Natural Aero Fish spawns stop when this many are already within 48 blocks (performance).")
                .translation("crazyalloy_revival.configuration.aeroShoalCap")
                .defineInRange("aeroShoalCap", 24, 0, 256);
        BUBBLE_GEL_COOLDOWN = b
                .comment("Ticks a Bubble Glider needs to form its gel again after it was gathered.")
                .translation("crazyalloy_revival.configuration.bubbleGelCooldown")
                .defineInRange("bubbleGelCooldown", 6000, 20, 240000);
        b.pop();

        b.comment("The Corrupted Sector (1.0.0 part 6): the damaged second biome of the digital dimension.")
                .translation("crazyalloy_revival.configuration.corruptedSector").push("corruptedSector");
        CORRUPTED_DISTANT_FLASHES = b
                .comment("Distant flashes (harmless, visual-only lightning far from players) light up the Corrupted Sector now and then.")
                .translation("crazyalloy_revival.configuration.corruptedDistantFlashes")
                .define("corruptedDistantFlashes", true);
        CORRUPTED_FEATURES = b
                .comment("Corruption features (floating fragments, repeated trees, grid patches, broken currents) generate in the Corrupted Sector.")
                .translation("crazyalloy_revival.configuration.corruptedFeatures").worldRestart()
                .define("corruptedFeatures", true);
        FRAGMENTED_ARCHIVE_FREQUENCY = b
                .comment("How often Fragmented Archives (a record to restore, Duplicators and Hungry Archives) appear in the Corrupted Sector.")
                .translation("crazyalloy_revival.configuration.fragmentedArchiveFrequency").worldRestart()
                .defineEnum("fragmentedArchiveFrequency", StructureFrequency.NORMAL);
        QUARANTINE_SPIRE_FREQUENCY = b
                .comment("How often Quarantine Spires (three stations, the tower and the Administrator) appear in the Corrupted Sector.")
                .translation("crazyalloy_revival.configuration.quarantineSpireFrequency").worldRestart()
                .defineEnum("quarantineSpireFrequency", StructureFrequency.NORMAL);
        CORRUPTED_RUIN_FREQUENCY = b
                .comment("How often damaged Aero buildings (corrupted towers and gardens with a Restoration Station) appear in the Corrupted Sector.")
                .translation("crazyalloy_revival.configuration.corruptedRuinFrequency").worldRestart()
                .defineEnum("corruptedRuinFrequency", StructureFrequency.NORMAL);
        FAULT_CYCLE_TICKS = b
                .comment("Length in ticks of a Fault Platform cycle: solid 60 %, fading (still solid) 20 %, off 20 %.")
                .translation("crazyalloy_revival.configuration.faultCycleTicks")
                .defineInRange("faultCycleTicks", 120, 40, 1200);
        VIRUS_MAX_INFECTIONS = b
                .comment("Most creatures a Parasitic Virus may have infected at the same time within 48 blocks.")
                .translation("crazyalloy_revival.configuration.virusMaxInfections")
                .defineInRange("virusMaxInfections", 2, 0, 16);
        GLITCH_BLINK_COOLDOWN = b
                .comment("Ticks between two Glitch shifts (halved while it carries a virus).")
                .translation("crazyalloy_revival.configuration.glitchBlinkCooldown")
                .defineInRange("glitchBlinkCooldown", 120, 40, 1200);
        GLITCH_BLINK_RANGE = b
                .comment("Farthest a Glitch shifts in one go, in blocks.")
                .translation("crazyalloy_revival.configuration.glitchBlinkRange")
                .defineInRange("glitchBlinkRange", 6, 2, 12);
        DUPLICATOR_MAX_COPIES = b
                .comment("Most copies a Duplicator keeps at once (copies never copy themselves).")
                .translation("crazyalloy_revival.configuration.duplicatorMaxCopies")
                .defineInRange("duplicatorMaxCopies", 3, 0, 8);
        HUNGRY_ARCHIVE_BOLT_DAMAGE = b
                .comment("Damage of each bolt a Hungry Archive sends back (fixed, whatever was absorbed).")
                .translation("crazyalloy_revival.configuration.hungryArchiveBoltDamage")
                .defineInRange("hungryArchiveBoltDamage", 4.0, 0.0, 40.0);
        HUNGRY_ARCHIVE_MAX_BOLTS = b
                .comment("Most bolts a Hungry Archive sends back in one discharge.")
                .translation("crazyalloy_revival.configuration.hungryArchiveMaxBolts")
                .defineInRange("hungryArchiveMaxBolts", 4, 1, 12);
        QUARANTINE_SENTINELS = b
                .comment("Corrupted Restoration Stations call a Quarantine Sentinel to guard them. If false, only sentinels placed by structures exist.")
                .translation("crazyalloy_revival.configuration.quarantineSentinels")
                .define("quarantineSentinels", true);
        SENTINEL_BOLT_DAMAGE = b
                .comment("Damage of a Quarantine Sentinel's shot.")
                .translation("crazyalloy_revival.configuration.sentinelBoltDamage")
                .defineInRange("sentinelBoltDamage", 5.0, 0.0, 40.0);
        SENTINEL_BARRIER_TICKS = b
                .comment("How long a Quarantine Sentinel's barrier lasts, in ticks.")
                .translation("crazyalloy_revival.configuration.sentinelBarrierTicks")
                .defineInRange("sentinelBarrierTicks", 100, 20, 600);
        ADMINISTRATOR_HEALTH = b
                .comment("Health of the Administrator.")
                .translation("crazyalloy_revival.configuration.administratorHealth")
                .defineInRange("administratorHealth", 300.0, 20.0, 2048.0);
        ADMINISTRATOR_SWEEP_DAMAGE = b
                .comment("Damage of the Administrator's line sweep.")
                .translation("crazyalloy_revival.configuration.administratorSweepDamage")
                .defineInRange("administratorSweepDamage", 10.0, 0.0, 60.0);
        ADMINISTRATOR_MAX_SENTINELS = b
                .comment("Most sentinels the Administrator keeps summoned at once.")
                .translation("crazyalloy_revival.configuration.administratorMaxSentinels")
                .defineInRange("administratorMaxSentinels", 3, 0, 8);
        b.pop();

        b.comment("Alloy Armor (Alloy Table): each complete section of a worn piece gives 1 point of its material; points add up over",
                        "the worn pieces and each material turns its points into an effect below. The numbers are revival proposals.")
                .translation("crazyalloy_revival.configuration.alloyArmor").push("alloyArmor");
        ALLOY_ARMOR_EFFECTS = b
                .comment("Worn Alloy Armor gives its material effects. Off: points are still shown but give nothing.")
                .translation("crazyalloy_revival.configuration.alloyArmorEffects")
                .define("alloyArmorEffects", true);
        alloyMaterial(b, "jade", "Jade", com.crazyalloy.revival.alloy.AlloyEffectType.MOVEMENT_SPEED, 1, 0.01, 0.15,
                "Jade is the speed material: +1% walking speed per point, at most +15% (proposal).");
        alloyMaterial(b, "tourmaline", "Tourmaline", com.crazyalloy.revival.alloy.AlloyEffectType.REGENERATION, 1, 0.5, 8.0,
                "Tourmaline is the regeneration material: 0.5 health per minute per point, at most 8 (proposal).");
        alloyMaterial(b, "nexite", "Nexite", com.crazyalloy.revival.alloy.AlloyEffectType.NONE, 1, 0.0, 0.0,
                "Nexite has no effect defined yet: pick one here to try it.");
        b.pop();

        b.comment("Creature spawning. Each value is the chance (0 to 1) that a natural spawn attempt is allowed.").translation("crazyalloy_revival.configuration.spawns").push("spawns");
        CANDY_TUBE_DOG_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.candyTubeDogSpawnChance")
                .defineInRange("candyTubeDogSpawnChance", 1.0, 0.0, 1.0);
        LOLLIPOP_GUY_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.lollipopGuySpawnChance")
                .defineInRange("lollipopGuySpawnChance", 1.0, 0.0, 1.0);
        BROWN_SUGAR_RHINO_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.brownSugarRhinoSpawnChance")
                .defineInRange("brownSugarRhinoSpawnChance", 1.0, 0.0, 1.0);
        COTTON_CANDY_TORNADO_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.cottonCandyTornadoSpawnChance")
                .defineInRange("cottonCandyTornadoSpawnChance", 1.0, 0.0, 1.0);
        BUBBLEGUM_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.bubblegumSpawnChance")
                .defineInRange("bubblegumSpawnChance", 1.0, 0.0, 1.0);
        JELLY_BUNNY_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.jellyBunnySpawnChance")
                .defineInRange("jellyBunnySpawnChance", 1.0, 0.0, 1.0);
        JELLY_SNAKE_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.jellySnakeSpawnChance")
                .defineInRange("jellySnakeSpawnChance", 1.0, 0.0, 1.0);
        JELLY_SHARK_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.jellySharkSpawnChance")
                .defineInRange("jellySharkSpawnChance", 1.0, 0.0, 1.0);
        ROLL_CAKE_MONSTER_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.rollCakeMonsterSpawnChance")
                .defineInRange("rollCakeMonsterSpawnChance", 1.0, 0.0, 1.0);
        BUBBALOO_CREEPER_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.bubbalooCreeperSpawnChance")
                .defineInRange("bubbalooCreeperSpawnChance", 1.0, 0.0, 1.0);
        IMPOSTOR_CAKE_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.impostorCakeSpawnChance")
                .defineInRange("impostorCakeSpawnChance", 1.0, 0.0, 1.0);
        ICE_CREAM_ZOMBIE_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.iceCreamZombieSpawnChance")
                .defineInRange("iceCreamZombieSpawnChance", 1.0, 0.0, 1.0);
        ICE_CREAM_BEAST_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.iceCreamBeastSpawnChance")
                .defineInRange("iceCreamBeastSpawnChance", 1.0, 0.0, 1.0);
        ICE_CREAM_GARGOYLE_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.iceCreamGargoyleSpawnChance")
                .defineInRange("iceCreamGargoyleSpawnChance", 1.0, 0.0, 1.0);
        LIVING_ICE_CREAM_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.livingIceCreamSpawnChance")
                .defineInRange("livingIceCreamSpawnChance", 1.0, 0.0, 1.0);
        ANGRY_ICE_CREAM_CONE_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.angryIceCreamConeSpawnChance")
                .defineInRange("angryIceCreamConeSpawnChance", 1.0, 0.0, 1.0);
        TROLL_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.trollSpawnChance")
                .defineInRange("trollSpawnChance", 1.0, 0.0, 1.0);
        FAIRY_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.fairySpawnChance")
                .defineInRange("fairySpawnChance", 1.0, 0.0, 1.0);
        EVIL_FAIRY_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.evilFairySpawnChance")
                .defineInRange("evilFairySpawnChance", 1.0, 0.0, 1.0);
        ENT_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.entSpawnChance")
                .defineInRange("entSpawnChance", 1.0, 0.0, 1.0);
        SHADOW_EYE_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.shadowEyeSpawnChance")
                .defineInRange("shadowEyeSpawnChance", 1.0, 0.0, 1.0);
        SHADOW_WANDERER_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.shadowWandererSpawnChance")
                .defineInRange("shadowWandererSpawnChance", 1.0, 0.0, 1.0);
        MUSHROOM_MAN_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.mushroomManSpawnChance")
                .defineInRange("mushroomManSpawnChance", 1.0, 0.0, 1.0);
        MUSHROOM_CYCLOPS_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.mushroomCyclopsSpawnChance")
                .defineInRange("mushroomCyclopsSpawnChance", 1.0, 0.0, 1.0);
        MUSHROOMCOPTER_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.mushroomcopterSpawnChance")
                .defineInRange("mushroomcopterSpawnChance", 1.0, 0.0, 1.0);
        GIANT_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.giantSpawnChance")
                .defineInRange("giantSpawnChance", 1.0, 0.0, 1.0);
        MAINTENANCE_ROBOT_SPAWN_CHANCE = b
                .comment("Chance that a natural Maintenance Robot spawn attempt in Techville is allowed.")
                .translation("crazyalloy_revival.configuration.maintenanceRobotSpawnChance")
                .defineInRange("maintenanceRobotSpawnChance", 1.0, 0.0, 1.0);
        GARDENER_ROBOT_SPAWN_CHANCE = b
                .comment("Chance that a natural Gardener Robot spawn attempt in Techville is allowed.")
                .translation("crazyalloy_revival.configuration.gardenerRobotSpawnChance")
                .defineInRange("gardenerRobotSpawnChance", 1.0, 0.0, 1.0);
        SCRAP_CRAB_SPAWN_CHANCE = b
                .comment("Chance that a natural Scrap Crab spawn attempt in Techville is allowed.")
                .translation("crazyalloy_revival.configuration.scrapCrabSpawnChance")
                .defineInRange("scrapCrabSpawnChance", 1.0, 0.0, 1.0);
        CABLE_WORM_SPAWN_CHANCE = b
                .comment("Chance that a natural Cable Worm spawn attempt in the Scrap Caverns is allowed.")
                .translation("crazyalloy_revival.configuration.cableWormSpawnChance")
                .defineInRange("cableWormSpawnChance", 1.0, 0.0, 1.0);
        SCRAP_COMPACTOR_SPAWN_CHANCE = b
                .comment("Chance that a natural Scrap Compactor spawn attempt in the Scrap Caverns is allowed.")
                .translation("crazyalloy_revival.configuration.scrapCompactorSpawnChance")
                .defineInRange("scrapCompactorSpawnChance", 1.0, 0.0, 1.0);
        CLOUD_FIGHTER_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.cloudFighterSpawnChance")
                .defineInRange("cloudFighterSpawnChance", 1.0, 0.0, 1.0);
        CLOUD_DOG_SPAWN_CHANCE = b
                .translation("crazyalloy_revival.configuration.cloudDogSpawnChance")
                .defineInRange("cloudDogSpawnChance", 1.0, 0.0, 1.0);
        AERO_DOLPHIN_SPAWN_CHANCE = b
                .comment("Chance that a natural Aero Dolphin spawn attempt in the Aero Gardens is allowed.")
                .translation("crazyalloy_revival.configuration.aeroDolphinSpawnChance")
                .defineInRange("aeroDolphinSpawnChance", 1.0, 0.0, 1.0);
        AERO_FISH_SPAWN_CHANCE = b
                .comment("Chance that a natural Aero Fish (shoal) spawn attempt in the Aero Gardens is allowed.")
                .translation("crazyalloy_revival.configuration.aeroFishSpawnChance")
                .defineInRange("aeroFishSpawnChance", 1.0, 0.0, 1.0);
        BUBBLE_GLIDER_SPAWN_CHANCE = b
                .comment("Chance that a natural Bubble Glider spawn attempt in the Aero Gardens is allowed.")
                .translation("crazyalloy_revival.configuration.bubbleGliderSpawnChance")
                .defineInRange("bubbleGliderSpawnChance", 1.0, 0.0, 1.0);
        PARASITIC_VIRUS_SPAWN_CHANCE = b
                .comment("Chance that a natural Parasitic Virus spawn attempt in the Corrupted Sector is allowed.")
                .translation("crazyalloy_revival.configuration.parasiticVirusSpawnChance")
                .defineInRange("parasiticVirusSpawnChance", 1.0, 0.0, 1.0);
        GLITCH_SPAWN_CHANCE = b
                .comment("Chance that a natural Glitch spawn attempt in the Corrupted Sector is allowed.")
                .translation("crazyalloy_revival.configuration.glitchSpawnChance")
                .defineInRange("glitchSpawnChance", 1.0, 0.0, 1.0);
        b.pop();

        b.comment("Difficulty of Crazy Alloy creatures, applied when they spawn.").translation("crazyalloy_revival.configuration.difficulty").push("difficulty");
        MOB_HEALTH_MULTIPLIER = b
                .translation("crazyalloy_revival.configuration.mobHealthMultiplier")
                .defineInRange("mobHealthMultiplier", 1.0, 0.25, 4.0);
        MOB_DAMAGE_MULTIPLIER = b
                .translation("crazyalloy_revival.configuration.mobDamageMultiplier")
                .defineInRange("mobDamageMultiplier", 1.0, 0.25, 4.0);
        GRAPE_SPIDER_POISON_SECONDS = b
                .comment("Seconds of Poison applied by Grape Spider bites on Normal difficulty (doubled on Hard, none on Easy).")
                .translation("crazyalloy_revival.configuration.grapeSpiderPoisonSeconds")
                .defineInRange("grapeSpiderPoisonSeconds", 4, 0, 30);
        JELLY_SNAKE_POISON_SECONDS = b
                .comment("Seconds of Poison II applied by Jelly Snake bites (the original used Poison III for 6 seconds).")
                .translation("crazyalloy_revival.configuration.jellySnakePoisonSeconds")
                .defineInRange("jellySnakePoisonSeconds", 5, 0, 30);
        BUBBLEGUM_EXPLOSION_POWER = b
                .comment("Power of the pop when a Bubblegum dies (creeper = 3, TNT = 4, original mod = 4). 0 disables it. Follows the mobGriefing game rule.")
                .translation("crazyalloy_revival.configuration.bubblegumExplosionPower")
                .defineInRange("bubblegumExplosionPower", 2.0, 0.0, 4.0);
        ORANGE_JELLY_EXPLOSION_POWER = b
                .comment("Power of the explosion when a player walks on an Orange Jelly Bean Block (original mod = 4). 0 disables it.")
                .translation("crazyalloy_revival.configuration.orangeJellyExplosionPower")
                .defineInRange("orangeJellyExplosionPower", 2.0, 0.0, 4.0);
        GINGERBREAD_KING_HEALTH = b
                .comment("Base health of the Gingerbread King (before mobHealthMultiplier). Applies to kings spawned after the change.")
                .translation("crazyalloy_revival.configuration.gingerbreadKingHealth")
                .defineInRange("gingerbreadKingHealth", 250, 20, 2000);
        GINGERBREAD_KING_MAX_GUARDS = b
                .comment("The Gingerbread King stops calling soldiers while this many Gingerbread Warriors and Soldiers are within 16 blocks. 0 disables the summon.")
                .translation("crazyalloy_revival.configuration.gingerbreadKingMaxGuards")
                .defineInRange("gingerbreadKingMaxGuards", 4, 0, 12);
        GRAPE_SPIDER_POUNCE = b
                .comment("Revival proposal: Grape Spiders crouch for half a second and then pounce at their target. If false they use the plain spider leap.")
                .translation("crazyalloy_revival.configuration.grapeSpiderPounce")
                .define("grapeSpiderPounce", true);
        BROWN_SUGAR_RHINO_CHARGE = b
                .comment("Revival proposal: an angry Brown Sugar Rhino lowers its head, scrapes the ground and then charges in a straight line.")
                .translation("crazyalloy_revival.configuration.brownSugarRhinoCharge")
                .define("brownSugarRhinoCharge", true);
        BROWN_SUGAR_RHINO_CHARGE_DAMAGE = b
                .comment("Damage of a Brown Sugar Rhino charge that connects (before mobDamageMultiplier). Its normal horn attack does 8.")
                .translation("crazyalloy_revival.configuration.brownSugarRhinoChargeDamage")
                .defineInRange("brownSugarRhinoChargeDamage", 12.0, 0.0, 40.0);
        IMPOSTOR_CAKE_DISGUISE = b
                .comment("Revival proposal: Impostor Cakes sit still with their mouth shut, like an ordinary cake, until a player comes close or hits them. If false they hunt like any other monster.")
                .translation("crazyalloy_revival.configuration.impostorCakeDisguise")
                .define("impostorCakeDisguise", true);
        IMPOSTOR_CAKE_REVEAL_DISTANCE = b
                .comment("How close (in blocks) a player must come before a disguised Impostor Cake opens its mouth.")
                .translation("crazyalloy_revival.configuration.impostorCakeRevealDistance")
                .defineInRange("impostorCakeRevealDistance", 4.0, 1.0, 16.0);
        ICE_CREAM_BEAST_BUFFS = b
                .comment("The Ice Cream Beast keeps renewing Speed, Strength, Resistance and Regeneration on itself while it has a target.")
                .translation("crazyalloy_revival.configuration.iceCreamBeastBuffs")
                .define("iceCreamBeastBuffs", true);
        ICE_CREAM_DRAGON_HEALTH = b
                .comment("Base health of the Ice Cream Dragon (before mobHealthMultiplier). Applies to dragons summoned after the change.")
                .translation("crazyalloy_revival.configuration.iceCreamDragonHealth")
                .defineInRange("iceCreamDragonHealth", 300, 20, 4000);
        ICE_CREAM_DRAGON_FIREBALL_POWER = b
                .comment("Explosion power of the Ice Cream Dragon's fireballs (a Ghast uses 1). 0 keeps the impact damage and fire but no explosion. Block damage follows the mobGriefing game rule.")
                .translation("crazyalloy_revival.configuration.iceCreamDragonFireballPower")
                .defineInRange("iceCreamDragonFireballPower", 1, 0, 4);
        ICE_CREAM_DRAGON_MAX_CONES = b
                .comment("The Ice Cream Dragon stops calling Angry Ice Cream Cones while this many are within 16 blocks. 0 disables the summon.")
                .translation("crazyalloy_revival.configuration.iceCreamDragonMaxCones")
                .defineInRange("iceCreamDragonMaxCones", 4, 0, 12);
        GUARD_DINOSAUR_ALERT = b
                .comment("Revival proposal: a Guard Dinosaur that spots a player first stops, raises the alarm (with a roar) and calls the other guards nearby, then attacks. If false it attacks straight away, like the original.")
                .translation("crazyalloy_revival.configuration.guardDinosaurAlert")
                .define("guardDinosaurAlert", true);
        GUARD_DINOSAUR_ALERT_RADIUS = b
                .comment("How far (in blocks) the alarm of a Guard Dinosaur reaches other Guard Dinosaurs and Segways.")
                .translation("crazyalloy_revival.configuration.guardDinosaurAlertRadius")
                .defineInRange("guardDinosaurAlertRadius", 16, 0, 48);
        AK47_BULLET_DAMAGE = b
                .comment("Damage of each AK47 bullet.")
                .translation("crazyalloy_revival.configuration.ak47BulletDamage")
                .defineInRange("ak47BulletDamage", 4.0, 0.5, 20.0);
        ENT_ROOTING = b
                .comment("Revival proposal: an idle Ent sometimes takes root and stands still with its arms raised like branches until it is hit, blending in with the trees. Naturally spawned Ents often start rooted. If false Ents always walk around.")
                .translation("crazyalloy_revival.configuration.entRooting")
                .define("entRooting", true);
        SHADOW_EYE_GAZE = b
                .comment("Revival proposal: the Shadow Eye warns for 1.5 seconds (rings line up, pupil widens) and then strikes a target still in its sight for 4 magic damage plus a short Darkness. If false it only floats around.")
                .translation("crazyalloy_revival.configuration.shadowEyeGaze")
                .define("shadowEyeGaze", true);
        MUSHROOM_CYCLOPS_SLAM = b
                .comment("Revival proposal: the Mushroom Cyclops raises both fists for a moment before it slams (step back to dodge). If false it hits at once, like a plain melee monster.")
                .translation("crazyalloy_revival.configuration.mushroomCyclopsSlam")
                .define("mushroomCyclopsSlam", true);
        b.pop();

        b.translation("crazyalloy_revival.configuration.machines").push("machines");
        CHOCOLATE_FACTORY_SPEED = b
                .comment("Processing speed multiplier for the Chocolate Factory.")
                .translation("crazyalloy_revival.configuration.chocolateFactorySpeed")
                .defineInRange("chocolateFactorySpeed", 1.0, 0.25, 4.0);
        ICE_CREAM_MACHINE_SPEED = b
                .comment("Serving speed multiplier for the Ice Cream Machine.")
                .translation("crazyalloy_revival.configuration.iceCreamMachineSpeed")
                .defineInRange("iceCreamMachineSpeed", 1.0, 0.25, 4.0);
        ICE_CREAM_MACHINE_SERVINGS_PER_BUCKET = b
                .comment("Ice creams the Ice Cream Machine makes from one Milk Bucket.")
                .translation("crazyalloy_revival.configuration.iceCreamMachineServingsPerBucket")
                .defineInRange("iceCreamMachineServingsPerBucket", 4, 1, 16);
        MINERAL_CONVERTER_ENABLED = b
                .comment("The Mineral Converter turns ingots and gems into Money and Coins. If false its Convert button does nothing.")
                .translation("crazyalloy_revival.configuration.mineralConverterEnabled")
                .define("mineralConverterEnabled", true);
        b.pop();

        SPEC = b.build();
    }

    private RevivalConfig() {}

    /** One ore of the Alloy System: where it generates and how much. */
    public static final class OreSettings {
        public final ModConfigSpec.BooleanValue enabled;
        public final ModConfigSpec.ConfigValue<List<? extends String>> biomes;
        public final ModConfigSpec.IntValue stoneVeins;
        public final ModConfigSpec.IntValue deepslateVeins;
        public final ModConfigSpec.IntValue stoneMinY;
        public final ModConfigSpec.IntValue stoneMaxY;
        public final ModConfigSpec.IntValue deepslateMinY;
        public final ModConfigSpec.IntValue deepslateMaxY;

        OreSettings(ModConfigSpec.Builder b, String id, String name, List<String> biomes, int stoneVeins, int deepslateVeins,
                    int stoneMinY, int stoneMaxY, int deepslateMinY, int deepslateMaxY) {
            String t = "crazyalloy_revival.configuration.ore.";
            b.translation("crazyalloy_revival.configuration." + id + "Ore").push(id);
            this.enabled = b.comment("Generate " + name + " ore.").translation(t + "enabled").worldRestart().define("enabled", true);
            this.biomes = b.comment("Biomes where " + name + " ore generates: biome ids, or biome tags written as #namespace:path.")
                    .translation(t + "biomes").worldRestart()
                    .defineListAllowEmpty("biomes", biomes, () -> "minecraft:plains", o -> o instanceof String s && !s.isBlank());
            this.stoneVeins = b.comment(name + " ore veins per chunk in stone.").translation(t + "stoneVeins")
                    .defineInRange("stoneVeinsPerChunk", stoneVeins, 0, 64);
            this.deepslateVeins = b.comment(name + " ore veins per chunk in deepslate.").translation(t + "deepslateVeins")
                    .defineInRange("deepslateVeinsPerChunk", deepslateVeins, 0, 64);
            this.stoneMinY = b.comment("Lowest Y of the stone variant.").translation(t + "stoneMinY").defineInRange("stoneMinY", stoneMinY, -64, 320);
            this.stoneMaxY = b.comment("Highest Y of the stone variant.").translation(t + "stoneMaxY").defineInRange("stoneMaxY", stoneMaxY, -64, 320);
            this.deepslateMinY = b.comment("Lowest Y of the deepslate variant.").translation(t + "deepslateMinY")
                    .defineInRange("deepslateMinY", deepslateMinY, -64, 320);
            this.deepslateMaxY = b.comment("Highest Y of the deepslate variant.").translation(t + "deepslateMaxY")
                    .defineInRange("deepslateMaxY", deepslateMaxY, -64, 320);
            b.pop();
        }
    }

    public enum StructureFrequency {
        DISABLED,
        RARE,
        NORMAL,
        COMMON
    }
}
