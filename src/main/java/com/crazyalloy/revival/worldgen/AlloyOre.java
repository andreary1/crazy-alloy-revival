package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.config.RevivalConfig;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/**
 * The ores of the Alloy System (0.8.0). Cobalt, Chromite and Lead are the conventional metals of the Overworld (each in
 * its own biomes); Tourmaline (Candy Cave) and Jade (Mushroom Depths) are the special materials that only the Alloy
 * Picker can mine. Where and how much each one generates comes from {@link RevivalConfig}.
 */
public enum AlloyOre implements StringRepresentable {
    COBALT("cobalt"),
    CHROMITE("chromite"),
    LEAD("lead"),
    TOURMALINE("tourmaline"),
    JADE("jade"),
    /** Nexite (1.0.0): the tech ore of the Scrap Caverns; provisional name. */
    NEXITE("nexite");

    public static final Codec<AlloyOre> CODEC = StringRepresentable.fromEnum(AlloyOre::values);

    private final String name;

    AlloyOre(String name) {
        this.name = name;
    }

    public RevivalConfig.OreSettings settings() {
        return switch (this) {
            case COBALT -> RevivalConfig.COBALT_ORE;
            case CHROMITE -> RevivalConfig.CHROMITE_ORE;
            case LEAD -> RevivalConfig.LEAD_ORE;
            case TOURMALINE -> RevivalConfig.TOURMALINE_ORE;
            case JADE -> RevivalConfig.JADE_ORE;
            case NEXITE -> RevivalConfig.NEXITE_ORE;
        };
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** Which rock an ore feature places its ore in. */
    public enum Variant implements StringRepresentable {
        STONE("stone"),
        DEEPSLATE("deepslate");

        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);

        private final String name;

        Variant(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
