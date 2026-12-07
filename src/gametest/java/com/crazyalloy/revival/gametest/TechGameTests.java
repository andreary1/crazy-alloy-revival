package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.tech.ChargingStationBlock;
import com.crazyalloy.revival.block.tech.ChargingStationBlockEntity;
import com.crazyalloy.revival.block.tech.Condition;
import com.crazyalloy.revival.block.tech.MaintenanceBlock;
import com.crazyalloy.revival.block.tech.PlanterBoxBlock;
import com.crazyalloy.revival.block.tech.SignalLightBlock;
import com.crazyalloy.revival.block.tech.SignalTowerControlBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.projectile.EnergyPulse;
import com.crazyalloy.revival.entity.tech.GardenerRobot;
import com.crazyalloy.revival.entity.tech.MaintenanceRobot;
import com.crazyalloy.revival.entity.tech.ScrapCrab;
import com.crazyalloy.revival.entity.tech.SecurityDrone;
import com.crazyalloy.revival.entity.tech.ServiceRobot;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.worldgen.ModWorldgen;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Game tests for 1.0.0 Techville: maintenance blocks, robots, the Security Drone, the Scrap Crab, the Charging Station, the Signal Tower and the structures. */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class TechGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    /** Tests that need a mock player alone near them (the drone watches every player in its zone) run in their own batch. */
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();

    static {
        TESTS.put("tech_mobs_tick_without_crashing", TechGameTests::mobsTick);
        TESTS.put("maintenance_robot_repairs_only_maintenance_blocks", TechGameTests::robotRepairs);
        TESTS.put("maintenance_robot_trades_scrap_for_parts", TechGameTests::robotTrade);
        TESTS.put("service_robot_docks_and_recharges", TechGameTests::robotDocks);
        TESTS.put("maintenance_blocks_hand_repair_and_wear", TechGameTests::handRepairAndWear);
        TESTS.put("charging_station_tool_cells_and_repair", TechGameTests::chargingStation);
        TESTS.put("gardener_robot_refills_and_waters_planters", TechGameTests::gardenerWaters);
        TESTS.put("gardener_robot_gifts_for_water_and_bone_meal", TechGameTests::gardenerGifts);
        TESTS.put("scrap_crab_shells_trade_armor_for_speed", TechGameTests::crabShells);
        SOLO.put("security_drone_from_structure_obeys_config", TechGameTests::droneConfig);
        TESTS.put("signal_tower_repair_lights_and_map", TechGameTests::signalTower);
        TESTS.put("tech_templates_contents", TechGameTests::templates);
        TESTS.put("tech_registry_biome_and_tab", TechGameTests::registry);
        SOLO.put("security_drone_warns_attacks_and_returns", TechGameTests::droneSequence);
        SOLO.put("scrap_crab_hides_peeks_and_pops_out", TechGameTests::crabHide);
    }

    private TechGameTests() {}

    private static ResourceKey<Consumer<GameTestHelper>> functionKey(String name) {
        return ResourceKey.create(Registries.TEST_FUNCTION, CrazyAlloyRevival.id(name));
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            TESTS.forEach((name, fn) -> helper.register(CrazyAlloyRevival.id(name), fn));
            SOLO.forEach((name, fn) -> helper.register(CrazyAlloyRevival.id(name), fn));
        });
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("tech"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 700, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("tech_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 700, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static List<ItemEntity> items(GameTestHelper helper, Vec3 around, double radius) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(around, around).inflate(radius));
    }

    private static int count(List<ItemEntity> items, Item item) {
        return items.stream().filter(i -> i.getItem().is(item)).mapToInt(i -> i.getItem().getCount()).sum();
    }

    private static InteractionResultHolder use(GameTestHelper helper, ServerPlayer player, BlockPos rel, ItemStack stack) {
        BlockPos abs = helper.absolutePos(rel);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var level = helper.getLevel();
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        var result = level.getBlockState(abs).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        return new InteractionResultHolder(result.consumesAction(), player.getMainHandItem());
    }

    private record InteractionResultHolder(boolean consumed, ItemStack hand) {}

    private static BlockState panel(Condition condition, boolean wear) {
        return ModBlocks.MAINTENANCE_PANEL.get().defaultBlockState().setValue(MaintenanceBlock.CONDITION, condition).setValue(MaintenanceBlock.WEAR, wear);
    }

    // ------------------------------------------------------------------ creatures
    private static void mobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var robot = helper.spawn(ModEntities.MAINTENANCE_ROBOT.get(), 2, 1, 2);
        var gardener = helper.spawn(ModEntities.GARDENER_ROBOT.get(), 6, 1, 2);
        var drone = helper.spawn(ModEntities.SECURITY_DRONE.get(), 2, 2, 6);
        var crab = helper.spawn(ModEntities.SCRAP_CRAB.get(), 6, 1, 6);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(robot.isAlive() && gardener.isAlive() && drone.isAlive() && crab.isAlive(), "a Techville creature died or was removed while ticking");
            helper.assertTrue(robot.getMaxHealth() == 30.0F && robot.getAttributeValue(Attributes.ARMOR) == 6.0, "Maintenance Robot: 30 health, armour 6");
            helper.assertTrue(gardener.getMaxHealth() == 16.0F, "Gardener Robot: 16 health");
            helper.assertTrue(robot.energy() < ServiceRobot.MAX_ENERGY, "robot energy should drain while it works");
            helper.succeed();
        });
    }

    /** A broken panel is repaired by the robot; vanilla blocks around it are left exactly as they were. */
    private static void robotRepairs(GameTestHelper helper) {
        BlockPos panelPos = new BlockPos(6, 1, 6);
        helper.setBlock(panelPos, panel(Condition.BROKEN, true));
        BlockPos anvil = new BlockPos(2, 1, 6), bricks = new BlockPos(6, 1, 2), glass = new BlockPos(1, 1, 1);
        helper.setBlock(anvil, Blocks.DAMAGED_ANVIL);
        helper.setBlock(bricks, Blocks.CRACKED_STONE_BRICKS);
        helper.setBlock(glass, Blocks.GLASS);
        helper.spawn(ModEntities.MAINTENANCE_ROBOT.get(), 3, 1, 3);
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getBlockState(panelPos).getValue(MaintenanceBlock.CONDITION) == Condition.WORKING, "the panel is not repaired yet");
            helper.assertBlockPresent(Blocks.DAMAGED_ANVIL, anvil);
            helper.assertBlockPresent(Blocks.CRACKED_STONE_BRICKS, bricks);
            helper.assertBlockPresent(Blocks.GLASS, glass);
        });
    }

    /** Two Scrap Metal for one part; a second trade right away is refused and keeps the scrap. */
    private static void robotTrade(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 2.5)));
        MaintenanceRobot robot = helper.spawn(ModEntities.MAINTENANCE_ROBOT.get(), 4, 1, 4);
        robot.setNoAi(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SCRAP_METAL.get(), 4));
        robot.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "a trade should take 2 scrap, hand has " + player.getMainHandItem().getCount());
        robot.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "the second trade should be refused while the robot is busy");
        helper.runAfterDelay(3, () -> {
            var near = items(helper, robot.position(), 3.0);
            int parts = count(near, ModItems.RECOVERED_CABLE.get()) + count(near, ModItems.CIRCUIT_BOARD.get()) + count(near, ModItems.EMPTY_ENERGY_CELL.get());
            helper.assertTrue(parts == 1, "expected exactly one part, found " + parts);
            removePlayer(helper, player);
            helper.succeed();
        });
    }

    /** Low on energy, a robot walks to a Charging Station, docks, and fills up from one unit of the station. */
    private static void robotDocks(GameTestHelper helper) {
        BlockPos stationPos = new BlockPos(4, 1, 7);
        helper.setBlock(stationPos, ModBlocks.CHARGING_STATION.get().defaultBlockState().setValue(ChargingStationBlock.FACING, Direction.NORTH));
        MaintenanceRobot robot = helper.spawn(ModEntities.MAINTENANCE_ROBOT.get(), 4, 1, 2);
        robot.setEnergy(ServiceRobot.LOW_ENERGY - 10);
        helper.succeedWhen(() -> {
            var be = (ChargingStationBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(stationPos));
            helper.assertTrue(robot.energy() >= ServiceRobot.MAX_ENERGY - 5, "the robot has not recharged: " + robot.energy());
            helper.assertTrue(be.energy() == be.capacity() - 1, "docking should use one unit of the station, it has " + be.energy());
        });
    }

    /** A Maintenance Tool (one charge) or a Circuit Board (consumed) repairs by hand; only generated blocks (wear) break down. */
    private static void handRepairAndWear(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 1.5)));
        BlockPos a = new BlockPos(2, 1, 4), b = new BlockPos(4, 1, 4), worn = new BlockPos(6, 1, 4), placed = new BlockPos(6, 1, 6);
        helper.setBlock(a, panel(Condition.BROKEN, true));
        helper.setBlock(b, ModBlocks.SERVICE_LAMP.get().defaultBlockState().setValue(MaintenanceBlock.CONDITION, Condition.SPARKING).setValue(MaintenanceBlock.WEAR, true));
        ItemStack tool = new ItemStack(ModItems.MAINTENANCE_TOOL.get());
        use(helper, player, a, tool);
        helper.assertTrue(helper.getBlockState(a).getValue(MaintenanceBlock.CONDITION) == Condition.WORKING, "the tool did not repair the panel");
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "a repair should use one charge, damage " + player.getMainHandItem().getDamageValue());
        var board = use(helper, player, b, new ItemStack(ModItems.CIRCUIT_BOARD.get(), 2));
        helper.assertTrue(helper.getBlockState(b).getValue(MaintenanceBlock.CONDITION) == Condition.WORKING, "the board did not repair the lamp");
        helper.assertTrue(board.hand().getCount() == 1, "the board should be used up");
        // Wear: a generated panel breaks down over many random ticks; a player's one never does.
        helper.setBlock(worn, panel(Condition.WORKING, true));
        helper.setBlock(placed, panel(Condition.WORKING, false));
        var level = helper.getLevel();
        for (int i = 0; i < 3000; i++) {
            level.getBlockState(helper.absolutePos(worn)).randomTick(level, helper.absolutePos(worn), level.getRandom());
            level.getBlockState(helper.absolutePos(placed)).randomTick(level, helper.absolutePos(placed), level.getRandom());
        }
        helper.assertTrue(helper.getBlockState(worn).getValue(MaintenanceBlock.CONDITION) != Condition.WORKING, "a generated panel should have broken down");
        helper.assertTrue(helper.getBlockState(placed).getValue(MaintenanceBlock.CONDITION) == Condition.WORKING, "a player's panel must never break down");
        removePlayer(helper, player);
        helper.succeed();
    }

    /** Tool recharge (1 unit = 32 uses), cells (2 units to fill, 4 back), the limit, and repairing a broken station. */
    private static void chargingStation(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 1.5)));
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.CHARGING_STATION.get().defaultBlockState());
        var be = (ChargingStationBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        int cap = be.capacity();
        helper.assertTrue(be.energy() == cap, "a new station starts full");
        ItemStack tool = new ItemStack(ModItems.MAINTENANCE_TOOL.get());
        tool.setDamageValue(40);
        use(helper, player, pos, tool);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 8 && be.energy() == cap - 1, "tool: damage " + player.getMainHandItem().getDamageValue() + ", energy " + be.energy());
        var cell = use(helper, player, pos, new ItemStack(ModItems.EMPTY_ENERGY_CELL.get()));
        helper.assertTrue(cell.hand().is(ModItems.ENERGY_CELL.get()) && be.energy() == cap - 3, "filling a cell should take 2 units");
        while (be.energy() >= 2) {
            use(helper, player, pos, new ItemStack(ModItems.EMPTY_ENERGY_CELL.get()));
        }
        var refused = use(helper, player, pos, new ItemStack(ModItems.EMPTY_ENERGY_CELL.get()));
        helper.assertTrue(refused.hand().is(ModItems.EMPTY_ENERGY_CELL.get()), "an almost empty station should refuse to fill a cell");
        int before = be.energy();
        var back = use(helper, player, pos, new ItemStack(ModItems.ENERGY_CELL.get()));
        helper.assertTrue(back.hand().is(ModItems.EMPTY_ENERGY_CELL.get()) && be.energy() == Math.min(cap, before + 4), "a cell should give 4 units back");
        helper.assertTrue(helper.getBlockState(pos).getValue(ChargingStationBlock.CHARGE) == be.bars(), "the screen should show the charge");
        // Broken station: nothing works until a Circuit Board repairs it.
        helper.setBlock(pos, ModBlocks.CHARGING_STATION.get().defaultBlockState().setValue(ChargingStationBlock.BROKEN, true));
        var broken = (ChargingStationBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        var none = use(helper, player, pos, new ItemStack(ModItems.EMPTY_ENERGY_CELL.get()));
        helper.assertTrue(none.hand().is(ModItems.EMPTY_ENERGY_CELL.get()), "a broken station should not fill cells");
        use(helper, player, pos, new ItemStack(ModItems.CIRCUIT_BOARD.get()));
        helper.assertFalse(helper.getBlockState(pos).getValue(ChargingStationBlock.BROKEN), "the board should repair the station");
        helper.assertFalse(broken.broken(), "the block entity should know it is repaired");
        removePlayer(helper, player);
        helper.succeed();
    }

    /** An empty gardener fills its tank at water, then waters the dry planter box (and nothing else). */
    private static void gardenerWaters(GameTestHelper helper) {
        BlockPos water = new BlockPos(1, 1, 1);
        for (BlockPos p : List.of(new BlockPos(0, 1, 1), new BlockPos(2, 1, 1), new BlockPos(1, 1, 0), new BlockPos(1, 1, 2))) {
            helper.setBlock(p, Blocks.STONE);
        }
        helper.setBlock(water, Blocks.WATER);
        BlockPos planter = new BlockPos(6, 1, 6);
        helper.setBlock(planter, ModBlocks.PLANTER_BOX.get());
        helper.setBlock(planter.above(), ModBlocks.SIGNAL_FLOWER.get());
        BlockPos farmland = new BlockPos(6, 1, 2);  // any vanilla block next to the garden
        helper.setBlock(farmland, Blocks.COARSE_DIRT);
        GardenerRobot gardener = helper.spawn(ModEntities.GARDENER_ROBOT.get(), 3, 1, 4);
        gardener.setWater(0);
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getBlockState(planter).getValue(PlanterBoxBlock.WATERED), "the planter box is still dry");
            helper.assertTrue(gardener.water() == GardenerRobot.TANK - 1, "it should have refilled and used one unit, tank " + gardener.water());
            helper.assertTrue(helper.getBlockState(farmland).is(Blocks.COARSE_DIRT), "the gardener changed a block that is not a planter box");
        });
    }

    /** Water bucket: fills the tank, gives the empty bucket back and two Signal Flowers; bone meal during the cooldown is kept. */
    private static void gardenerGifts(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 2.5)));
        GardenerRobot gardener = helper.spawn(ModEntities.GARDENER_ROBOT.get(), 4, 1, 4);
        gardener.setNoAi(true);
        gardener.setWater(1);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        gardener.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "the empty bucket should come back");
        helper.assertTrue(gardener.water() == GardenerRobot.TANK, "the tank should be full");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 3));
        gardener.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(player.getMainHandItem().getCount() == 3, "bone meal during the gift cooldown should be kept");
        helper.runAfterDelay(3, () -> {
            int flowers = count(items(helper, gardener.position(), 3.0), ModItems.SIGNAL_FLOWER.get());
            helper.assertTrue(flowers == 2, "expected 2 Signal Flowers, found " + flowers);
            removePlayer(helper, player);
            helper.succeed();
        });
    }

    private static void crabShells(GameTestHelper helper) {
        ScrapCrab heavy = helper.spawn(ModEntities.SCRAP_CRAB.get(), 2, 1, 2);
        ScrapCrab light = helper.spawn(ModEntities.SCRAP_CRAB.get(), 6, 1, 6);
        heavy.setShell(ScrapCrab.Shell.METAL_BOX);
        light.setShell(ScrapCrab.Shell.COMPUTER_CASE);
        helper.assertTrue(heavy.getAttributeValue(Attributes.ARMOR) == 8.0 && light.getAttributeValue(Attributes.ARMOR) == 1.0,
                "armour: metal box 8, computer case 1; got " + heavy.getAttributeValue(Attributes.ARMOR) + " and " + light.getAttributeValue(Attributes.ARMOR));
        helper.assertTrue(heavy.getAttributeValue(Attributes.MOVEMENT_SPEED) < light.getAttributeValue(Attributes.MOVEMENT_SPEED), "the light shell should be faster");
        helper.assertTrue(heavy.textureVariant() == 0 && light.textureVariant() == 2, "each shell has its own texture");
        // Shell parts drop by shell.
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        Vec3 at = light.position();
        light.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 100.0F);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(!items(helper, at, 1.5).isEmpty(), "the crab should drop parts of its shell");
            removePlayer(helper, player);
            helper.succeed();
        });
    }

    /** With securityDrones=false, a drone placed by a structure removes itself; one from a spawn egg stays. */
    private static void droneConfig(GameTestHelper helper) {
        boolean old = RevivalConfig.SECURITY_DRONES.get();
        RevivalConfig.SECURITY_DRONES.set(false);
        SecurityDrone structure = helper.spawn(ModEntities.SECURITY_DRONE.get(), 2, 2, 2);
        structure.markFromStructure();
        SecurityDrone egg = helper.spawn(ModEntities.SECURITY_DRONE.get(), 6, 2, 6);
        helper.runAfterDelay(10, () -> {
            RevivalConfig.SECURITY_DRONES.set(old);
            helper.assertTrue(structure.isRemoved(), "the structure drone should vanish when drones are disabled");
            helper.assertTrue(egg.isAlive(), "a drone from an egg should stay");
            helper.succeed();
        });
    }

    /** Observe (patrol) -> warning (alert) -> attack with a charged pulse -> search -> back to patrol near its post. */
    private static void droneSequence(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        SecurityDrone drone = helper.spawn(ModEntities.SECURITY_DRONE.get(), 4, 3, 4);
        drone.setHome(helper.absolutePos(new BlockPos(4, 1, 4)));
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 7.5)));
        int warn = RevivalConfig.SECURITY_DRONE_WARN_TICKS.get();
        helper.runAfterDelay(10, () -> helper.assertTrue(drone.state() == SecurityDrone.STATE_ALERT, "the drone should warn first, state " + drone.state()));
        helper.runAfterDelay(warn - 10, () -> {
            helper.assertTrue(drone.state() == SecurityDrone.STATE_ALERT, "it should not attack during the warning, state " + drone.state());
            helper.assertTrue(helper.getLevel().getEntitiesOfClass(EnergyPulse.class, new AABB(drone.blockPosition()).inflate(16)).isEmpty(), "no shot during the warning");
        });
        helper.runAfterDelay(warn + 15, () -> helper.assertTrue(drone.state() == SecurityDrone.STATE_ATTACK, "the drone should attack after the warning, state " + drone.state()));
        // A pulse lives only a short while: watch for one (or for the hit) every tick of the attack.
        boolean[] fired = {false};
        for (int t = warn; t <= warn + 60; t++) {
            helper.runAfterDelay(t, () -> fired[0] |= player.getHealth() < player.getMaxHealth()
                    || !helper.getLevel().getEntitiesOfClass(EnergyPulse.class, new AABB(drone.blockPosition()).inflate(20)).isEmpty());
        }
        helper.runAfterDelay(warn + 60, () -> {
            helper.assertTrue(fired[0], "the drone should have fired a pulse");
            // Run far away: it gives up the chase, searches briefly and returns to its post.
            player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 4.5 + RevivalConfig.SECURITY_DRONE_CHASE_RANGE.get() + 12)));
            player.setHealth(player.getMaxHealth());
        });
        helper.runAfterDelay(warn + 70, () -> helper.assertTrue(drone.state() == SecurityDrone.STATE_SEARCH, "it should search after losing the target, state " + drone.state()));
        helper.runAfterDelay(warn + 70 + 160, () -> {
            helper.assertTrue(drone.state() == SecurityDrone.STATE_PATROL, "it should be back on patrol, state " + drone.state());
            helper.assertTrue(drone.position().distanceTo(Vec3.atCenterOf(drone.home())) < SecurityDrone.zoneRadius() + 2, "it should be back near its post");
            removePlayer(helper, player);
            helper.succeed();
        });
    }

    /** Still for a while it hides; a player at a few blocks makes it peek; closer, it pops out and goes for them. */
    private static void crabHide(GameTestHelper helper) {
        ScrapCrab crab = helper.spawn(ModEntities.SCRAP_CRAB.get(), 4, 1, 4);
        crab.setShell(ScrapCrab.Shell.MONITOR);
        crab.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        helper.runAfterDelay(ScrapCrab.HIDE_AFTER + 20, () -> {
            helper.assertTrue(crab.hideState() == ScrapCrab.HIDDEN, "the crab should be hidden, state " + crab.hideState());
            ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
            player.snapTo(crab.position().add(0, 0, 5.5));
            helper.runAfterDelay(10, () -> {
                helper.assertTrue(crab.hideState() == ScrapCrab.PEEKING, "the crab should peek, state " + crab.hideState());
                player.snapTo(crab.position().add(0, 0, 2.0));
            });
            helper.runAfterDelay(20, () -> {
                helper.assertTrue(crab.hideState() == ScrapCrab.OUT && crab.getTarget() == player, "the crab should pop out and defend its spot");
                removePlayer(helper, player);
                helper.succeed();
            });
        });
    }

    // ------------------------------------------------------------------ machines and structures
    /** Board, then cell: the tower lights its own Signal Lights (not far ones) and the box shows a short map. */
    private static void signalTower(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 7.5)));
        BlockPos box = new BlockPos(2, 1, 2);
        helper.setBlock(box, ModBlocks.SIGNAL_TOWER_CONTROL.get().defaultBlockState().setValue(SignalTowerControlBlock.STAGE, SignalTowerControlBlock.Stage.BROKEN));
        BlockPos near1 = new BlockPos(2, 3, 2), near2 = new BlockPos(5, 2, 5), far = new BlockPos(8, 1, 8);
        for (BlockPos p : List.of(near1, near2, far)) {
            helper.setBlock(p, ModBlocks.SIGNAL_LIGHT.get().defaultBlockState().setValue(SignalLightBlock.LIT, false));
        }
        var none = use(helper, player, box, new ItemStack(ModItems.ENERGY_CELL.get()));
        helper.assertTrue(helper.getBlockState(box).getValue(SignalTowerControlBlock.STAGE) == SignalTowerControlBlock.Stage.BROKEN,
                "a cell cannot power a broken box");
        use(helper, player, box, new ItemStack(ModItems.CIRCUIT_BOARD.get()));
        helper.assertTrue(helper.getBlockState(box).getValue(SignalTowerControlBlock.STAGE) == SignalTowerControlBlock.Stage.WIRED, "the board should wire the box");
        use(helper, player, box, new ItemStack(ModItems.ENERGY_CELL.get()));
        helper.assertTrue(helper.getBlockState(box).getValue(SignalTowerControlBlock.STAGE) == SignalTowerControlBlock.Stage.ACTIVE, "the cell should power the box");
        helper.assertTrue(helper.getBlockState(near1).getValue(SignalLightBlock.LIT) && helper.getBlockState(near2).getValue(SignalLightBlock.LIT), "the tower's lights should be on");
        helper.assertFalse(helper.getBlockState(far).getValue(SignalLightBlock.LIT), "a light outside the tower should stay off");
        List<Component> map = SignalTowerControlBlock.map(helper.getLevel(), helper.absolutePos(box));
        helper.assertTrue(map.size() >= 2 && map.size() <= 1 + RevivalConfig.SIGNAL_TOWER_MAP_ENTRIES.get(), "the map should have a header and at most "
                + RevivalConfig.SIGNAL_TOWER_MAP_ENTRIES.get() + " lines, got " + map.size());
        helper.assertTrue(SignalTowerControlBlock.direction(BlockPos.ZERO, new BlockPos(0, 0, -10)).equals("n")
                && SignalTowerControlBlock.direction(BlockPos.ZERO, new BlockPos(10, 0, 10)).equals("se"), "map directions");
        removePlayer(helper, player);
        helper.succeed();
    }

    /** Each template holds what its design says (creatures, chests, machines, lights). */
    private static void templates(GameTestHelper helper) {
        var level = helper.getLevel();
        String[] names = {"service_outpost_preserved", "service_outpost_overgrown", "service_outpost_guarded", "signal_tower_public",
                          "signal_tower_restricted", "utility_access"};
        BlockPos[] spots = new BlockPos[names.length];
        for (int i = 0; i < names.length; i++) {
            spots[i] = helper.absolutePos(new BlockPos(i * 20, 170, 40));
            RevivalGameTests.placeTemplate(helper, names[i], spots[i]);
        }
        // Entities placed in freshly forced chunks only become visible once their sections are loaded (sometimes a few
        // ticks after the blocks): check the blocks once, then wait until every template shows its creatures.
        int[][] counts = new int[names.length][];
        helper.runAfterDelay(40, () -> {
            for (int i = 0; i < names.length; i++) {
                String name = names[i];
                BlockPos where = spots[i];
                var size = level.getStructureManager().get(CrazyAlloyRevival.id(name)).orElseThrow().getSize();
                int chests = 0, stations = 0, lights = 0, boxes = 0, maintenance = 0;
                for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                    BlockState s = level.getBlockState(p);
                    if (level.getBlockEntity(p) instanceof ChestBlockEntity c && c.getLootTable() != null) {
                        chests++;
                    }
                    if (s.is(ModBlocks.CHARGING_STATION.get())) {
                        stations++;
                    }
                    if (s.is(ModBlocks.SIGNAL_LIGHT.get())) {
                        helper.assertFalse(s.getValue(SignalLightBlock.LIT), name + ": signal lights start off");
                        lights++;
                    }
                    if (s.is(ModBlocks.SIGNAL_TOWER_CONTROL.get())) {
                        helper.assertTrue(s.getValue(SignalTowerControlBlock.STAGE) == SignalTowerControlBlock.Stage.BROKEN, name + ": the control box starts broken");
                        boxes++;
                    }
                    if (s.hasProperty(MaintenanceBlock.WEAR)) {
                        helper.assertTrue(s.getValue(MaintenanceBlock.WEAR), name + ": generated maintenance blocks should wear");
                        maintenance++;
                    }
                }
                counts[i] = new int[] {chests, stations, lights, boxes, maintenance};
            }
            helper.succeedWhen(() -> {
                for (int i = 0; i < names.length; i++) {
                    String name = names[i];
                    BlockPos where = spots[i];
                    var tsize = level.getStructureManager().get(CrazyAlloyRevival.id(name)).orElseThrow().getSize();
                    List<Entity> found = level.getEntitiesOfClass(Entity.class, new AABB(where.getX(), where.getY(), where.getZ(),
                            where.getX() + tsize.getX(), where.getY() + tsize.getY(), where.getZ() + tsize.getZ()).inflate(3.0, 2.0, 3.0),
                            e -> !(e instanceof net.minecraft.world.entity.player.Player) && !(e instanceof ItemEntity));
                    int chests = counts[i][0], stations = counts[i][1], lights = counts[i][2], boxes = counts[i][3], maintenance = counts[i][4];
                    long robots = found.stream().filter(e -> e instanceof MaintenanceRobot).count();
                    long gardeners = found.stream().filter(e -> e instanceof GardenerRobot).count();
                    long drones = found.stream().filter(e -> e instanceof SecurityDrone).count();
                    long crabs = found.stream().filter(e -> e instanceof ScrapCrab).count();
                    long hostile = found.stream().filter(e -> e instanceof Monster).count();
                    String seen = name + " [robots " + robots + ", gardeners " + gardeners + ", drones " + drones + ", crabs " + crabs + ", hostile " + hostile
                            + ", chests " + chests + ", stations " + stations + ", lights " + lights + ", boxes " + boxes + ", maintenance " + maintenance + ", all "
                            + found.stream().map(e -> e.getType().toShortString()).toList() + "]";
                    switch (name) {
                        case "service_outpost_preserved" -> {
                            helper.assertTrue(robots == 1 && gardeners == 1 && hostile == 0, seen);
                            helper.assertTrue(chests == 1 && stations == 1 && maintenance >= 3, seen);
                        }
                        case "service_outpost_overgrown" -> helper.assertTrue(crabs == 1 && chests == 1 && stations == 1, seen);
                        case "service_outpost_guarded" -> helper.assertTrue(drones == 1 && robots == 1 && chests == 2, seen);
                        case "signal_tower_public" -> helper.assertTrue(boxes == 1 && lights >= 9 && chests == 1 && drones == 0, seen);
                        case "signal_tower_restricted" -> helper.assertTrue(boxes == 1 && lights >= 9 && drones == 1, seen);
                        default -> helper.assertTrue(found.isEmpty() && chests == 1 && stations == 1, seen);
                    }
                }
                for (int i = 0; i < names.length; i++) {
                    BlockPos where = spots[i];
                    level.getEntitiesOfClass(Entity.class, new AABB(where).inflate(40), e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
                }
            });
        });
    }

    /** Techville and its structures are registered; the Tech tab holds the new items; Techville gets the structures. */
    private static void registry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var biomes = access.lookupOrThrow(Registries.BIOME);
        var techville = biomes.getOrThrow(ModWorldgen.TECHVILLE);
        for (String s : List.of("service_outpost", "signal_tower", "utility_access")) {
            helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id(s)), "no " + s + " structure");
            helper.assertTrue(techville.is(TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/" + s))), s + " should generate in Techville");
            helper.assertFalse(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS).is(TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/" + s))),
                    s + " should not generate in Plains");
        }
        helper.assertTrue(techville.is(net.minecraft.tags.BiomeTags.IS_OVERWORLD), "Techville is an Overworld biome");
        var tab = ModItems.TECH_TAB_ORDER.stream().map(d -> (Item) d.get()).toList();
        for (Item item : List.of(ModItems.MAINTENANCE_TOOL.get(), ModItems.CHARGING_STATION.get().asItem(), ModItems.SCRAP_METAL.get(), ModItems.ENERGY_CELL.get(),
                ModItems.MAINTENANCE_ROBOT_SPAWN_EGG.get(), ModItems.SECURITY_DRONE_SPAWN_EGG.get(), ModItems.SCRAP_CRAB_SPAWN_EGG.get(),
                ModItems.GARDENER_ROBOT_SPAWN_EGG.get(), ModItems.SIGNAL_TOWER_CONTROL.get().asItem(), ModItems.WIRED_LOG.get().asItem())) {
            helper.assertTrue(tab.contains(item), item + " is missing from the Tech tab");
        }
        helper.assertFalse(tab.contains(ModItems.ENERGY_PULSE.get()), "the energy pulse is not an item for the tab");
        helper.assertTrue(access.lookupOrThrow(Registries.CONFIGURED_FEATURE).containsKey(CrazyAlloyRevival.id("wired_tree")), "no wired_tree feature");
        helper.succeed();
    }
}
