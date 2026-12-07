package com.crazyalloy.revival.alloy;

import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.ArmorType;

/**
 * The four Alloy Armor pieces. Section {@code i} is the letter {@code 'A' + i} of the piece's Alloy Table pattern and
 * region {@code i} of its look (icon and worn armor). "Left" and "right" are always as seen from the front: the left of
 * the recipe grid is the left of the inventory icon and the wearer's right side.
 */
public enum AlloyPiece {
    HELMET(ArmorType.HELMET, List.of("top_left", "top_center", "top_right", "side_left", "side_right")),
    CHESTPLATE(ArmorType.CHESTPLATE, List.of("shoulder_left", "shoulder_right", "chest", "abdomen", "waist")),
    LEGGINGS(ArmorType.LEGGINGS, List.of("thigh_left", "waist", "thigh_right", "shin_left", "shin_right")),
    BOOTS(ArmorType.BOOTS, List.of("shaft_left", "shaft_right", "foot_left", "foot_right"));

    private final ArmorType armorType;
    private final List<String> regions;

    AlloyPiece(ArmorType armorType, List<String> regions) {
        this.armorType = armorType;
        this.regions = regions;
    }

    public ArmorType armorType() {
        return armorType;
    }

    public EquipmentSlot slot() {
        return armorType.getSlot();
    }

    public int sections() {
        return regions.size();
    }

    /** Name of a region, for translation keys {@code alloy_armor.crazyalloy_revival.region.<name>}. */
    public String region(int section) {
        return regions.get(section);
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public static AlloyPiece of(ArmorType type) {
        for (AlloyPiece piece : values()) {
            if (piece.armorType == type) {
                return piece;
            }
        }
        throw new IllegalArgumentException("No alloy piece for " + type);
    }
}
