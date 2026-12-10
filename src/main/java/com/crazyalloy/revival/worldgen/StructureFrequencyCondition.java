package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.config.RevivalConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Data pack load condition: true when the configured frequency of {@code structure} equals {@code frequency}.
 * Each frequency has its own structure set file, so exactly one of them loads per structure.
 */
public record StructureFrequencyCondition(RevivalConfig.StructureFrequency frequency, String structure) implements ICondition {
    private static final Codec<RevivalConfig.StructureFrequency> FREQUENCY = Codec.STRING
            .xmap(s -> RevivalConfig.StructureFrequency.valueOf(s.toUpperCase(Locale.ROOT)), f -> f.name().toLowerCase(Locale.ROOT));
    public static final MapCodec<StructureFrequencyCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            FREQUENCY.fieldOf("frequency").forGetter(StructureFrequencyCondition::frequency),
            Codec.STRING.optionalFieldOf("structure", "cookie_hut").forGetter(StructureFrequencyCondition::structure)
    ).apply(i, StructureFrequencyCondition::new));

    @Override
    public boolean test(IContext context) {
        var setting = switch (structure) {
            case "gingerbread_tower" -> RevivalConfig.GINGERBREAD_TOWER_FREQUENCY;
            case "gingerbread_fortress" -> RevivalConfig.GINGERBREAD_FORTRESS_FREQUENCY;
            case "ice_cream_truck" -> RevivalConfig.ICE_CREAM_TRUCK_FREQUENCY;
            case "ice_cream_nest" -> RevivalConfig.ICE_CREAM_NEST_FREQUENCY;
            case "bank" -> RevivalConfig.BANK_FREQUENCY;
            case "wizard_tower" -> RevivalConfig.WIZARD_TOWER_FREQUENCY;
            case "dwarf_hut" -> RevivalConfig.DWARF_HUT_FREQUENCY;
            case "mushroom_outpost" -> RevivalConfig.MUSHROOM_OUTPOST_FREQUENCY;
            case "mushroom_base" -> RevivalConfig.MUSHROOM_BASE_FREQUENCY;
            case "cloud_arena" -> RevivalConfig.CLOUD_ARENA_FREQUENCY;
            case "champion_arena" -> RevivalConfig.CHAMPION_ARENA_FREQUENCY;
            case "cloud_king_castle" -> RevivalConfig.CLOUD_KING_CASTLE_FREQUENCY;
            case "casino" -> RevivalConfig.CASINO_FREQUENCY;
            case "service_outpost" -> RevivalConfig.SERVICE_OUTPOST_FREQUENCY;
            case "signal_tower" -> RevivalConfig.SIGNAL_TOWER_FREQUENCY;
            case "utility_access" -> RevivalConfig.UTILITY_ACCESS_FREQUENCY;
            case "scrap_depot" -> RevivalConfig.SCRAP_DEPOT_FREQUENCY;
            case "coolant_reservoir" -> RevivalConfig.COOLANT_RESERVOIR_FREQUENCY;
            case "buried_section" -> RevivalConfig.BURIED_SECTION_FREQUENCY;
            case "abandoned_company" -> RevivalConfig.ABANDONED_COMPANY_FREQUENCY;
            case "glass_garden" -> RevivalConfig.GLASS_GARDEN_FREQUENCY;
            case "aquarium_tower" -> RevivalConfig.AQUARIUM_TOWER_FREQUENCY;
            case "fragmented_archive" -> RevivalConfig.FRAGMENTED_ARCHIVE_FREQUENCY;
            case "quarantine_spire" -> RevivalConfig.QUARANTINE_SPIRE_FREQUENCY;
            case "corrupted_ruin" -> RevivalConfig.CORRUPTED_RUIN_FREQUENCY;
            case "ogre_house" -> RevivalConfig.OGRE_HOUSE_FREQUENCY;
            case "dwarven_base" -> RevivalConfig.DWARVEN_BASE_FREQUENCY;
            default -> RevivalConfig.COOKIE_HUT_FREQUENCY;
        };
        return setting.get() == frequency;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
