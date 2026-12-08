package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    public static final class Items {
        public static final TagKey<Item> BROWN_SUGAR_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("brown_sugar_repair_materials"));
        /** Heals and breeds Jelly Bunnies. */
        public static final TagKey<Item> JELLY_BUNNY_FOOD = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("jelly_bunny_food"));
        /** 1.0.0 Aero Gardens: treats that win an Aero Dolphin's trust (fish and Bubble Bloom). */
        public static final TagKey<Item> AERO_DOLPHIN_FOOD = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("aero_dolphin_food"));
        public static final TagKey<Item> MUSHROOM_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("mushroom_repair_materials"));
        public static final TagKey<Item> TOURMALINE_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("tourmaline_repair_materials"));
        public static final TagKey<Item> CLOUD_FIBER_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("cloud_fiber_repair_materials"));
        /** Heals and breeds Candy Tube Dogs. */
        public static final TagKey<Item> CANDY_TUBE_DOG_FOOD = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("candy_tube_dog_food"));
        /** Sweets that Candy Tube Dogs sniff out when dropped on the ground. */
        public static final TagKey<Item> SWEETS = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("sweets"));
        /** What the Ice Cream Machine makes. */
        public static final TagKey<Item> ICE_CREAMS = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("ice_creams"));

        /** Repairs the Alloy Picker: Cobalt and Lead Ingots. */
        public static final TagKey<Item> ALLOY_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("alloy_repair_materials"));

        /** 1.0.0: repairs Jade tools and armor (Jade). */
        /** Alloy Armor is mended with any of its materials (Jade, Tourmaline, Nexite Crystal). */
        public static final TagKey<Item> ALLOY_ARMOR_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("alloy_armor_repair_materials"));
        public static final TagKey<Item> JADE_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("jade_repair_materials"));
        /** 1.0.0: repairs the Miner's Hat (Leather). */
        public static final TagKey<Item> MINER_HAT_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("miner_hat_repair_materials"));
        /** 1.0.0: repairs the Gingerbread Longsword and Cannon (Gingerbread). */
        public static final TagKey<Item> GINGERBREAD_REPAIR = TagKey.create(Registries.ITEM, CrazyAlloyRevival.id("gingerbread_repair_materials"));

        private Items() {}
    }

    public static final class Blocks {
        /** Jelly Bean Fields ground; jumping off these bounces you higher. */
        public static final TagKey<Block> JELLY_BEAN_BLOCKS = TagKey.create(Registries.BLOCK, CrazyAlloyRevival.id("jelly_bean_blocks"));
        public static final TagKey<Block> SWEET_GROUND = TagKey.create(Registries.BLOCK, CrazyAlloyRevival.id("sweet_ground"));

        /** Special materials only the Alloy Picker can mine (Jade and Tourmaline ores); in every vanilla incorrect_for_*_tool tag. */
        public static final TagKey<Block> NEEDS_ALLOY_TOOL = TagKey.create(Registries.BLOCK, CrazyAlloyRevival.id("needs_alloy_tool"));
        /** What the Alloy Picker cannot harvest (diamond-tier and netherite-tier blocks). */
        public static final TagKey<Block> INCORRECT_FOR_ALLOY_TOOL = TagKey.create(Registries.BLOCK, CrazyAlloyRevival.id("incorrect_for_alloy_tool"));

        /** The mod's scrap heaps (Scrap Pile, Circuit Scrap, Cable Scrap): what Scrap Crabs rummage in and Scrap Compactors collect. */
        public static final TagKey<Block> SCRAP_HEAPS = TagKey.create(Registries.BLOCK, CrazyAlloyRevival.id("scrap_heaps"));

        private Blocks() {}
    }

    public static final class Entities {
        /** Creatures Trolls hunt on sight: the Shadow Eye and the Shadow Wanderer (optional entries until they exist). */
        public static final TagKey<net.minecraft.world.entity.EntityType<?>> TROLL_ENEMIES =
                TagKey.create(Registries.ENTITY_TYPE, CrazyAlloyRevival.id("troll_enemies"));

        private Entities() {}
    }

    private ModTags() {}

    public static final class Fluids {
        /** Coolant (1.0.0), source and flowing. */
        public static final TagKey<net.minecraft.world.level.material.Fluid> COOLANT = TagKey.create(Registries.FLUID, CrazyAlloyRevival.id("coolant"));

        private Fluids() {}
    }
}
