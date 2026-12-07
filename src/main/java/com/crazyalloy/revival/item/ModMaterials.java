package com.crazyalloy.revival.item;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModTags;
import java.util.EnumMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Util;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Tourmaline sits between iron and diamond: iron-tier mining level, more durable than iron,
 * and the most enchantable of the mid-tier materials (it is a gem).
 *
 * <pre>
 *              durability  speed  dmg bonus  enchant
 * iron            250       6.0     2.0        14
 * tourmaline      600       7.0     2.5        18
 * diamond        1561       8.0     3.0        10
 * </pre>
 */
public final class ModMaterials {
    public static final ToolMaterial TOURMALINE_TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 600, 7.0F, 2.5F, 18, ModTags.Items.TOURMALINE_REPAIR);

    public static final ResourceKey<EquipmentAsset> TOURMALINE_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, CrazyAlloyRevival.id("tourmaline"));

    /** Armor points 2/5/7/2 (iron 2/5/6/2, diamond 3/6/8/3), toughness 1, durability factor 22. */
    public static final ArmorMaterial TOURMALINE_ARMOR = new ArmorMaterial(22, Util.make(new EnumMap<>(ArmorType.class), map -> {
        map.put(ArmorType.BOOTS, 2);
        map.put(ArmorType.LEGGINGS, 5);
        map.put(ArmorType.CHESTPLATE, 7);
        map.put(ArmorType.HELMET, 2);
        map.put(ArmorType.BODY, 6);
    }), 18, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F, ModTags.Items.TOURMALINE_REPAIR, TOURMALINE_ASSET);

    public static final ResourceKey<EquipmentAsset> CLOUD_LINED_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, CrazyAlloyRevival.id("cloud_lined"));

    /**
     * Cloud-Lined Boots (0.9.0): iron boots lined with Cloud Fiber and braced with Cobalt. Armor like iron boots (2), a
     * little less durable (factor 13); the lining softens falls (see CommonEvents#onLivingFall). Repaired with Cloud Fiber.
     */
    public static final ArmorMaterial CLOUD_LINED_ARMOR = new ArmorMaterial(13, Util.make(new EnumMap<>(ArmorType.class), map -> {
        map.put(ArmorType.BOOTS, 2);
        map.put(ArmorType.LEGGINGS, 5);
        map.put(ArmorType.CHESTPLATE, 6);
        map.put(ArmorType.HELMET, 2);
        map.put(ArmorType.BODY, 5);
    }), 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, ModTags.Items.CLOUD_FIBER_REPAIR, CLOUD_LINED_ASSET);

    /** Brown Sugar Sword: brittle (110 uses, like the original) but hits hard enough to knock enemies back. */
    public static final ToolMaterial BROWN_SUGAR_TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 110, 4.0F, 1.0F, 10, ModTags.Items.BROWN_SUGAR_REPAIR);

    /**
     * Mushroom Sword (Mushroom Depths loot): iron-tier, a little more durable than iron (350 uses), repaired with
     * mushrooms.
     */
    public static final ToolMaterial MUSHROOM_TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 350, 6.0F, 2.0F, 16, ModTags.Items.MUSHROOM_REPAIR);

    /**
     * Alloy Picker (Alloy Table): iron-tier for ordinary blocks, and the only pickaxe that mines the special materials
     * (block tag crazyalloy_revival:needs_alloy_tool: Jade and Tourmaline ores). Revival numbers: 750 uses, speed 6.5,
     * repaired with Cobalt or Lead Ingots.
     */
    public static final ToolMaterial ALLOY_TOOL = new ToolMaterial(
            ModTags.Blocks.INCORRECT_FOR_ALLOY_TOOL, 750, 6.5F, 2.5F, 14, ModTags.Items.ALLOY_REPAIR);

    /**
     * Jade tools (1.0.0, revival numbers: André's text leaves them open). Same shapes as Tourmaline, own values: iron-tier
     * blocks, quicker to mine with (speed 8.5) and a little more durable (750); no special effect (Jade's own effect in
     * gear belongs to the future combined-effects work, not implemented).
     */
    public static final ToolMaterial JADE_TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 750, 8.5F, 2.5F, 20, ModTags.Items.JADE_REPAIR);

    public static final ResourceKey<EquipmentAsset> JADE_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, CrazyAlloyRevival.id("jade"));

    /** Jade armor (revival numbers): 2/5/6/2 like iron, toughness 0.5, durability factor 20, very enchantable (20). */
    public static final ArmorMaterial JADE_ARMOR = new ArmorMaterial(20, Util.make(new EnumMap<>(ArmorType.class), map -> {
        map.put(ArmorType.BOOTS, 2);
        map.put(ArmorType.LEGGINGS, 5);
        map.put(ArmorType.CHESTPLATE, 6);
        map.put(ArmorType.HELMET, 2);
        map.put(ArmorType.BODY, 5);
    }), 20, SoundEvents.ARMOR_EQUIP_IRON, 0.5F, 0.0F, ModTags.Items.JADE_REPAIR, JADE_ASSET);

    public static final ResourceKey<EquipmentAsset> MINER_HAT_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, CrazyAlloyRevival.id("miner_hat"));

    /** Miner's Hat (revival numbers): a helmet with 1 armor point, leather-like durability (factor 10), mended with Leather. */
    public static final ArmorMaterial MINER_HAT_ARMOR = new ArmorMaterial(10, Util.make(new EnumMap<>(ArmorType.class), map -> {
        map.put(ArmorType.BOOTS, 1);
        map.put(ArmorType.LEGGINGS, 1);
        map.put(ArmorType.CHESTPLATE, 1);
        map.put(ArmorType.HELMET, 1);
        map.put(ArmorType.BODY, 1);
    }), 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, ModTags.Items.MINER_HAT_REPAIR, MINER_HAT_ASSET);

    /**
     * Gingerbread Longsword and Cannon (Gingerbread King drops). The longsword's 15 damage is André's; it gets its damage
     * from the item itself, so the material adds none. Revival numbers: 900 uses, mended with Gingerbread.
     */
    public static final ToolMaterial GINGERBREAD_TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 900, 4.0F, 0.0F, 14, ModTags.Items.GINGERBREAD_REPAIR);

    public static final ResourceKey<EquipmentAsset> ALLOY_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, CrazyAlloyRevival.id("alloy"));

    /**
     * Nexite as an armor material (1.0.0, PROPOSED numbers: Nexite has no armor piece of its own). Used only as one of
     * the materials averaged by Alloy Armor: 2/6/5/2 like Jade, toughness 1.5 (the tech crystal is the hardest of the
     * three), durability factor 21 (between Jade 20 and Tourmaline 22), enchantability 16.
     */
    public static final ArmorMaterial NEXITE_ARMOR = new ArmorMaterial(21, Util.make(new EnumMap<>(ArmorType.class), map -> {
        map.put(ArmorType.BOOTS, 2);
        map.put(ArmorType.LEGGINGS, 5);
        map.put(ArmorType.CHESTPLATE, 6);
        map.put(ArmorType.HELMET, 2);
        map.put(ArmorType.BODY, 5);
    }), 16, SoundEvents.ARMOR_EQUIP_IRON, 1.5F, 0.0F, ModTags.Items.ALLOY_ARMOR_REPAIR, ALLOY_ASSET);

    private ModMaterials() {}
}
