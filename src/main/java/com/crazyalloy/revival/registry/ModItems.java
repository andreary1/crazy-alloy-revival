package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.item.Ak47Item;
import com.crazyalloy.revival.item.BrownSugarBrickItem;
import com.crazyalloy.revival.item.BrownSugarSwordItem;
import com.crazyalloy.revival.item.IceCreamAmuletItem;
import com.crazyalloy.revival.item.JellyBazookaItem;
import com.crazyalloy.revival.item.ModFoods;
import com.crazyalloy.revival.item.ModMaterials;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CrazyAlloyRevival.MOD_ID);
    /** Creative tab order. */
    public static final List<DeferredItem<? extends Item>> TAB_ORDER = new ArrayList<>();
    /** Order of the Overworld tab: content not tied to a candy biome or dimension (the Bank, stage 7). */
    public static final List<DeferredItem<? extends Item>> OVERWORLD_TAB_ORDER = new ArrayList<>();
    public static final List<DeferredItem<com.crazyalloy.revival.alloy.AlloyArmorItem>> ALLOY_ARMOR = new ArrayList<>();
    /** Order of the Tech tab: Techville and the technological saga (1.0.0). */
    public static final List<DeferredItem<? extends Item>> TECH_TAB_ORDER = new ArrayList<>();
    /** Order of the Enchanted tab: the Mystic Grove and its creatures (stage 8). */
    public static final List<DeferredItem<? extends Item>> ENCHANTED_TAB_ORDER = new ArrayList<>();

    // --- Block items (same order as the creative tab) -------------------------------------
    public static final DeferredItem<?> CHOCOLATE_GRASS_BLOCK = block(ModBlocks.CHOCOLATE_GRASS_BLOCK);
    public static final DeferredItem<?> CHOCOLATE_SOIL = block(ModBlocks.CHOCOLATE_SOIL);
    public static final DeferredItem<?> SWEETWOOD_LOG = block(ModBlocks.SWEETWOOD_LOG);
    public static final DeferredItem<?> SWEETWOOD_PLANKS = block(ModBlocks.SWEETWOOD_PLANKS);
    public static final DeferredItem<?> COTTON_CANDY_LEAVES = block(ModBlocks.COTTON_CANDY_LEAVES);
    public static final DeferredItem<?> SWEETWOOD_STAIRS = block(ModBlocks.SWEETWOOD_STAIRS);
    public static final DeferredItem<?> SWEETWOOD_SLAB = block(ModBlocks.SWEETWOOD_SLAB);
    public static final DeferredItem<?> SWEETWOOD_FENCE = block(ModBlocks.SWEETWOOD_FENCE);
    public static final DeferredItem<?> SWEETWOOD_FENCE_GATE = block(ModBlocks.SWEETWOOD_FENCE_GATE);
    public static final DeferredItem<?> SWEETWOOD_DOOR = tab(ITEMS.registerItem("sweetwood_door",
            p -> new DoubleHighBlockItem(ModBlocks.SWEETWOOD_DOOR.get(), p), p -> p.useBlockDescriptionPrefix()));
    public static final DeferredItem<?> SWEETWOOD_BUTTON = block(ModBlocks.SWEETWOOD_BUTTON);
    public static final DeferredItem<?> SWEETWOOD_PRESSURE_PLATE = block(ModBlocks.SWEETWOOD_PRESSURE_PLATE);
    public static final DeferredItem<?> SWEETWOOD_SAPLING = block(ModBlocks.SWEETWOOD_SAPLING);
    public static final DeferredItem<?> LOLLIPOP_FLOWER = block(ModBlocks.LOLLIPOP_FLOWER);
    public static final DeferredItem<?> RED_LICORICE_PLANT = block(ModBlocks.RED_LICORICE_PLANT);
    public static final DeferredItem<?> GINGERBREAD_BLOCK = block(ModBlocks.GINGERBREAD_BLOCK);
    public static final DeferredItem<?> FROSTED_GINGERBREAD_BLOCK = block(ModBlocks.FROSTED_GINGERBREAD_BLOCK);
    public static final DeferredItem<?> GINGERBREAD_STAIRS = block(ModBlocks.GINGERBREAD_STAIRS);
    public static final DeferredItem<?> GINGERBREAD_SLAB = block(ModBlocks.GINGERBREAD_SLAB);
    public static final DeferredItem<?> GREEN_JELLY_BEAN_BLOCK = block(ModBlocks.GREEN_JELLY_BEAN_BLOCK);
    public static final DeferredItem<?> YELLOW_JELLY_BEAN_BLOCK = block(ModBlocks.YELLOW_JELLY_BEAN_BLOCK);
    public static final DeferredItem<?> RED_JELLY_BEAN_BLOCK = block(ModBlocks.RED_JELLY_BEAN_BLOCK);
    public static final DeferredItem<?> ORANGE_JELLY_BEAN_BLOCK = block(ModBlocks.ORANGE_JELLY_BEAN_BLOCK);
    public static final DeferredItem<?> PURPLE_JELLY_BEAN_BLOCK = block(ModBlocks.PURPLE_JELLY_BEAN_BLOCK);
    public static final DeferredItem<?> INFESTED_PURPLE_JELLY_BEAN_BLOCK = block(ModBlocks.INFESTED_PURPLE_JELLY_BEAN_BLOCK);
    public static final DeferredItem<?> CHOCOLATE_BLOCK = block(ModBlocks.CHOCOLATE_BLOCK);
    public static final DeferredItem<?> CHOCOLATE_BRICKS = block(ModBlocks.CHOCOLATE_BRICKS);
    public static final DeferredItem<?> CHOCOLATE_BRICK_STAIRS = block(ModBlocks.CHOCOLATE_BRICK_STAIRS);
    public static final DeferredItem<?> CHOCOLATE_BRICK_SLAB = block(ModBlocks.CHOCOLATE_BRICK_SLAB);
    public static final DeferredItem<?> CHOCOLATE_BRICK_WALL = block(ModBlocks.CHOCOLATE_BRICK_WALL);
    public static final DeferredItem<?> CHISELED_CHOCOLATE_BRICKS = block(ModBlocks.CHISELED_CHOCOLATE_BRICKS);
    public static final DeferredItem<?> TOURMALINE_ORE = block(ModBlocks.TOURMALINE_ORE);
    public static final DeferredItem<?> DEEPSLATE_TOURMALINE_ORE = block(ModBlocks.DEEPSLATE_TOURMALINE_ORE);
    public static final DeferredItem<?> TOURMALINE_BLOCK = block(ModBlocks.TOURMALINE_BLOCK);
    public static final DeferredItem<?> CHOCOLATE_FACTORY = block(ModBlocks.CHOCOLATE_FACTORY);
    public static final DeferredItem<?> ICE_CREAM_MACHINE = block(ModBlocks.ICE_CREAM_MACHINE);
    public static final DeferredItem<?> PINK_CANDY_ROCK = block(ModBlocks.PINK_CANDY_ROCK);
    public static final DeferredItem<?> PURPLE_CANDY_ROCK = block(ModBlocks.PURPLE_CANDY_ROCK);
    public static final DeferredItem<?> SUGAR_CRYSTAL = block(ModBlocks.SUGAR_CRYSTAL);
    public static final DeferredItem<?> VANILLA_ICE_CREAM_BLOCK = block(ModBlocks.VANILLA_ICE_CREAM_BLOCK);
    public static final DeferredItem<?> CHOCOLATE_ICE_CREAM_BLOCK = block(ModBlocks.CHOCOLATE_ICE_CREAM_BLOCK);
    public static final DeferredItem<?> STRAWBERRY_ICE_CREAM_BLOCK = block(ModBlocks.STRAWBERRY_ICE_CREAM_BLOCK);
    public static final DeferredItem<?> MINT_ICE_CREAM_BLOCK = block(ModBlocks.MINT_ICE_CREAM_BLOCK);
    public static final DeferredItem<?> ICE_CREAM_DRAGON_EGG = tab(ITEMS.registerSimpleBlockItem(ModBlocks.ICE_CREAM_DRAGON_EGG, p -> p.rarity(Rarity.EPIC)));

    // --- Ingredients ----------------------------------------------------------------------
    public static final DeferredItem<Item> TOURMALINE = simple("tourmaline");
    public static final DeferredItem<Item> COCOA_POWDER = simple("cocoa_powder");
    public static final DeferredItem<Item> CANDY_TUBE = simple("candy_tube");
    public static final DeferredItem<BrownSugarBrickItem> BROWN_SUGAR_BRICK = tab(ITEMS.registerItem("brown_sugar_brick", BrownSugarBrickItem::new, p -> p.stacksTo(16)));
    public static final DeferredItem<Item> DEAD_JELLY_SNAKE = simple("dead_jelly_snake");
    public static final DeferredItem<BucketItem> MELTED_CHOCOLATE_BUCKET = tab(ITEMS.registerItem("melted_chocolate_bucket",
            p -> new BucketItem(ModFluids.MELTED_CHOCOLATE.get(), p), p -> p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<BucketItem> BUBBALOO_BUCKET = tab(ITEMS.registerItem("bubbaloo_bucket",
            p -> new BucketItem(ModFluids.BUBBALOO.get(), p), p -> p.craftRemainder(Items.BUCKET).stacksTo(1)));

    // --- Food -----------------------------------------------------------------------------
    public static final DeferredItem<Item> CHOCOLATE_BAR = food("chocolate_bar", ModFoods.CHOCOLATE_BAR, ModFoods.CHOCOLATE_BAR_CONSUMABLE);
    public static final DeferredItem<Item> MILK_CHOCOLATE = food("milk_chocolate", ModFoods.MILK_CHOCOLATE, ModFoods.MILK_CHOCOLATE_CONSUMABLE);
    public static final DeferredItem<Item> LOLLIPOP = food("lollipop", ModFoods.LOLLIPOP, ModFoods.LOLLIPOP_CONSUMABLE);
    public static final DeferredItem<Item> COTTON_CANDY = food("cotton_candy", ModFoods.COTTON_CANDY, ModFoods.COTTON_CANDY_CONSUMABLE);
    public static final DeferredItem<Item> GRAPE = food("grape", ModFoods.GRAPE, ModFoods.GRAPE_CONSUMABLE);
    public static final DeferredItem<Item> RED_LICORICE = food("red_licorice", ModFoods.RED_LICORICE, ModFoods.RED_LICORICE_CONSUMABLE);
    public static final DeferredItem<Item> COOKED_LICORICE = food("cooked_licorice", ModFoods.COOKED_LICORICE, ModFoods.COOKED_LICORICE_CONSUMABLE);
    public static final DeferredItem<Item> GINGERBREAD = food("gingerbread", ModFoods.GINGERBREAD, ModFoods.GINGERBREAD_CONSUMABLE);
    public static final DeferredItem<Item> GUMDROP = food("gumdrop", ModFoods.GUMDROP, ModFoods.GUMDROP_CONSUMABLE);
    public static final DeferredItem<Item> ROLL_CAKE = food("roll_cake", ModFoods.ROLL_CAKE, ModFoods.ROLL_CAKE_CONSUMABLE);
    public static final DeferredItem<Item> JELLY_BEANS = food("jelly_beans", ModFoods.JELLY_BEANS, ModFoods.JELLY_BEANS_CONSUMABLE);
    public static final DeferredItem<Item> WAFER_CONE = food("wafer_cone", ModFoods.WAFER_CONE, ModFoods.WAFER_CONE_CONSUMABLE);
    public static final DeferredItem<Item> VANILLA_ICE_CREAM = food("vanilla_ice_cream", ModFoods.VANILLA_ICE_CREAM, ModFoods.VANILLA_ICE_CREAM_CONSUMABLE);
    public static final DeferredItem<Item> STRAWBERRY_ICE_CREAM = food("strawberry_ice_cream", ModFoods.STRAWBERRY_ICE_CREAM, ModFoods.STRAWBERRY_ICE_CREAM_CONSUMABLE);
    public static final DeferredItem<Item> CHOCOLATE_ICE_CREAM = food("chocolate_ice_cream", ModFoods.CHOCOLATE_ICE_CREAM, ModFoods.CHOCOLATE_ICE_CREAM_CONSUMABLE);
    public static final DeferredItem<Item> MINT_ICE_CREAM = food("mint_ice_cream", ModFoods.MINT_ICE_CREAM, ModFoods.MINT_ICE_CREAM_CONSUMABLE);
    public static final DeferredItem<Item> ULTIMATE_ICE_CREAM = tab(ITEMS.registerSimpleItem("ultimate_ice_cream", p -> p.food(ModFoods.ULTIMATE_ICE_CREAM)
            .component(DataComponents.CONSUMABLE, ModFoods.ULTIMATE_ICE_CREAM_CONSUMABLE).rarity(Rarity.RARE)));
    /** Opens the portal to the Ice Cream Dimension (stage 6). Sold by the Ice Cream Vendor at level 5. */
    public static final DeferredItem<IceCreamAmuletItem> ICE_CREAM_AMULET = tab(ITEMS.registerItem("ice_cream_amulet", IceCreamAmuletItem::new,
            p -> p.stacksTo(1).rarity(Rarity.EPIC)));

    // --- Candy weapons and gear ------------------------------------------------------------
    public static final DeferredItem<BrownSugarSwordItem> BROWN_SUGAR_SWORD = tab(ITEMS.registerItem("brown_sugar_sword",
            BrownSugarSwordItem::new, p -> p.sword(ModMaterials.BROWN_SUGAR_TOOL, 3.0F, -2.4F)));
    public static final DeferredItem<JellyBazookaItem> JELLY_BAZOOKA = tab(ITEMS.registerItem("jelly_bazooka",
            JellyBazookaItem::new, p -> p.durability(250)));

    // --- Tourmaline equipment -------------------------------------------------------------
    public static final DeferredItem<Item> TOURMALINE_SWORD = tab(ITEMS.registerItem("tourmaline_sword",
            Item::new, p -> p.sword(ModMaterials.TOURMALINE_TOOL, 3.0F, -2.4F)));
    public static final DeferredItem<Item> TOURMALINE_PICKAXE = tab(ITEMS.registerItem("tourmaline_pickaxe",
            Item::new, p -> p.pickaxe(ModMaterials.TOURMALINE_TOOL, 1.0F, -2.8F)));
    public static final DeferredItem<AxeItem> TOURMALINE_AXE = tab(ITEMS.registerItem("tourmaline_axe",
            p -> new AxeItem(ModMaterials.TOURMALINE_TOOL, 5.5F, -3.05F, p)));
    public static final DeferredItem<ShovelItem> TOURMALINE_SHOVEL = tab(ITEMS.registerItem("tourmaline_shovel",
            p -> new ShovelItem(ModMaterials.TOURMALINE_TOOL, 1.5F, -3.0F, p)));
    public static final DeferredItem<HoeItem> TOURMALINE_HOE = tab(ITEMS.registerItem("tourmaline_hoe",
            p -> new HoeItem(ModMaterials.TOURMALINE_TOOL, -2.5F, -0.5F, p)));
    public static final DeferredItem<Item> TOURMALINE_HELMET = armor("tourmaline_helmet", ArmorType.HELMET);
    public static final DeferredItem<Item> TOURMALINE_CHESTPLATE = armor("tourmaline_chestplate", ArmorType.CHESTPLATE);
    public static final DeferredItem<Item> TOURMALINE_LEGGINGS = armor("tourmaline_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<Item> TOURMALINE_BOOTS = armor("tourmaline_boots", ArmorType.BOOTS);

    // --- Spawn eggs -----------------------------------------------------------------------
    public static final DeferredItem<SpawnEggItem> CANDY_TUBE_DOG_SPAWN_EGG = tab(ITEMS.registerItem("candy_tube_dog_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.CANDY_TUBE_DOG.get()))));
    public static final DeferredItem<SpawnEggItem> LOLLIPOP_GUY_SPAWN_EGG = tab(ITEMS.registerItem("lollipop_guy_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.LOLLIPOP_GUY.get()))));
    public static final DeferredItem<SpawnEggItem> GRAPE_SPIDER_SPAWN_EGG = tab(ITEMS.registerItem("grape_spider_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.GRAPE_SPIDER.get()))));

    public static final DeferredItem<SpawnEggItem> BROWN_SUGAR_RHINO_SPAWN_EGG = egg("brown_sugar_rhino", ModEntities.BROWN_SUGAR_RHINO);
    public static final DeferredItem<SpawnEggItem> COTTON_CANDY_TORNADO_SPAWN_EGG = egg("cotton_candy_tornado", ModEntities.COTTON_CANDY_TORNADO);
    public static final DeferredItem<SpawnEggItem> BUBBLEGUM_SPAWN_EGG = egg("bubblegum", ModEntities.BUBBLEGUM);
    public static final DeferredItem<SpawnEggItem> GINGERBREAD_WARRIOR_SPAWN_EGG = egg("gingerbread_warrior", ModEntities.GINGERBREAD_WARRIOR);
    public static final DeferredItem<SpawnEggItem> GINGERBREAD_SOLDIER_SPAWN_EGG = egg("gingerbread_soldier", ModEntities.GINGERBREAD_SOLDIER);
    public static final DeferredItem<SpawnEggItem> JELLY_BUNNY_SPAWN_EGG = egg("jelly_bunny", ModEntities.JELLY_BUNNY);
    public static final DeferredItem<SpawnEggItem> JELLY_SNAKE_SPAWN_EGG = egg("jelly_snake", ModEntities.JELLY_SNAKE);
    public static final DeferredItem<SpawnEggItem> JELLY_SHARK_SPAWN_EGG = egg("jelly_shark", ModEntities.JELLY_SHARK);
    public static final DeferredItem<SpawnEggItem> ROLL_CAKE_MONSTER_SPAWN_EGG = egg("roll_cake_monster", ModEntities.ROLL_CAKE_MONSTER);
    public static final DeferredItem<SpawnEggItem> BUBBALOO_CREEPER_SPAWN_EGG = egg("bubbaloo_creeper", ModEntities.BUBBALOO_CREEPER);
    public static final DeferredItem<SpawnEggItem> GINGERBREAD_KING_SPAWN_EGG = egg("gingerbread_king", ModEntities.GINGERBREAD_KING);
    public static final DeferredItem<SpawnEggItem> ICE_CREAM_VENDOR_SPAWN_EGG = egg("ice_cream_vendor", ModEntities.ICE_CREAM_VENDOR);
    public static final DeferredItem<SpawnEggItem> IMPOSTOR_CAKE_SPAWN_EGG = egg("impostor_cake", ModEntities.IMPOSTOR_CAKE);
    public static final DeferredItem<SpawnEggItem> ICE_CREAM_ZOMBIE_SPAWN_EGG = egg("ice_cream_zombie", ModEntities.ICE_CREAM_ZOMBIE);
    public static final DeferredItem<SpawnEggItem> ICE_CREAM_BEAST_SPAWN_EGG = egg("ice_cream_beast", ModEntities.ICE_CREAM_BEAST);
    public static final DeferredItem<SpawnEggItem> ICE_CREAM_GARGOYLE_SPAWN_EGG = egg("ice_cream_gargoyle", ModEntities.ICE_CREAM_GARGOYLE);
    public static final DeferredItem<SpawnEggItem> LIVING_ICE_CREAM_SPAWN_EGG = egg("living_ice_cream", ModEntities.LIVING_ICE_CREAM);
    public static final DeferredItem<SpawnEggItem> ANGRY_ICE_CREAM_CONE_SPAWN_EGG = egg("angry_ice_cream_cone", ModEntities.ANGRY_ICE_CREAM_CONE);
    public static final DeferredItem<SpawnEggItem> ICE_CREAM_DRAGON_SPAWN_EGG = egg("ice_cream_dragon", ModEntities.ICE_CREAM_DRAGON);

    // --- Overworld tab: the Bank and the money economy (stage 7) -----------------------------
    public static final DeferredItem<?> MINERAL_CONVERTER = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.MINERAL_CONVERTER, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> MONEY = overworld(ITEMS.registerSimpleItem("money"));
    public static final DeferredItem<Item> COIN = overworld(ITEMS.registerSimpleItem("coin"));
    public static final DeferredItem<Ak47Item> AK47 = overworld(ITEMS.registerItem("ak47", Ak47Item::new, p -> p.durability(600).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> AK47_AMMO = overworld(ITEMS.registerSimpleItem("ak47_ammo"));
    public static final DeferredItem<SpawnEggItem> GUARD_DINOSAUR_SPAWN_EGG = overworld(ITEMS.registerItem("guard_dinosaur_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.GUARD_DINOSAUR.get()))));
    public static final DeferredItem<SpawnEggItem> SEGWAY_SPAWN_EGG = overworld(ITEMS.registerItem("segway_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.SEGWAY.get()))));

    // --- Overworld tab: the Alloy System (0.8.0) --------------------------------------------------
    public static final DeferredItem<?> ALLOY_TABLE = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.ALLOY_TABLE, p -> p.rarity(Rarity.UNCOMMON)));
    /** Made only at the Alloy Table; the one pickaxe that mines Jade and Tourmaline. */
    public static final DeferredItem<Item> ALLOY_PICKER = overworld(ITEMS.registerItem("alloy_picker",
            Item::new, p -> p.pickaxe(ModMaterials.ALLOY_TOOL, 1.0F, -2.8F).rarity(Rarity.RARE)));
    // Alloy Armor (1.0.0): one item per piece; the materials of each section are saved on the stack.
    public static final DeferredItem<com.crazyalloy.revival.alloy.AlloyArmorItem> ALLOY_HELMET = alloyArmor("alloy_helmet", com.crazyalloy.revival.alloy.AlloyPiece.HELMET);
    public static final DeferredItem<com.crazyalloy.revival.alloy.AlloyArmorItem> ALLOY_CHESTPLATE = alloyArmor("alloy_chestplate", com.crazyalloy.revival.alloy.AlloyPiece.CHESTPLATE);
    public static final DeferredItem<com.crazyalloy.revival.alloy.AlloyArmorItem> ALLOY_LEGGINGS = alloyArmor("alloy_leggings", com.crazyalloy.revival.alloy.AlloyPiece.LEGGINGS);
    public static final DeferredItem<com.crazyalloy.revival.alloy.AlloyArmorItem> ALLOY_BOOTS = alloyArmor("alloy_boots", com.crazyalloy.revival.alloy.AlloyPiece.BOOTS);
    public static final DeferredItem<?> COBALT_ORE = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.COBALT_ORE));
    public static final DeferredItem<?> DEEPSLATE_COBALT_ORE = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_COBALT_ORE));
    public static final DeferredItem<Item> RAW_COBALT = overworld(ITEMS.registerSimpleItem("raw_cobalt"));
    public static final DeferredItem<Item> COBALT_INGOT = overworld(ITEMS.registerSimpleItem("cobalt_ingot"));
    public static final DeferredItem<?> CHROMITE_ORE = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.CHROMITE_ORE));
    public static final DeferredItem<?> DEEPSLATE_CHROMITE_ORE = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_CHROMITE_ORE));
    public static final DeferredItem<Item> CHROMITE = overworld(ITEMS.registerSimpleItem("chromite"));
    public static final DeferredItem<?> LEAD_ORE = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.LEAD_ORE));
    public static final DeferredItem<?> DEEPSLATE_LEAD_ORE = overworld(ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_LEAD_ORE));
    public static final DeferredItem<Item> RAW_LEAD = overworld(ITEMS.registerSimpleItem("raw_lead"));
    public static final DeferredItem<Item> LEAD_INGOT = overworld(ITEMS.registerSimpleItem("lead_ingot"));

    // --- Enchanted tab: the Mystic Grove and its creatures (stage 8) ----------------------------
    public static final DeferredItem<?> MYSTIC_GRASS_BLOCK = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_GRASS_BLOCK));
    public static final DeferredItem<?> MYSTIC_DIRT = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_DIRT));
    public static final DeferredItem<?> MYSTIC_LOG = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_LOG));
    public static final DeferredItem<?> MYSTIC_PLANKS = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_PLANKS));
    public static final DeferredItem<?> MYSTIC_LEAVES = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_LEAVES));
    public static final DeferredItem<?> MYSTIC_SAPLING = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_SAPLING));
    public static final DeferredItem<?> PURPLE_MUSHROOM = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.PURPLE_MUSHROOM));
    public static final DeferredItem<?> BLUE_MUSHROOM = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.BLUE_MUSHROOM));
    public static final DeferredItem<?> MYSTIC_STAIRS = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_STAIRS));
    public static final DeferredItem<?> MYSTIC_SLAB = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_SLAB));
    public static final DeferredItem<?> MYSTIC_FENCE = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_FENCE));
    public static final DeferredItem<?> MYSTIC_FENCE_GATE = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_FENCE_GATE));
    public static final DeferredItem<?> MYSTIC_DOOR = enchanted(ITEMS.registerItem("mystic_door",
            p -> new DoubleHighBlockItem(ModBlocks.MYSTIC_DOOR.get(), p), p -> p.useBlockDescriptionPrefix()));
    public static final DeferredItem<?> MYSTIC_BUTTON = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_BUTTON));
    public static final DeferredItem<?> MYSTIC_PRESSURE_PLATE = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.MYSTIC_PRESSURE_PLATE));
    /** Empty jar: use it on a Fairy to catch it. */
    public static final DeferredItem<Item> JAR = enchanted(ITEMS.registerSimpleItem("jar", p -> p.stacksTo(16)));
    public static final DeferredItem<com.crazyalloy.revival.item.FairyJarItem> JAR_WITH_A_FAIRY = enchanted(ITEMS.registerItem("jar_with_a_fairy",
            com.crazyalloy.revival.item.FairyJarItem::new, p -> p.stacksTo(1).rarity(Rarity.UNCOMMON)));
    /** Use it on an Evil Fairy to turn it into an ordinary fairy. */
    public static final DeferredItem<Item> ELIXIR_OF_LIFE = enchanted(ITEMS.registerSimpleItem("elixir_of_life",
            p -> p.stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<SpawnEggItem> TROLL_SPAWN_EGG = enchanted(ITEMS.registerItem("troll_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.TROLL.get()))));
    public static final DeferredItem<SpawnEggItem> FAIRY_SPAWN_EGG = enchanted(ITEMS.registerItem("fairy_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.FAIRY.get()))));
    public static final DeferredItem<SpawnEggItem> EVIL_FAIRY_SPAWN_EGG = enchanted(ITEMS.registerItem("evil_fairy_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.EVIL_FAIRY.get()))));
    public static final DeferredItem<SpawnEggItem> ENT_SPAWN_EGG = enchanted(ITEMS.registerItem("ent_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.ENT.get()))));
    public static final DeferredItem<SpawnEggItem> WIZARD_SPAWN_EGG = enchanted(ITEMS.registerItem("wizard_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.WIZARD.get()))));
    public static final DeferredItem<SpawnEggItem> DWARF_SPAWN_EGG = enchanted(ITEMS.registerItem("dwarf_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.DWARF.get()))));
    public static final DeferredItem<SpawnEggItem> SHADOW_EYE_SPAWN_EGG = enchanted(ITEMS.registerItem("shadow_eye_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.SHADOW_EYE.get()))));
    public static final DeferredItem<SpawnEggItem> SHADOW_WANDERER_SPAWN_EGG = enchanted(ITEMS.registerItem("shadow_wanderer_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.SHADOW_WANDERER.get()))));

    // --- Enchanted tab: the Mushroom Depths (0.8.0) ---------------------------------------------
    /** Spore fired by the Mushroomcopter; also its drop. */
    public static final DeferredItem<Item> MUSHROOM_SPORE = enchanted(ITEMS.registerSimpleItem("mushroom_spore"));
    public static final DeferredItem<com.crazyalloy.revival.item.MushroomSwordItem> MUSHROOM_SWORD = enchanted(ITEMS.registerItem("mushroom_sword",
            com.crazyalloy.revival.item.MushroomSwordItem::new, p -> p.sword(ModMaterials.MUSHROOM_TOOL, 3.0F, -2.4F).rarity(Rarity.UNCOMMON)));
    /** A shield like the vanilla one (same blocking), 400 uses, repaired with mushrooms; no banner patterns. */
    public static final DeferredItem<net.minecraft.world.item.ShieldItem> MUSHROOM_SHIELD = enchanted(ITEMS.registerItem("mushroom_shield",
            net.minecraft.world.item.ShieldItem::new, p -> p.durability(400).rarity(Rarity.UNCOMMON)
                    .repairable(ModTags.Items.MUSHROOM_REPAIR)
                    .equippableUnswappable(net.minecraft.world.entity.EquipmentSlot.OFFHAND)
                    .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new net.minecraft.world.item.component.BlocksAttacks(
                            0.25F, 1.0F, List.of(new net.minecraft.world.item.component.BlocksAttacks.DamageReduction(90.0F, java.util.Optional.empty(), 0.0F, 1.0F)),
                            new net.minecraft.world.item.component.BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                            java.util.Optional.of(context.getOrThrow(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)),
                            java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK), java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BREAK)))
                    .component(DataComponents.BREAK_SOUND, net.minecraft.sounds.SoundEvents.SHIELD_BREAK)));
    public static final DeferredItem<com.crazyalloy.revival.item.ElementalBookItem> FIRE_BOOK = book(com.crazyalloy.revival.item.ElementalBookItem.Element.FIRE);
    public static final DeferredItem<com.crazyalloy.revival.item.ElementalBookItem> WATER_BOOK = book(com.crazyalloy.revival.item.ElementalBookItem.Element.WATER);
    public static final DeferredItem<com.crazyalloy.revival.item.ElementalBookItem> POISON_BOOK = book(com.crazyalloy.revival.item.ElementalBookItem.Element.POISON);
    public static final DeferredItem<com.crazyalloy.revival.item.ElementalBookItem> AIR_BOOK = book(com.crazyalloy.revival.item.ElementalBookItem.Element.AIR);
    public static final DeferredItem<com.crazyalloy.revival.item.ElementalBookItem> LIGHTNING_BOOK = book(com.crazyalloy.revival.item.ElementalBookItem.Element.LIGHTNING);
    public static final DeferredItem<com.crazyalloy.revival.item.ElementalBookItem> EARTH_BOOK = book(com.crazyalloy.revival.item.ElementalBookItem.Element.EARTH);
    public static final DeferredItem<SpawnEggItem> MUSHROOM_MAN_SPAWN_EGG = enchanted(ITEMS.registerItem("mushroom_man_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.MUSHROOM_MAN.get()))));
    public static final DeferredItem<SpawnEggItem> MUSHROOM_CYCLOPS_SPAWN_EGG = enchanted(ITEMS.registerItem("mushroom_cyclops_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.MUSHROOM_CYCLOPS.get()))));
    public static final DeferredItem<SpawnEggItem> MUSHROOMCOPTER_SPAWN_EGG = enchanted(ITEMS.registerItem("mushroomcopter_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.MUSHROOMCOPTER.get()))));

    /** Jade: the special material of the Mushroom Depths, mined with the Alloy Picker. */
    public static final DeferredItem<?> JADE_ORE = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.JADE_ORE));
    public static final DeferredItem<?> DEEPSLATE_JADE_ORE = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_JADE_ORE));
    public static final DeferredItem<Item> JADE = enchanted(ITEMS.registerSimpleItem("jade"));
    // Jade equipment (1.0.0): tourmaline shapes in jade greens; stats are revival numbers (no special effect yet).
    public static final DeferredItem<Item> JADE_SWORD = enchanted(ITEMS.registerItem("jade_sword",
            Item::new, p -> p.sword(ModMaterials.JADE_TOOL, 3.0F, -2.4F)));
    public static final DeferredItem<Item> JADE_PICKAXE = enchanted(ITEMS.registerItem("jade_pickaxe",
            Item::new, p -> p.pickaxe(ModMaterials.JADE_TOOL, 1.0F, -2.8F)));
    public static final DeferredItem<AxeItem> JADE_AXE = enchanted(ITEMS.registerItem("jade_axe",
            p -> new AxeItem(ModMaterials.JADE_TOOL, 5.5F, -3.05F, p)));
    public static final DeferredItem<ShovelItem> JADE_SHOVEL = enchanted(ITEMS.registerItem("jade_shovel",
            p -> new ShovelItem(ModMaterials.JADE_TOOL, 1.5F, -3.0F, p)));
    public static final DeferredItem<HoeItem> JADE_HOE = enchanted(ITEMS.registerItem("jade_hoe",
            p -> new HoeItem(ModMaterials.JADE_TOOL, -2.5F, -0.5F, p)));
    public static final DeferredItem<Item> JADE_HELMET = jadeArmor("jade_helmet", ArmorType.HELMET);
    public static final DeferredItem<Item> JADE_CHESTPLATE = jadeArmor("jade_chestplate", ArmorType.CHESTPLATE);
    public static final DeferredItem<Item> JADE_LEGGINGS = jadeArmor("jade_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<Item> JADE_BOOTS = jadeArmor("jade_boots", ArmorType.BOOTS);

    // --- Enchanted tab: the Wizard's magic (0.8.0) -------------------------------------------------
    /** Dropped by the Shadow Eye and the Shadow Wanderer; the Wizard asks 64 for his staff. */
    public static final DeferredItem<Item> SHADOW_FRAGMENT = enchanted(ITEMS.registerSimpleItem("shadow_fragment", p -> p.rarity(Rarity.UNCOMMON)));
    /** Dropped by the Ent; the Wizard asks 32 for his staff. */
    public static final DeferredItem<Item> ENT_HEART = enchanted(ITEMS.registerSimpleItem("ent_heart", p -> p.rarity(Rarity.UNCOMMON)));
    /** Casts the elemental powers learned from the books; Shift + right click picks the power. */
    public static final DeferredItem<com.crazyalloy.revival.item.WizardStaffItem> WIZARD_STAFF = enchanted(ITEMS.registerItem("wizard_staff",
            com.crazyalloy.revival.item.WizardStaffItem::new, p -> p.stacksTo(1).rarity(Rarity.EPIC)));

    // --- Enchanted tab: the Cloud Dimension (0.9.0) ----------------------------------------------
    /** Found in the Wizard Tower's chest; planted, it becomes a sprout that the Special Fertilizer turns into a Giant Beanstalk. */
    public static final DeferredItem<?> MYSTERIOUS_BEAN = enchanted(ITEMS.registerItem("mysterious_bean",
            p -> new net.minecraft.world.item.BlockItem(ModBlocks.MYSTERIOUS_BEAN.get(), p), p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<com.crazyalloy.revival.item.SpecialFertilizerItem> SPECIAL_FERTILIZER = enchanted(ITEMS.registerItem("special_fertilizer",
            com.crazyalloy.revival.item.SpecialFertilizerItem::new, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<?> GIANT_BEANSTALK = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.GIANT_BEANSTALK));
    public static final DeferredItem<?> BEANSTALK_LEAF = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.BEANSTALK_LEAF));
    public static final DeferredItem<?> CLOUD_BLOCK = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.CLOUD_BLOCK));
    public static final DeferredItem<?> CLOUD_TELEPORT = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.CLOUD_TELEPORT, p -> p.rarity(Rarity.EPIC)));
    public static final DeferredItem<SpawnEggItem> GIANT_SPAWN_EGG = enchanted(ITEMS.registerItem("giant_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.GIANT.get()))));

    // 0.9.0 part 2: the Cloud Fighter, the Cloud Dog, updrafts, Charged Clouds, Cloud Fiber, the Cloud Condenser
    public static final DeferredItem<Item> CLOUD_FIBER = enchanted(ITEMS.registerSimpleItem("cloud_fiber"));
    public static final DeferredItem<?> CLOUD_CUSHION = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.CLOUD_CUSHION));
    public static final DeferredItem<?> CLOUD_CARPET = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.CLOUD_CARPET));
    public static final DeferredItem<Item> CLOUD_LINED_BOOTS = enchanted(ITEMS.registerItem("cloud_lined_boots", Item::new,
            p -> p.humanoidArmor(com.crazyalloy.revival.item.ModMaterials.CLOUD_LINED_ARMOR, ArmorType.BOOTS)));
    public static final DeferredItem<?> CHARGED_CLOUD = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.CHARGED_CLOUD));
    public static final DeferredItem<?> STORM_NODE = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.STORM_NODE));
    public static final DeferredItem<Item> STORM_SHARD = enchanted(ITEMS.registerSimpleItem("storm_shard", p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<?> CLOUD_CONDENSER = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.CLOUD_CONDENSER));
    public static final DeferredItem<?> UPDRAFT_VENT = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.UPDRAFT_VENT, p -> p.rarity(Rarity.RARE)));
    /** Dropped by the Cloud Fighter Champion; crafts an Updraft Vent. */
    public static final DeferredItem<Item> GALE_CORE = enchanted(ITEMS.registerSimpleItem("gale_core", p -> p.rarity(Rarity.EPIC)));
    public static final DeferredItem<SpawnEggItem> CLOUD_FIGHTER_SPAWN_EGG = enchanted(ITEMS.registerItem("cloud_fighter_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.CLOUD_FIGHTER.get()))));
    public static final DeferredItem<SpawnEggItem> CLOUD_FIGHTER_CHAMPION_SPAWN_EGG = enchanted(ITEMS.registerItem("cloud_fighter_champion_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.CLOUD_FIGHTER_CHAMPION.get()))));
    public static final DeferredItem<SpawnEggItem> CLOUD_DOG_SPAWN_EGG = enchanted(ITEMS.registerItem("cloud_dog_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.CLOUD_DOG.get()))));

    // --- Overworld tab: the Casino (0.9.0) -------------------------------------------------------
    public static final DeferredItem<com.crazyalloy.revival.item.ThrowingCardItem> THROWING_CARD_SPADES = overworld(ITEMS.registerItem("throwing_card_spades",
            p -> new com.crazyalloy.revival.item.ThrowingCardItem(com.crazyalloy.revival.entity.CardSuit.SPADES, p)));
    public static final DeferredItem<com.crazyalloy.revival.item.ThrowingCardItem> THROWING_CARD_CLUBS = overworld(ITEMS.registerItem("throwing_card_clubs",
            p -> new com.crazyalloy.revival.item.ThrowingCardItem(com.crazyalloy.revival.entity.CardSuit.CLUBS, p)));
    public static final DeferredItem<com.crazyalloy.revival.item.ThrowingCardItem> THROWING_CARD_HEARTS = overworld(ITEMS.registerItem("throwing_card_hearts",
            p -> new com.crazyalloy.revival.item.ThrowingCardItem(com.crazyalloy.revival.entity.CardSuit.HEARTS, p)));
    public static final DeferredItem<com.crazyalloy.revival.item.ThrowingCardItem> THROWING_CARD_DIAMONDS = overworld(ITEMS.registerItem("throwing_card_diamonds",
            p -> new com.crazyalloy.revival.item.ThrowingCardItem(com.crazyalloy.revival.entity.CardSuit.DIAMONDS, p)));
    public static final DeferredItem<com.crazyalloy.revival.item.RandomDiceItem> RANDOM_DICE = overworld(ITEMS.registerItem("random_dice",
            com.crazyalloy.revival.item.RandomDiceItem::new, p -> p.stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<SpawnEggItem> LIVING_CARD_SPAWN_EGG = overworld(ITEMS.registerItem("living_card_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.LIVING_CARD.get()))));
    public static final DeferredItem<SpawnEggItem> LIVING_DICE_SPAWN_EGG = overworld(ITEMS.registerItem("living_dice_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.LIVING_DICE.get()))));
    public static final DeferredItem<SpawnEggItem> SLOT_MACHINE_SPAWN_EGG = overworld(ITEMS.registerItem("slot_machine_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.SLOT_MACHINE.get()))));

    // --- Tech tab: Techville (1.0.0) -----------------------------------------------------------
    public static final DeferredItem<?> TECHVILLE_CONCRETE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.TECHVILLE_CONCRETE));
    public static final DeferredItem<?> CRACKED_TECHVILLE_CONCRETE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_TECHVILLE_CONCRETE));
    public static final DeferredItem<?> METAL_FLOOR = tech(ITEMS.registerSimpleBlockItem(ModBlocks.METAL_FLOOR));
    public static final DeferredItem<?> RUSTY_METAL_FLOOR = tech(ITEMS.registerSimpleBlockItem(ModBlocks.RUSTY_METAL_FLOOR));
    public static final DeferredItem<?> ASPHALT = tech(ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT));
    public static final DeferredItem<?> ASPHALT_LINE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT_LINE));
    public static final DeferredItem<?> HAZARD_FLOOR = tech(ITEMS.registerSimpleBlockItem(ModBlocks.HAZARD_FLOOR));
    public static final DeferredItem<?> TECH_GLASS = tech(ITEMS.registerSimpleBlockItem(ModBlocks.TECH_GLASS));
    public static final DeferredItem<?> SCRAP_PILE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SCRAP_PILE));
    public static final DeferredItem<?> WIRED_LOG = tech(ITEMS.registerSimpleBlockItem(ModBlocks.WIRED_LOG));
    public static final DeferredItem<?> HANGING_CABLES = tech(ITEMS.registerSimpleBlockItem(ModBlocks.HANGING_CABLES));
    public static final DeferredItem<?> WIRED_SAPLING = tech(ITEMS.registerSimpleBlockItem(ModBlocks.WIRED_SAPLING));
    public static final DeferredItem<?> SIGNAL_FLOWER = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SIGNAL_FLOWER));
    public static final DeferredItem<?> PLANTER_BOX = tech(ITEMS.registerSimpleBlockItem(ModBlocks.PLANTER_BOX));
    public static final DeferredItem<?> MAINTENANCE_PANEL = tech(ITEMS.registerSimpleBlockItem(ModBlocks.MAINTENANCE_PANEL));
    public static final DeferredItem<?> SERVICE_LAMP = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SERVICE_LAMP));
    public static final DeferredItem<?> CHARGING_STATION = tech(ITEMS.registerSimpleBlockItem(ModBlocks.CHARGING_STATION, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<?> SIGNAL_LIGHT = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SIGNAL_LIGHT));
    public static final DeferredItem<?> SIGNAL_TOWER_CONTROL = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SIGNAL_TOWER_CONTROL, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> SCRAP_METAL = tech(ITEMS.registerSimpleItem("scrap_metal"));
    public static final DeferredItem<Item> RECOVERED_CABLE = tech(ITEMS.registerSimpleItem("recovered_cable"));
    public static final DeferredItem<Item> CIRCUIT_BOARD = tech(ITEMS.registerSimpleItem("circuit_board"));
    public static final DeferredItem<Item> SENSOR_LENS = tech(ITEMS.registerSimpleItem("sensor_lens", p -> p.rarity(Rarity.UNCOMMON)));
    /** Not in any tab: only the look of the Security Drone's energy pulse in flight. */
    public static final DeferredItem<Item> ENERGY_PULSE = ITEMS.registerSimpleItem("energy_pulse");
    public static final DeferredItem<Item> EMPTY_ENERGY_CELL = tech(ITEMS.registerSimpleItem("empty_energy_cell", p -> p.stacksTo(16)));
    public static final DeferredItem<Item> ENERGY_CELL = tech(ITEMS.registerSimpleItem("energy_cell", p -> p.stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<com.crazyalloy.revival.item.MaintenanceToolItem> MAINTENANCE_TOOL = tech(ITEMS.registerItem("maintenance_tool",
            com.crazyalloy.revival.item.MaintenanceToolItem::new, p -> p.durability(64).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<SpawnEggItem> MAINTENANCE_ROBOT_SPAWN_EGG = tech(ITEMS.registerItem("maintenance_robot_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.MAINTENANCE_ROBOT.get()))));
    public static final DeferredItem<SpawnEggItem> GARDENER_ROBOT_SPAWN_EGG = tech(ITEMS.registerItem("gardener_robot_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.GARDENER_ROBOT.get()))));
    public static final DeferredItem<SpawnEggItem> SECURITY_DRONE_SPAWN_EGG = tech(ITEMS.registerItem("security_drone_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.SECURITY_DRONE.get()))));
    public static final DeferredItem<SpawnEggItem> SCRAP_CRAB_SPAWN_EGG = tech(ITEMS.registerItem("scrap_crab_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.SCRAP_CRAB.get()))));

    // --- Tech tab: Scrap Caverns and the Abandoned Tech Company (1.0.0, part 2) ------------------
    public static final DeferredItem<?> CIRCUIT_SCRAP = tech(ITEMS.registerSimpleBlockItem(ModBlocks.CIRCUIT_SCRAP));
    public static final DeferredItem<?> CABLE_SCRAP = tech(ITEMS.registerSimpleBlockItem(ModBlocks.CABLE_SCRAP));
    public static final DeferredItem<?> COMPACTED_SCRAP = tech(ITEMS.registerSimpleBlockItem(ModBlocks.COMPACTED_SCRAP));
    public static final DeferredItem<?> DISCARDED_MONITOR = tech(ITEMS.registerSimpleBlockItem(ModBlocks.DISCARDED_MONITOR));
    public static final DeferredItem<?> COMPUTER_CARCASS = tech(ITEMS.registerSimpleBlockItem(ModBlocks.COMPUTER_CARCASS));
    public static final DeferredItem<?> CABLE_BUNDLE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.CABLE_BUNDLE));
    public static final DeferredItem<?> METAL_GRATING = tech(ITEMS.registerSimpleBlockItem(ModBlocks.METAL_GRATING));
    public static final DeferredItem<?> BROKEN_CONVEYOR = tech(ITEMS.registerSimpleBlockItem(ModBlocks.BROKEN_CONVEYOR));
    public static final DeferredItem<?> NEXITE_ORE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.NEXITE_ORE));
    public static final DeferredItem<?> DEEPSLATE_NEXITE_ORE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_NEXITE_ORE));
    public static final DeferredItem<?> NEXITE_BLOCK = tech(ITEMS.registerSimpleBlockItem(ModBlocks.NEXITE_BLOCK));
    public static final DeferredItem<?> BATTERY_MODULE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.BATTERY_MODULE));
    public static final DeferredItem<?> CIRCUIT_BREAKER = tech(ITEMS.registerSimpleBlockItem(ModBlocks.CIRCUIT_BREAKER));
    public static final DeferredItem<?> COOLANT_VALVE = tech(ITEMS.registerSimpleBlockItem(ModBlocks.COOLANT_VALVE));
    public static final DeferredItem<?> COMPONENT_PROCESSOR = tech(ITEMS.registerSimpleBlockItem(ModBlocks.COMPONENT_PROCESSOR, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<?> POWER_JUNCTION = tech(ITEMS.registerSimpleBlockItem(ModBlocks.POWER_JUNCTION));
    public static final DeferredItem<?> SECURITY_SHUTTER = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SECURITY_SHUTTER));
    public static final DeferredItem<?> SERVER_RACK = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SERVER_RACK));
    public static final DeferredItem<?> GUIDE_LIGHT = tech(ITEMS.registerSimpleBlockItem(ModBlocks.GUIDE_LIGHT));
    public static final DeferredItem<?> OFFICE_COMPUTER = tech(ITEMS.registerSimpleBlockItem(ModBlocks.OFFICE_COMPUTER));
    public static final DeferredItem<?> DISPLAY_SCREEN = tech(ITEMS.registerSimpleBlockItem(ModBlocks.DISPLAY_SCREEN));
    public static final DeferredItem<?> COMPANY_LOGO = tech(ITEMS.registerSimpleBlockItem(ModBlocks.COMPANY_LOGO));
    public static final DeferredItem<?> SERVICE_EXIT = tech(ITEMS.registerSimpleBlockItem(ModBlocks.SERVICE_EXIT));
    public static final DeferredItem<?> GATEWAY_COMPUTER = tech(ITEMS.registerSimpleBlockItem(ModBlocks.GATEWAY_COMPUTER, p -> p.rarity(Rarity.EPIC)));
    public static final DeferredItem<BucketItem> COOLANT_BUCKET = tech(ITEMS.registerItem("coolant_bucket",
            p -> new BucketItem(ModFluids.COOLANT.get(), p), p -> p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> DAMAGED_COMPONENT = tech(ITEMS.registerSimpleItem("damaged_component"));
    public static final DeferredItem<Item> CONDUCTIVE_COIL = tech(ITEMS.registerSimpleItem("conductive_coil"));
    public static final DeferredItem<Item> RAW_NEXITE = tech(ITEMS.registerSimpleItem("raw_nexite"));
    public static final DeferredItem<Item> NEXITE_CRYSTAL = tech(ITEMS.registerSimpleItem("nexite_crystal", p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> MEMORY_CIRCUIT = tech(ITEMS.registerSimpleItem("memory_circuit", p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> INTERFACE_PROTOTYPE = tech(ITEMS.registerSimpleItem("interface_prototype", p -> p.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> INTERFACE_MODULE = tech(ITEMS.registerSimpleItem("interface_module", p -> p.stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<SpawnEggItem> CABLE_WORM_SPAWN_EGG = tech(ITEMS.registerItem("cable_worm_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.CABLE_WORM.get()))));
    public static final DeferredItem<SpawnEggItem> SCRAP_COMPACTOR_SPAWN_EGG = tech(ITEMS.registerItem("scrap_compactor_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.SCRAP_COMPACTOR.get()))));

    // --- 1.0.0 classics -------------------------------------------------------------------------
    public static final DeferredItem<Item> ONION = enchanted(ITEMS.registerSimpleItem("onion",
            p -> p.food(ModFoods.ONION).component(DataComponents.CONSUMABLE, ModFoods.ONION_CONSUMABLE)));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> ONION_SEEDS = enchanted(ITEMS.registerItem("onion_seeds",
            p -> new net.minecraft.world.item.BlockItem(ModBlocks.ONION_CROP.get(), p), p -> p.useItemDescriptionPrefix()));
    public static final DeferredItem<?> GNOME_STATUE = enchanted(ITEMS.registerSimpleBlockItem(ModBlocks.GNOME_STATUE));
    /** Lights the way while worn (see ClassicsEvents); found in the Dwarven Base. */
    public static final DeferredItem<Item> MINER_HAT = enchanted(ITEMS.registerItem("miner_hat", Item::new,
            p -> p.humanoidArmor(ModMaterials.MINER_HAT_ARMOR, ArmorType.HELMET).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<SpawnEggItem> OGRE_SPAWN_EGG = enchanted(ITEMS.registerItem("ogre_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ModEntities.OGRE.get()))));
    /** Gingerbread King drop: 15 attack damage in total (1 + 0 material + 14). */
    public static final DeferredItem<Item> GINGERBREAD_LONGSWORD = tab(ITEMS.registerItem("gingerbread_longsword",
            Item::new, p -> p.sword(ModMaterials.GINGERBREAD_TOOL, 14.0F, -3.0F).rarity(Rarity.RARE)));
    public static final DeferredItem<com.crazyalloy.revival.item.classic.GingerbreadCannonItem> GINGERBREAD_CANNON = tab(ITEMS.registerItem("gingerbread_cannon",
            com.crazyalloy.revival.item.classic.GingerbreadCannonItem::new, p -> p.durability(300).rarity(Rarity.RARE)));
    /** Harvested from a weakened Cotton Candy Tornado. */
    public static final DeferredItem<com.crazyalloy.revival.item.classic.CottonCandyHookItem> COTTON_CANDY_HOOK = tab(ITEMS.registerItem("cotton_candy_hook",
            com.crazyalloy.revival.item.classic.CottonCandyHookItem::new, p -> p.durability(128).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<SpawnEggItem> GINGERBREAD_MINION_SPAWN_EGG = egg("gingerbread_minion", ModEntities.GINGERBREAD_MINION);

    /** Alloy Armor pieces are not added to the tab list: the tab shows one uniform piece per material instead. */
    private static DeferredItem<com.crazyalloy.revival.alloy.AlloyArmorItem> alloyArmor(String name, com.crazyalloy.revival.alloy.AlloyPiece piece) {
        DeferredItem<com.crazyalloy.revival.alloy.AlloyArmorItem> item = ITEMS.registerItem(name,
                p -> new com.crazyalloy.revival.alloy.AlloyArmorItem(piece, p), p -> com.crazyalloy.revival.alloy.AlloyArmorItem.properties(piece, p));
        ALLOY_ARMOR.add(item);
        return item;
    }

    private static DeferredItem<Item> jadeArmor(String name, ArmorType type) {
        return enchanted(ITEMS.registerItem(name, Item::new, p -> p.humanoidArmor(ModMaterials.JADE_ARMOR, type)));
    }

    private static <I extends Item> DeferredItem<I> tech(DeferredItem<I> item) {
        TECH_TAB_ORDER.add(item);
        return item;
    }

    private static DeferredItem<com.crazyalloy.revival.item.ElementalBookItem> book(com.crazyalloy.revival.item.ElementalBookItem.Element element) {
        return enchanted(ITEMS.registerItem(element.id() + "_book", p -> new com.crazyalloy.revival.item.ElementalBookItem(element, p),
                p -> p.stacksTo(16).rarity(Rarity.RARE)));
    }

    private static <I extends Item> DeferredItem<I> enchanted(DeferredItem<I> item) {
        ENCHANTED_TAB_ORDER.add(item);
        return item;
    }

    private static <I extends Item> DeferredItem<I> overworld(DeferredItem<I> item) {
        OVERWORLD_TAB_ORDER.add(item);
        return item;
    }

    private static DeferredItem<SpawnEggItem> egg(String name, java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<?>> type) {
        return tab(ITEMS.registerItem(name + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get()))));
    }

    private static <I extends Item> DeferredItem<I> tab(DeferredItem<I> item) {
        TAB_ORDER.add(item);
        return item;
    }

    private static DeferredItem<?> block(DeferredBlock<? extends Block> block) {
        return tab(ITEMS.registerSimpleBlockItem(block));
    }

    private static DeferredItem<Item> simple(String name) {
        return tab(ITEMS.registerSimpleItem(name));
    }

    private static DeferredItem<Item> food(String name, net.minecraft.world.food.FoodProperties food,
                                          net.minecraft.world.item.component.Consumable consumable) {
        return tab(ITEMS.registerSimpleItem(name, p -> p.food(food).component(DataComponents.CONSUMABLE, consumable)));
    }

    private static DeferredItem<Item> armor(String name, ArmorType type) {
        return tab(ITEMS.registerItem(name, Item::new, p -> p.humanoidArmor(ModMaterials.TOURMALINE_ARMOR, type).rarity(Rarity.COMMON)));
    }

    private ModItems() {}
}
