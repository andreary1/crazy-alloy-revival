package com.crazyalloy.revival.royal;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModItems;
import java.util.EnumMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.registries.DeferredItem;

/** Items of the Cloud King's court (1.0.0 part 7), shown at the end of the Enchanted tab after the Cloud Dimension. */
public final class RoyalItems {
    private RoyalItems() {}

    public static void init() {
    }

    /** Repairs the Royal Cloud Scepter. */
    public static final TagKey<Item> SCEPTER_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("royal_scepter_repair_materials"));

    /**
     * The scepter as a tool material (revival numbers): 900 uses, mended with Condensed Cloud Stone. Its damage comes
     * from the item (1 + 10 = 11, the slowest swing of the mod's weapons).
     */
    public static final ToolMaterial SCEPTER_TOOL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 900, 6.0F, 0.0F, 18, SCEPTER_REPAIR);

    public static final ResourceKey<EquipmentAsset> CROWN_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, CrazyAlloyRevival.id("cloud_king_crown"));
    /** The Cloud King's crown as a helmet: gold-like durability, 3 armor and a little toughness (revival numbers). */
    public static final ArmorMaterial CROWN_ARMOR = new ArmorMaterial(15, Util.make(new EnumMap<>(ArmorType.class), map -> {
        map.put(ArmorType.BOOTS, 1);
        map.put(ArmorType.LEGGINGS, 1);
        map.put(ArmorType.CHESTPLATE, 1);
        map.put(ArmorType.HELMET, 3);
        map.put(ArmorType.BODY, 1);
    }), 25, SoundEvents.ARMOR_EQUIP_GOLD, 1.0F, 0.0F, ItemTags.REPAIRS_GOLD_ARMOR, CROWN_ASSET);

    /** The Cloud King's reward: a heavy scepter with a pressure wave (hold right click, then release). */
    public static final DeferredItem<RoyalCloudScepterItem> ROYAL_CLOUD_SCEPTER = tab(ModItems.ITEMS.registerItem("royal_cloud_scepter",
            RoyalCloudScepterItem::new, p -> p.sword(SCEPTER_TOOL, 10.0F, -3.2F).rarity(Rarity.EPIC)));
    /** The cloud stone of the King's scepter: crafts a new Royal Cloud Scepter and repairs one. */
    public static final DeferredItem<Item> CONDENSED_CLOUD_STONE = tab(ModItems.ITEMS.registerSimpleItem("condensed_cloud_stone", p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<Item> CLOUD_KING_CROWN = tab(ModItems.ITEMS.registerItem("cloud_king_crown", Item::new,
            p -> p.humanoidArmor(CROWN_ARMOR, ArmorType.HELMET).rarity(Rarity.EPIC)));
    public static final DeferredItem<SpawnEggItem> CLOUD_KING_SPAWN_EGG = tab(ModItems.ITEMS.registerItem("cloud_king_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(RoyalEntities.CLOUD_KING.get()))));
    public static final DeferredItem<SpawnEggItem> ROYAL_GIANT_SPAWN_EGG = tab(ModItems.ITEMS.registerItem("royal_giant_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(RoyalEntities.ROYAL_GIANT.get()))));

    /** The look of the King's thrown cloud mass (not in the tab). */
    public static final DeferredItem<Item> CLOUD_MASS = ModItems.ITEMS.registerSimpleItem("cloud_mass");

    private static <I extends Item> DeferredItem<I> tab(DeferredItem<I> item) {
        ModItems.ENCHANTED_TAB_ORDER.add(item);
        return item;
    }
}
