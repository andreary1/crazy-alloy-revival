package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.entity.ChocolateFactoryBlockEntity;
import com.crazyalloy.revival.entity.CandyTubeDog;
import com.crazyalloy.revival.entity.GingerbreadKing;
import com.crazyalloy.revival.entity.GingerbreadSoldier;
import com.crazyalloy.revival.entity.GingerbreadWarrior;
import com.crazyalloy.revival.entity.GrapeSpider;
import com.crazyalloy.revival.entity.LollipopGuy;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import com.crazyalloy.revival.block.OrangeJellyBeanBlock;
import com.crazyalloy.revival.entity.Bubblegum;
import com.crazyalloy.revival.entity.CottonCandyTornado;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Headless game tests for stage 1. They live in their own source set, so they are loaded by the dev
 * runs (runGameTestServer, runServer, runClient) but are not packaged into the release JAR.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class RevivalGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("mobs_tick_without_crashing", RevivalGameTests::mobsTickWithoutCrashing);
        TESTS.put("candy_tube_dog_tames_with_lollipops", RevivalGameTests::candyTubeDogTames);
        TESTS.put("lollipop_guy_trades_sugar_for_lollipop", RevivalGameTests::lollipopGuyTrades);
        TESTS.put("grape_spider_poisons_on_hit", RevivalGameTests::grapeSpiderPoisons);
        TESTS.put("chocolate_factory_makes_chocolate_bar", RevivalGameTests::chocolateFactoryWorks);
        TESTS.put("sweetwood_sapling_grows_on_chocolate_soil", RevivalGameTests::saplingGrows);
        TESTS.put("stage2_mobs_tick_without_crashing", RevivalGameTests::stage2MobsTick);
        TESTS.put("yellow_jelly_gives_mining_fatigue", RevivalGameTests::yellowJellyFatigue);
        TESTS.put("orange_jelly_explodes_after_fuse", RevivalGameTests::orangeJellyExplodes);
        TESTS.put("infested_jelly_releases_grape_spiders", RevivalGameTests::infestedJellySpawnsSpiders);
        TESTS.put("cotton_candy_tornado_caught_with_stick", RevivalGameTests::tornadoCatch);
        TESTS.put("bubblegum_pops_on_death", RevivalGameTests::bubblegumPops);
        TESTS.put("bubbaloo_creeper_leaves_bubbaloo", RevivalGameTests::bubbalooCreeperPuddle);
        TESTS.put("factory_turns_melted_chocolate_into_bars", RevivalGameTests::factoryMeltedChocolate);
        TESTS.put("licorice_grows_only_on_sweet_ground", RevivalGameTests::licoricePlacement);
        TESTS.put("jelly_bazooka_fires_dead_snakes", RevivalGameTests::bazookaFires);
        TESTS.put("gingerbread_warrior_fights_bare_handed", RevivalGameTests::warriorBareHanded);
        TESTS.put("stage3_mobs_tick_without_crashing", RevivalGameTests::stage3MobsTick);
        TESTS.put("gingerbread_soldier_fires_gumdrop", RevivalGameTests::soldierFires);
        TESTS.put("gingerbread_king_slam_hits_bystanders", RevivalGameTests::kingSlam);
        TESTS.put("gingerbread_king_calls_guards", RevivalGameTests::kingSummons);
        TESTS.put("stage4_mobs_tick_without_crashing", RevivalGameTests::stage4MobsTick);
        TESTS.put("grape_spider_crouches_and_pounces", RevivalGameTests::spiderPounces);
        TESTS.put("brown_sugar_rhino_scrapes_and_charges", RevivalGameTests::rhinoCharges);
        TESTS.put("ice_cream_vendor_sells_ice_cream", RevivalGameTests::vendorTrades);
        TESTS.put("fortress_template_has_king_on_throne", RevivalGameTests::fortressTemplate);
        TESTS.put("ice_cream_truck_template_has_vendor", RevivalGameTests::truckTemplate);
        TESTS.put("stage5_mobs_tick_without_crashing", RevivalGameTests::stage5MobsTick);
        TESTS.put("impostor_cake_waits_disguised_then_reveals", RevivalGameTests::impostorCakeReveals);
        TESTS.put("impostor_cake_reveals_when_hit", RevivalGameTests::impostorCakeRevealsWhenHit);
        TESTS.put("ice_cream_machine_serves_from_milk_tank", RevivalGameTests::iceCreamMachineServes);
        TESTS.put("ice_cream_truck_template_has_machine", RevivalGameTests::truckHasMachine);
        TESTS.put("stage5_registry_and_tags", RevivalGameTests::stage5Registry);
        TESTS.put("stage6_mobs_tick_without_crashing", RevivalGameTests::stage6MobsTick);
        TESTS.put("ultimate_ice_cream_recipe", RevivalGameTests::ultimateRecipe);
        TESTS.put("ice_cream_amulet_lights_frame", RevivalGameTests::amuletLightsFrame);
        TESTS.put("ice_cream_amulet_needs_complete_frame", RevivalGameTests::amuletNeedsFrame);
        TESTS.put("ice_cream_portal_leads_to_dimension", RevivalGameTests::portalDestination);
        TESTS.put("ice_cream_vendor_levels_up_to_amulet", RevivalGameTests::vendorLevelsUp);
        TESTS.put("living_ice_cream_scooped_with_cone", RevivalGameTests::livingIceCreamScoop);
        TESTS.put("ice_cream_beast_buffs_itself", RevivalGameTests::beastBuffs);
        TESTS.put("ice_cream_gargoyle_flies_and_dives", RevivalGameTests::gargoyleDives);
        TESTS.put("ice_cream_dragon_egg_summons_dragon", RevivalGameTests::eggSummonsDragon);
        TESTS.put("ice_cream_dragon_fires_volley", RevivalGameTests::dragonVolley);
        TESTS.put("ice_cream_dragon_regenerates_and_summons_cones", RevivalGameTests::dragonRegenAndCones);
        TESTS.put("ice_cream_dragon_drops_ice_creams", RevivalGameTests::dragonLoot);
        TESTS.put("ice_cream_nest_template_has_egg", RevivalGameTests::nestTemplate);
        TESTS.put("stage6_registry_and_worldgen", RevivalGameTests::stage6Registry);
        TESTS.put("ice_cream_flavors_are_variants", RevivalGameTests::flavorVariants);
        TESTS.put("stage7_mobs_tick_without_crashing", RevivalGameTests::stage7MobsTick);
        TESTS.put("mineral_converter_follows_table", RevivalGameTests::converterTable);
        TESTS.put("mineral_converter_convert_button", RevivalGameTests::converterButton);
        TESTS.put("guard_dinosaur_raises_alarm_before_attacking", RevivalGameTests::guardAlarm);
        TESTS.put("ak47_fires_bullets_and_uses_ammo", RevivalGameTests::ak47Fires);
        TESTS.put("bank_template_has_guards_and_vault", RevivalGameTests::bankTemplate);
        TESTS.put("stage7_registry_and_worldgen", RevivalGameTests::stage7Registry);
        TESTS.put("stage8_mobs_tick_without_crashing", RevivalGameTests::stage8MobsTick);
        TESTS.put("jar_catches_fairy", RevivalGameTests::jarCatchesFairy);
        TESTS.put("jar_with_a_fairy_releases_it", RevivalGameTests::fairyJarReleases);
        TESTS.put("elixir_of_life_cures_evil_fairy", RevivalGameTests::elixirCuresEvilFairy);
        TESTS.put("troll_fights_back_and_hunts_its_enemies", RevivalGameTests::trollFightsBack);
        TESTS.put("ent_uproots_when_hurt", RevivalGameTests::entUproots);
        TESTS.put("giant_red_mushroom_generates", RevivalGameTests::giantMushroomGrows);
        TESTS.put("mystic_sapling_grows", RevivalGameTests::mysticSaplingGrows);
        TESTS.put("stage8_registry_and_worldgen", RevivalGameTests::stage8Registry);
        TESTS.put("shadow_creatures_tick_without_crashing", RevivalGameTests::shadowMobsTick);
        TESTS.put("troll_hunts_shadow_wanderer", RevivalGameTests::trollHuntsWanderer);
        TESTS.put("troll_hunts_shadow_eye", RevivalGameTests::trollHuntsEye);
        TESTS.put("shadow_eye_gaze_needs_line_of_sight", RevivalGameTests::shadowEyeGaze);
        TESTS.put("shadow_eye_gazes_at_its_target", RevivalGameTests::shadowEyeGazeGoal);
        TESTS.put("shadow_wanderer_claws_players", RevivalGameTests::wandererClaws);
        TESTS.put("shadow_creatures_spawn_only_at_night", RevivalGameTests::shadowNightSpawns);
        TESTS.put("shadow_creatures_registry", RevivalGameTests::shadowRegistry);
        TESTS.put("mystic_dwellers_tick_without_crashing", RevivalGameTests::dwellersTick);
        TESTS.put("wizard_trades", RevivalGameTests::wizardTrades);
        TESTS.put("dwarf_trades", RevivalGameTests::dwarfTrades);
        TESTS.put("mystic_mushrooms_need_soil", RevivalGameTests::mysticMushroomSoil);
        TESTS.put("dwarf_hut_template_has_dwarf_and_chest", RevivalGameTests::dwarfHutTemplate);
        TESTS.put("wizard_tower_template_has_wizard_and_lab", RevivalGameTests::wizardTowerTemplate);
        TESTS.put("wizard_and_dwarf_registry_and_worldgen", RevivalGameTests::dwellerRegistry);
        TESTS.put("mushroom_depths_mobs_tick_without_crashing", RevivalGameTests::depthsMobsTick);
        TESTS.put("mushroomcopter_shoots_poison_spores", RevivalGameTests::copterShoots);
        TESTS.put("mushroomcopter_attacks_on_its_own", RevivalGameTests::copterAttacks);
        TESTS.put("mushroom_cyclops_slam_hits_in_front", RevivalGameTests::cyclopsSlam);
        TESTS.put("mushroom_man_attacks_players", RevivalGameTests::mushroomManAttacks);
        TESTS.put("elemental_books_teach_their_element_once", RevivalGameTests::booksCast);
        TESTS.put("fire_power_sets_target_on_fire", RevivalGameTests::fireBookHits);
        TESTS.put("wizard_staff_selects_and_casts_learned_powers", RevivalGameTests::staffSelectsAndCasts);
        TESTS.put("wizard_trading_staff_and_elixir", RevivalGameTests::wizardTrading);
        TESTS.put("ent_and_shadow_creatures_drop_staff_materials", RevivalGameTests::magicDrops);
        TESTS.put("mushroom_outpost_template_spawners_and_chests", RevivalGameTests::outpostTemplate);
        TESTS.put("mushroom_base_template_spawners_and_chests", RevivalGameTests::baseTemplate);
        TESTS.put("mushroom_depths_registry_and_worldgen", RevivalGameTests::depthsRegistry);
        TESTS.put("alloy_table_crafts_alloy_picker", RevivalGameTests::alloyTableCrafts);
        TESTS.put("alloy_table_rejects_wrong_pattern", RevivalGameTests::alloyTableRejects);
        TESTS.put("alloy_picker_mines_jade_and_tourmaline", RevivalGameTests::alloyPickerMines);
        TESTS.put("alloy_ores_in_their_biomes", RevivalGameTests::alloyOresBiomes);
        TESTS.put("alloy_system_registry_and_recipes", RevivalGameTests::alloyRegistry);
        TESTS.put("giant_ticks_without_crashing", RevivalGameTests::giantTicks);
        TESTS.put("giant_is_neutral_until_hurt", RevivalGameTests::giantNeutral);
        TESTS.put("giant_smash_throws_target", RevivalGameTests::giantSmash);
        TESTS.put("mysterious_bean_needs_soil", RevivalGameTests::beanSoil);
        TESTS.put("special_fertilizer_grows_beanstalk", RevivalGameTests::fertilizerGrows);
        TESTS.put("special_fertilizer_kept_when_blocked", RevivalGameTests::fertilizerBlocked);
        TESTS.put("beanstalk_staircase_is_walkable", RevivalGameTests::beanstalkStaircase);
        TESTS.put("cloud_teleport_platform_and_way_back", RevivalGameTests::cloudTeleportPlatform);
        TESTS.put("cloud_block_cushions_falls", RevivalGameTests::cloudCushions);
        TESTS.put("wizard_tower_chest_has_mysterious_bean", RevivalGameTests::wizardTowerBean);
        TESTS.put("cloud_dimension_registry_and_recipe", RevivalGameTests::cloudRegistry);
        TESTS.put("cloud_fighter_punch_pushes_target", RevivalGameTests::fighterPunch);
        TESTS.put("cloud_fighter_threat_combo_recovery", RevivalGameTests::fighterPhases);
        TESTS.put("cloud_fighter_gale_weaker_near_drop", RevivalGameTests::fighterGaleNearDrop);
        TESTS.put("cloud_fighter_champion_wave_and_dash", RevivalGameTests::championMoves);
        TESTS.put("cloud_dog_tame_and_brush", RevivalGameTests::dogBrush);
        TESTS.put("cloud_dog_shows_updraft", RevivalGameTests::dogShowsUpdraft);
        TESTS.put("updraft_lifts_and_hovers", RevivalGameTests::updraftLifts);
        TESTS.put("storm_node_warns_then_strikes", RevivalGameTests::stormNode);
        TESTS.put("cloud_condenser_makes_water", RevivalGameTests::condenserWater);
        TESTS.put("cloud_cushion_and_boots_soften_falls", RevivalGameTests::cushionAndBoots);
        TESTS.put("cloud_part2_recipes_and_loot", RevivalGameTests::cloudPart2Recipes);
        TESTS.put("cloud_arena_templates", RevivalGameTests::arenaTemplates);
    }

    private RevivalGameTests() {}

    private static ResourceKey<Consumer<GameTestHelper>> functionKey(String name) {
        return ResourceKey.create(Registries.TEST_FUNCTION, CrazyAlloyRevival.id(name));
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> TESTS.forEach((name, fn) -> helper.register(CrazyAlloyRevival.id(name), fn)));
    }

    // sky_access = true: without it the test area gets a barrier ceiling and the sapling has no room to grow.
    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("default"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 400, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
    }

    /** Regression for the missing tempt_range attribute: every mob must survive a few seconds of AI ticks. */
    private static void mobsTickWithoutCrashing(GameTestHelper helper) {
        CandyTubeDog dog = helper.spawn(ModEntities.CANDY_TUBE_DOG.get(), 2, 1, 2);
        LollipopGuy guy = helper.spawn(ModEntities.LOLLIPOP_GUY.get(), 6, 1, 2);
        GrapeSpider spider = helper.spawn(ModEntities.GRAPE_SPIDER.get(), 4, 1, 6);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(dog.isAlive() && guy.isAlive() && spider.isAlive(), "a stage 1 mob died or was removed while ticking");
            helper.succeed();
        });
    }

    private static void candyTubeDogTames(GameTestHelper helper) {
        CandyTubeDog dog = helper.spawn(ModEntities.CANDY_TUBE_DOG.get(), 4, 1, 4);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.LOLLIPOP.get(), 64));
        // Each lollipop has a 1 in 3 chance; 60 tries fail with probability (2/3)^60, about 3e-11.
        for (int i = 0; i < 60 && !dog.isTame(); i++) {
            dog.mobInteract(player, InteractionHand.MAIN_HAND);
        }
        helper.assertTrue(dog.isTame(), "dog was not tamed after 60 lollipops");
        helper.assertTrue(dog.isOwnedBy(player), "dog is not owned by the player who tamed it");
        helper.assertTrue(dog.getMaxHealth() == 30.0F, "tamed dog max health should be 30, was " + dog.getMaxHealth());
        helper.succeed();
    }

    private static void lollipopGuyTrades(GameTestHelper helper) {
        LollipopGuy guy = helper.spawn(ModEntities.LOLLIPOP_GUY.get(), 4, 1, 4);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SUGAR, 4));
        guy.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(ModItems.LOLLIPOP.get()));
    }

    private static void grapeSpiderPoisons(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        GrapeSpider spider = helper.spawn(ModEntities.GRAPE_SPIDER.get(), 4, 1, 4);
        Pig pig = helper.spawn(EntityType.PIG, 5, 1, 4);
        helper.assertTrue(spider.doHurtTarget(helper.getLevel(), pig), "grape spider attack did not land");
        helper.assertTrue(pig.hasEffect(MobEffects.POISON), "grape spider hit did not apply poison on Normal");
        helper.succeed();
    }

    private static void chocolateFactoryWorks(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.CHOCOLATE_FACTORY.get());
        ChocolateFactoryBlockEntity factory = helper.getBlockEntity(pos, ChocolateFactoryBlockEntity.class);
        factory.setItem(ChocolateFactoryBlockEntity.SLOT_INPUT_A, new ItemStack(ModItems.COCOA_POWDER.get()));
        factory.setItem(ChocolateFactoryBlockEntity.SLOT_INPUT_B, new ItemStack(Items.SUGAR));
        factory.setItem(ChocolateFactoryBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL));
        // Default recipe time is 200 ticks; the test allows 400.
        helper.succeedWhen(() -> {
            ItemStack out = factory.getItem(ChocolateFactoryBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(out.is(ModItems.CHOCOLATE_BAR.get()), "no chocolate bar in the output slot yet");
            helper.assertTrue(factory.getItem(ChocolateFactoryBlockEntity.SLOT_INPUT_A).isEmpty(), "cocoa powder was not consumed");
            helper.assertTrue(factory.getItem(ChocolateFactoryBlockEntity.SLOT_INPUT_B).isEmpty(), "sugar was not consumed");
        });
    }

    private static void saplingGrows(GameTestHelper helper) {
        BlockPos soil = new BlockPos(4, 0, 4);
        BlockPos sapling = soil.above();
        helper.setBlock(soil, ModBlocks.CHOCOLATE_SOIL.get());
        helper.setBlock(sapling, ModBlocks.SWEETWOOD_SAPLING.get());
        BlockPos abs = helper.absolutePos(sapling);
        for (int i = 0; i < 20 && helper.getLevel().getBlockState(abs).getBlock() instanceof SaplingBlock; i++) {
            BlockState state = helper.getLevel().getBlockState(abs);
            ((SaplingBlock) state.getBlock()).advanceTree(helper.getLevel(), abs, state, helper.getLevel().getRandom());
        }
        helper.assertBlockPresent(ModBlocks.SWEETWOOD_LOG.get(), sapling);
        helper.succeed();
    }

    // ------------------------------------------------------------------ stage 2

    private static void stage2MobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<? extends Mob> mobs = List.of(
                helper.spawn(ModEntities.BROWN_SUGAR_RHINO.get(), 1, 1, 1), helper.spawn(ModEntities.COTTON_CANDY_TORNADO.get(), 4, 1, 1),
                helper.spawn(ModEntities.BUBBLEGUM.get(), 7, 2, 1), helper.spawn(ModEntities.GINGERBREAD_WARRIOR.get(), 1, 1, 4),
                helper.spawn(ModEntities.GINGERBREAD_SOLDIER.get(), 4, 1, 4), helper.spawn(ModEntities.JELLY_BUNNY.get(), 7, 1, 4),
                helper.spawn(ModEntities.JELLY_SNAKE.get(), 1, 1, 7), helper.spawn(ModEntities.JELLY_SHARK.get(), 4, 1, 7),
                helper.spawn(ModEntities.ROLL_CAKE_MONSTER.get(), 7, 1, 7), helper.spawn(ModEntities.BUBBALOO_CREEPER.get(), 2, 1, 2));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.succeed();
        });
    }

    private static void yellowJellyFatigue(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 0, 4);
        helper.setBlock(pos, ModBlocks.YELLOW_JELLY_BEAN_BLOCK.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos abs = helper.absolutePos(pos);
        ModBlocks.YELLOW_JELLY_BEAN_BLOCK.get().stepOn(helper.getLevel(), abs, helper.getLevel().getBlockState(abs), player);
        helper.assertTrue(player.hasEffect(MobEffects.MINING_FATIGUE), "walking on yellow jelly did not give Mining Fatigue");
        helper.succeed();
    }

    private static void orangeJellyExplodes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 0, 4);
        helper.setBlock(pos, ModBlocks.ORANGE_JELLY_BEAN_BLOCK.get());
        BlockPos abs = helper.absolutePos(pos);
        Player sneaking = helper.makeMockPlayer(GameType.SURVIVAL);
        sneaking.setShiftKeyDown(true);
        ModBlocks.ORANGE_JELLY_BEAN_BLOCK.get().stepOn(helper.getLevel(), abs, helper.getLevel().getBlockState(abs), sneaking);
        helper.assertFalse(helper.getLevel().getBlockState(abs).getValue(OrangeJellyBeanBlock.PRIMED), "a sneaking player primed orange jelly");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ModBlocks.ORANGE_JELLY_BEAN_BLOCK.get().stepOn(helper.getLevel(), abs, helper.getLevel().getBlockState(abs), player);
        helper.assertTrue(helper.getLevel().getBlockState(abs).getValue(OrangeJellyBeanBlock.PRIMED), "stepping on orange jelly did not prime it");
        helper.succeedWhen(() -> helper.assertBlockNotPresent(ModBlocks.ORANGE_JELLY_BEAN_BLOCK.get(), pos));
    }

    private static void infestedJellySpawnsSpiders(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.INFESTED_PURPLE_JELLY_BEAN_BLOCK.get());
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true, null);
        helper.succeedWhen(() -> helper.assertEntityPresent(ModEntities.GRAPE_SPIDER.get()));
    }

    /** 1.0.0 rule: below half health a right-click (any hand) winds the tornado up into one Cotton Candy Hook. */
    private static void tornadoCatch(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        CottonCandyTornado tornado = helper.spawn(ModEntities.COTTON_CANDY_TORNADO.get(), 4, 1, 4);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        tornado.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(tornado.isAlive(), "a healthy tornado was caught");
        tornado.setHealth(tornado.getMaxHealth() * 0.5F);
        tornado.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(tornado.isAlive(), "at exactly half health it cannot be harvested yet");
        tornado.setHealth(tornado.getMaxHealth() * 0.5F - 0.5F);
        tornado.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(tornado.isRemoved(), "a tornado below half health was not harvested");
        helper.assertTrue(player.getInventory().countItem(ModItems.COTTON_CANDY_HOOK.get()) == 1, "harvesting gives exactly one Cotton Candy Hook");
        tornado.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(player.getInventory().countItem(ModItems.COTTON_CANDY_HOOK.get()) == 1, "a harvested tornado gives nothing more");
        helper.succeed();
    }

    private static void bubblegumPops(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        Bubblegum gum = helper.spawn(ModEntities.BUBBLEGUM.get(), 4, 1, 4);
        Pig pig = helper.spawn(EntityType.PIG, 5, 1, 4);
        gum.kill(helper.getLevel());
        helper.succeedWhen(() -> helper.assertTrue(pig.getHealth() < pig.getMaxHealth() || !pig.isAlive(), "the pop did not hurt the pig next to it"));
    }

    private static void bubbalooCreeperPuddle(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        Mob creeper = helper.spawn(ModEntities.BUBBALOO_CREEPER.get(), 4, 1, 4);
        helper.runAfterDelay(5, () -> {
            BlockPos at = creeper.blockPosition();
            creeper.kill(helper.getLevel());
            helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getBlockState(at).is(ModBlocks.BUBBALOO.get()),
                    "no Bubbaloo where the creeper died, found " + helper.getLevel().getBlockState(at)));
        });
    }

    private static void factoryMeltedChocolate(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.CHOCOLATE_FACTORY.get());
        ChocolateFactoryBlockEntity factory = helper.getBlockEntity(pos, ChocolateFactoryBlockEntity.class);
        factory.setItem(ChocolateFactoryBlockEntity.SLOT_INPUT_A, new ItemStack(ModItems.MELTED_CHOCOLATE_BUCKET.get()));
        factory.setItem(ChocolateFactoryBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL));
        helper.succeedWhen(() -> {
            ItemStack out = factory.getItem(ChocolateFactoryBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(out.is(ModItems.CHOCOLATE_BAR.get()) && out.getCount() == 10, "expected 10 chocolate bars, got " + out);
            helper.assertTrue(factory.getItem(ChocolateFactoryBlockEntity.SLOT_INPUT_A).is(Items.BUCKET), "the empty bucket was not left behind");
        });
    }

    private static void licoricePlacement(GameTestHelper helper) {
        BlockState licorice = ModBlocks.RED_LICORICE_PLANT.get().defaultBlockState();
        helper.setBlock(new BlockPos(2, 0, 2), ModBlocks.CHOCOLATE_GRASS_BLOCK.get());
        helper.assertTrue(licorice.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(2, 1, 2))), "licorice cannot grow on Gummy Grass");
        helper.assertFalse(licorice.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(6, 1, 6))), "licorice should not grow on stone");
        helper.succeed();
    }

    private static void bazookaFires(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(4.5, 1, 4.5)));
        ItemStack bazooka = new ItemStack(ModItems.JELLY_BAZOOKA.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, bazooka);
        player.getInventory().add(new ItemStack(ModItems.DEAD_JELLY_SNAKE.get(), 2));
        bazooka.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getInventory().countItem(ModItems.DEAD_JELLY_SNAKE.get()) == 1, "firing did not use one Dead Jelly Snake");
        helper.assertTrue(bazooka.getDamageValue() == 1, "firing did not cost durability");
        helper.assertEntityPresent(ModEntities.JELLY_SNAKE_SHOT.get());
        helper.succeed();
    }

    private static void warriorBareHanded(GameTestHelper helper) {
        Mob warrior = ModEntities.GINGERBREAD_WARRIOR.get().spawn(helper.getLevel(), helper.absolutePos(new BlockPos(4, 1, 4)), EntitySpawnReason.SPAWNER);
        helper.assertTrue(warrior != null && warrior.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty(),
                "gingerbread warrior should spawn without a weapon (stage 3: it fights with its fists)");
        helper.assertTrue(warrior.getAttributeValue(Attributes.ATTACK_DAMAGE) >= 6.0, "warrior fists should deal 6");
        helper.succeed();
    }

    private static void stage3MobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<? extends Mob> mobs = List.of(
                ModEntities.GINGERBREAD_KING.get().spawn(helper.getLevel(), helper.absolutePos(new BlockPos(4, 1, 4)), EntitySpawnReason.SPAWN_ITEM_USE),
                helper.spawn(ModEntities.GINGERBREAD_WARRIOR.get(), 1, 1, 1), helper.spawn(ModEntities.GINGERBREAD_SOLDIER.get(), 7, 1, 1),
                helper.spawn(ModEntities.COTTON_CANDY_TORNADO.get(), 1, 1, 7), helper.spawn(ModEntities.ROLL_CAKE_MONSTER.get(), 7, 1, 7),
                helper.spawn(ModEntities.JELLY_SHARK.get(), 4, 1, 1));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.assertTrue(mobs.get(0).isPersistenceRequired(), "the king must not despawn");
            helper.succeed();
        });
    }

    private static void soldierFires(GameTestHelper helper) {
        GingerbreadSoldier soldier = helper.spawn(ModEntities.GINGERBREAD_SOLDIER.get(), 2, 1, 4);
        Pig pig = helper.spawn(EntityType.PIG, 7, 1, 4);
        soldier.performRangedAttack(pig, 1.0F);
        helper.assertEntityPresent(ModEntities.GUMDROP_SHOT.get());
        helper.succeed();
    }

    /** The slam hurts a pig standing behind the king, which his punches (aimed at his target) never reach. */
    private static void kingSlam(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        GingerbreadKing king = (GingerbreadKing) ModEntities.GINGERBREAD_KING.get().spawn(helper.getLevel(),
                helper.absolutePos(new BlockPos(4, 1, 4)), EntitySpawnReason.SPAWN_ITEM_USE);
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 4, 1, 1); // sturdy, so the fight lasts
        Pig bystander = helper.spawn(EntityType.PIG, 4, 1, 6);
        target.setNoAi(true);
        bystander.setNoAi(true);
        king.setTarget(target);
        helper.succeedWhen(() -> helper.assertTrue(bystander.getHealth() < bystander.getMaxHealth() || !bystander.isAlive(),
                "the ground slam did not hurt the pig behind the king"));
    }

    private static void kingSummons(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        GingerbreadKing king = (GingerbreadKing) ModEntities.GINGERBREAD_KING.get().spawn(helper.getLevel(),
                helper.absolutePos(new BlockPos(4, 1, 4)), EntitySpawnReason.SPAWN_ITEM_USE);
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 1, 1, 1);
        target.setNoAi(true);
        king.setHealth(king.getMaxHealth() * 0.6F);
        king.setTarget(target);
        helper.succeedWhen(() -> helper.assertTrue(
                !helper.getLevel().getEntitiesOfClass(Mob.class, king.getBoundingBox().inflate(16.0),
                        m -> m instanceof GingerbreadSoldier || m instanceof GingerbreadWarrior).isEmpty(),
                "the wounded king did not call any guards"));
    }

    // ------------------------------------------------------------------ stage 4

    private static void stage4MobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<? extends Mob> mobs = List.of(helper.spawn(ModEntities.BROWN_SUGAR_RHINO.get(), 2, 1, 2),
                helper.spawn(ModEntities.GRAPE_SPIDER.get(), 6, 1, 6), helper.spawn(ModEntities.CANDY_TUBE_DOG.get(), 2, 1, 6),
                helper.spawn(ModEntities.ICE_CREAM_VENDOR.get(), 6, 1, 2));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.succeed();
        });
    }

    /** With the pounce on (default), the spider stops, then leaps through the air and bites the target. */
    private static void spiderPounces(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        GrapeSpider spider = helper.spawn(ModEntities.GRAPE_SPIDER.get(), 1, 1, 4);
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 6, 1, 4);
        target.setNoAi(true);
        spider.setTarget(target);
        java.util.concurrent.atomic.AtomicBoolean leapt = new java.util.concurrent.atomic.AtomicBoolean();
        helper.onEachTick(() -> {
            if (!spider.onGround() && spider.getDeltaMovement().y > 0.25) {
                leapt.set(true);
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(leapt.get(), "the spider never leapt");
            helper.assertTrue(target.getHealth() < target.getMaxHealth(), "the pounce did not bite the target");
        });
    }

    /** The rhino scrapes, charges (synced charging flag) and hits a target 7 blocks away. */
    private static void rhinoCharges(GameTestHelper helper) {
        com.crazyalloy.revival.entity.BrownSugarRhino rhino = helper.spawn(ModEntities.BROWN_SUGAR_RHINO.get(), 1, 1, 4);
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 8, 1, 4);
        target.setNoAi(true);
        rhino.setTarget(target);
        java.util.concurrent.atomic.AtomicBoolean charged = new java.util.concurrent.atomic.AtomicBoolean();
        helper.onEachTick(() -> {
            if (rhino.isCharging()) {
                charged.set(true);
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(charged.get(), "the rhino never charged");
            helper.assertTrue(target.getHealth() <= target.getMaxHealth() - 11.0F, "the charge did not hit hard, target health " + target.getHealth());
        });
    }

    private static void vendorTrades(GameTestHelper helper) {
        com.crazyalloy.revival.entity.IceCreamVendor vendor = helper.spawn(ModEntities.ICE_CREAM_VENDOR.get(), 4, 1, 4);
        var offers = vendor.getOffers();
        helper.assertTrue(offers.size() == 8, "expected 8 offers, got " + offers.size());
        helper.assertTrue(offers.stream().anyMatch(o -> o.getResult().is(ModItems.VANILLA_ICE_CREAM.get()) && o.getCostA().is(Items.EMERALD)),
                "no vanilla ice cream for emeralds");
        helper.assertTrue(offers.stream().anyMatch(o -> o.getCostA().is(Items.SUGAR) && o.getResult().is(Items.EMERALD)), "does not buy sugar");
        helper.succeed();
    }

    static List<net.minecraft.world.entity.Entity> placeTemplate(GameTestHelper helper, String name, BlockPos where) {
        var level = helper.getLevel();
        var template = level.getStructureManager().get(CrazyAlloyRevival.id(name)).orElseThrow();
        var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings().setFinalizeEntities(true);
        // Large templates reach past the chunks the test loads; entities placed in unloaded chunks would be lost.
        var tsize = template.getSize();
        for (int cx = where.getX() >> 4; cx <= (where.getX() + tsize.getX()) >> 4; cx++) {
            for (int cz = where.getZ() >> 4; cz <= (where.getZ() + tsize.getZ()) >> 4; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }
        template.placeInWorld(level, where, where, settings, level.getRandom(), 2);
        var size = template.getSize();
        var box = new net.minecraft.world.phys.AABB(where.getX(), where.getY(), where.getZ(),
                where.getX() + size.getX(), where.getY() + size.getY(), where.getZ() + size.getZ());
        return level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, box, e -> !(e instanceof Player));
    }

    /** Places the fortress high above the test area: one King (from the fortress, persistent) and four guards. */
    private static void fortressTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 60, 0));
        List<net.minecraft.world.entity.Entity> found = placeTemplate(helper, "gingerbread_fortress", where);
        long kings = found.stream().filter(e -> e instanceof GingerbreadKing).count();
        long guards = found.stream().filter(e -> e instanceof GingerbreadWarrior || e instanceof GingerbreadSoldier).count();
        helper.assertTrue(kings == 1, "expected 1 king in the fortress, found " + kings);
        helper.assertTrue(guards == 4, "expected 4 placed guards, found " + guards);
        GingerbreadKing king = (GingerbreadKing) found.stream().filter(e -> e instanceof GingerbreadKing).findFirst().orElseThrow();
        helper.assertTrue(king.isPersistenceRequired() && king.hasHome(), "the fortress king must be persistent and tied to his throne");
        helper.assertTrue(helper.getLevel().getBlockState(where.offset(16, 12, 27)).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK),
                "throne crown missing");
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(king.isAlive(), "the fortress king was removed although gingerbreadKingInFortresses is on");
            helper.succeed();
        });
    }

    private static void truckTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 40, 0));
        List<net.minecraft.world.entity.Entity> found = placeTemplate(helper, "ice_cream_truck", where);
        long vendors = found.stream().filter(e -> e instanceof com.crazyalloy.revival.entity.IceCreamVendor).count();
        helper.assertTrue(vendors == 1, "expected 1 vendor in the truck, found " + vendors);
        var banner = helper.getLevel().getBlockEntity(where.offset(1, 4, 0));
        helper.assertTrue(banner instanceof net.minecraft.world.level.block.entity.BannerBlockEntity b && b.getPatterns().layers().size() == 2,
                "truck banner should carry the two ice cream patterns");
        helper.succeed();
    }

    // ------------------------------------------------------------------ stage 5

    private static void stage5MobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<? extends Mob> mobs = List.of(helper.spawn(ModEntities.IMPOSTOR_CAKE.get(), 2, 1, 2),
                helper.spawn(ModEntities.JELLY_SHARK.get(), 6, 1, 6), helper.spawn(ModEntities.BROWN_SUGAR_RHINO.get(), 2, 1, 6));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.succeed();
        });
    }

    /**
     * A disguised cake ignores a target it has not noticed yet and stays put; a survival player stepping within the
     * reveal distance makes it open up, hold still for the reveal and then bite.
     */
    private static void impostorCakeReveals(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        com.crazyalloy.revival.entity.ImpostorCake cake = helper.spawn(ModEntities.IMPOSTOR_CAKE.get(), 2, 1, 4);
        cake.setDisguised(true);
        Vec3 start = cake.position();
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(8.5, 1, 4.5)));
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(cake.isDisguised(), "the cake revealed itself to a player 6 blocks away");
            helper.assertTrue(cake.position().distanceTo(start) < 0.05, "a disguised cake moved");
            player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 4.5)));
        });
        helper.runAfterDelay(45, () -> helper.assertFalse(cake.isDisguised(), "the cake did not reveal itself to a player 2 blocks away"));
        helper.succeedWhen(() -> helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the revealed cake never bit the player"));
    }

    /** {@link GameTestHelper#makeMockServerPlayerInLevel()} always reports creative mode, which the cake ignores. */
    static ServerPlayer survivalMockPlayer(GameTestHelper helper) {
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-survival-player"), false);
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(), cookie.clientInformation()) {
            @Override
            public GameType gameMode() {
                return GameType.SURVIVAL;
            }
        };
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        // Players are invulnerable until their client reports the world loaded.
        player.connection.markClientLoaded();
        // The game test server's default mode is creative, which also makes the abilities invulnerable.
        player.setGameMode(GameType.SURVIVAL);
        player.getAbilities().invulnerable = false;
        return player;
    }

    private static void impostorCakeRevealsWhenHit(GameTestHelper helper) {
        com.crazyalloy.revival.entity.ImpostorCake cake = helper.spawn(ModEntities.IMPOSTOR_CAKE.get(), 4, 1, 4);
        cake.setDisguised(true);
        Mob attacker = helper.spawn(EntityType.IRON_GOLEM, 7, 1, 4);
        attacker.setNoAi(true);
        cake.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1.0F);
        helper.assertFalse(cake.isDisguised(), "a hit cake stayed disguised");
        helper.assertTrue(cake.isRevealing(), "the reveal pause did not start");
        helper.assertTrue(cake.getTarget() == attacker, "the cake did not turn on whoever hit it");
        helper.succeed();
    }

    /** One milk bucket fills the tank; two servings use two cones and two flavour items and leave the empty bucket. */
    private static void iceCreamMachineServes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.ICE_CREAM_MACHINE.get());
        var machine = helper.getBlockEntity(pos, com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity.class);
        machine.setItem(com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity.SLOT_CONE, new ItemStack(ModItems.WAFER_CONE.get(), 2));
        machine.setItem(com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity.SLOT_FLAVOR, new ItemStack(Items.SWEET_BERRIES, 2));
        machine.setItem(com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity.SLOT_MILK, new ItemStack(Items.MILK_BUCKET));
        // 80 ticks per serving; the test allows 400.
        helper.succeedWhen(() -> {
            ItemStack out = machine.getItem(com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(out.is(ModItems.STRAWBERRY_ICE_CREAM.get()) && out.getCount() == 2, "expected 2 strawberry ice creams, got " + out);
            helper.assertTrue(machine.getItem(com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity.SLOT_CONE).isEmpty(), "cones were not used");
            helper.assertTrue(machine.getItem(com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity.SLOT_MILK).is(Items.BUCKET), "the empty bucket should stay in the milk slot");
            helper.assertTrue(machine.milk() == 2, "4 servings per bucket minus 2 used should leave 2, was " + machine.milk());
        });
    }

    private static void truckHasMachine(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 40, 0));
        placeTemplate(helper, "ice_cream_truck", where);
        BlockState machine = helper.getLevel().getBlockState(where.offset(2, 2, 4));
        helper.assertTrue(machine.is(ModBlocks.ICE_CREAM_MACHINE.get()), "no Ice Cream Machine inside the truck, found " + machine);
        helper.assertTrue(helper.getLevel().getBlockEntity(where.offset(2, 2, 4)) instanceof com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity,
                "the truck's machine has no block entity");
        helper.succeed();
    }

    /** Heavy Boots are gone, the cave biome exists, trucks only in Sweet Forests, bigger shark and rhino. */
    private static void stage5Registry(GameTestHelper helper) {
        var items = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        helper.assertFalse(items.containsKey(CrazyAlloyRevival.id("heavy_boots")), "heavy_boots is still registered");
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        var cave = biomes.getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.CANDY_CAVE);
        var truckTag = net.minecraft.tags.TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/ice_cream_truck"));
        helper.assertTrue(biomes.getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.SWEET_FOREST).is(truckTag), "trucks must spawn in Sweet Forests");
        helper.assertFalse(biomes.getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.JELLY_BEAN_FIELDS).is(truckTag), "trucks must no longer spawn in Jelly Bean Fields");
        boolean creepers = cave.value().getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap().stream()
                .anyMatch(w -> w.value().type() == ModEntities.BUBBALOO_CREEPER.get());
        helper.assertTrue(creepers, "Bubbaloo Creepers must spawn in Candy Caves");
        helper.assertTrue(ModEntities.JELLY_SHARK.get().getWidth() > 1.5F && ModEntities.BROWN_SUGAR_RHINO.get().getWidth() > 1.4F,
                "the shark and the rhino should be bigger than in 0.4.0");
        helper.succeed();
    }

    // ------------------------------------------------------------------ stage 6

    private static void stage6MobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Mob> mobs = new java.util.ArrayList<>();
        for (var flavor : com.crazyalloy.revival.entity.IceCreamFlavor.values()) {
            var zombie = helper.spawn(ModEntities.ICE_CREAM_ZOMBIE.get(), 1 + flavor.ordinal() * 2, 1, 1);
            zombie.setFlavor(flavor);
            var living = helper.spawn(ModEntities.LIVING_ICE_CREAM.get(), 1 + flavor.ordinal() * 2, 1, 7);
            living.setFlavor(flavor);
            mobs.add(zombie);
            mobs.add(living);
        }
        mobs.add(helper.spawn(ModEntities.ICE_CREAM_BEAST.get(), 2, 1, 4));
        mobs.add(helper.spawn(ModEntities.ICE_CREAM_GARGOYLE.get(), 7, 2, 4));
        mobs.add(helper.spawn(ModEntities.ANGRY_ICE_CREAM_CONE.get(), 5, 1, 5));
        helper.assertTrue(mobs.get(0).getMaxHealth() == 20.0F, "ice cream zombies should have 20 health, got " + mobs.get(0).getMaxHealth());
        helper.assertTrue(mobs.get(8).getMaxHealth() == 100.0F, "the beast should have 100 health, got " + mobs.get(8).getMaxHealth());
        helper.assertTrue(mobs.get(9).getMaxHealth() == 30.0F, "the gargoyle should have 30 health, got " + mobs.get(9).getMaxHealth());
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.succeed();
        });
    }

    /** Mint and chocolate on top, vanilla and strawberry below make one Ultimate Ice Cream; four of a flavour make its block. */
    private static void ultimateRecipe(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipes = level.getServer().getRecipeManager();
        var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 2, List.of(new ItemStack(ModItems.MINT_ICE_CREAM.get()),
                new ItemStack(ModItems.CHOCOLATE_ICE_CREAM.get()), new ItemStack(ModItems.VANILLA_ICE_CREAM.get()), new ItemStack(ModItems.STRAWBERRY_ICE_CREAM.get())));
        ItemStack out = recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
                .map(h -> h.value().assemble(input)).orElse(ItemStack.EMPTY);
        helper.assertTrue(out.is(ModItems.ULTIMATE_ICE_CREAM.get()), "the 2x2 of four flavours did not make an Ultimate Ice Cream: " + out);
        ItemStack choc = new ItemStack(ModItems.CHOCOLATE_ICE_CREAM.get());
        var blockInput = net.minecraft.world.item.crafting.CraftingInput.of(2, 2, List.of(choc.copy(), choc.copy(), choc.copy(), choc.copy()));
        ItemStack block = recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, blockInput, level)
                .map(h -> h.value().assemble(blockInput)).orElse(ItemStack.EMPTY);
        helper.assertTrue(block.is(ModItems.CHOCOLATE_ICE_CREAM_BLOCK.get()), "4 chocolate ice creams did not make the block: " + block);
        helper.succeed();
    }

    /** A 4 x 5 frame of Chocolate Ice Cream Blocks on the X axis, opening 2 x 3 starting at (3, 2, 4). */
    private static void buildFrame(GameTestHelper helper) {
        BlockState frame = ModBlocks.CHOCOLATE_ICE_CREAM_BLOCK.get().defaultBlockState();
        for (int x = 2; x <= 5; x++) {
            for (int y = 1; y <= 5; y++) {
                boolean edge = x == 2 || x == 5 || y == 1 || y == 5;
                helper.setBlock(new BlockPos(x, y, 4), edge ? frame : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void useAmulet(GameTestHelper helper, BlockPos clicked) {
        ServerPlayer player = survivalMockPlayer(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ICE_CREAM_AMULET.get()));
        BlockPos abs = helper.absolutePos(clicked);
        var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(abs), net.minecraft.core.Direction.UP, abs, false);
        player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(player.getMainHandItem().is(ModItems.ICE_CREAM_AMULET.get()), "the amulet should not be used up");
    }

    private static void amuletLightsFrame(GameTestHelper helper) {
        buildFrame(helper);
        // Corners are optional, as for a Nether portal.
        for (BlockPos corner : List.of(new BlockPos(2, 1, 4), new BlockPos(5, 1, 4), new BlockPos(2, 5, 4), new BlockPos(5, 5, 4))) {
            helper.setBlock(corner, net.minecraft.world.level.block.Blocks.AIR);
        }
        useAmulet(helper, new BlockPos(3, 1, 4)); // the top face of the frame's bottom edge, like clicking the inside floor
        for (int x = 3; x <= 4; x++) {
            for (int y = 2; y <= 4; y++) {
                helper.assertBlockPresent(ModBlocks.ICE_CREAM_PORTAL.get(), new BlockPos(x, y, 4));
            }
        }
        // Breaking the frame breaks the portal.
        helper.setBlock(new BlockPos(5, 3, 4), net.minecraft.world.level.block.Blocks.AIR);
        helper.runAfterDelay(2, () -> {
            helper.assertBlockNotPresent(ModBlocks.ICE_CREAM_PORTAL.get(), new BlockPos(4, 3, 4));
            helper.succeed();
        });
    }

    private static void amuletNeedsFrame(GameTestHelper helper) {
        buildFrame(helper);
        helper.setBlock(new BlockPos(2, 3, 4), net.minecraft.world.level.block.Blocks.AIR);
        useAmulet(helper, new BlockPos(3, 1, 4));
        helper.assertBlockNotPresent(ModBlocks.ICE_CREAM_PORTAL.get(), new BlockPos(3, 2, 4));
        // Obsidian is the Nether's frame, not ours.
        buildFrame(helper);
        for (int y = 1; y <= 5; y++) {
            helper.setBlock(new BlockPos(2, y, 4), net.minecraft.world.level.block.Blocks.OBSIDIAN);
        }
        useAmulet(helper, new BlockPos(3, 1, 4));
        helper.assertBlockNotPresent(ModBlocks.ICE_CREAM_PORTAL.get(), new BlockPos(3, 2, 4));
        helper.succeed();
    }

    /**
     * The game test server only creates the Overworld (it ignores datapack dimensions), so real travel is checked on
     * the dev server. Here: the exit builder makes a lit 4 x 5 frame and a found portal is reused.
     */
    private static void portalDestination(GameTestHelper helper) {
        BlockPos near = helper.absolutePos(new BlockPos(3, 1, 4));
        var opening = com.crazyalloy.revival.worldgen.IceCreamPortals.build(helper.getLevel(), near, net.minecraft.core.Direction.Axis.X);
        BlockPos bottom = opening.minCorner;
        helper.assertTrue(opening.axis1Size == 2 && opening.axis2Size == 3, "the exit opening should be 2 x 3");
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 3; y++) {
                helper.assertTrue(helper.getLevel().getBlockState(bottom.offset(x, y, 0)).is(ModBlocks.ICE_CREAM_PORTAL.get()), "the exit portal is not lit at " + x + "," + y);
            }
        }
        helper.assertTrue(com.crazyalloy.revival.worldgen.IceCreamPortals.isFrame(helper.getLevel().getBlockState(bottom.offset(-1, 0, 0))), "no frame beside the exit");
        helper.assertTrue(com.crazyalloy.revival.worldgen.IceCreamPortals.isFrame(helper.getLevel().getBlockState(bottom.below())), "no frame under the exit");
        // From the Overworld the portal targets the Ice Cream Dimension; the test server has none, so no transition (and no crash).
        Pig pig = helper.spawn(EntityType.PIG, 1, 1, 1);
        helper.assertTrue(com.crazyalloy.revival.worldgen.IceCreamPortals.destination(helper.getLevel(), pig, bottom) == null,
                "without the dimension loaded there should be no destination");
        helper.succeed();
    }

    /** Trading experience takes the vendor from level 1 to 5; level 5 sells the amulet for 5 Ultimate Ice Creams. */
    private static void vendorLevelsUp(GameTestHelper helper) {
        com.crazyalloy.revival.entity.IceCreamVendor vendor = helper.spawn(ModEntities.ICE_CREAM_VENDOR.get(), 4, 1, 4);
        helper.assertTrue(vendor.getVendorLevel() == 1, "a new vendor should start at level 1");
        helper.assertFalse(vendor.getOffers().stream().anyMatch(o -> o.getResult().is(ModItems.ICE_CREAM_AMULET.get())), "a new vendor already sells the amulet");
        vendor.addTradeXp(10);
        helper.assertTrue(vendor.getVendorLevel() == 2, "10 xp should reach level 2, got " + vendor.getVendorLevel());
        vendor.addTradeXp(240);
        helper.assertTrue(vendor.getVendorLevel() == 5, "250 xp should reach level 5, got " + vendor.getVendorLevel());
        helper.assertTrue(vendor.getOffers().stream().anyMatch(o -> o.getResult().is(ModItems.ICE_CREAM_AMULET.get())
                && o.getCostA().is(ModItems.ULTIMATE_ICE_CREAM.get()) && o.getCostA().getCount() == 5), "level 5 does not sell the amulet for 5 Ultimate Ice Creams");
        helper.succeed();
    }

    /** A wafer cone on a living ice cream gives its flavour, uses the cone and leaves an angry cone after the player. */
    private static void livingIceCreamScoop(GameTestHelper helper) {
        com.crazyalloy.revival.entity.LivingIceCream living = helper.spawn(ModEntities.LIVING_ICE_CREAM.get(), 4, 1, 4);
        living.setFlavor(com.crazyalloy.revival.entity.IceCreamFlavor.STRAWBERRY);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(6.5, 1, 4.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WAFER_CONE.get(), 2));
        living.interact(player, InteractionHand.MAIN_HAND, living.position());
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "the cone was not used, hand holds " + player.getMainHandItem());
        helper.assertTrue(player.getInventory().contains(new ItemStack(ModItems.STRAWBERRY_ICE_CREAM.get())), "no strawberry ice cream for the player");
        helper.assertFalse(living.isAlive(), "the living ice cream is still there");
        var cones = helper.getLevel().getEntitiesOfClass(com.crazyalloy.revival.entity.AngryIceCreamCone.class, living.getBoundingBox().inflate(2.0));
        helper.assertTrue(cones.size() == 1, "expected 1 angry cone, found " + cones.size());
        helper.assertTrue(cones.get(0).getTarget() == player, "the angry cone is not after the player");
        helper.succeed();
    }

    private static void beastBuffs(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        com.crazyalloy.revival.entity.IceCreamBeast beast = helper.spawn(ModEntities.ICE_CREAM_BEAST.get(), 2, 1, 4);
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 7, 1, 4);
        target.setNoAi(true);
        beast.setTarget(target);
        helper.succeedWhen(() -> {
            helper.assertTrue(beast.hasEffect(MobEffects.SPEED) && beast.hasEffect(MobEffects.STRENGTH)
                    && beast.hasEffect(MobEffects.RESISTANCE) && beast.hasEffect(MobEffects.REGENERATION), "the beast has not buffed itself");
        });
    }

    private static void gargoyleDives(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        com.crazyalloy.revival.entity.IceCreamGargoyle gargoyle = helper.spawn(ModEntities.ICE_CREAM_GARGOYLE.get(), 2, 3, 2);
        helper.assertTrue(gargoyle.isNoGravity(), "the gargoyle should fly");
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 6, 1, 6);
        target.setNoAi(true);
        gargoyle.setTarget(target);
        helper.succeedWhen(() -> helper.assertTrue(target.getHealth() < target.getMaxHealth(), "the gargoyle never hit its target"));
    }

    /** Right-clicking the egg: 60 ticks later the egg is gone and a 300-health dragon stands there. */
    private static void eggSummonsDragon(GameTestHelper helper) {
        BlockPos egg = new BlockPos(4, 1, 4);
        helper.setBlock(egg, ModBlocks.ICE_CREAM_DRAGON_EGG.get());
        ServerPlayer player = survivalMockPlayer(helper);
        BlockPos abs = helper.absolutePos(egg);
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        helper.getLevel().getBlockState(abs).useWithoutItem(helper.getLevel(), player,
                new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(abs), net.minecraft.core.Direction.UP, abs, false));
        helper.runAfterDelay(com.crazyalloy.revival.block.IceCreamDragonEggBlock.SUMMON_TICKS - 5, () -> {
            helper.assertBlockPresent(ModBlocks.ICE_CREAM_DRAGON_EGG.get(), egg);
            helper.assertEntityNotPresent(ModEntities.ICE_CREAM_DRAGON.get());
        });
        helper.runAfterDelay(com.crazyalloy.revival.block.IceCreamDragonEggBlock.SUMMON_TICKS + 3, () -> {
            helper.assertBlockNotPresent(ModBlocks.ICE_CREAM_DRAGON_EGG.get(), egg);
            helper.assertEntityPresent(ModEntities.ICE_CREAM_DRAGON.get());
            var dragon = helper.getLevel().getEntitiesOfClass(com.crazyalloy.revival.entity.IceCreamDragon.class, new net.minecraft.world.phys.AABB(abs).inflate(4)).get(0);
            double expected = com.crazyalloy.revival.config.RevivalConfig.ICE_CREAM_DRAGON_HEALTH.get()
                    * com.crazyalloy.revival.config.RevivalConfig.MOB_HEALTH_MULTIPLIER.get();
            helper.assertTrue(Math.abs(dragon.getMaxHealth() - expected) < 0.5,
                    "the dragon should have about " + expected + " health, got " + dragon.getMaxHealth());
            helper.assertTrue(dragon.isPersistenceRequired(), "the summoned dragon should not despawn");
            dragon.discard();
            helper.succeed();
        });
    }

    private static void dragonVolley(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var dragon = helper.spawn(ModEntities.ICE_CREAM_DRAGON.get(), 1, 1, 4);
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 8, 1, 4);
        target.setNoAi(true);
        // Resistance V blocks all damage but, unlike invulnerability, leaves it a valid target.
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.RESISTANCE, 1000, 4));
        dragon.setTarget(target);
        helper.succeedWhen(() -> {
            var balls = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball.class,
                    new net.minecraft.world.phys.AABB(helper.absolutePos(BlockPos.ZERO)).inflate(16));
            helper.assertTrue(dragon.isAlive(), "the dragon died or was removed: " + dragon.getRemovalReason());
            helper.assertFalse(balls.isEmpty(), "the dragon has not fired, busy " + dragon.isBusy() + " target " + dragon.getTarget() + " ticks " + dragon.tickCount);
            balls.forEach(net.minecraft.world.entity.Entity::discard);
            dragon.discard();
        });
    }

    /** Falling below 2/3 health gives Regeneration; below 80% with a target it roars and calls angry cones. */
    private static void dragonRegenAndCones(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var dragon = helper.spawn(ModEntities.ICE_CREAM_DRAGON.get(), 4, 1, 4);
        Mob target = helper.spawn(EntityType.IRON_GOLEM, 7, 1, 7);
        target.setNoAi(true);
        // Resistance V blocks all damage but, unlike invulnerability, leaves it a valid target.
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.RESISTANCE, 1000, 4));
        dragon.setTarget(target);
        dragon.setHealth(dragon.getMaxHealth() * 0.6F);
        helper.runAfterDelay(5, () -> helper.assertTrue(dragon.hasEffect(MobEffects.REGENERATION), "no regeneration below 2/3 health"));
        helper.succeedWhen(() -> {
            helper.assertTrue(dragon.isAlive(), "the dragon died or was removed: " + dragon.getRemovalReason());
            var cones = helper.getLevel().getEntitiesOfClass(com.crazyalloy.revival.entity.AngryIceCreamCone.class, dragon.getBoundingBox().inflate(8));
            helper.assertTrue(cones.size() >= 2, "the dragon did not call its cones, found " + cones.size());
            cones.forEach(net.minecraft.world.entity.Entity::discard);
            dragon.discard();
        });
    }

    /** 10-15 ice creams of each flavour and 5-10 Ultimate Ice Creams. */
    private static void dragonLoot(GameTestHelper helper) {
        var dragon = helper.spawn(ModEntities.ICE_CREAM_DRAGON.get(), 4, 1, 4);
        dragon.kill(helper.getLevel());
        helper.runAfterDelay(5, () -> {
            var items = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12));
            java.util.function.ToIntFunction<net.minecraft.world.item.Item> count = item -> items.stream()
                    .filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
            for (var item : List.of(ModItems.CHOCOLATE_ICE_CREAM.get(), ModItems.VANILLA_ICE_CREAM.get(), ModItems.STRAWBERRY_ICE_CREAM.get(), ModItems.MINT_ICE_CREAM.get())) {
                int n = count.applyAsInt(item);
                helper.assertTrue(n >= 10 && n <= 15, "expected 10-15 " + item + ", got " + n);
            }
            int ultimate = count.applyAsInt(ModItems.ULTIMATE_ICE_CREAM.get());
            helper.assertTrue(ultimate >= 5 && ultimate <= 10, "expected 5-10 Ultimate Ice Creams, got " + ultimate);
            helper.succeed();
        });
    }

    private static void nestTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 40, 0));
        placeTemplate(helper, "ice_cream_nest", where);
        var level = helper.getLevel();
        helper.assertTrue(level.getBlockState(where.offset(18, 11, 18)).is(ModBlocks.ICE_CREAM_DRAGON_EGG.get()), "no egg in the middle of the nest");
        helper.assertTrue(level.getBlockState(where.offset(18, 10, 18)).is(net.minecraft.world.level.block.Blocks.OBSIDIAN), "the egg is not on obsidian");
        helper.assertTrue(level.getBlockState(where.offset(18, 11, 11)).is(net.minecraft.world.level.block.Blocks.OBSIDIAN), "no obsidian rim");
        helper.assertTrue(level.getBlockState(where.offset(18, 5, 18)).getBlock() instanceof net.minecraft.world.level.block.Block b
                && net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath().endsWith("_ice_cream_block"), "the platform does not stand on ice cream");
        helper.succeed();
    }

    /** The dimension and its biome load, the biome hosts the nest and its creatures, and the ice cream machine knows mint. */
    private static void stage6Registry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        helper.assertTrue(access.lookupOrThrow(Registries.DIMENSION_TYPE).containsKey(CrazyAlloyRevival.id("ice_cream")), "no ice_cream dimension type");
        helper.assertTrue(access.lookupOrThrow(Registries.NOISE_SETTINGS).containsKey(CrazyAlloyRevival.id("ice_cream")), "no ice_cream noise settings");
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        var plains = biomes.getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.ICE_CREAM_PLAINS);
        var nestTag = net.minecraft.tags.TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/ice_cream_nest"));
        helper.assertTrue(plains.is(nestTag), "nests must spawn in the Ice Cream Plains");
        var monsters = plains.value().getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap();
        helper.assertTrue(monsters.stream().anyMatch(w -> w.value().type() == ModEntities.ICE_CREAM_BEAST.get()), "no beasts in the Ice Cream Plains");
        helper.assertTrue(monsters.stream().anyMatch(w -> w.value().type() == ModEntities.ICE_CREAM_GARGOYLE.get()), "no gargoyles in the Ice Cream Plains");
        var creatures = plains.value().getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.CREATURE).unwrap();
        helper.assertTrue(creatures.stream().anyMatch(w -> w.value().type() == ModEntities.LIVING_ICE_CREAM.get()), "no living ice creams in the Ice Cream Plains");
        helper.assertTrue(ModBlocks.CHOCOLATE_ICE_CREAM_BLOCK.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL),
                "ice cream blocks should be dug with a shovel");
        helper.succeed();
    }

    /**
     * One zombie type and one living ice cream type with the flavour as a saved variant (one spawn egg each), the
     * flavour in the name and in the drop; the Beast and the Dragon got bigger.
     */
    private static void flavorVariants(GameTestHelper helper) {
        var items = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        var types = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE;
        for (String old : List.of("chocolate_ice_cream_zombie", "mint_ice_cream_zombie", "living_vanilla_ice_cream", "living_strawberry_ice_cream")) {
            helper.assertFalse(types.containsKey(CrazyAlloyRevival.id(old)), old + " is still a separate entity type");
            helper.assertFalse(items.containsKey(CrazyAlloyRevival.id(old + "_spawn_egg")), old + " still has its own spawn egg");
        }
        helper.assertTrue(items.containsKey(CrazyAlloyRevival.id("ice_cream_zombie_spawn_egg")) && items.containsKey(CrazyAlloyRevival.id("living_ice_cream_spawn_egg")),
                "missing the shared spawn eggs");
        var level = helper.getLevel();
        // A spawn egg / natural spawn rolls a flavour; over 40 rolls all four should come up.
        java.util.Set<com.crazyalloy.revival.entity.IceCreamFlavor> rolled = java.util.EnumSet.noneOf(com.crazyalloy.revival.entity.IceCreamFlavor.class);
        for (int i = 0; i < 40; i++) {
            var z = ModEntities.ICE_CREAM_ZOMBIE.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            z.finalizeSpawn(level, level.getCurrentDifficultyAt(helper.absolutePos(BlockPos.ZERO)), EntitySpawnReason.SPAWN_ITEM_USE, null);
            rolled.add(z.flavor());
        }
        helper.assertTrue(rolled.size() == 4, "spawned flavours: " + rolled);
        // The flavour survives a save and load, and shows in the name.
        var zombie = helper.spawn(ModEntities.ICE_CREAM_ZOMBIE.get(), 2, 1, 2);
        zombie.setFlavor(com.crazyalloy.revival.entity.IceCreamFlavor.MINT);
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithoutContext(net.minecraft.util.ProblemReporter.DISCARDING);
        zombie.saveWithoutId(out);
        var copy = ModEntities.ICE_CREAM_ZOMBIE.get().create(level, EntitySpawnReason.LOAD);
        copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
        helper.assertTrue(copy.flavor() == com.crazyalloy.revival.entity.IceCreamFlavor.MINT, "the flavour was not saved, got " + copy.flavor());
        helper.assertTrue(zombie.getName().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t
                && t.getKey().equals("entity.crazyalloy_revival.ice_cream_zombie.mint"), "the name should carry the flavour: " + zombie.getName());
        // Killing a mint zombie drops mint ice cream (0-1, so try a few).
        boolean mint = false;
        for (int i = 0; i < 12 && !mint; i++) {
            var z = helper.spawn(ModEntities.ICE_CREAM_ZOMBIE.get(), 6, 1, 6);
            z.setFlavor(com.crazyalloy.revival.entity.IceCreamFlavor.MINT);
            z.kill(level);
            mint = !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12),
                    e -> e.getItem().is(ModItems.MINT_ICE_CREAM.get())).isEmpty();
        }
        helper.assertTrue(mint, "12 mint zombies dropped no mint ice cream");
        helper.assertTrue(ModEntities.ICE_CREAM_BEAST.get().getHeight() > 3.5F, "the beast should be bigger");
        helper.assertTrue(ModEntities.ICE_CREAM_DRAGON.get().getWidth() > 3.5F && ModEntities.ICE_CREAM_DRAGON.get().getHeight() > 4.5F, "the dragon should be bigger");
        helper.succeed();
    }
    // ------------------------------------------------------------------ stage 7: the Bank (Overworld tab)

    private static void stage7MobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Mob> mobs = List.of(helper.spawn(ModEntities.GUARD_DINOSAUR.get(), 2, 1, 2), helper.spawn(ModEntities.SEGWAY.get(), 6, 1, 6));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.assertTrue(mobs.get(0).getMaxHealth() == 30.0F && mobs.get(0).getAttributeValue(Attributes.ATTACK_DAMAGE) == 5.0,
                    "guard dinosaur should have 30 health and 5 damage");
            helper.assertTrue(mobs.get(1).getMaxHealth() == 20.0F && mobs.get(1).getAttributeValue(Attributes.ATTACK_DAMAGE) == 3.0,
                    "segway should have 20 health and 3 damage");
            helper.succeed();
        });
    }

    /** Every row of the original table, one unit at a time; refused materials and a full output change nothing. */
    private static void converterTable(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.MINERAL_CONVERTER.get());
        var converter = helper.getBlockEntity(pos, com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.class);
        record Row(net.minecraft.world.item.Item item, int money, int coin) {}
        List<Row> table = List.of(new Row(Items.COPPER_INGOT, 1, 1), new Row(Items.IRON_INGOT, 2, 2), new Row(Items.GOLD_INGOT, 3, 5),
                new Row(Items.EMERALD, 7, 10), new Row(Items.DIAMOND, 10, 15), new Row(ModItems.TOURMALINE.get(), 20, 20),
                new Row(Items.NETHERITE_INGOT, 64, 64));
        int slotIn = com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.SLOT_INPUT;
        int slotMoney = com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.SLOT_MONEY;
        int slotCoin = com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.SLOT_COIN;
        for (Row row : table) {
            converter.setItem(slotMoney, ItemStack.EMPTY);
            converter.setItem(slotCoin, ItemStack.EMPTY);
            converter.setItem(slotIn, new ItemStack(row.item(), 2));
            helper.assertTrue(converter.convert(), "converting " + row.item() + " failed");
            ItemStack money = converter.getItem(slotMoney);
            ItemStack coin = converter.getItem(slotCoin);
            helper.assertTrue(money.is(ModItems.MONEY.get()) && money.getCount() == row.money(), row.item() + " should give " + row.money() + " money, got " + money);
            helper.assertTrue(coin.is(ModItems.COIN.get()) && coin.getCount() == row.coin(), row.item() + " should give " + row.coin() + " coins, got " + coin);
            helper.assertTrue(converter.getItem(slotIn).getCount() == 1, "one unit of " + row.item() + " should be used");
        }
        // The netherite row filled both slots to 64: a second netherite ingot must wait.
        helper.assertFalse(converter.convert(), "converted although the output slots are full");
        helper.assertTrue(converter.getItem(slotIn).getCount() == 1, "a refused conversion used the material");
        converter.setItem(slotMoney, ItemStack.EMPTY);
        converter.setItem(slotCoin, ItemStack.EMPTY);
        converter.setItem(slotIn, new ItemStack(Items.COBBLESTONE));
        helper.assertFalse(converter.convert(), "cobblestone is not on the table");
        helper.assertTrue(converter.getItem(slotMoney).isEmpty() && converter.getItem(slotIn).getCount() == 1, "a refused material changed the slots");
        helper.succeed();
    }

    /** The Convert button reaches the server through the menu (as the client's button click does). */
    private static void converterButton(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.MINERAL_CONVERTER.get());
        var converter = helper.getBlockEntity(pos, com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.class);
        converter.setItem(com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.SLOT_INPUT, new ItemStack(Items.DIAMOND, 3));
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 6.5)));
        var menu = (com.crazyalloy.revival.menu.MineralConverterMenu) converter.createMenu(1, player.getInventory(), player);
        helper.assertTrue(menu.money() == 10 && menu.coin() == 15 && menu.ready(), "the screen preview should show 10 + 15 for a diamond");
        menu.clickMenuButton(player, com.crazyalloy.revival.menu.MineralConverterMenu.BUTTON_CONVERT);
        menu.clickMenuButton(player, com.crazyalloy.revival.menu.MineralConverterMenu.BUTTON_CONVERT);
        helper.assertTrue(converter.getItem(com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.SLOT_MONEY).getCount() == 20,
                "two presses should give 20 money");
        helper.assertTrue(converter.getItem(com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.SLOT_COIN).getCount() == 30,
                "two presses should give 30 coins");
        helper.assertTrue(converter.getItem(com.crazyalloy.revival.block.entity.MineralConverterBlockEntity.SLOT_INPUT).getCount() == 1,
                "two presses should use two diamonds");
        helper.succeed();
    }

    /**
     * A guard that spots a player first stops and raises the alarm (the player is not hit during the pause); the
     * alarm sends the other guard and the Segway (both without AI, so only the alarm can give them a target) after
     * the same player; then the guard attacks.
     */
    private static void guardAlarm(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var guard = helper.spawn(ModEntities.GUARD_DINOSAUR.get(), 2, 1, 2);
        var other = helper.spawn(ModEntities.GUARD_DINOSAUR.get(), 7, 1, 7);
        var segway = helper.spawn(ModEntities.SEGWAY.get(), 7, 1, 2);
        other.setNoAi(true);
        segway.setNoAi(true);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(5.5, 1, 4.5)));
        float[] healthAtAlarm = {-1.0F};
        helper.onEachTick(() -> {
            if (healthAtAlarm[0] < 0.0F && other.getTarget() == player) {
                healthAtAlarm[0] = player.getHealth();
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(guard.getTarget() == player, "the guard did not notice the player");
            helper.assertTrue(other.getTarget() == player, "the alarm did not reach the other guard");
            helper.assertTrue(segway.getTarget() == player, "the alarm did not reach the Segway");
            helper.assertTrue(healthAtAlarm[0] == player.getMaxHealth(), "the player was hit before the alarm, health " + healthAtAlarm[0]);
            helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the guard never attacked after the alarm");
        });
    }

    /** Each shot uses one ammo and one point of durability, and the bullet hurts what it hits. */
    private static void ak47Fires(GameTestHelper helper) {
        ServerPlayer player = survivalMockPlayer(helper);
        Pig pig = helper.spawn(EntityType.PIG, 2, 1, 7);
        pig.setNoAi(true);
        Vec3 eye = helper.absoluteVec(new Vec3(2.5, 1, 2.5));
        player.snapTo(eye.x, eye.y, eye.z, 0.0F, 12.0F);
        ItemStack gun = new ItemStack(ModItems.AK47.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        player.getInventory().add(new ItemStack(ModItems.AK47_AMMO.get(), 5));
        helper.assertTrue(com.crazyalloy.revival.item.Ak47Item.fire(helper.getLevel(), player, gun), "the AK47 did not fire");
        int ammo = player.getInventory().countItem(ModItems.AK47_AMMO.get());
        helper.assertTrue(ammo == 4, "one shot should use one ammo, 4 left, found " + ammo);
        helper.assertTrue(gun.getDamageValue() == 1, "one shot should cost one durability");
        helper.succeedWhen(() -> helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "the bullet did not hit the pig"));
    }

    /** The bank: guards in the security room, four vault chests behind obsidian with bank loot, the gold "$". */
    private static void bankTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 100, 0));
        placeTemplate(helper, "bank", where);
        var level = helper.getLevel();
        // Entities in freshly loaded chunks only become visible once those chunks tick, so check a few ticks later.
        helper.runAfterDelay(5, () -> bankTemplateChecks(helper, where));
    }

    private static void bankTemplateChecks(GameTestHelper helper, BlockPos where) {
        var level = helper.getLevel();
        var box = new net.minecraft.world.phys.AABB(where.getX(), where.getY(), where.getZ(), where.getX() + 21, where.getY() + 22, where.getZ() + 48);
        List<net.minecraft.world.entity.Entity> found = level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, box, e -> !(e instanceof Player));
        long dinos = found.stream().filter(e -> e instanceof com.crazyalloy.revival.entity.GuardDinosaur).count();
        long segways = found.stream().filter(e -> e instanceof com.crazyalloy.revival.entity.Segway).count();
        helper.assertTrue(dinos == 2 && segways == 1, "expected 2 guard dinosaurs and 1 segway, found " + dinos + " and " + segways);
        helper.assertTrue(level.getBlockState(where.offset(10, 14, 3)).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK), "no gold $ on the facade");
        helper.assertTrue(level.getBlockState(where.offset(10, 1, 4)).is(net.minecraft.world.level.block.Blocks.IRON_DOOR), "no iron front door");
        helper.assertTrue(level.getBlockState(where.offset(2, 5, 2)).is(net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR), "no fluted column");
        for (int x = 1; x <= 19; x++) {
            helper.assertTrue(level.getBlockState(where.offset(x, 2, 43)).is(net.minecraft.world.level.block.Blocks.OBSIDIAN), "gap in the obsidian barrier at x " + x);
        }
        int spawners = 0;
        for (BlockPos p : BlockPos.betweenClosed(where, where.offset(20, 3, 47))) {
            if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity) {
                spawners++;
            }
        }
        helper.assertTrue(spawners == 3, "expected 3 spawners (2 guard dinosaurs, 1 segway), found " + spawners);
        java.util.Set<net.minecraft.world.item.Item> allowed = java.util.Set.of(ModItems.MONEY.get(), ModItems.COIN.get(), Items.GOLD_INGOT,
                Items.EMERALD, Items.DIAMOND, ModItems.AK47.get(), ModItems.AK47_AMMO.get(), ModItems.MINERAL_CONVERTER.get());
        int stacks = 0;
        for (int x : new int[] {4, 8, 12, 16}) {
            var chest = level.getBlockEntity(where.offset(x, 1, 46));
            helper.assertTrue(chest instanceof net.minecraft.world.level.block.entity.ChestBlockEntity, "no vault chest at x " + x);
            var c = (net.minecraft.world.level.block.entity.ChestBlockEntity) chest;
            c.unpackLootTable(null);
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack stack = c.getItem(i);
                if (!stack.isEmpty()) {
                    stacks++;
                    helper.assertTrue(allowed.contains(stack.getItem()), "unexpected vault loot " + stack);
                }
            }
        }
        helper.assertTrue(stacks >= 4, "the four vault chests held only " + stacks + " stacks");
        helper.succeed();
    }

    /** The bank is registered for Plains only, the converter knows the 7 materials, and the Overworld tab holds the new items. */
    private static void stage7Registry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id("bank")), "no bank structure");
        var biomes = access.lookupOrThrow(Registries.BIOME);
        var bankTag = net.minecraft.tags.TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/bank"));
        helper.assertTrue(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS).is(bankTag), "banks must generate in Plains");
        helper.assertFalse(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.FOREST).is(bankTag), "banks should only generate in Plains");
        long recipes = helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(h -> h.value().getType() == com.crazyalloy.revival.registry.ModRecipes.MINERAL_CONVERTER_TYPE.get()).count();
        helper.assertTrue(recipes == 7, "expected 7 mineral converter recipes, found " + recipes);
        helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(CrazyAlloyRevival.id("overworld")), "no Overworld tab");
        var overworld = ModItems.OVERWORLD_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(ModItems.MINERAL_CONVERTER.get().asItem(), ModItems.MONEY.get(), ModItems.COIN.get(), ModItems.AK47.get(),
                ModItems.AK47_AMMO.get(), ModItems.GUARD_DINOSAUR_SPAWN_EGG.get(), ModItems.SEGWAY_SPAWN_EGG.get())) {
            helper.assertTrue(overworld.contains(item), item + " is missing from the Overworld tab");
        }
        helper.assertFalse(ModItems.TAB_ORDER.stream().anyMatch(d -> d.get() == ModItems.MONEY.get()), "money should not be in the candy tab");
        helper.succeed();
    }

    // ------------------------------------------------------------------ stage 8

    private static void stage8MobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Mob> mobs = List.of(helper.spawn(ModEntities.TROLL.get(), 2, 1, 2), helper.spawn(ModEntities.FAIRY.get(), 6, 2, 2),
                helper.spawn(ModEntities.EVIL_FAIRY.get(), 6, 2, 6), helper.spawn(ModEntities.ENT.get(), 2, 1, 6));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                // The evil fairy hunts fairies, so the fairy may be dead, but only by its hand.
                boolean killedByEvil = mob == mobs.get(1) && mob.getLastHurtByMob() == mobs.get(2);
                helper.assertTrue(mob.isAlive() || killedByEvil, mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.assertTrue(mobs.get(0).getMaxHealth() == 40.0F && mobs.get(0).getAttributeValue(Attributes.ATTACK_DAMAGE) == 7.0, "troll should have 40 health and 7 damage");
            helper.assertTrue(mobs.get(1).getMaxHealth() == 6.0F, "fairy should have 6 health");
            helper.assertTrue(mobs.get(2).getMaxHealth() == 10.0F && mobs.get(2).getAttributeValue(Attributes.ATTACK_DAMAGE) == 3.0, "evil fairy should have 10 health and 3 damage");
            helper.assertTrue(mobs.get(3).getMaxHealth() == 80.0F && mobs.get(3).getAttributeValue(Attributes.ATTACK_DAMAGE) == 9.0, "ent should have 80 health and 9 damage");
            helper.succeed();
        });
    }

    private static void jarCatchesFairy(GameTestHelper helper) {
        var fairy = helper.spawn(ModEntities.FAIRY.get(), 4, 1, 4);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.JAR.get(), 3));
        fairy.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(fairy.isRemoved(), "the fairy was not caught");
        helper.assertTrue(player.getInventory().countItem(ModItems.JAR.get()) == 2, "catching should use up one jar");
        helper.assertTrue(player.getInventory().countItem(ModItems.JAR_WITH_A_FAIRY.get()) == 1, "catching did not give a Jar With A Fairy");
        helper.succeed();
    }

    private static void fairyJarReleases(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.JAR_WITH_A_FAIRY.get()));
        BlockPos floor = helper.absolutePos(new BlockPos(4, 0, 4));
        var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), net.minecraft.core.Direction.UP, floor, false);
        player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertEntityPresent(ModEntities.FAIRY.get());
        helper.assertTrue(player.getMainHandItem().is(ModItems.JAR.get()), "releasing should give the empty jar back");
        helper.succeed();
    }

    private static void elixirCuresEvilFairy(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var evil = helper.spawn(ModEntities.EVIL_FAIRY.get(), 4, 2, 4);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ELIXIR_OF_LIFE.get()));
        evil.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(evil.isCuring(), "the elixir did not start the cure");
        helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "the elixir was not used up");
        var adv = helper.getLevel().getServer().getAdvancements().get(CrazyAlloyRevival.id("the_miracle_of_life"));
        helper.assertTrue(adv != null, "missing advancement the_miracle_of_life");
        helper.runAfterDelay(com.crazyalloy.revival.entity.EvilFairy.CURE_TICKS + 5, () -> {
            helper.assertEntityNotPresent(ModEntities.EVIL_FAIRY.get());
            helper.assertEntityPresent(ModEntities.FAIRY.get());
            helper.assertTrue(player.getAdvancements().getOrStartProgress(adv).isDone(), "The Miracle Of Life was not granted");
            player.discard();
            helper.succeed();
        });
    }

    private static void trollFightsBack(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var troll = helper.spawn(ModEntities.TROLL.get(), 2, 1, 4);
        Mob attacker = helper.spawn(EntityType.PIG, 6, 1, 4);
        helper.assertFalse(com.crazyalloy.revival.entity.Troll.isEnemy(attacker), "a pig should not be a troll enemy");
        // Hit it after a few ticks: a hit on the spawn tick has the same timestamp HurtByTargetGoal starts from.
        helper.runAfterDelay(5, () -> {
            troll.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1.0F);
            // The troll may kill the pig quickly, which clears its target, so a hit from the troll also counts.
            helper.succeedWhen(() -> helper.assertTrue(troll.getTarget() == attacker || attacker.getLastHurtByMob() == troll,
                    "the troll did not turn on whoever hit it"));
        });
    }

    private static void entUproots(GameTestHelper helper) {
        var ent = helper.spawn(ModEntities.ENT.get(), 4, 1, 4);
        ent.setRooted(1000);
        helper.assertTrue(ent.isRooted(), "the ent did not take root");
        Vec3 start = ent.position();
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(ent.position().distanceTo(start) < 0.05, "a rooted ent moved");
            Mob attacker = helper.spawn(EntityType.PIG, 7, 1, 4);
            ent.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1.0F);
            helper.assertFalse(ent.isRooted(), "the ent stayed rooted after being hit");
            helper.succeed();
        });
    }

    private static void giantMushroomGrows(GameTestHelper helper) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 0, z), ModBlocks.MYSTIC_DIRT.get());
            }
        }
        var level = helper.getLevel();
        var feature = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
                .getValue(CrazyAlloyRevival.id("giant_red_mushroom"));
        helper.assertTrue(feature != null, "missing configured feature giant_red_mushroom");
        BlockPos origin = helper.absolutePos(new BlockPos(4, 1, 4));
        boolean placed = false;
        for (int i = 0; i < 10 && !placed; i++) {
            placed = feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(), origin);
        }
        helper.assertTrue(placed, "the giant mushroom did not generate");
        helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.MUSHROOM_STEM, new BlockPos(4, 1, 4));
        int caps = 0;
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-7, 0, -7), origin.offset(7, 14, 7))) {
            if (level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.RED_MUSHROOM_BLOCK)) {
                caps++;
            }
        }
        helper.assertTrue(caps > 40, "the cap is too small: " + caps + " red mushroom blocks");
        helper.succeed();
    }

    private static void mysticSaplingGrows(GameTestHelper helper) {
        BlockPos soil = new BlockPos(4, 0, 4);
        BlockPos sapling = soil.above();
        helper.setBlock(soil, ModBlocks.MYSTIC_GRASS_BLOCK.get());
        helper.setBlock(sapling, ModBlocks.MYSTIC_SAPLING.get());
        BlockPos abs = helper.absolutePos(sapling);
        for (int i = 0; i < 40 && helper.getLevel().getBlockState(abs).getBlock() instanceof SaplingBlock; i++) {
            BlockState state = helper.getLevel().getBlockState(abs);
            ((SaplingBlock) state.getBlock()).advanceTree(helper.getLevel(), abs, state, helper.getLevel().getRandom());
        }
        helper.assertBlockPresent(ModBlocks.MYSTIC_LOG.get(), sapling);
        helper.succeed();
    }

    private static void stage8Registry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var biomes = access.lookupOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.containsKey(CrazyAlloyRevival.id("mystic_grove")), "no mystic_grove biome");
        var grove = biomes.getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.MYSTIC_GROVE);
        helper.assertTrue(grove.is(net.minecraft.tags.BiomeTags.IS_OVERWORLD), "mystic grove should be an overworld biome");
        helper.assertTrue(grove.is(net.minecraft.tags.BiomeTags.IS_FOREST), "mystic grove should be a forest");
        helper.assertTrue(access.lookupOrThrow(Registries.ENTITY_TYPE).getOrThrow(ModEntities.TROLL.getKey()).value() == ModEntities.TROLL.get(), "troll not registered");
        var recipes = helper.getLevel().getServer().getRecipeManager();
        for (String id : List.of("mystic_planks", "jar", "elixir_of_life", "mystic_door", "mystic_fence")) {
            helper.assertTrue(recipes.byKey(net.minecraft.resources.ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id(id))).isPresent(), "missing recipe " + id);
        }
        helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(CrazyAlloyRevival.id("land_of_fantastic_things")) != null, "missing advancement land_of_fantastic_things");
        helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(CrazyAlloyRevival.id("enchanted")), "no Enchanted tab");
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(ModItems.JAR.get(), ModItems.JAR_WITH_A_FAIRY.get(), ModItems.ELIXIR_OF_LIFE.get(), ModItems.TROLL_SPAWN_EGG.get(),
                ModItems.FAIRY_SPAWN_EGG.get(), ModItems.EVIL_FAIRY_SPAWN_EGG.get(), ModItems.ENT_SPAWN_EGG.get(),
                ModBlocks.MYSTIC_GRASS_BLOCK.get().asItem(), ModBlocks.MYSTIC_LOG.get().asItem(), ModBlocks.MYSTIC_PRESSURE_PLATE.get().asItem())) {
            helper.assertTrue(enchanted.contains(item), item + " is missing from the Enchanted tab");
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ shadow creatures

    private static void shadowMobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Mob> mobs = List.of(helper.spawn(ModEntities.SHADOW_EYE.get(), 2, 2, 2), helper.spawn(ModEntities.SHADOW_WANDERER.get(), 6, 1, 6));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.assertTrue(mobs.get(0).getMaxHealth() == 16.0F, "shadow eye should have 16 health");
            helper.assertTrue(mobs.get(1).getMaxHealth() == 30.0F && mobs.get(1).getAttributeValue(Attributes.ATTACK_DAMAGE) == 6.0,
                    "shadow wanderer should have 30 health and 6 damage");
            helper.assertTrue(mobs.get(0).getY() >= helper.absoluteVec(Vec3.ZERO).y + 1.5, "the shadow eye should float above the ground");
            helper.succeed();
        });
    }

    private static void trollHuntsWanderer(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var troll = helper.spawn(ModEntities.TROLL.get(), 1, 1, 4);
        var wanderer = helper.spawn(ModEntities.SHADOW_WANDERER.get(), 7, 1, 4);
        wanderer.setNoAi(true);
        helper.assertTrue(com.crazyalloy.revival.entity.Troll.isEnemy(wanderer), "the shadow wanderer should be a troll enemy");
        helper.succeedWhen(() -> helper.assertTrue(troll.getTarget() == wanderer || wanderer.getLastHurtByMob() == troll,
                "the troll did not go after the shadow wanderer"));
    }

    private static void trollHuntsEye(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var troll = helper.spawn(ModEntities.TROLL.get(), 1, 1, 4);
        var eye = helper.spawn(ModEntities.SHADOW_EYE.get(), 7, 2, 4);
        eye.setNoAi(true);
        helper.assertTrue(com.crazyalloy.revival.entity.Troll.isEnemy(eye), "the shadow eye should be a troll enemy");
        helper.succeedWhen(() -> helper.assertTrue(troll.getTarget() == eye, "the troll did not go after the shadow eye"));
    }

    /** A clear line hurts and slows; a wall in between makes the gaze miss. */
    private static void shadowEyeGaze(GameTestHelper helper) {
        var level = helper.getLevel();
        var eye = helper.spawn(ModEntities.SHADOW_EYE.get(), 1, 2, 4);
        eye.setNoAi(true);
        var pig = helper.spawn(EntityType.PIG, 6, 1, 4);
        pig.setNoAi(true);
        helper.assertTrue(eye.gaze(level, pig), "the gaze missed a pig in plain sight");
        helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "the gaze did no damage");
        helper.assertTrue(pig.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS), "the gaze did not slow the pig");
        var pig2 = helper.spawn(EntityType.PIG, 6, 1, 7);
        pig2.setNoAi(true);
        for (int y = 1; y <= 4; y++) {
            for (int z = 6; z <= 8; z++) {
                helper.setBlock(new BlockPos(4, y, z), net.minecraft.world.level.block.Blocks.STONE);
            }
        }
        eye.snapTo(helper.absoluteVec(new Vec3(1.5, 2, 7.5)));
        helper.assertFalse(eye.gaze(level, pig2), "the gaze went through a wall");
        helper.assertTrue(pig2.getHealth() == pig2.getMaxHealth(), "a pig behind a wall was hurt");
        helper.succeed();
    }

    /** With a target in sight the eye warns, then strikes on its own. */
    private static void shadowEyeGazeGoal(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var eye = helper.spawn(ModEntities.SHADOW_EYE.get(), 1, 2, 4);
        var pig = helper.spawn(EntityType.PIG, 7, 1, 4);
        pig.setNoAi(true);
        pig.setInvulnerable(false);
        eye.setTarget(pig);
        helper.succeedWhen(() -> {
            eye.setTarget(pig);
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "the shadow eye never struck its target");
        });
    }

    private static void wandererClaws(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var wanderer = helper.spawn(ModEntities.SHADOW_WANDERER.get(), 2, 1, 4);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(6.5, 1, 4.5)));
        helper.succeedWhen(() -> {
            helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the shadow wanderer did not attack the player");
            player.discard();
        });
    }

    private static void shadowNightSpawns(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        server.getCommands().performPrefixedCommand(source, "time set noon");
        helper.runAfterDelay(3, () -> {
            helper.assertFalse(com.crazyalloy.revival.entity.ShadowWanderer.nightOrNotNatural(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.NATURAL),
                    "shadow creatures should not spawn naturally at noon");
            helper.assertTrue(com.crazyalloy.revival.entity.ShadowWanderer.nightOrNotNatural(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE),
                    "spawn eggs should work by day");
            server.getCommands().performPrefixedCommand(source, "time set midnight");
            helper.runAfterDelay(3, () -> {
                boolean night = com.crazyalloy.revival.entity.ShadowWanderer.nightOrNotNatural(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.NATURAL);
                server.getCommands().performPrefixedCommand(source, "time set day");
                helper.assertTrue(night, "shadow creatures should spawn naturally at midnight");
                helper.succeed();
            });
        });
    }

    private static void shadowRegistry(GameTestHelper helper) {
        var grove = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.MYSTIC_GROVE);
        var monsters = grove.value().getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap().stream().map(w -> w.value().type()).toList();
        helper.assertTrue(monsters.contains(ModEntities.SHADOW_EYE.get()), "the shadow eye does not spawn in the mystic grove");
        helper.assertTrue(monsters.contains(ModEntities.SHADOW_WANDERER.get()), "the shadow wanderer does not spawn in the mystic grove");
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        helper.assertTrue(enchanted.contains(ModItems.SHADOW_EYE_SPAWN_EGG.get()) && enchanted.contains(ModItems.SHADOW_WANDERER_SPAWN_EGG.get()),
                "shadow spawn eggs missing from the Enchanted tab");
        helper.succeed();
    }

    // ------------------------------------------------------------------ wizard, dwarf, mushrooms

    private static void dwellersTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Mob> mobs = List.of(helper.spawn(ModEntities.WIZARD.get(), 2, 1, 2), helper.spawn(ModEntities.DWARF.get(), 6, 1, 6));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
                helper.assertTrue(mob.getMaxHealth() == 20.0F, mob.getType().toShortString() + " should have 20 health");
                helper.assertFalse(mob.removeWhenFarAway(1000.0), mob.getType().toShortString() + " should never despawn");
            }
            helper.succeed();
        });
    }

    private static void wizardTrades(GameTestHelper helper) {
        var wizard = helper.spawn(ModEntities.WIZARD.get(), 4, 1, 4);
        wizard.setNoAi(true);
        var offers = wizard.getOffers();
        helper.assertTrue(offers.size() == 6, "expected 6 wizard emerald offers, got " + offers.size());
        helper.assertTrue(offers.stream().anyMatch(o -> o.getCostA().is(ModItems.PURPLE_MUSHROOM.get()) && o.getResult().is(Items.EMERALD)), "does not buy purple mushrooms");
        helper.assertTrue(offers.stream().anyMatch(o -> o.getCostA().is(ModItems.BLUE_MUSHROOM.get()) && o.getResult().is(Items.EMERALD)), "does not buy blue mushrooms");
        // A completed trade uses the offer up once and drops experience.
        var jar = offers.stream().filter(o -> o.getResult().is(ModItems.JAR.get())).findFirst().orElseThrow();
        wizard.notifyTrade(jar);
        helper.assertTrue(jar.getUses() == 1, "the trade was not counted");
        helper.runAfterDelay(1, () -> {
            var box = wizard.getBoundingBox().inflate(3.0);
            helper.assertFalse(helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, box).isEmpty(), "trading gave no experience");
            helper.succeed();
        });
    }

    private static void dwarfTrades(GameTestHelper helper) {
        var dwarf = helper.spawn(ModEntities.DWARF.get(), 4, 1, 4);
        dwarf.setNoAi(true);
        var offers = dwarf.getOffers();
        helper.assertTrue(offers.size() == 7, "expected 7 dwarf offers, got " + offers.size());
        helper.assertTrue(offers.stream().anyMatch(o -> o.getCostA().is(Items.RAW_IRON) && o.getResult().is(Items.EMERALD)), "does not buy raw iron");
        helper.assertTrue(offers.stream().anyMatch(o -> o.getCostA().is(Items.EMERALD) && o.getResult().is(Items.IRON_PICKAXE)), "does not sell an iron pickaxe");
        helper.assertTrue(offers.stream().anyMatch(o -> o.getResult().is(ModItems.TOURMALINE.get())), "does not sell tourmaline");
        helper.succeed();
    }

    /** The mushrooms stand on mystic grass and dirt but not on stone, and break when their soil turns to stone. */
    private static void mysticMushroomSoil(GameTestHelper helper) {
        var level = helper.getLevel();
        for (var block : List.of(ModBlocks.PURPLE_MUSHROOM.get(), ModBlocks.BLUE_MUSHROOM.get())) {
            int z = block == ModBlocks.PURPLE_MUSHROOM.get() ? 2 : 6;
            helper.setBlock(new BlockPos(2, 0, z), ModBlocks.MYSTIC_GRASS_BLOCK.get());
            helper.setBlock(new BlockPos(6, 0, z), net.minecraft.world.level.block.Blocks.STONE);
            BlockState state = block.defaultBlockState();
            helper.assertTrue(state.canSurvive(level, helper.absolutePos(new BlockPos(2, 1, z))), block + " cannot stand on mystic grass");
            helper.assertFalse(state.canSurvive(level, helper.absolutePos(new BlockPos(6, 1, z))), block + " can stand on stone");
            helper.setBlock(new BlockPos(2, 1, z), block);
            helper.setBlock(new BlockPos(2, 0, z), net.minecraft.world.level.block.Blocks.STONE);
        }
        helper.runAfterDelay(2, () -> {
            helper.assertBlockNotPresent(ModBlocks.PURPLE_MUSHROOM.get(), new BlockPos(2, 1, 2));
            helper.assertBlockNotPresent(ModBlocks.BLUE_MUSHROOM.get(), new BlockPos(2, 1, 6));
            helper.succeed();
        });
    }

    private static void dwarfHutTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 60, 0));
        placeTemplate(helper, "dwarf_hut", where);
        helper.runAfterDelay(5, () -> {
            var level = helper.getLevel();
            var box = new net.minecraft.world.phys.AABB(where.getX(), where.getY(), where.getZ(), where.getX() + 11, where.getY() + 9, where.getZ() + 9);
            var dwarves = level.getEntitiesOfClass(com.crazyalloy.revival.entity.Dwarf.class, box);
            helper.assertTrue(dwarves.size() == 1, "expected 1 dwarf in the hut, found " + dwarves.size());
            var dwarf = dwarves.get(0);
            helper.assertTrue(dwarf.isFromStructure() && dwarf.hasHome(), "the hut dwarf should be tied to his hut");
            helper.assertTrue(level.getBlockEntity(where.offset(7, 1, 4)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity, "no chest at the back of the hut");
            helper.assertTrue(level.getBlockState(where.offset(7, 1, 1)).isAir() && level.getBlockState(where.offset(7, 2, 1)).isAir(), "the doorway should be open");
            helper.assertTrue(level.getBlockState(where.offset(1, 1, 3)).is(net.minecraft.world.level.block.Blocks.IRON_ORE), "no ore block in the yard");
            BlockState corner = level.getBlockState(where.offset(0, 1, 1));
            helper.assertTrue(corner.getValue(net.minecraft.world.level.block.CrossCollisionBlock.EAST) && corner.getValue(net.minecraft.world.level.block.CrossCollisionBlock.SOUTH),
                    "the yard fence corner is not joined");
            helper.succeed();
        });
    }

    private static void wizardTowerTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 100, 0));
        placeTemplate(helper, "wizard_tower", where);
        helper.runAfterDelay(5, () -> {
            var level = helper.getLevel();
            var box = new net.minecraft.world.phys.AABB(where.getX(), where.getY(), where.getZ(), where.getX() + 33, where.getY() + 30, where.getZ() + 11);
            var wizards = level.getEntitiesOfClass(com.crazyalloy.revival.entity.Wizard.class, box);
            helper.assertTrue(wizards.size() == 1, "expected 1 wizard in the tower, found " + wizards.size());
            var wizard = wizards.get(0);
            helper.assertTrue(wizard.isFromStructure() && wizard.hasHome(), "the tower wizard should be tied to his tower");
            helper.assertTrue(wizard.getY() >= where.getY() + 14.5, "the wizard should live on the glass top floor, he is at y " + (wizard.getY() - where.getY()));
            helper.assertTrue(level.getBlockState(where.offset(16, 16, 8)).is(net.minecraft.world.level.block.Blocks.BREWING_STAND), "no brewing stand in the lab");
            helper.assertTrue(level.getBlockEntity(where.offset(13, 15, 3)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity
                    && level.getBlockEntity(where.offset(13, 15, 4)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity, "no double chest in the lab");
            // The two halves must really form one double chest, and the study windows must join the walls beside them.
            BlockState half = level.getBlockState(where.offset(13, 15, 3));
            helper.assertTrue(half.getValue(net.minecraft.world.level.block.ChestBlock.TYPE) != net.minecraft.world.level.block.state.properties.ChestType.SINGLE
                    && where.offset(13, 15, 3).relative(net.minecraft.world.level.block.ChestBlock.getConnectedDirection(half)).equals(where.offset(13, 15, 4)),
                    "the lab chests do not join into a double chest");
            BlockState pane = level.getBlockState(where.offset(12, 9, 3));
            helper.assertTrue(pane.getValue(net.minecraft.world.level.block.CrossCollisionBlock.NORTH) && pane.getValue(net.minecraft.world.level.block.CrossCollisionBlock.SOUTH),
                    "the study window pane is not joined to the wall");
            int lecterns = 0, glass = 0;
            for (BlockPos p : BlockPos.betweenClosed(where, where.offset(32, 29, 10))) {
                BlockState st = level.getBlockState(p);
                if (st.is(net.minecraft.world.level.block.Blocks.LECTERN)) {
                    lecterns++;
                } else if (st.is(net.minecraft.tags.BlockTags.IMPERMEABLE)) {
                    glass++;
                }
            }
            helper.assertTrue(lecterns >= 2, "the study needs two lecterns, found " + lecterns);
            helper.assertTrue(glass > 40, "the top floor should be glass, found only " + glass + " glass blocks");
            helper.succeed();
        });
    }

    private static void dwellerRegistry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        for (String id : List.of("wizard_tower", "dwarf_hut")) {
            helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id(id)), "no " + id + " structure");
            var tag = net.minecraft.tags.TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/" + id));
            helper.assertTrue(access.lookupOrThrow(Registries.BIOME).getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.MYSTIC_GROVE).is(tag), id + " should generate in the mystic grove");
        }
        var grove = access.lookupOrThrow(Registries.BIOME).getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.MYSTIC_GROVE);
        var features = grove.value().getGenerationSettings().features().stream().flatMap(h -> h.stream())
                .map(h -> h.unwrapKey().map(k -> k.identifier().getPath()).orElse("")).toList();
        helper.assertTrue(features.contains("purple_mushroom_patch") && features.contains("blue_mushroom_patch"), "mushroom patches missing from the mystic grove: " + features);
        var recipes = helper.getLevel().getServer().getRecipeManager();
        for (String id : List.of("purple_dye_from_purple_mushroom", "blue_dye_from_blue_mushroom")) {
            helper.assertTrue(recipes.byKey(net.minecraft.resources.ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id(id))).isPresent(), "missing recipe " + id);
        }
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(ModItems.PURPLE_MUSHROOM.get(), ModItems.BLUE_MUSHROOM.get(), ModItems.WIZARD_SPAWN_EGG.get(), ModItems.DWARF_SPAWN_EGG.get())) {
            helper.assertTrue(enchanted.contains(item), item + " is missing from the Enchanted tab");
        }
        helper.succeed();
    }

    // ============================================================== 0.8.0: Mushroom Depths
    private static void depthsMobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Mob> mobs = List.of(helper.spawn(ModEntities.MUSHROOM_MAN.get(), 2, 1, 2), helper.spawn(ModEntities.MUSHROOM_CYCLOPS.get(), 6, 1, 6),
                helper.spawn(ModEntities.MUSHROOMCOPTER.get(), 2, 2, 6));
        helper.runAfterDelay(100, () -> {
            for (Mob mob : mobs) {
                helper.assertTrue(mob.isAlive(), mob.getType().toShortString() + " died or was removed while ticking");
            }
            helper.assertTrue(mobs.get(0).getMaxHealth() == 20.0F && mobs.get(0).getAttributeValue(Attributes.ATTACK_DAMAGE) == 4.0, "mushroom man should have 20 health and 4 damage");
            helper.assertTrue(mobs.get(1).getMaxHealth() == 40.0F && mobs.get(1).getAttributeValue(Attributes.ATTACK_DAMAGE) == 7.0, "mushroom cyclops should have 40 health and 7 damage");
            helper.assertTrue(mobs.get(2).getMaxHealth() == 14.0F, "mushroomcopter should have 14 health");
            helper.assertTrue(mobs.stream().allMatch(m -> m instanceof net.minecraft.world.entity.monster.Enemy), "all three should be hostile monsters");
            helper.succeed();
        });
    }

    private static void copterShoots(GameTestHelper helper) {
        var copter = helper.spawn(ModEntities.MUSHROOMCOPTER.get(), 2, 2, 4);
        copter.setNoAi(true);
        var pig = helper.spawn(EntityType.PIG, 6, 1, 4);
        pig.setNoAi(true);
        var shot = copter.shoot(pig);
        helper.assertTrue(shot != null && shot.isAlive(), "the mushroomcopter did not fire a spore");
        helper.succeedWhen(() -> helper.assertTrue(pig.getHealth() < pig.getMaxHealth() && pig.hasEffect(MobEffects.POISON),
                "the spore did not hurt and poison the pig"));
    }

    private static void copterAttacks(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var copter = helper.spawn(ModEntities.MUSHROOMCOPTER.get(), 1, 3, 4);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(7.5, 1, 4.5)));
        helper.succeedWhen(() -> {
            copter.setTarget(player);
            helper.assertTrue(!helper.getLevel().getEntitiesOfClass(com.crazyalloy.revival.entity.projectile.SporeShot.class, copter.getBoundingBox().inflate(20)).isEmpty()
                    || player.getHealth() < player.getMaxHealth(), "the mushroomcopter never shot at the player");
            player.discard();
        });
    }

    private static void cyclopsSlam(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var cyclops = helper.spawn(ModEntities.MUSHROOM_CYCLOPS.get(), 4, 1, 2);
        cyclops.setNoAi(true);
        cyclops.setYRot(0.0F);   // facing south (+z)
        cyclops.setYBodyRot(0.0F);
        ServerPlayer front = survivalMockPlayer(helper);
        front.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 4.6)));
        ServerPlayer behind = survivalMockPlayer(helper);
        behind.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 0.2)));
        int hits = cyclops.slam(helper.getLevel());
        helper.assertTrue(hits == 1, "the slam should hit only the player in front, hit " + hits);
        helper.assertTrue(front.getHealth() < front.getMaxHealth() && behind.getHealth() == behind.getMaxHealth(), "the slam hit the wrong player");
        front.discard();
        behind.discard();
        helper.succeed();
    }

    private static void mushroomManAttacks(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        helper.spawn(ModEntities.MUSHROOM_MAN.get(), 2, 1, 4);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(6.5, 1, 4.5)));
        helper.succeedWhen(() -> {
            helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the mushroom man did not attack the player");
            player.discard();
        });
    }

    /** Every book teaches its element once: used up the first time, kept (and refused) when already known. */
    private static void booksCast(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = survivalMockPlayer(helper);
        var books = List.of(ModItems.FIRE_BOOK.get(), ModItems.WATER_BOOK.get(), ModItems.POISON_BOOK.get(), ModItems.AIR_BOOK.get(),
                ModItems.LIGHTNING_BOOK.get(), ModItems.EARTH_BOOK.get());
        helper.assertTrue(com.crazyalloy.revival.item.ElementalBookItem.learnedMask(player) == 0, "a new player should know no element");
        for (var book : books) {
            ItemStack stack = new ItemStack(book, 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            book.use(level, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(stack.getCount() == 1, book + " should be used up when it teaches its element");
            helper.assertTrue(com.crazyalloy.revival.item.ElementalBookItem.hasLearned(player, book.element()), book + " did not teach " + book.element());
            var result = book.use(level, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(stack.getCount() == 1 && result == net.minecraft.world.InteractionResult.FAIL, book + " was used again although its element is known");
            var adv = level.getServer().getAdvancements().get(CrazyAlloyRevival.id("learn_" + book.element().id()));
            helper.assertTrue(adv != null && player.getAdvancements().getOrStartProgress(adv).isDone(), "no advancement for learning " + book.element());
        }
        helper.assertTrue(com.crazyalloy.revival.item.ElementalBookItem.learnedMask(player) == 0b111111, "all six elements should be known");
        player.discard();
        helper.succeed();
    }

    /** The staff needs a selected, learned element; Shift + right click opens the power menu, whose buttons select. */
    private static void staffSelectsAndCasts(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = survivalMockPlayer(helper);
        Vec3 eye = helper.absoluteVec(new Vec3(4.5, 1, 4.5));
        player.snapTo(eye.x, eye.y, eye.z, 0.0F, -60.0F);
        ItemStack staff = new ItemStack(ModItems.WIZARD_STAFF.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        var staffItem = ModItems.WIZARD_STAFF.get();
        helper.assertTrue(staffItem.use(level, player, InteractionHand.MAIN_HAND) == net.minecraft.world.InteractionResult.FAIL, "the staff cast with no power selected");
        // Shift + right click opens the power menu.
        player.setShiftKeyDown(true);
        staffItem.use(level, player, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        helper.assertTrue(player.containerMenu instanceof com.crazyalloy.revival.menu.StaffMenu, "Shift + right click did not open the power menu, open: " + player.containerMenu);
        var menu = player.containerMenu;
        int fire = com.crazyalloy.revival.item.ElementalBookItem.Element.FIRE.ordinal();
        helper.assertTrue(!menu.clickMenuButton(player, fire), "a locked element could be selected");
        helper.assertTrue(com.crazyalloy.revival.item.WizardStaffItem.selected(staff) == null, "a locked element was selected");
        com.crazyalloy.revival.item.ElementalBookItem.learn(player, com.crazyalloy.revival.item.ElementalBookItem.Element.FIRE);
        helper.assertTrue(menu.clickMenuButton(player, fire), "a learned element could not be selected");
        helper.assertTrue(com.crazyalloy.revival.item.WizardStaffItem.selected(staff) == com.crazyalloy.revival.item.ElementalBookItem.Element.FIRE, "fire was not selected");
        var cmd = staff.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
        helper.assertTrue(cmd != null && "fire".equals(cmd.getString(0)), "the staff model data does not show the fire glow");
        player.closeContainer();
        helper.assertTrue(staffItem.use(level, player, InteractionHand.MAIN_HAND) == net.minecraft.world.InteractionResult.SUCCESS, "the staff did not cast fire");
        helper.assertTrue(player.getCooldowns().isOnCooldown(staff), "the staff should go on cooldown after a cast");
        var bolts = level.getEntitiesOfClass(com.crazyalloy.revival.entity.projectile.SpellBolt.class, player.getBoundingBox().inflate(8));
        helper.assertTrue(bolts.size() == 1 && bolts.get(0).element() == com.crazyalloy.revival.item.ElementalBookItem.Element.FIRE, "expected one fire bolt, found " + bolts.size());
        // Each element casts its own bolt.
        for (var e : com.crazyalloy.revival.item.ElementalBookItem.Element.values()) {
            helper.assertTrue(com.crazyalloy.revival.item.WizardStaffItem.cast(level, player, e).element() == e, "wrong bolt for " + e);
        }
        player.discard();
        helper.succeed();
    }

    private static void fireBookHits(GameTestHelper helper) {
        ServerPlayer player = survivalMockPlayer(helper);
        var pig = helper.spawn(EntityType.PIG, 2, 1, 7);
        pig.setNoAi(true);
        Vec3 eye = helper.absoluteVec(new Vec3(2.5, 1, 2.5));
        player.snapTo(eye.x, eye.y, eye.z, 0.0F, 12.0F);
        ItemStack staff = new ItemStack(ModItems.WIZARD_STAFF.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        com.crazyalloy.revival.item.ElementalBookItem.learn(player, com.crazyalloy.revival.item.ElementalBookItem.Element.FIRE);
        com.crazyalloy.revival.item.WizardStaffItem.select(staff, com.crazyalloy.revival.item.ElementalBookItem.Element.FIRE);
        ModItems.WIZARD_STAFF.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.succeedWhen(() -> {
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth() && pig.getRemainingFireTicks() > 0, "the fire bolt did not burn the pig");
            player.discard();
        });
    }

    /** Talking to the Wizard opens Wizard Trading; the staff and elixir recipes take exactly their materials. */
    private static void wizardTrading(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 3.5)));
        var wizard = helper.spawn(ModEntities.WIZARD.get(), 4, 1, 5);
        wizard.setNoAi(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        wizard.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.containerMenu instanceof com.crazyalloy.revival.menu.WizardTradingMenu, "talking to the wizard did not open Wizard Trading: " + player.containerMenu);
        var menu = player.containerMenu;
        // Not enough materials: nothing changes.
        player.getInventory().add(new ItemStack(ModItems.SHADOW_FRAGMENT.get(), 64));
        player.getInventory().add(new ItemStack(ModItems.ENT_HEART.get(), 31));
        helper.assertTrue(!menu.clickMenuButton(player, 0), "the staff was traded with only 31 ent hearts");
        helper.assertTrue(com.crazyalloy.revival.menu.WizardTradingMenu.carried(player, ModItems.SHADOW_FRAGMENT.get()) == 64, "a failed trade took materials");
        player.getInventory().add(new ItemStack(ModItems.ENT_HEART.get(), 3));
        helper.assertTrue(menu.clickMenuButton(player, 0), "the staff trade failed with enough materials");
        helper.assertTrue(player.getInventory().countItem(ModItems.WIZARD_STAFF.get()) == 1, "no staff after the trade");
        helper.assertTrue(com.crazyalloy.revival.menu.WizardTradingMenu.carried(player, ModItems.SHADOW_FRAGMENT.get()) == 0
                && com.crazyalloy.revival.menu.WizardTradingMenu.carried(player, ModItems.ENT_HEART.get()) == 2, "the staff trade took the wrong amounts");
        // The elixir: 64 blue mushrooms, split over two stacks.
        player.getInventory().add(new ItemStack(ModItems.BLUE_MUSHROOM.get(), 40));
        player.getInventory().add(new ItemStack(ModItems.BLUE_MUSHROOM.get(), 30));
        helper.assertTrue(menu.clickMenuButton(player, 1), "the elixir trade failed");
        helper.assertTrue(player.getInventory().countItem(ModItems.ELIXIR_OF_LIFE.get()) == 1
                && com.crazyalloy.revival.menu.WizardTradingMenu.carried(player, ModItems.BLUE_MUSHROOM.get().asItem()) == 6, "the elixir trade took the wrong amounts");
        helper.assertTrue(!menu.clickMenuButton(player, 1), "a second elixir was traded with 6 mushrooms");
        // "Other trades" opens the vanilla merchant window with the emerald trades.
        menu.clickMenuButton(player, com.crazyalloy.revival.menu.WizardTradingMenu.BUTTON_OTHER_TRADES);
        helper.assertTrue(player.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu, "other trades did not open the merchant window");
        helper.assertTrue(wizard.getOffers().stream().noneMatch(o -> o.getResult().is(ModItems.ELIXIR_OF_LIFE.get())), "the elixir should no longer be sold for emeralds");
        player.closeContainer();
        player.discard();
        helper.succeed();
    }

    private static void magicDrops(GameTestHelper helper) {
        var tables = helper.getLevel().getServer().reloadableRegistries();
        for (var pair : List.of(java.util.Map.entry("ent", ModItems.ENT_HEART.get()), java.util.Map.entry("shadow_eye", ModItems.SHADOW_FRAGMENT.get()),
                java.util.Map.entry("shadow_wanderer", ModItems.SHADOW_FRAGMENT.get()))) {
            var key = net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("entities/" + pair.getKey()));
            var table = tables.getLootTable(key);
            boolean found = false;
            var pig = helper.spawn(EntityType.PIG, 1, 1, 1);
            for (int i = 0; i < 20 && !found; i++) {
                var ctx = new net.minecraft.world.level.storage.loot.LootParams.Builder(helper.getLevel())
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, pig)
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, helper.absoluteVec(new Vec3(1, 1, 1)))
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, helper.getLevel().damageSources().generic())
                        .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
                found = table.getRandomItems(ctx).stream().anyMatch(st -> st.is(pair.getValue()));
            }
            helper.assertTrue(found, pair.getKey() + " never dropped " + pair.getValue());
        }
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(ModItems.WIZARD_STAFF.get(), ModItems.SHADOW_FRAGMENT.get(), ModItems.ENT_HEART.get())) {
            helper.assertTrue(enchanted.contains(item), item + " is missing from the Enchanted tab");
        }
        helper.succeed();
    }

    private static void outpostTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 100, 0));
        placeTemplate(helper, "mushroom_outpost", where);
        checkMushroomTemplate(helper, "mushroom_outpost", where, new net.minecraft.core.Vec3i(14, 13, 13),
                Map.of("mushroom_man", 2, "mushroomcopter", 2), Map.of("mushroom_outpost", 2), 0);
        helper.succeed();
    }

    private static void baseTemplate(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(new BlockPos(0, 100, 0));
        placeTemplate(helper, "mushroom_base", where);
        checkMushroomTemplate(helper, "mushroom_base", where, new net.minecraft.core.Vec3i(24, 19, 25),
                Map.of("mushroom_man", 2, "mushroomcopter", 2, "mushroom_cyclops", 1), Map.of("mushroom_outpost", 4, "mushroom_base", 1), 1);
        helper.succeed();
    }

    /**
     * Checks a Mushroom Depths template's size, its spawners (by creature) and its chests (by loot table). When
     * {@code best} is 1, the single mushroom_base chest must be the highest chest and the cyclops spawner the highest spawner.
     */
    private static int checkMushroomTemplate(GameTestHelper helper, String name, BlockPos where, net.minecraft.core.Vec3i size,
                                             Map<String, Integer> spawners, Map<String, Integer> chests, int best) {
        var level = helper.getLevel();
        var template = level.getStructureManager().get(CrazyAlloyRevival.id(name)).orElseThrow();
        helper.assertTrue(template.getSize().equals(size), "template size should be " + size + ", is " + template.getSize());
        var foundSpawners = new java.util.HashMap<String, Integer>();
        var foundChests = new java.util.HashMap<String, Integer>();
        int topChest = -1, topSpawner = -1, baseChestY = -1;
        String topSpawnerType = "";
        for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
            var be = level.getBlockEntity(p);
            if (be instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner) {
                var shown = spawner.getSpawner().getOrCreateDisplayEntity(level, p.immutable());
                String type = shown == null ? "none" : EntityType.getKey(shown.getType()).getPath();
                foundSpawners.merge(type, 1, Integer::sum);
                if (p.getY() > topSpawner) {
                    topSpawner = p.getY();
                    topSpawnerType = type;
                }
            } else if (be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
                var table = chest.getLootTable();
                String id = table == null ? "none" : table.identifier().getPath().replace("chests/", "");
                foundChests.merge(id, 1, Integer::sum);
                topChest = Math.max(topChest, p.getY());
                if (id.equals("mushroom_base")) {
                    baseChestY = p.getY();
                }
            }
        }
        helper.assertTrue(foundSpawners.equals(spawners), "spawners should be " + spawners + ", found " + foundSpawners);
        helper.assertTrue(foundChests.equals(chests), "chests should be " + chests + ", found " + foundChests);
        if (best == 1) {
            helper.assertTrue(baseChestY == topChest, "the mushroom_base chest should be the highest chest");
            helper.assertTrue(topSpawnerType.equals("mushroom_cyclops"), "the cyclops spawner should be at the top, the top one is " + topSpawnerType);
        }
        return topChest;
    }

    private static void depthsRegistry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var biomes = access.lookupOrThrow(Registries.BIOME);
        var depths = biomes.getOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.MUSHROOM_DEPTHS);
        for (String id : List.of("mushroom_outpost", "mushroom_base")) {
            helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id(id)), "no " + id + " structure");
            var tag = net.minecraft.tags.TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/" + id));
            helper.assertTrue(depths.is(tag), id + " should generate in the mushroom depths");
            var loot = net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("chests/" + id));
            helper.assertTrue(helper.getLevel().getServer().reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE).flatMap(l -> l.get(loot)).isPresent(), "no loot table " + loot);
        }
        var features = depths.value().getGenerationSettings().features().stream().flatMap(h -> h.stream())
                .map(h -> h.unwrapKey().map(k -> k.identifier().getPath()).orElse("")).toList();
        for (String f : List.of("wall_mushrooms", "red_mushroom_floor_patches", "depths_pillars", "depths_stalactites")) {
            helper.assertTrue(features.contains(f), f + " missing from the mushroom depths: " + features);
        }
        helper.assertTrue(features.contains("ore_diamond") || features.contains("ore_diamond_medium"), "no diamond ore in the mushroom depths");
        helper.assertTrue(features.contains("monster_room") || features.contains("monster_room_deep"), "no monster rooms in the mushroom depths");
        var spawns = depths.value().getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap().stream().map(d -> d.value().type()).toList();
        for (var type : List.of(ModEntities.MUSHROOM_MAN.get(), ModEntities.MUSHROOM_CYCLOPS.get(), ModEntities.MUSHROOMCOPTER.get(),
                EntityType.ZOMBIE, EntityType.SKELETON, EntityType.WITCH)) {
            helper.assertTrue(spawns.contains(type), type.toShortString() + " should spawn in the mushroom depths");
        }
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(ModItems.MUSHROOM_SWORD.get(), ModItems.MUSHROOM_SHIELD.get(), ModItems.MUSHROOM_SPORE.get(), ModItems.FIRE_BOOK.get(),
                ModItems.EARTH_BOOK.get(), ModItems.MUSHROOM_MAN_SPAWN_EGG.get(), ModItems.MUSHROOM_CYCLOPS_SPAWN_EGG.get(), ModItems.MUSHROOMCOPTER_SPAWN_EGG.get())) {
            helper.assertTrue(enchanted.contains(item), item + " is missing from the Enchanted tab");
        }
        helper.assertTrue(ModItems.MUSHROOM_SHIELD.get().getDefaultInstance().has(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS), "the mushroom shield cannot block");
        helper.succeed();
    }

    // ======================================================================== Alloy System (0.8.0)
    /** The Alloy Picker pattern from the original (C Cobalt Ingot, L Lead Ingot, X Chromite, G Stick). */
    private static final String[] PICKER = {" XCCCCC", "XXLLLLC", "   GGLC", "  GGGLC", " GGG LC", "GGG  XX", "GG   X "};

    private static ItemStack pickerIngredient(char c) {
        return switch (c) {
            case 'C' -> new ItemStack(ModItems.COBALT_INGOT.get());
            case 'L' -> new ItemStack(ModItems.LEAD_INGOT.get());
            case 'X' -> new ItemStack(ModItems.CHROMITE.get());
            case 'G' -> new ItemStack(Items.STICK);
            default -> ItemStack.EMPTY;
        };
    }

    private static com.crazyalloy.revival.menu.AlloyTableMenu alloyMenu(GameTestHelper helper, ServerPlayer player) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.ALLOY_TABLE.get());
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 6.5)));
        return new com.crazyalloy.revival.menu.AlloyTableMenu(1, player.getInventory(),
                net.minecraft.world.inventory.ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(pos)));
    }

    private static void fillPicker(com.crazyalloy.revival.menu.AlloyTableMenu menu, int perSlot) {
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 7; col++) {
                ItemStack stack = pickerIngredient(PICKER[row].charAt(col));
                stack.setCount(stack.isEmpty() ? 0 : perSlot);
                menu.getSlot(com.crazyalloy.revival.menu.AlloyTableMenu.GRID_START + row * 7 + col).set(stack);
            }
        }
    }

    /** The exact pattern gives the Alloy Picker; taking it uses one item per slot and leaves the rest for a second craft. */
    private static void alloyTableCrafts(GameTestHelper helper) {
        ServerPlayer player = survivalMockPlayer(helper);
        var menu = alloyMenu(helper, player);
        fillPicker(menu, 2);
        var result = menu.getSlot(com.crazyalloy.revival.menu.AlloyTableMenu.RESULT_SLOT);
        helper.assertTrue(result.getItem().is(ModItems.ALLOY_PICKER.get()), "the picker pattern should give an Alloy Picker, got " + result.getItem());
        ItemStack moved = menu.quickMoveStack(player, com.crazyalloy.revival.menu.AlloyTableMenu.RESULT_SLOT);
        helper.assertTrue(moved.is(ModItems.ALLOY_PICKER.get()), "shift-clicking the result should craft the picker");
        helper.assertTrue(player.getInventory().clearOrCountMatchingItems(st -> st.is(ModItems.ALLOY_PICKER.get()), 0, player.inventoryMenu.getCraftSlots()) == 1,
                "the player should have one Alloy Picker");
        int left = 0;
        for (int i = 0; i < 49; i++) {
            left += menu.getSlot(com.crazyalloy.revival.menu.AlloyTableMenu.GRID_START + i).getItem().getCount();
        }
        helper.assertTrue(left == 35, "one item of each of the 35 filled slots should be used, " + left + " left (expected 35)");
        helper.assertTrue(menu.getSlot(com.crazyalloy.revival.menu.AlloyTableMenu.RESULT_SLOT).getItem().is(ModItems.ALLOY_PICKER.get()),
                "the remaining items still make a second picker");
        menu.removed(player);
        helper.assertTrue(player.getInventory().clearOrCountMatchingItems(st -> st.is(ModItems.COBALT_INGOT.get()), 0, player.inventoryMenu.getCraftSlots()) == 9,
                "closing the table should give the 9 remaining Cobalt Ingots back");
        helper.succeed();
    }

    /** One wrong cell, a missing cell or an extra item: no result. */
    private static void alloyTableRejects(GameTestHelper helper) {
        ServerPlayer player = survivalMockPlayer(helper);
        var menu = alloyMenu(helper, player);
        int resultSlot = com.crazyalloy.revival.menu.AlloyTableMenu.RESULT_SLOT;
        int start = com.crazyalloy.revival.menu.AlloyTableMenu.GRID_START;
        fillPicker(menu, 1);
        helper.assertTrue(menu.getSlot(resultSlot).hasItem(), "the full pattern should match");
        menu.getSlot(start + 2).set(new ItemStack(ModItems.LEAD_INGOT.get()));  // a Cobalt cell holding Lead
        helper.assertTrue(!menu.getSlot(resultSlot).hasItem(), "Lead in a Cobalt cell must not match");
        menu.getSlot(start + 2).set(new ItemStack(ModItems.COBALT_INGOT.get()));
        menu.getSlot(start).set(new ItemStack(Items.STICK));  // the empty top-left cell
        helper.assertTrue(!menu.getSlot(resultSlot).hasItem(), "an item in an empty cell must not match");
        menu.getSlot(start).set(ItemStack.EMPTY);
        menu.getSlot(start + 48 - 1).set(ItemStack.EMPTY);  // the last Chromite (row 7, column 6)
        helper.assertTrue(!menu.getSlot(resultSlot).hasItem(), "a missing Chromite must not match");
        menu.getSlot(start + 47).set(new ItemStack(ModItems.CHROMITE.get()));
        helper.assertTrue(menu.getSlot(resultSlot).hasItem(), "restoring the pattern should match again");
        // A 3x3 vanilla-like pickaxe is not an Alloy Table recipe.
        for (int i = 0; i < 49; i++) {
            menu.getSlot(start + i).set(ItemStack.EMPTY);
        }
        for (int i : new int[] {0, 1, 2}) {
            menu.getSlot(start + i).set(new ItemStack(ModItems.COBALT_INGOT.get()));
        }
        menu.getSlot(start + 8).set(new ItemStack(Items.STICK));
        menu.getSlot(start + 15).set(new ItemStack(Items.STICK));
        helper.assertTrue(!menu.getSlot(resultSlot).hasItem(), "a small pickaxe shape must not match");
        menu.removed(player);
        helper.succeed();
    }

    /** Only the Alloy Picker harvests Jade and Tourmaline ores; Cobalt, Chromite and Lead need a stone pickaxe. */
    private static void alloyPickerMines(GameTestHelper helper) {
        ServerPlayer player = survivalMockPlayer(helper);
        BlockPos pos = new BlockPos(3, 1, 3);
        BlockPos abs = helper.absolutePos(pos);
        var special = List.of(ModBlocks.JADE_ORE.get(), ModBlocks.DEEPSLATE_JADE_ORE.get(), ModBlocks.TOURMALINE_ORE.get(), ModBlocks.DEEPSLATE_TOURMALINE_ORE.get());
        var others = List.of(Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.GOLDEN_PICKAXE, Items.DIAMOND_PICKAXE,
                Items.NETHERITE_PICKAXE, ModItems.TOURMALINE_PICKAXE.get());
        for (var block : special) {
            helper.setBlock(pos, block);
            BlockState state = helper.getLevel().getBlockState(abs);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ALLOY_PICKER.get()));
            helper.assertTrue(state.canHarvestBlock(helper.getLevel(), abs, player), "the Alloy Picker should harvest " + block);
            var drops = net.minecraft.world.level.block.Block.getDrops(state, helper.getLevel(), abs, null, player, player.getMainHandItem());
            var gem = block == ModBlocks.JADE_ORE.get() || block == ModBlocks.DEEPSLATE_JADE_ORE.get() ? ModItems.JADE.get() : ModItems.TOURMALINE.get();
            helper.assertTrue(drops.stream().anyMatch(d -> d.is(gem)), block + " should drop " + gem + ", dropped " + drops);
            for (var tool : others) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
                helper.assertTrue(!state.canHarvestBlock(helper.getLevel(), abs, player), tool + " must not harvest " + block);
            }
        }
        // Breaking it for real with a diamond pickaxe gives nothing; with the Alloy Picker it gives Jade.
        helper.setBlock(pos, ModBlocks.JADE_ORE.get());
        player.snapTo(helper.absoluteVec(new Vec3(3.5, 1, 5.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.gameMode.destroyBlock(abs);
        helper.assertTrue(helper.getLevel().getBlockState(abs).isAir(), "the jade ore should be broken");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(abs).inflate(2))
                .stream().noneMatch(e -> e.getItem().is(ModItems.JADE.get())), "a diamond pickaxe must not drop Jade");
        helper.setBlock(pos, ModBlocks.JADE_ORE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ALLOY_PICKER.get()));
        player.gameMode.destroyBlock(abs);
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(abs).inflate(2))
                .stream().anyMatch(e -> e.getItem().is(ModItems.JADE.get())), "the Alloy Picker should drop Jade");
        // Conventional metals.
        for (var block : List.of(ModBlocks.COBALT_ORE.get(), ModBlocks.DEEPSLATE_CHROMITE_ORE.get(), ModBlocks.LEAD_ORE.get())) {
            helper.setBlock(pos, block);
            BlockState state = helper.getLevel().getBlockState(abs);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WOODEN_PICKAXE));
            helper.assertTrue(!state.canHarvestBlock(helper.getLevel(), abs, player), "a wooden pickaxe must not harvest " + block);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE_PICKAXE));
            helper.assertTrue(state.canHarvestBlock(helper.getLevel(), abs, player), "a stone pickaxe should harvest " + block);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ALLOY_PICKER.get()));
            helper.assertTrue(state.canHarvestBlock(helper.getLevel(), abs, player), "the Alloy Picker should harvest " + block);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ALLOY_PICKER.get()));
        helper.setBlock(pos, net.minecraft.world.level.block.Blocks.OBSIDIAN);
        helper.assertTrue(!helper.getLevel().getBlockState(abs).canHarvestBlock(helper.getLevel(), abs, player), "the Alloy Picker is iron-tier: no obsidian");
        helper.setBlock(pos, net.minecraft.world.level.block.Blocks.DIAMOND_ORE);
        helper.assertTrue(helper.getLevel().getBlockState(abs).canHarvestBlock(helper.getLevel(), abs, player), "the Alloy Picker should harvest diamond ore");
        helper.succeed();
    }

    /** Each ore is in the default biomes of the original configuration, at the front of the ore step, and nowhere else. */
    private static void alloyOresBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        java.util.function.BiFunction<ResourceKey<net.minecraft.world.level.biome.Biome>, String, Integer> index = (key, feature) -> {
            var ores = biomes.getOrThrow(key).value().getGenerationSettings().features();
            int step = net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES.ordinal();
            if (ores.size() <= step) {
                return -1;
            }
            var list = ores.get(step).stream().map(h -> h.unwrapKey().map(k -> k.identifier().toString()).orElse("")).toList();
            return list.indexOf(CrazyAlloyRevival.MOD_ID + ":" + feature);
        };
        Map<String, List<ResourceKey<net.minecraft.world.level.biome.Biome>>> where = new LinkedHashMap<>();
        where.put("cobalt", List.of(net.minecraft.world.level.biome.Biomes.FOREST, net.minecraft.world.level.biome.Biomes.MEADOW, net.minecraft.world.level.biome.Biomes.PLAINS));
        where.put("chromite", List.of(net.minecraft.world.level.biome.Biomes.DESERT, net.minecraft.world.level.biome.Biomes.BADLANDS));
        where.put("lead", List.of(net.minecraft.world.level.biome.Biomes.TAIGA, net.minecraft.world.level.biome.Biomes.SNOWY_TAIGA, net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS));
        where.put("tourmaline", List.of(ResourceKey.create(Registries.BIOME, CrazyAlloyRevival.id("candy_cave"))));
        where.put("jade", List.of(com.crazyalloy.revival.worldgen.ModWorldgen.MUSHROOM_DEPTHS));
        var all = where.values().stream().flatMap(List::stream).distinct().toList();
        for (var e : where.entrySet()) {
            for (var biome : all) {
                boolean expected = e.getValue().contains(biome);
                for (String variant : List.of("stone", "deepslate")) {
                    int i = index.apply(biome, "ore_" + e.getKey() + "_" + variant);
                    helper.assertTrue(expected == (i >= 0), "ore_" + e.getKey() + "_" + variant + (expected ? " missing from " : " should not be in ") + biome.identifier());
                    helper.assertTrue(!expected || i < 2, "ore_" + e.getKey() + "_" + variant + " should be at the front of the ore step in " + biome.identifier() + ", index " + i);
                }
            }
        }
        // The stage 1 Overworld-wide tourmaline is gone; the candy rock blobs come after the tourmaline.
        helper.assertTrue(index.apply(net.minecraft.world.level.biome.Biomes.PLAINS, "ore_tourmaline") < 0, "the old Overworld tourmaline feature is still in plains");
        var candy = ResourceKey.create(Registries.BIOME, CrazyAlloyRevival.id("candy_cave"));
        helper.assertTrue(index.apply(candy, "ore_pink_candy_rock") > index.apply(candy, "ore_tourmaline_deepslate"), "candy rock should be placed after tourmaline");
        var cfg = com.crazyalloy.revival.config.RevivalConfig.COBALT_ORE;
        helper.assertTrue(cfg.stoneMinY.get() == -20 && cfg.stoneMaxY.get() == 16 && cfg.deepslateMinY.get() == -50 && cfg.deepslateMaxY.get() == 8,
                "cobalt heights should default to -20..16 and -50..8");
        var jade = com.crazyalloy.revival.config.RevivalConfig.JADE_ORE;
        helper.assertTrue(jade.stoneMinY.get() == -45 && jade.stoneMaxY.get() == 5, "jade heights should default to -45..5");
        var tour = com.crazyalloy.revival.config.RevivalConfig.TOURMALINE_ORE;
        helper.assertTrue(tour.stoneMinY.get() == -25 && tour.stoneMaxY.get() == 15, "tourmaline heights should default to -25..15");
        // Biome tags also work in the lists.
        helper.assertTrue(com.crazyalloy.revival.worldgen.AlloyOresBiomeModifier.matches(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.BIRCH_FOREST),
                List.of("#minecraft:is_forest")), "a #tag entry should match its biomes");
        helper.succeed();
    }

    private static void alloyRegistry(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var holder = server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id("alloy_table/alloy_picker")));
        helper.assertTrue(holder.isPresent() && holder.get().value() instanceof com.crazyalloy.revival.recipe.AlloyTableRecipe, "no Alloy Picker recipe");
        var recipe = (com.crazyalloy.revival.recipe.AlloyTableRecipe) holder.get().value();
        helper.assertTrue(recipe.width() == 7 && recipe.height() == 7, "the Alloy Picker pattern should be 7x7");
        var counts = recipe.ingredientCounts();
        helper.assertTrue(counts.get('C') == 9 && counts.get('L') == 7 && counts.get('X') == 6 && counts.get('G') == 13,
                "the Alloy Picker takes 9 Cobalt, 7 Lead, 6 Chromite, 13 Sticks; got " + counts);
        long alloyRecipes = server.getRecipeManager().getRecipes().stream().filter(h -> h.value().getType() == com.crazyalloy.revival.registry.ModRecipes.ALLOY_TABLE_TYPE.get()).count();
        // 1.0.0 part 2 adds the Memory Circuit and the Interface Module (Abandoned Tech Company).
        helper.assertTrue(alloyRecipes == 3, "Alloy Picker, Memory Circuit and Interface Module should be the Alloy Table recipes, found " + alloyRecipes);
        var overworld = ModItems.OVERWORLD_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(ModItems.ALLOY_TABLE.get(), ModItems.ALLOY_PICKER.get(), ModItems.COBALT_INGOT.get(), ModItems.LEAD_INGOT.get(),
                ModItems.CHROMITE.get(), ModItems.COBALT_ORE.get(), ModItems.DEEPSLATE_LEAD_ORE.get())) {
            helper.assertTrue(overworld.contains(item), item + " is missing from the Overworld tab");
        }
        helper.assertTrue(ModItems.ENCHANTED_TAB_ORDER.stream().anyMatch(d -> d.get() == ModItems.JADE.get()), "Jade is missing from the Enchanted tab");
        helper.assertTrue(new ItemStack(ModItems.ALLOY_PICKER.get()).is(net.minecraft.tags.ItemTags.PICKAXES), "the Alloy Picker is not a pickaxe");
        // Smelting.
        var smelt = server.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING,
                new net.minecraft.world.item.crafting.SingleRecipeInput(new ItemStack(ModItems.RAW_COBALT.get())), helper.getLevel());
        helper.assertTrue(smelt.isPresent() && smelt.get().value().assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(new ItemStack(ModItems.RAW_COBALT.get())))
                .is(ModItems.COBALT_INGOT.get()), "raw cobalt should smelt into a cobalt ingot");
        helper.succeed();
    }

    // ------------------------------------------------------------------ 0.9.0: the Cloud Dimension

    private static void giantTicks(GameTestHelper helper) {
        var giant = helper.spawn(ModEntities.GIANT.get(), 4, 1, 4);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(giant.isAlive(), "the giant died or was removed while ticking");
            helper.succeed();
        });
    }

    /** A player standing next to a giant is left alone; after the player hits it, the giant goes for the player. */
    private static void giantNeutral(GameTestHelper helper) {
        var giant = helper.spawn(ModEntities.GIANT.get(), 4, 1, 4);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(6.5, 1, 4.5)));
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(giant.getTarget() == null, "the giant picked a target without being hurt: " + giant.getTarget());
            giant.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 2.0F);
            helper.succeedWhen(() -> {
                helper.assertTrue(giant.getTarget() == player || player.getLastHurtByMob() == giant, "the giant did not fight back against the player who hurt it (last hurt by "
                        + giant.getLastHurtByMob() + ", hp " + giant.getHealth() + ")");
                player.discard();
            });
        });
    }

    private static void giantSmash(GameTestHelper helper) {
        var giant = helper.spawn(ModEntities.GIANT.get(), 4, 1, 4);
        giant.setNoAi(true);
        Pig pig = helper.spawn(EntityType.PIG, 4, 1, 6);
        float before = pig.getHealth();
        helper.assertTrue(giant.doHurtTarget(helper.getLevel(), pig), "the giant's smash did not land");
        helper.assertTrue(pig.getHealth() < before || !pig.isAlive(), "the smash did no damage");
        helper.assertTrue(pig.getDeltaMovement().y > 0.1, "the smash did not throw the target up: " + pig.getDeltaMovement());
        helper.succeed();
    }

    private static void beanSoil(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockState bean = ModBlocks.MYSTERIOUS_BEAN.get().defaultBlockState();
        helper.setBlock(new BlockPos(2, 0, 2), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
        helper.setBlock(new BlockPos(4, 0, 2), net.minecraft.world.level.block.Blocks.FARMLAND);
        helper.setBlock(new BlockPos(6, 0, 2), net.minecraft.world.level.block.Blocks.STONE);
        helper.assertTrue(bean.canSurvive(level, helper.absolutePos(new BlockPos(2, 1, 2))), "the bean cannot be planted on grass, below is "
                + level.getBlockState(helper.absolutePos(new BlockPos(2, 0, 2))) + " at " + helper.absolutePos(new BlockPos(2, 0, 2)));
        helper.assertTrue(bean.canSurvive(level, helper.absolutePos(new BlockPos(4, 1, 2))), "the bean cannot be planted on farmland");
        helper.assertFalse(bean.canSurvive(level, helper.absolutePos(new BlockPos(6, 1, 2))), "the bean can be planted on stone");
        helper.assertTrue(new ItemStack(ModItems.MYSTERIOUS_BEAN.get()).getItem() instanceof net.minecraft.world.item.BlockItem bi
                && bi.getBlock() == ModBlocks.MYSTERIOUS_BEAN.get(), "the bean item does not plant the bean");
        helper.succeed();
    }

    /** High above the test (the beanstalk is wider than the test area). */
    private static BlockPos beanSpot(GameTestHelper helper) {
        BlockPos bean = helper.absolutePos(new BlockPos(4, 130, 4));
        var level = helper.getLevel();
        for (int cx = (bean.getX() - 16) >> 4; cx <= (bean.getX() + 16) >> 4; cx++) {
            for (int cz = (bean.getZ() - 16) >> 4; cz <= (bean.getZ() + 16) >> 4; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                for (int dy = 0; dy <= 40; dy++) {
                    level.setBlockAndUpdate(bean.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                }
            }
        }
        level.setBlockAndUpdate(bean.below(), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(bean, ModBlocks.MYSTERIOUS_BEAN.get().defaultBlockState());
        return bean;
    }

    /** Fertilizer on the bean: one is used, the root grows the beanstalk layer by layer up to the platform and teleport. */
    private static void fertilizerGrows(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos bean = beanSpot(helper);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModItems.SPECIAL_FERTILIZER.get(), 2);
        int height = 24;
        var result = com.crazyalloy.revival.item.SpecialFertilizerItem.grow(level, bean, stack, player, height);
        helper.assertTrue(result == com.crazyalloy.revival.item.SpecialFertilizerItem.Result.GREW, "the beanstalk did not start growing: " + result);
        helper.assertTrue(stack.getCount() == 1, "exactly one fertilizer should be used, " + stack.getCount() + " left");
        helper.assertTrue(level.getBlockState(bean).is(ModBlocks.GIANT_BEANSTALK_ROOT.get()), "the bean did not become the beanstalk root");
        var be = (com.crazyalloy.revival.block.entity.GiantBeanstalkBlockEntity) level.getBlockEntity(bean);
        helper.assertTrue(be != null && be.isGrowing(), "the root is not growing");
        BlockPos top = com.crazyalloy.revival.worldgen.GiantBeanstalk.teleportCentre(bean, height);
        helper.assertFalse(level.getBlockState(top).is(ModBlocks.CLOUD_TELEPORT.get()), "the beanstalk appeared at once instead of growing");
        helper.runAfterDelay(4, () -> helper.assertTrue(level.getBlockState(com.crazyalloy.revival.worldgen.GiantBeanstalk.centre(bean, 1)).is(ModBlocks.GIANT_BEANSTALK.get()),
                "the first segments did not grow"));
        // 25 layers, one every 2 ticks by default.
        helper.runAfterDelay(80, () -> {
            helper.assertFalse(be.isGrowing(), "the beanstalk is still growing after 80 ticks");
            helper.assertTrue(level.getBlockState(top).is(ModBlocks.CLOUD_TELEPORT.get()), "no Cloud Teleport at the top of the beanstalk");
            helper.assertTrue(level.getBlockState(top.below()).is(ModBlocks.CLOUD_BLOCK.get()), "no white platform under the Cloud Teleport");
            helper.assertTrue(level.getBlockState(com.crazyalloy.revival.worldgen.GiantBeanstalk.centre(bean, 12)).is(ModBlocks.GIANT_BEANSTALK.get()), "no stalk half way up");
            player.discard();
            helper.succeed();
        });
    }

    private static void fertilizerBlocked(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos bean = beanSpot(helper);
        level.setBlockAndUpdate(bean.above(5), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModItems.SPECIAL_FERTILIZER.get(), 1);
        var result = com.crazyalloy.revival.item.SpecialFertilizerItem.grow(level, bean, stack, player, 24);
        helper.assertTrue(result == com.crazyalloy.revival.item.SpecialFertilizerItem.Result.NO_ROOM, "a block over the bean should stop the growth: " + result);
        helper.assertTrue(stack.getCount() == 1, "the fertilizer was used up although nothing grew");
        helper.assertTrue(level.getBlockState(bean).is(ModBlocks.MYSTERIOUS_BEAN.get()), "the bean should still be there");
        // Anything but the bean: nothing happens and nothing is used.
        var other = com.crazyalloy.revival.item.SpecialFertilizerItem.grow(level, bean.below(), stack, player, 24);
        helper.assertTrue(other == com.crazyalloy.revival.item.SpecialFertilizerItem.Result.NOT_A_BEAN && stack.getCount() == 1, "the fertilizer did something on grass");
        player.discard();
        helper.succeed();
    }

    /**
     * The whole staircase: two half-block steps in every layer up to the platform, the last one half a block under it,
     * and nothing solid in the two blocks over any step except other leaf steps.
     */
    private static void beanstalkStaircase(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos root = beanSpot(helper);
        int height = 30;
        level.setBlockAndUpdate(root, ModBlocks.GIANT_BEANSTALK_ROOT.get().defaultBlockState());
        com.crazyalloy.revival.worldgen.GiantBeanstalk.growAll(level, root, height);
        int problems = 0;
        StringBuilder first = new StringBuilder();
        for (int layer = 0; layer < height - 1; layer++) {
            int bottoms = 0, tops = 0;
            for (int dx = -11; dx <= 11; dx++) {
                for (int dz = -11; dz <= 11; dz++) {
                    BlockPos p = root.offset(dx, layer, dz);
                    BlockState st = level.getBlockState(p);
                    if (!st.is(ModBlocks.BEANSTALK_LEAF.get())) {
                        continue;
                    }
                    var type = st.getValue(net.minecraft.world.level.block.SlabBlock.TYPE);
                    if (type == net.minecraft.world.level.block.state.properties.SlabType.BOTTOM) bottoms++; else tops++;
                    for (int up = 1; up <= 2; up++) {
                        BlockState above = level.getBlockState(p.above(up));
                        if (!above.is(ModBlocks.BEANSTALK_LEAF.get()) && !above.getCollisionShape(level, p.above(up)).isEmpty()) {
                            if (problems++ == 0) first.append(above).append(" over the step at ").append(p).append(" (layer ").append(layer).append(")");
                        }
                    }
                }
            }
            helper.assertTrue(bottoms > 0 && (tops > 0 || layer == height - 1), "layer " + layer + " is missing a step (bottom " + bottoms + ", top " + tops + ")");
        }
        helper.assertTrue(problems == 0, problems + " steps have no headroom, first: " + first);
        BlockPos pad = com.crazyalloy.revival.worldgen.GiantBeanstalk.teleportCentre(root, height);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                helper.assertTrue(level.getBlockState(pad.offset(dx, 0, dz)).is(ModBlocks.CLOUD_TELEPORT.get()), "the 3x3 Cloud Teleport is incomplete");
            }
        }
        // The last step sits in the platform layer, so the platform is half a block above it.
        boolean lastStep = false;
        for (int dx = -9; dx <= 9 && !lastStep; dx++) {
            for (int dz = -9; dz <= 9 && !lastStep; dz++) {
                BlockState st = level.getBlockState(root.offset(dx, height - 1, dz));
                lastStep = st.is(ModBlocks.BEANSTALK_LEAF.get());
            }
        }
        helper.assertTrue(lastStep, "the staircase does not reach the platform layer");
        Vec3 spot = com.crazyalloy.revival.worldgen.CloudTeleports.standingSpot(level, pad);
        BlockPos spotPos = BlockPos.containing(spot);
        helper.assertFalse(level.getBlockState(spotPos).is(ModBlocks.CLOUD_TELEPORT.get()), "the way-back arrival spot is on the pad itself");
        helper.assertTrue(level.getBlockState(spotPos.below()).is(ModBlocks.CLOUD_BLOCK.get()), "the arrival spot on the beanstalk is not on the white platform: " + level.getBlockState(spotPos.below()));
        helper.succeed();
    }

    private static void cloudTeleportPlatform(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos centre = helper.absolutePos(new BlockPos(4, 150, 4));
        com.crazyalloy.revival.worldgen.CloudTeleports.buildPlatform(level, centre);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                helper.assertTrue(level.getBlockState(centre.offset(dx, -1, dz)).is(ModBlocks.CLOUD_BLOCK.get()), "hole in the arrival platform");
                boolean pad = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                helper.assertTrue(level.getBlockState(centre.offset(dx, 0, dz)).is(ModBlocks.CLOUD_TELEPORT.get()) == pad, "the pad should be the middle 3x3");
            }
        }
        Vec3 spot = com.crazyalloy.revival.worldgen.CloudTeleports.standingSpot(level, centre);
        helper.assertTrue(level.getBlockState(BlockPos.containing(spot)).isAir() && level.getBlockState(BlockPos.containing(spot).below()).is(ModBlocks.CLOUD_BLOCK.get()),
                "the arrival spot should be on the platform beside the pad: " + spot);
        // The Cloud Teleport is in the POI registry, so the way back can find it.
        helper.assertTrue(level.getPoiManager().getType(centre).map(h -> h.is(com.crazyalloy.revival.registry.ModPoiTypes.CLOUD_TELEPORT.getKey())).orElse(false),
                "the Cloud Teleport is not a point of interest");
        // The test server has no Cloud Dimension: the pad gives no destination (and does not crash).
        Pig pig = helper.spawn(EntityType.PIG, 1, 1, 1);
        helper.assertTrue(com.crazyalloy.revival.worldgen.CloudTeleports.destination(level, pig, centre) == null, "without the dimension there should be no destination");
        BlockState padState = level.getBlockState(centre);
        helper.assertTrue(padState.getCollisionShape(level, centre).isEmpty(), "the pad should have no collision");
        helper.assertTrue(padState.getLightEmission(level, centre) >= 10, "the pad should glow");
        helper.succeed();
    }

    private static void cloudCushions(GameTestHelper helper) {
        var level = helper.getLevel();
        Pig a = helper.spawn(EntityType.PIG, 2, 1, 2);
        Pig b = helper.spawn(EntityType.PIG, 6, 1, 6);
        BlockState cloud = ModBlocks.CLOUD_BLOCK.get().defaultBlockState();
        cloud.getBlock().fallOn(level, cloud, a.blockPosition().below(), a, 12.0);
        net.minecraft.world.level.block.Blocks.STONE.fallOn(level, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), b.blockPosition().below(), b, 12.0);
        float onCloud = a.getMaxHealth() - a.getHealth(), onStone = b.getMaxHealth() - b.getHealth();
        helper.assertTrue(onStone > 0 && onCloud < onStone * 0.35F, "the Cloud Block should take most of the fall damage: cloud " + onCloud + ", stone " + onStone);
        helper.succeed();
    }

    private static void wizardTowerBean(GameTestHelper helper) {
        var tables = helper.getLevel().getServer().reloadableRegistries();
        var key = net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("chests/wizard_tower_treasure"));
        var table = tables.getLootTable(key);
        for (int i = 0; i < 20; i++) {
            var ctx = new net.minecraft.world.level.storage.loot.LootParams.Builder(helper.getLevel())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, helper.absoluteVec(new Vec3(1, 1, 1)))
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            long beans = table.getRandomItems(ctx).stream().filter(st -> st.is(ModItems.MYSTERIOUS_BEAN.get())).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(beans == 1, "the treasure half of the Wizard Tower chest should hold exactly one Mysterious Bean, roll " + i + " had " + beans);
        }
        // The tower template uses it for one half of the lab's double chest.
        var template = helper.getLevel().getStructureManager().get(CrazyAlloyRevival.id("wizard_tower")).orElseThrow();
        var tag = template.save(new net.minecraft.nbt.CompoundTag());
        helper.assertTrue(tag.toString().contains("crazyalloy_revival:chests/wizard_tower_treasure"), "the Wizard Tower template has no treasure chest");
        helper.succeed();
    }

    private static void cloudRegistry(GameTestHelper helper) {
        var level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.lookupOrThrow(Registries.BIOME).get(com.crazyalloy.revival.worldgen.ModWorldgen.CLOUDS).isPresent(), "no clouds biome");
        helper.assertTrue(access.lookupOrThrow(Registries.NOISE_SETTINGS).get(ResourceKey.create(Registries.NOISE_SETTINGS, CrazyAlloyRevival.id("cloud_dimension"))).isPresent(),
                "no cloud_dimension noise settings");
        var biome = access.lookupOrThrow(Registries.BIOME).getValueOrThrow(com.crazyalloy.revival.worldgen.ModWorldgen.CLOUDS);
        var creatures = biome.getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.CREATURE).unwrap();
        var creatureTypes = creatures.stream().map(w -> w.value().type()).toList();
        helper.assertTrue(creatureTypes.size() == 2 && creatureTypes.contains(ModEntities.GIANT.get()) && creatureTypes.contains(ModEntities.CLOUD_DOG.get()),
                "the clouds' creatures should be the Giant and the Cloud Dog: " + creatureTypes);
        var monsters = biome.getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap();
        helper.assertTrue(monsters.size() == 1 && monsters.get(0).value().type() == ModEntities.CLOUD_FIGHTER.get(), "the Cloud Fighter should be the clouds' only monster");
        // Special Fertilizer: blue mushrooms in the corners, bone meal on the edges, an Ent Heart in the middle.
        ItemStack m = new ItemStack(ModItems.BLUE_MUSHROOM.get()), b = new ItemStack(net.minecraft.world.item.Items.BONE_MEAL), h = new ItemStack(ModItems.ENT_HEART.get());
        var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, List.of(m.copy(), b.copy(), m.copy(), b.copy(), h.copy(), b.copy(), m.copy(), b.copy(), m.copy()));
        ItemStack out = level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
                .map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
        helper.assertTrue(out.is(ModItems.SPECIAL_FERTILIZER.get()) && out.getCount() == 1, "the Special Fertilizer recipe did not work: " + out);
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(ModItems.MYSTERIOUS_BEAN.get(), ModItems.SPECIAL_FERTILIZER.get(), ModItems.CLOUD_BLOCK.get(), ModItems.GIANT_SPAWN_EGG.get())) {
            helper.assertTrue(enchanted.contains(item), item + " is missing from the Enchanted tab");
        }
        helper.succeed();
    }

    // ================================================================== 0.9.0 part 2: life in the clouds

    private static Pig toughPig(GameTestHelper helper, int x, int y, int z) {
        Pig pig = helper.spawn(EntityType.PIG, x, y, z);
        pig.setNoAi(true);
        pig.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200.0);
        pig.setHealth(200.0F);
        return pig;
    }

    /** One punch hurts the target in front and pushes it away (here with ground behind it). */
    private static void fighterPunch(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var fighter = helper.spawn(ModEntities.CLOUD_FIGHTER.get(), 4, 1, 2);
        fighter.setNoAi(true);
        fighter.setYRot(0.0F);
        fighter.yBodyRot = 0.0F;
        Pig pig = toughPig(helper, 4, 1, 4);
        fighter.setTarget(pig);
        float before = pig.getHealth();
        int hits = fighter.punch(helper.getLevel(), true);
        helper.assertTrue(hits == 1, "the punch should hit the pig in front, hits: " + hits);
        helper.assertTrue(pig.getHealth() < before, "the punch did no damage");
        helper.assertTrue(pig.getDeltaMovement().z > 0.1, "the punch did not push the pig away: " + pig.getDeltaMovement());
        // Behind it: nothing is hit.
        Pig behind = toughPig(helper, 4, 1, 0);
        fighter.setTarget(behind);
        helper.assertTrue(fighter.punch(helper.getLevel(), false) == 0, "the punch hit something behind the fighter");
        helper.succeed();
    }

    /** With a target: the threat gesture first, then the two-punch combo, then the recovery pause. */
    private static void fighterPhases(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var fighter = helper.spawn(ModEntities.CLOUD_FIGHTER.get(), 4, 1, 2);
        Pig pig = toughPig(helper, 4, 1, 4);
        fighter.setTarget(pig);
        java.util.List<Integer> order = new java.util.ArrayList<>();
        helper.succeedWhen(() -> {
            int phase = fighter.phase();
            if (order.isEmpty() || order.get(order.size() - 1) != phase) {
                order.add(phase);
            }
            int threat = order.indexOf(com.crazyalloy.revival.entity.CloudFighter.PHASE_THREAT);
            int combo = order.indexOf(com.crazyalloy.revival.entity.CloudFighter.PHASE_COMBO);
            int recover = order.lastIndexOf(com.crazyalloy.revival.entity.CloudFighter.PHASE_RECOVER);
            helper.assertTrue(threat >= 0 && combo > threat && recover > combo, "phases so far: " + order);
            helper.assertTrue(pig.getHealth() < 200.0F, "the combo did not hurt the pig");
        });
    }

    /** The gale punch pushes hard on solid ground and much less with a drop behind the target. */
    private static void fighterGaleNearDrop(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var level = helper.getLevel();
        double[] speed = new double[2];
        for (int i = 0; i < 2; i++) {
            BlockPos base = helper.absolutePos(new BlockPos(2 + i * 4, 230, 0));
            int length = i == 0 ? 14 : 6; // the second strip ends just behind the pig
            for (int z = 0; z < length; z++) {
                level.setBlockAndUpdate(base.offset(0, 0, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            }
            var fighter = ModEntities.CLOUD_FIGHTER.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            fighter.snapTo(base.getX() + 0.5, base.getY() + 1, base.getZ() + 0.5, 0.0F, 0.0F);
            fighter.setNoAi(true);
            fighter.yBodyRot = 0.0F;
            level.addFreshEntity(fighter);
            Pig pig = EntityType.PIG.create(level, EntitySpawnReason.MOB_SUMMONED);
            pig.snapTo(base.getX() + 0.5, base.getY() + 1, base.getZ() + 4.5, 0.0F, 0.0F);
            pig.setNoAi(true);
            pig.setOnGround(true);
            level.addFreshEntity(pig);
            fighter.setTarget(pig);
            helper.assertTrue(com.crazyalloy.revival.entity.CloudFighter.nearDrop(pig, new Vec3(0, 0, 1)) == (i == 1),
                    "nearDrop wrong on strip " + i);
            int hits = fighter.galePunch(level);
            helper.assertTrue(hits == 1, "the gale did not hit the pig on strip " + i);
            speed[i] = pig.getDeltaMovement().horizontalDistance();
            helper.assertTrue(pig.getDeltaMovement().z > 0.0, "the gale pushed the pig the wrong way: " + pig.getDeltaMovement());
        }
        helper.assertTrue(speed[0] > 0.6, "the gale should push hard on solid ground: " + speed[0]);
        helper.assertTrue(speed[1] < speed[0] * 0.5, "near a drop the push should be much weaker: " + speed[1] + " vs " + speed[0]);
        helper.succeed();
    }

    /** The Champion's ground wave hits what stands in its ring once; the dash starts from range and ends in recovery. */
    private static void championMoves(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var level = helper.getLevel();
        var champ = helper.spawn(ModEntities.CLOUD_FIGHTER_CHAMPION.get(), 2, 1, 2);
        champ.setNoAi(true);
        Pig near = toughPig(helper, 5, 1, 2);
        int first = champ.waveRing(level, 3.0);
        helper.assertTrue(first == 1 && near.getHealth() < 200.0F, "the wave did not hit the pig in its ring: " + first);
        helper.assertTrue(champ.waveRing(level, 3.0) == 0, "the wave hit the same pig twice");
        Pig far = toughPig(helper, 2, 1, 7);
        helper.assertTrue(champ.waveRing(level, 1.0) == 0, "the wave hit something outside its ring");
        // The dash, driven by its own AI from 5+ blocks away (neither can walk, so the distance stays 6).
        near.discard();
        far.discard();
        Pig target = helper.spawn(EntityType.PIG, 2, 1, 8);
        target.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200.0);
        target.setHealth(200.0F);
        champ.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        champ.setNoAi(false);
        champ.setTarget(target);
        java.util.List<Integer> order = new java.util.ArrayList<>();
        helper.succeedWhen(() -> {
            int phase = champ.phase();
            if (order.isEmpty() || order.get(order.size() - 1) != phase) {
                order.add(phase);
            }
            int windup = order.indexOf(com.crazyalloy.revival.entity.CloudFighter.PHASE_DASH_WINDUP);
            int dash = order.indexOf(com.crazyalloy.revival.entity.CloudFighter.PHASE_DASH);
            int recover = order.lastIndexOf(com.crazyalloy.revival.entity.CloudFighter.PHASE_RECOVER);
            helper.assertTrue(windup >= 0 && dash > windup && recover > dash, "champion phases so far: " + order);
        });
    }

    /** Tame with bones, brush once for fiber, then the cords must grow back before the next brushing. */
    private static void dogBrush(GameTestHelper helper) {
        var dog = helper.spawn(ModEntities.CLOUD_DOG.get(), 4, 1, 4);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 2.5)));
        helper.assertTrue(dog.furLevel() == com.crazyalloy.revival.entity.CloudDog.FUR_FULL, "a new dog should have full cords");
        // An untamed dog cannot be brushed.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
        dog.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(dog.furLevel() == com.crazyalloy.revival.entity.CloudDog.FUR_FULL, "an untamed dog was brushed");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE, 64));
        for (int i = 0; i < 60 && !dog.isTame(); i++) {
            dog.mobInteract(player, InteractionHand.MAIN_HAND);
        }
        helper.assertTrue(dog.isTame() && dog.isOwnedBy(player), "60 bones did not tame the dog");
        ItemStack brush = new ItemStack(Items.BRUSH);
        player.setItemInHand(InteractionHand.MAIN_HAND, brush);
        var first = dog.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(first.consumesAction(), "brushing the tamed dog did nothing: " + first);
        helper.assertTrue(dog.furLevel() == 0, "the cords should be brushed off: " + dog.furLevel());
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "the brush should lose one use");
        var second = dog.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertFalse(second.consumesAction(), "the dog was brushed again before its cords grew back");
        helper.succeedWhen(() -> {
            helper.assertItemEntityPresent(ModItems.CLOUD_FIBER.get());
            player.discard();
        });
    }

    /** A tamed dog finds an Updraft Vent nearby, walks to the edge of its column (not into it) and barks. */
    private static void dogShowsUpdraft(GameTestHelper helper) {
        var level = helper.getLevel();
        helper.setBlock(new BlockPos(7, 0, 7), ModBlocks.UPDRAFT_VENT.get());
        BlockPos vent = helper.absolutePos(new BlockPos(7, 0, 7));
        var dog = helper.spawn(ModEntities.CLOUD_DOG.get(), 1, 1, 1);
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 3.5)));
        dog.tame(player);
        helper.assertTrue(level.getPoiManager().getType(vent).map(h -> h.is(com.crazyalloy.revival.registry.ModPoiTypes.UPDRAFT.getKey())).orElse(false),
                "the Updraft Vent is not a point of interest");
        helper.assertTrue(dog.findUpdraft(level).map(vent::equals).orElse(false), "the dog does not find the vent");
        Vec3 spot = com.crazyalloy.revival.entity.CloudDog.edgeSpot(dog, vent);
        double fromCentre = spot.subtract(Vec3.atBottomCenterOf(vent)).horizontalDistance();
        helper.assertTrue(fromCentre > com.crazyalloy.revival.block.entity.UpdraftBlockEntity.RADIUS + 0.5, "the dog's spot is inside the column: " + fromCentre);
        // Its own goal: once it has barked at the vent, the vent counts as shown and is not found again.
        helper.succeedWhen(() -> {
            helper.assertTrue(dog.findUpdraft(level).isEmpty(), "the dog has not shown the vent yet (at " + dog.position() + ")");
            helper.assertTrue(dog.position().distanceTo(Vec3.atBottomCenterOf(vent.above())) < 4.5, "the dog barked far from the vent");
            helper.assertTrue(dog.getY() < vent.getY() + 2.0, "the dog was lifted by the updraft");
            player.discard();
        });
    }

    /** A pig in the column rises gradually and hovers near the top instead of flying off. */
    private static void updraftLifts(GameTestHelper helper) {
        var level = helper.getLevel();
        helper.setBlock(new BlockPos(4, 1, 4), ModBlocks.UPDRAFT_VENT.get());
        BlockPos vent = helper.absolutePos(new BlockPos(4, 1, 4));
        var be = (com.crazyalloy.revival.block.entity.UpdraftBlockEntity) level.getBlockEntity(vent);
        be.setHeight(8);
        helper.assertTrue(be.reach() == 8, "the column should reach 8 blocks: " + be.reach());
        Pig pig = helper.spawn(EntityType.PIG, 4, 2, 4);
        pig.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0); // keeps its physics (NoAI mobs do not move at all)
        double[] firstRise = {Double.NaN};
        helper.runAfterDelay(10, () -> {
            firstRise[0] = pig.getY() - (vent.getY() + 1);
            helper.assertTrue(firstRise[0] > 0.3 && firstRise[0] < 4.0, "the rise should be gradual, after 10 ticks: " + firstRise[0]);
        });
        helper.runAfterDelay(120, () -> {
            double top = be.topY();
            helper.assertTrue(pig.getY() > top - 2.0 && pig.getY() < top + 0.6, "the pig should hover just under the top (" + top + "), is at " + pig.getY());
            helper.assertTrue(Math.abs(pig.getDeltaMovement().y) < 0.12, "the pig is not hovering: " + pig.getDeltaMovement());
            helper.assertTrue(pig.fallDistance < 1.0, "fall distance builds up in the column: " + pig.fallDistance);
            helper.succeed();
        });
    }

    /** The node glows and sparks (charge 1-3) for 3 seconds before it strikes; only the strike hurts. */
    private static void stormNode(GameTestHelper helper) {
        var level = helper.getLevel();
        helper.setBlock(new BlockPos(4, 1, 4), ModBlocks.STORM_NODE.get());
        BlockPos pos = helper.absolutePos(new BlockPos(4, 1, 4));
        var be = (com.crazyalloy.revival.block.entity.StormNodeBlockEntity) level.getBlockEntity(pos);
        Pig pig = toughPig(helper, 5, 2, 4);
        helper.setBlock(new BlockPos(5, 1, 4), net.minecraft.world.level.block.Blocks.STONE);
        Pig outside = toughPig(helper, 4, 1, 8);
        be.startCharging();
        helper.runAfterDelay(5, () -> {
            int charge = level.getBlockState(pos).getValue(com.crazyalloy.revival.block.StormNodeBlock.CHARGE);
            helper.assertTrue(charge >= 1, "no warning glow while charging: charge " + charge);
            helper.assertTrue(pig.getHealth() == 200.0F, "hurt before the strike");
        });
        helper.runAfterDelay(50, () -> {
            helper.assertTrue(level.getBlockState(pos).getValue(com.crazyalloy.revival.block.StormNodeBlock.CHARGE) == 3, "not at full charge just before striking");
            helper.assertTrue(pig.getHealth() == 200.0F, "hurt before the strike");
        });
        helper.runAfterDelay(70, () -> {
            helper.assertTrue(pig.getHealth() < 200.0F, "the strike did not hurt the pig next to the node");
            helper.assertTrue(outside.getHealth() == 200.0F, "the strike hurt a pig 4 blocks away");
            helper.assertTrue(level.getBlockState(pos).getValue(com.crazyalloy.revival.block.StormNodeBlock.CHARGE) == 0, "the node should go quiet after striking");
            helper.assertFalse(be.isCharging(), "still charging after the strike");
            helper.succeed();
        });
    }

    /** Outside the Cloud Dimension the condenser needs Cloud Blocks as vapour: idle, then working, then full; a bucket takes water. */
    private static void condenserWater(GameTestHelper helper) {
        var level = helper.getLevel();
        int saved = com.crazyalloy.revival.config.RevivalConfig.CONDENSER_TICKS_PER_BUCKET.get();
        com.crazyalloy.revival.config.RevivalConfig.CONDENSER_TICKS_PER_BUCKET.set(20);
        helper.setBlock(new BlockPos(4, 1, 4), ModBlocks.CLOUD_CONDENSER.get());
        BlockPos pos = helper.absolutePos(new BlockPos(4, 1, 4));
        var block = com.crazyalloy.revival.block.CloudCondenserBlock.class;
        ServerPlayer player = survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 2.5)));
        var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.NORTH, pos, false);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(level.getBlockState(pos).getValue(com.crazyalloy.revival.block.CloudCondenserBlock.STATUS)
                    == com.crazyalloy.revival.block.CloudCondenserBlock.Status.IDLE, "without vapour the condenser should be idle");
            ItemStack clouds = new ItemStack(ModItems.CLOUD_BLOCK.get(), 8);
            player.setItemInHand(InteractionHand.MAIN_HAND, clouds);
            for (int i = 0; i < 6; i++) {
                level.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
            }
            helper.assertTrue(player.getMainHandItem().getCount() == 8 - com.crazyalloy.revival.block.entity.CloudCondenserBlockEntity.MAX_VAPOR,
                    "it should take at most " + com.crazyalloy.revival.block.entity.CloudCondenserBlockEntity.MAX_VAPOR + " Cloud Blocks, left " + player.getMainHandItem().getCount());
        });
        helper.runAfterDelay(10, () -> helper.assertTrue(level.getBlockState(pos).getValue(com.crazyalloy.revival.block.CloudCondenserBlock.STATUS)
                == com.crazyalloy.revival.block.CloudCondenserBlock.Status.WORKING, "with vapour the condenser should be working"));
        helper.runAfterDelay(80, () -> {
            BlockState state = level.getBlockState(pos);
            helper.assertTrue(state.getValue(com.crazyalloy.revival.block.CloudCondenserBlock.WATER) == 3, "3 buckets after 60+ ticks, has " + state.getValue(com.crazyalloy.revival.block.CloudCondenserBlock.WATER));
            helper.assertTrue(state.getValue(com.crazyalloy.revival.block.CloudCondenserBlock.STATUS) == com.crazyalloy.revival.block.CloudCondenserBlock.Status.FULL, "should show full");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            state.useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "the bucket was not filled: " + player.getMainHandItem());
            helper.assertTrue(level.getBlockState(pos).getValue(com.crazyalloy.revival.block.CloudCondenserBlock.WATER) == 2, "taking a bucket should lower the water");
            com.crazyalloy.revival.config.RevivalConfig.CONDENSER_TICKS_PER_BUCKET.set(saved);
            player.discard();
            helper.succeed();
        });
    }

    private static void cushionAndBoots(GameTestHelper helper) {
        var level = helper.getLevel();
        Pig a = helper.spawn(EntityType.PIG, 2, 1, 2);
        Pig b = helper.spawn(EntityType.PIG, 6, 1, 6);
        BlockState cushion = ModBlocks.CLOUD_CUSHION.get().defaultBlockState();
        cushion.getBlock().fallOn(level, cushion, a.blockPosition().below(), a, 20.0);
        net.minecraft.world.level.block.Blocks.STONE.fallOn(level, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), b.blockPosition().below(), b, 6.0);
        float onCushion = a.getMaxHealth() - a.getHealth(), onStone = b.getMaxHealth() - b.getHealth();
        helper.assertTrue(onStone > 0 && onCushion < onStone, "a 20-block fall on a Cloud Cushion should hurt less than 6 blocks on stone: " + onCushion + " vs " + onStone);
        // Cloud-Lined Boots: a 12-block fall hurts much less, and the boots wear a little.
        var plain = helper.spawn(EntityType.ZOMBIE, 2, 1, 6);
        var booted = helper.spawn(EntityType.ZOMBIE, 6, 1, 2);
        plain.setNoAi(true);
        booted.setNoAi(true);
        booted.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.CLOUD_LINED_BOOTS.get()));
        plain.causeFallDamage(12.0, 1.0F, level.damageSources().fall());
        booted.causeFallDamage(12.0, 1.0F, level.damageSources().fall());
        float lostPlain = plain.getMaxHealth() - plain.getHealth(), lostBooted = booted.getMaxHealth() - booted.getHealth();
        helper.assertTrue(lostPlain > 0 && lostBooted < lostPlain * 0.5F, "the boots should take most of the fall: " + lostBooted + " vs " + lostPlain);
        helper.assertTrue(booted.getItemBySlot(EquipmentSlot.FEET).getDamageValue() == 1, "the boots should lose one use per softened fall");
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, int w, int h, net.minecraft.world.item.Item... grid) {
        var level = helper.getLevel();
        var items = java.util.Arrays.stream(grid).map(i -> i == null ? ItemStack.EMPTY : new ItemStack(i)).toList();
        var input = net.minecraft.world.item.crafting.CraftingInput.of(w, h, items);
        return level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
                .map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
    }

    private static void cloudPart2Recipes(GameTestHelper helper) {
        var F = ModItems.CLOUD_FIBER.get();
        ItemStack cushion = craft(helper, 2, 2, F, F, F, F);
        helper.assertTrue(cushion.is(ModItems.CLOUD_CUSHION.get()), "4 Cloud Fiber should make a Cloud Cushion: " + cushion);
        ItemStack carpet = craft(helper, 2, 1, ModItems.CLOUD_CUSHION.get(), ModItems.CLOUD_CUSHION.get());
        helper.assertTrue(carpet.is(ModItems.CLOUD_CARPET.get()) && carpet.getCount() == 3, "2 cushions should make 3 Cloud Carpet: " + carpet);
        var I = ModItems.COBALT_INGOT.get();
        ItemStack boots = craft(helper, 3, 3, null, F, null, F, Items.IRON_BOOTS, F, I, F, I);
        helper.assertTrue(boots.is(ModItems.CLOUD_LINED_BOOTS.get()), "Cloud-Lined Boots recipe failed: " + boots);
        ItemStack condenser = craft(helper, 3, 3, I, ModItems.STORM_SHARD.get(), I, Items.GLASS, ModItems.CLOUD_BLOCK.get(), Items.GLASS, I, Items.BUCKET, I);
        helper.assertTrue(condenser.is(ModItems.CLOUD_CONDENSER.get()), "Cloud Condenser recipe failed: " + condenser);
        var K = ModItems.CLOUD_BLOCK.get();
        ItemStack vent = craft(helper, 3, 3, null, K, null, K, ModItems.GALE_CORE.get(), K, null, K, null);
        helper.assertTrue(vent.is(ModItems.UPDRAFT_VENT.get()), "Updraft Vent recipe failed: " + vent);
        // The Champion always drops its Gale Core.
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var champ = helper.spawn(ModEntities.CLOUD_FIGHTER_CHAMPION.get(), 4, 1, 4);
        champ.setNoAi(true);
        var tables = helper.getLevel().getServer().reloadableRegistries();
        var table = tables.getLootTable(champ.getLootTable().orElseThrow());
        for (int i = 0; i < 5; i++) {
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(helper.getLevel())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, champ)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, champ.position())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, helper.getLevel().damageSources().generic())
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
            long cores = table.getRandomItems(params).stream().filter(st -> st.is(ModItems.GALE_CORE.get())).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(cores == 1, "the Champion should drop exactly one Gale Core, roll " + i + " had " + cores);
        }
        champ.discard();
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toList();
        for (var item : List.of(F, ModItems.CLOUD_CONDENSER.get(), ModItems.UPDRAFT_VENT.get(), ModItems.CLOUD_DOG_SPAWN_EGG.get(), ModItems.GALE_CORE.get())) {
            helper.assertTrue(enchanted.contains(item), item + " is missing from the Enchanted tab");
        }
        helper.succeed();
    }

    /** Arena templates: fighters inside, a reward chest at the back, the entrance pillars at the front. */
    private static void arenaTemplates(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var level = helper.getLevel();
        String[] names = {"cloud_arena", "champion_arena"};
        for (int i = 0; i < 2; i++) {
            BlockPos where = helper.absolutePos(new BlockPos(0, 160 + i * 30, 0));
            var found = placeTemplate(helper, names[i], where);
            long fighters = found.stream().filter(e -> e.getType() == ModEntities.CLOUD_FIGHTER.get()).count();
            long champs = found.stream().filter(e -> e.getType() == ModEntities.CLOUD_FIGHTER_CHAMPION.get()).count();
            if (i == 0) {
                helper.assertTrue(fighters == 2 && champs == 0, "cloud_arena should hold 2 fighters: " + fighters + "/" + champs);
            } else {
                helper.assertTrue(champs == 1 && fighters == 0, "champion_arena should hold 1 champion: " + fighters + "/" + champs);
            }
            var size = level.getStructureManager().get(CrazyAlloyRevival.id(names[i])).orElseThrow().getSize();
            int chests = 0, chestZ = -1;
            for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest
                        && chest.getLootTable() != null && chest.getLootTable().identifier().equals(CrazyAlloyRevival.id("chests/" + names[i]))) {
                    chests++;
                    chestZ = p.getZ() - where.getZ();
                }
            }
            helper.assertTrue(chests == 1, names[i] + " should have one reward chest, has " + chests);
            helper.assertTrue(chestZ > size.getZ() * 3 / 4, names[i] + ": the reward niche should be at the back, chest z " + chestZ);
            found.forEach(net.minecraft.world.entity.Entity::discard);
        }
        helper.succeed();
    }
}
