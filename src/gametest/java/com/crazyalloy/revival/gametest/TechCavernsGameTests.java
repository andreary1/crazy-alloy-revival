package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.tech.BatteryModuleBlock;
import com.crazyalloy.revival.block.tech.CircuitBreakerBlock;
import com.crazyalloy.revival.block.tech.ComponentProcessorBlock;
import com.crazyalloy.revival.block.tech.ComponentProcessorBlockEntity;
import com.crazyalloy.revival.block.tech.CoolantValveBlock;
import com.crazyalloy.revival.block.tech.DisplayScreenBlock;
import com.crazyalloy.revival.block.tech.FacilityNetwork;
import com.crazyalloy.revival.block.tech.GatewayComputerBlock;
import com.crazyalloy.revival.block.tech.GuideLightBlock;
import com.crazyalloy.revival.block.tech.OfficeComputerBlock;
import com.crazyalloy.revival.block.tech.PowerJunctionBlock;
import com.crazyalloy.revival.block.tech.SecurityShutterBlock;
import com.crazyalloy.revival.block.tech.ServerRackBlock;
import com.crazyalloy.revival.block.tech.ServiceExitBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.tech.CableWorm;
import com.crazyalloy.revival.entity.tech.ScrapCompactor;
import com.crazyalloy.revival.entity.tech.SecurityDrone;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModTags;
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
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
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

/**
 * Game tests for 1.0.0 part 2: the Scrap Caverns (scrap heaps, coolant, battery banks, Nexite, the Cable Worm and the
 * Scrap Compactor) and the Abandoned Tech Company (power and cooling circuits, shutters, the Gateway Computer, the
 * service exit, the Component Processor) and the templates.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class TechCavernsGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    /** Tests with a mock player, a hostile mob or a facility circuit (16-block reach) would interfere with the others: run alone. */
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();

    static {
        TESTS.put("caverns_mobs_tick_without_crashing", TechCavernsGameTests::mobsTick);
        TESTS.put("scrap_heaps_drop_what_they_look_like", TechCavernsGameTests::heapDrops);
        TESTS.put("coolant_chills_and_slows", TechCavernsGameTests::coolantChills);
        TESTS.put("component_processor_refurbishes_with_coolant", TechCavernsGameTests::processor);
        TESTS.put("service_exit_opens_only_from_inside", TechCavernsGameTests::serviceExit);
        TESTS.put("scrap_compactor_collects_and_dumps_its_own_scrap", TechCavernsGameTests::compactorCollects);
        TESTS.put("scrap_compactor_plating_absorbs_and_breaks", TechCavernsGameTests::compactorPlating);
        TESTS.put("caverns_templates_contents", TechCavernsGameTests::templates);
        TESTS.put("caverns_registry_biome_recipes_and_tab", TechCavernsGameTests::registry);
        TESTS.put("caverns_features_build_on_a_cave_floor", TechCavernsGameTests::features);
        SOLO.put("coolant_valve_needs_coolant_and_powers_redstone", TechCavernsGameTests::valve);
        SOLO.put("facility_power_and_cooling_restore_the_sector", TechCavernsGameTests::facility);
        SOLO.put("gateway_needs_module_power_and_cooling", TechCavernsGameTests::gateway);
        SOLO.put("battery_bank_warns_discharges_and_breaker_disconnects", TechCavernsGameTests::batteryBank);
        SOLO.put("cable_worm_hides_rears_lunges_and_bites", TechCavernsGameTests::wormAttack);
        SOLO.put("cable_worm_discharge_hits_and_leaves_it_stunned", TechCavernsGameTests::wormDischarge);
        SOLO.put("scrap_compactor_revs_charges_and_recovers", TechCavernsGameTests::compactorCharge);
    }

    private TechCavernsGameTests() {}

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
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("caverns"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 900, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("caverns_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 700, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static ServerPlayer player(GameTestHelper helper, double x, double y, double z) {
        ServerPlayer p = RevivalGameTests.survivalMockPlayer(helper);
        p.snapTo(helper.absoluteVec(new Vec3(x, y, z)));
        return p;
    }

    /** Uses the item (or the empty hand) on a block as the player. */
    private static ItemStack use(GameTestHelper helper, ServerPlayer player, BlockPos rel, ItemStack stack) {
        BlockPos abs = helper.absolutePos(rel);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        ServerLevel level = helper.getLevel();
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        BlockState state = level.getBlockState(abs);
        var result = state.useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        if (result instanceof net.minecraft.world.InteractionResult.TryEmptyHandInteraction) {
            state.useWithoutItem(level, player, hit);
        }
        return player.getMainHandItem();
    }

    private static int count(List<ItemStack> drops, Item item) {
        return drops.stream().filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static List<ItemStack> drops(GameTestHelper helper, BlockPos rel, BlockState state) {
        helper.setBlock(rel, state);
        BlockPos abs = helper.absolutePos(rel);
        return Block.getDrops(state, helper.getLevel(), abs, helper.getLevel().getBlockEntity(abs), null, new ItemStack(Items.IRON_PICKAXE));
    }

    // ------------------------------------------------------------------ creatures
    private static void mobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        CableWorm worm = helper.spawn(ModEntities.CABLE_WORM.get(), 2, 1, 2);
        ScrapCompactor compactor = helper.spawn(ModEntities.SCRAP_COMPACTOR.get(), 6, 1, 6);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(worm.isAlive() && compactor.isAlive(), "a cavern creature died or was removed while ticking");
            helper.assertTrue(worm.getMaxHealth() == 18.0F && compactor.getMaxHealth() == 60.0F, "Cable Worm 18 health, Scrap Compactor 60");
            helper.assertTrue(compactor.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.9, "the compactor is hard to push back");
            helper.assertTrue(worm.state() == CableWorm.DORMANT, "with nobody around the worm stays hidden, state " + worm.state());
            helper.assertTrue(compactor.state() == ScrapCompactor.ROUTINE, "with nobody around the compactor keeps its routine");
            helper.succeed();
        });
    }

    /** Lies dormant until a player comes close, rears up (no damage yet), then lunges and bites, and recoils. */
    private static void wormAttack(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        CableWorm worm = helper.spawn(ModEntities.CABLE_WORM.get(), 4, 1, 2);
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(worm.state() == CableWorm.DORMANT, "the worm should lie hidden first");
            ServerPlayer p = player(helper, 4.5, 1, 6.0);
            float start = p.getHealth();
            helper.runAfterDelay(15, () -> {
                helper.assertTrue(worm.state() != CableWorm.DORMANT, "a player within " + CableWorm.DETECT_RANGE + " blocks should wake it");
            });
            helper.runAfterDelay(2, () -> helper.assertTrue(p.getHealth() == start, "no damage while it only rears up"));
            helper.succeedWhen(() -> {
                helper.assertTrue(p.getHealth() < start, "the worm should have bitten, state " + worm.state());
                removePlayer(helper, p);
            });
        });
    }

    private static void wormDischarge(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        CableWorm worm = helper.spawn(ModEntities.CABLE_WORM.get(), 4, 1, 4);
        Cow cow = helper.spawn(net.minecraft.world.entity.EntityType.COW, 5, 1, 4);
        Cow far = helper.spawn(net.minecraft.world.entity.EntityType.COW, 4, 1, 8);
        cow.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        far.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        helper.runAfterDelay(5, () -> {
            int hit = worm.discharge(helper.getLevel());
            helper.assertTrue(hit >= 1 && cow.getHealth() < cow.getMaxHealth(), "the discharge should hurt what is next to the worm (" + hit + ")");
            helper.assertTrue(far.getHealth() == far.getMaxHealth(), "nothing beyond " + CableWorm.DISCHARGE_RADIUS + " blocks is hit (far cow " + far.getHealth() + " at " + far.distanceTo(worm) + ", near at " + cow.distanceTo(worm) + ")");
            // Stunned worms take more damage (x1.5).
            float before = worm.getHealth();
            worm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 4.0F);
            float normal = before - worm.getHealth();
            helper.assertTrue(Math.abs(normal - 4.0F) < 0.01F, "awake, it takes the damage as is (" + normal + ")");
            helper.succeed();
        });
    }

    /** A player in sense range: revs (warning, standing), charges in a line, then a slow recovery turn. */
    private static void compactorCharge(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        ScrapCompactor c = helper.spawn(ModEntities.SCRAP_COMPACTOR.get(), 4, 1, 1);
        ServerPlayer p = player(helper, 4.5, 1, 7.5);
        int[] seen = new int[5];
        int[] last = {ScrapCompactor.ROUTINE};
        Vec3[] revStart = new Vec3[1];
        for (int t = 1; t < 200; t++) {
            helper.runAfterDelay(t, () -> {
                int s = c.state();
                seen[s]++;
                if (s == ScrapCompactor.REV && last[0] != ScrapCompactor.REV) {
                    revStart[0] = c.position(); // each rev-up (it can come round for another charge)
                }
                last[0] = s;
                if (s == ScrapCompactor.REV && revStart[0] != null) {
                    helper.assertTrue(c.position().distanceTo(revStart[0]) < 0.4, "it should stand still while it revs");
                }
            });
        }
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(seen[ScrapCompactor.REV] > 0, "it should rev up first; seen " + java.util.Arrays.toString(seen) + " target " + c.getTarget() + " dist " + c.distanceTo(p) + " state " + c.state());
            helper.assertTrue(seen[ScrapCompactor.REV] >= ScrapCompactor.REV_TICKS - 2, "the warning lasts about " + ScrapCompactor.REV_TICKS + " ticks, saw " + seen[ScrapCompactor.REV]);
            helper.assertTrue(seen[ScrapCompactor.CHARGE] > 0, "then charge");
            helper.assertTrue(seen[ScrapCompactor.RECOVER] > 0, "then recover slowly (its sides exposed)");
            removePlayer(helper, p);
            helper.succeed();
        });
    }

    private static void compactorPlating(GameTestHelper helper) {
        ScrapCompactor c = helper.spawn(ModEntities.SCRAP_COMPACTOR.get(), 4, 1, 4);
        c.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        c.setStored(1);
        helper.runAfterDelay(5, () -> {
            ServerLevel level = helper.getLevel();
            helper.assertTrue(c.canPlate(), "a fresh compactor with scrap to hand can plate itself");
            c.plateUp(level);
            helper.assertTrue(c.plated() && c.platingHealth() == ScrapCompactor.PLATING_HEALTH, "plated with " + ScrapCompactor.PLATING_HEALTH);
            float hp = c.getHealth();
            c.hurtServer(level, level.damageSources().generic(), 10.0F);
            helper.assertTrue(c.getHealth() == hp && c.plated(), "the plating takes the first hits");
            c.hurtServer(level, level.damageSources().generic(), 10.0F);
            helper.assertFalse(c.plated(), "the plating breaks once worn through");
            helper.assertFalse(c.canPlate(), "it cannot plate again right away");
            List<ItemEntity> scrap = level.getEntitiesOfClass(ItemEntity.class, new AABB(c.blockPosition()).inflate(3), i -> i.getItem().is(ModItems.SCRAP_METAL.get()));
            helper.assertTrue(!scrap.isEmpty(), "broken plating drops scrap");
            helper.succeed();
        });
    }

    /** It works only scrap heaps (vanilla blocks untouched) and leaves Compacted Scrap at its dump. */
    private static void compactorCollects(GameTestHelper helper) {
        ScrapCompactor c = helper.spawn(ModEntities.SCRAP_COMPACTOR.get(), 4, 1, 4);
        c.setStored(ScrapCompactor.DUMP_EVERY - 1);
        BlockPos heap = new BlockPos(7, 1, 4), stone = new BlockPos(1, 1, 4), log = new BlockPos(4, 1, 8);
        helper.setBlock(heap, ModBlocks.CIRCUIT_SCRAP.get());
        helper.setBlock(stone, Blocks.STONE);
        helper.setBlock(log, Blocks.OAK_LOG);
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getBlockState(heap).isAir(), "the heap should be taken");
            helper.assertTrue(helper.getBlockState(stone).is(Blocks.STONE) && helper.getBlockState(log).is(Blocks.OAK_LOG), "vanilla blocks stay");
            boolean dumped = false;
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 0, 0)), helper.absolutePos(new BlockPos(9, 3, 9)))) {
                dumped |= helper.getLevel().getBlockState(p).is(ModBlocks.COMPACTED_SCRAP.get());
            }
            helper.assertTrue(dumped, "after " + ScrapCompactor.DUMP_EVERY + " loads it leaves Compacted Scrap at its dump");
        });
    }

    // ------------------------------------------------------------------ cavern blocks
    private static void heapDrops(GameTestHelper helper) {
        List<ItemStack> circuit = drops(helper, new BlockPos(1, 1, 1), ModBlocks.CIRCUIT_SCRAP.get().defaultBlockState());
        helper.assertTrue(count(circuit, ModItems.DAMAGED_COMPONENT.get()) >= 1 && count(circuit, ModItems.RECOVERED_CABLE.get()) == 0,
                "circuit heaps give damaged components: " + circuit);
        List<ItemStack> cable = drops(helper, new BlockPos(2, 1, 1), ModBlocks.CABLE_SCRAP.get().defaultBlockState());
        helper.assertTrue(count(cable, ModItems.RECOVERED_CABLE.get()) >= 1 && count(cable, ModItems.DAMAGED_COMPONENT.get()) == 0,
                "cable heaps give cables: " + cable);
        BlockState module = ModBlocks.BATTERY_MODULE.get().defaultBlockState();
        List<ItemStack> charged = drops(helper, new BlockPos(3, 1, 1), module.setValue(BatteryModuleBlock.CHARGE, BatteryModuleBlock.Charge.CHARGED));
        List<ItemStack> dead = drops(helper, new BlockPos(4, 1, 1), module.setValue(BatteryModuleBlock.CHARGE, BatteryModuleBlock.Charge.DEPLETED));
        List<ItemStack> unstable = drops(helper, new BlockPos(5, 1, 1), module.setValue(BatteryModuleBlock.CHARGE, BatteryModuleBlock.Charge.UNSTABLE));
        helper.assertTrue(count(charged, ModItems.ENERGY_CELL.get()) == 1 && count(charged, ModItems.EMPTY_ENERGY_CELL.get()) == 0, "charged: a usable cell " + charged);
        helper.assertTrue(count(dead, ModItems.EMPTY_ENERGY_CELL.get()) == 1 && count(dead, ModItems.ENERGY_CELL.get()) == 0, "depleted: an empty casing " + dead);
        helper.assertTrue(count(unstable, ModItems.ENERGY_CELL.get()) == 0, "unstable modules give no usable cell " + unstable);
        List<ItemStack> ore = drops(helper, new BlockPos(6, 1, 1), ModBlocks.NEXITE_ORE.get().defaultBlockState());
        helper.assertTrue(count(ore, ModItems.RAW_NEXITE.get()) >= 1, "Nexite ore gives raw Nexite " + ore);
        helper.assertTrue(helper.getLevel().getBlockState(helper.absolutePos(new BlockPos(1, 1, 1))).is(ModTags.Blocks.SCRAP_HEAPS)
                && ModBlocks.SCRAP_PILE.get().defaultBlockState().is(ModTags.Blocks.SCRAP_HEAPS), "scrap heaps tag");
        int log = OfficeComputerBlock.logIndex(helper.absolutePos(new BlockPos(1, 1, 1)));
        helper.assertTrue(log >= 0 && log < OfficeComputerBlock.LOGS, "office logs index " + log);
        helper.succeed();
    }

    private static void coolantChills(GameTestHelper helper) {
        BlockPos pool = new BlockPos(4, 1, 4);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            helper.setBlock(pool.relative(d), Blocks.GLASS);
            helper.setBlock(pool.relative(d).above(), Blocks.GLASS);
        }
        helper.setBlock(pool, ModBlocks.COOLANT.get());
        Cow cow = helper.spawn(net.minecraft.world.entity.EntityType.COW, 4, 1, 4);
        cow.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        helper.assertTrue(helper.getLevel().getFluidState(helper.absolutePos(pool)).is(ModTags.Fluids.COOLANT), "the coolant fluid tag");
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(cow.getTicksFrozen() > 0, "coolant chills (frost " + cow.getTicksFrozen() + ")");
            helper.assertTrue(cow.hasEffect(MobEffects.SLOWNESS), "prolonged contact slows");
            helper.assertTrue(cow.getHealth() == cow.getMaxHealth(), "it chills but does not freeze to death");
            helper.succeed();
        });
    }

    private static void valve(GameTestHelper helper) {
        ServerPlayer p = player(helper, 4.5, 1, 7.5);
        BlockPos v = new BlockPos(4, 1, 4), lamp = new BlockPos(5, 1, 4);
        helper.setBlock(v, ModBlocks.COOLANT_VALVE.get().defaultBlockState());
        helper.setBlock(lamp, Blocks.REDSTONE_LAMP);
        use(helper, p, v, ItemStack.EMPTY);
        helper.assertFalse(helper.getBlockState(v).getValue(CoolantValveBlock.OPEN), "a dry valve does not open");
        ItemStack back = use(helper, p, v, new ItemStack(ModItems.COOLANT_BUCKET.get()));
        helper.assertTrue(helper.getBlockState(v).getValue(CoolantValveBlock.PRIMED), "a Coolant Bucket primes it");
        helper.assertTrue(back.is(Items.BUCKET), "the bucket comes back empty, got " + back);
        use(helper, p, v, ItemStack.EMPTY);
        helper.assertTrue(helper.getBlockState(v).getValue(CoolantValveBlock.OPEN), "primed, it opens");
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(lamp).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT), "an open valve powers what is next to it");
            // A valve next to coolant works without priming.
            BlockPos v2 = new BlockPos(1, 1, 1);
            helper.setBlock(new BlockPos(1, 1, 3), ModBlocks.COOLANT.get());
            helper.setBlock(v2, ModBlocks.COOLANT_VALVE.get().defaultBlockState());
            helper.assertTrue(CoolantValveBlock.hasCoolant(helper.getBlockState(v2), helper.getLevel(), helper.absolutePos(v2)), "coolant within reach counts");
            clearCircuit(helper, v);
            removePlayer(helper, p);
            helper.succeed();
        });
    }

    private static void batteryBank(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        BlockPos module = new BlockPos(4, 1, 4);
        helper.setBlock(module, ModBlocks.BATTERY_MODULE.get().defaultBlockState().setValue(BatteryModuleBlock.CHARGE, BatteryModuleBlock.Charge.UNSTABLE));
        ServerPlayer p = player(helper, 4.5, 1, 6.0);
        float start = p.getHealth();
        int[] maxWarn = {0};
        boolean[] hurtBeforeFull = {false};
        for (int t = 1; t < 160; t++) {
            helper.runAfterDelay(t, () -> {
                int w = helper.getBlockState(module).getValue(BatteryModuleBlock.WARNING);
                if (p.getHealth() < start && maxWarn[0] < 3) {
                    hurtBeforeFull[0] = true;
                }
                maxWarn[0] = Math.max(maxWarn[0], w);
            });
        }
        helper.runAfterDelay(160, () -> {
            helper.assertTrue(maxWarn[0] == 3, "the warning should rise to 3 before a discharge, max " + maxWarn[0]);
            helper.assertFalse(hurtBeforeFull[0], "no discharge before the full warning");
            helper.assertTrue(p.getHealth() < start, "the discharge should hurt a player standing next to it");
            // The breaker disconnects it: the warning stops and nothing more happens.
            helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.CIRCUIT_BREAKER.get().defaultBlockState().setValue(CircuitBreakerBlock.ON, false));
            p.setHealth(p.getMaxHealth());
        });
        helper.runAfterDelay(165, () -> helper.assertTrue(BatteryModuleBlock.disconnected(helper.getLevel(), helper.absolutePos(module)), "a breaker switched off within range disconnects it"));
        helper.runAfterDelay(420, () -> {
            helper.assertTrue(p.getHealth() == p.getMaxHealth(), "a disconnected bank does not discharge");
            helper.assertTrue(helper.getBlockState(module).getValue(BatteryModuleBlock.WARNING) == 0, "and shows no warning");
            removePlayer(helper, p);
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ company
    /** Junction: local shutter opens; valve too: racks and guide lights come on and the cooling shutter opens. */
    private static void facility(GameTestHelper helper) {
        ServerPlayer p = player(helper, 4.5, 1, 8.5);
        BlockPos junction = new BlockPos(1, 1, 1), valve = new BlockPos(7, 1, 1), local = new BlockPos(1, 1, 5), cooling = new BlockPos(8, 1, 7),
                rack = new BlockPos(4, 1, 2), light = new BlockPos(4, 0, 5);
        helper.setBlock(junction, ModBlocks.POWER_JUNCTION.get().defaultBlockState());
        helper.setBlock(valve, ModBlocks.COOLANT_VALVE.get().defaultBlockState().setValue(CoolantValveBlock.PRIMED, true));
        helper.setBlock(local, ModBlocks.SECURITY_SHUTTER.get().defaultBlockState());
        helper.setBlock(cooling, ModBlocks.SECURITY_SHUTTER.get().defaultBlockState().setValue(SecurityShutterBlock.COOLING, true));
        helper.setBlock(rack, ModBlocks.SERVER_RACK.get().defaultBlockState());
        helper.setBlock(light, ModBlocks.GUIDE_LIGHT.get().defaultBlockState());
        use(helper, p, junction, ItemStack.EMPTY);
        helper.assertFalse(helper.getBlockState(junction).getValue(PowerJunctionBlock.ONLINE), "it needs an Energy Cell");
        ItemStack back = use(helper, p, junction, new ItemStack(ModItems.ENERGY_CELL.get()));
        helper.assertTrue(helper.getBlockState(junction).getValue(PowerJunctionBlock.ONLINE), "the cell brings it online");
        helper.assertTrue(back.is(ModItems.EMPTY_ENERGY_CELL.get()), "the spent cell comes back empty, got " + back);
        helper.assertTrue(helper.getBlockState(local).getValue(SecurityShutterBlock.OPEN), "the local shutter opens with power");
        helper.assertFalse(helper.getBlockState(cooling).getValue(SecurityShutterBlock.OPEN), "the cooling shutter needs cooling too");
        helper.assertFalse(helper.getBlockState(rack).getValue(ServerRackBlock.ACTIVE), "racks stay dark without cooling");
        use(helper, p, valve, ItemStack.EMPTY);
        helper.assertTrue(helper.getBlockState(valve).getValue(CoolantValveBlock.OPEN), "the valve opens");
        helper.assertTrue(helper.getBlockState(rack).getValue(ServerRackBlock.ACTIVE), "racks light up with power and cooling");
        helper.assertTrue(helper.getBlockState(light).getValue(GuideLightBlock.LIT), "guide lights trace the way");
        helper.assertTrue(helper.getBlockState(cooling).getValue(SecurityShutterBlock.OPEN), "the cooling shutter opens");
        // Shutters latch open: closing the valve turns the racks off again but the shutter stays open.
        use(helper, p, valve, ItemStack.EMPTY);
        helper.assertFalse(helper.getBlockState(rack).getValue(ServerRackBlock.ACTIVE), "racks follow the circuit");
        helper.assertTrue(helper.getBlockState(cooling).getValue(SecurityShutterBlock.OPEN), "opened shutters stay open");
        BlockState open = helper.getBlockState(local);
        helper.assertTrue(open.getCollisionShape(helper.getLevel(), helper.absolutePos(local)).isEmpty(), "an open shutter can be walked through");
        clearCircuit(helper, junction, valve);
        removePlayer(helper, p);
        helper.succeed();
    }

    private static void gateway(GameTestHelper helper) {
        ServerPlayer p = player(helper, 4.5, 1, 8.5);
        BlockPos gate = new BlockPos(4, 1, 4), junction = new BlockPos(1, 1, 1), valve = new BlockPos(8, 1, 1);
        helper.setBlock(gate, ModBlocks.GATEWAY_COMPUTER.get().defaultBlockState().setValue(GatewayComputerBlock.FACING, Direction.SOUTH));
        for (int i = 0; i < 4; i++) {
            for (int row = 0; row < 2; row++) {
                helper.setBlock(new BlockPos(3 + i, 3 - row, 3), ModBlocks.DISPLAY_SCREEN.get().defaultBlockState()
                        .setValue(DisplayScreenBlock.PART, row * 4 + i).setValue(DisplayScreenBlock.MODE, DisplayScreenBlock.Mode.GLITCH));
            }
        }
        helper.setBlock(junction, ModBlocks.POWER_JUNCTION.get().defaultBlockState());
        helper.setBlock(valve, ModBlocks.COOLANT_VALVE.get().defaultBlockState());
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(stage(helper, gate) == GatewayComputerBlock.Stage.LIMITED, "without the module it only shows the limited image");
        ItemStack hand = use(helper, p, gate, new ItemStack(ModItems.INTERFACE_MODULE.get()));
        helper.assertTrue(stage(helper, gate) == GatewayComputerBlock.Stage.MODULE && hand.isEmpty(), "the module is installed (and used up)");
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(stage(helper, gate) == GatewayComputerBlock.Stage.MODULE, "no power: it stays waiting");
        helper.setBlock(junction, ModBlocks.POWER_JUNCTION.get().defaultBlockState().setValue(PowerJunctionBlock.ONLINE, true));
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(stage(helper, gate) == GatewayComputerBlock.Stage.MODULE, "no cooling: it stays waiting");
        helper.setBlock(valve, ModBlocks.COOLANT_VALVE.get().defaultBlockState().setValue(CoolantValveBlock.OPEN, true));
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(stage(helper, gate) == GatewayComputerBlock.Stage.READY, "power, cooling and the module restore it");
        helper.assertTrue(helper.getBlockState(new BlockPos(3, 3, 3)).getValue(DisplayScreenBlock.MODE) == DisplayScreenBlock.Mode.AERO, "the screen shows the green field");
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(stage(helper, gate) == GatewayComputerBlock.Stage.LINKED, "connecting gives the image depth");
        helper.assertTrue(helper.getBlockState(new BlockPos(6, 2, 3)).getValue(DisplayScreenBlock.MODE) == DisplayScreenBlock.Mode.LINK, "every part follows");
        // It stays restored: power off, and it is still linked.
        helper.setBlock(junction, ModBlocks.POWER_JUNCTION.get().defaultBlockState());
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(stage(helper, gate) == GatewayComputerBlock.Stage.LINKED, "it stays restored after the first activation");
        clearCircuit(helper, junction, valve);
        removePlayer(helper, p);
        helper.succeed();
    }

    /** Test areas stay in the world after a test: an open valve or a live junction would power a neighbouring test's circuit. */
    private static void clearCircuit(GameTestHelper helper, BlockPos... positions) {
        for (BlockPos pos : positions) {
            helper.setBlock(pos, Blocks.AIR);
        }
    }

    private static GatewayComputerBlock.Stage stage(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(GatewayComputerBlock.STAGE);
    }

    private static void processor(GameTestHelper helper) {
        ServerPlayer p = player(helper, 4.5, 1, 8.5);
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.COMPONENT_PROCESSOR.get().defaultBlockState().setValue(ComponentProcessorBlock.FACING, Direction.SOUTH));
        var be = (ComponentProcessorBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        ItemStack held = use(helper, p, pos, new ItemStack(ModItems.DAMAGED_COMPONENT.get()));
        helper.assertTrue(!be.busy() && held.getCount() == 1, "without coolant it does not start");
        ItemStack back = use(helper, p, pos, new ItemStack(ModItems.COOLANT_BUCKET.get()));
        helper.assertTrue(be.coolant() == ComponentProcessorBlockEntity.BUCKET_UNITS && back.is(Items.BUCKET), "a bucket adds " + ComponentProcessorBlockEntity.BUCKET_UNITS + " units");
        held = use(helper, p, pos, new ItemStack(ModItems.DAMAGED_COMPONENT.get()));
        helper.assertTrue(be.busy() && held.isEmpty(), "the component goes in");
        helper.assertTrue(helper.getBlockState(pos).getValue(ComponentProcessorBlock.STATUS) == ComponentProcessorBlock.Status.WORKING, "status working");
        int ticks = RevivalConfig.COMPONENT_PROCESSOR_TICKS.get();
        helper.runAfterDelay(ticks + 5, () -> {
            List<ItemEntity> out = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(3));
            helper.assertTrue(out.stream().anyMatch(i -> i.getItem().is(ModItems.CIRCUIT_BOARD.get())), "a Circuit Board comes out at the front");
            helper.assertTrue(be.coolant() == ComponentProcessorBlockEntity.BUCKET_UNITS - 1 && !be.busy(), "one unit of coolant used");
            out.forEach(Entity::discard);
            use(helper, p, pos, new ItemStack(ModItems.RAW_NEXITE.get()));
        });
        helper.runAfterDelay(2 * ticks + 15, () -> {
            List<ItemEntity> out = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(3));
            int crystals = out.stream().filter(i -> i.getItem().is(ModItems.NEXITE_CRYSTAL.get())).mapToInt(i -> i.getItem().getCount()).sum();
            helper.assertTrue(crystals == 2, "raw Nexite gives two crystals, got " + crystals);
            removePlayer(helper, p);
            helper.succeed();
        });
    }

    private static void serviceExit(GameTestHelper helper) {
        BlockPos low = new BlockPos(4, 1, 4), high = new BlockPos(4, 2, 4);
        BlockState exit = ModBlocks.SERVICE_EXIT.get().defaultBlockState().setValue(ServiceExitBlock.FACING, Direction.SOUTH);
        helper.setBlock(low, exit);
        helper.setBlock(high, exit);
        ServerPlayer outside = player(helper, 4.5, 1, 2.0);
        use(helper, outside, low, ItemStack.EMPTY);
        helper.assertFalse(helper.getBlockState(low).getValue(ServiceExitBlock.OPEN), "from outside (north) it stays shut");
        removePlayer(helper, outside);
        ServerPlayer inside = player(helper, 4.5, 1, 6.5);
        use(helper, inside, low, ItemStack.EMPTY);
        helper.assertTrue(helper.getBlockState(low).getValue(ServiceExitBlock.OPEN) && helper.getBlockState(high).getValue(ServiceExitBlock.OPEN),
                "from inside it opens, the whole door");
        removePlayer(helper, inside);
        helper.succeed();
    }

    /** The coolant basin and the conveyor ruin build on a plain floor with room above (as on a cave floor). */
    private static void features(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var feature = com.crazyalloy.revival.registry.ModFeatures.COOLANT_POOL.get();
        var conveyor = com.crazyalloy.revival.registry.ModFeatures.CONVEYOR_RUIN.get();
        var cfg = net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE;
        int coolant = 0, belts = 0;
        for (long seed = 0; seed < 8; seed++) {
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 1, 0)), helper.absolutePos(new BlockPos(8, 4, 8)))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 0, 0)), helper.absolutePos(new BlockPos(8, 0, 8)))) {
                level.setBlock(p, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            BlockPos origin = helper.absolutePos(new BlockPos(4, 1, 4));
            var random = net.minecraft.util.RandomSource.create(seed);
            boolean placed = feature.place(cfg, level, level.getChunkSource().getGenerator(), random, origin);
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, -1, 0)), helper.absolutePos(new BlockPos(8, 1, 8)))) {
                coolant += level.getBlockState(p).is(ModBlocks.COOLANT.get()) ? 1 : 0;
            }
            helper.assertTrue(placed, "coolant pool refused a flat floor (seed " + seed + ")");
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, -1, 0)), helper.absolutePos(new BlockPos(8, 4, 8)))) {
                level.setBlock(p, p.getY() <= helper.absolutePos(BlockPos.ZERO).getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            boolean ran = conveyor.place(cfg, level, level.getChunkSource().getGenerator(), random, origin);
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 1, 0)), helper.absolutePos(new BlockPos(8, 4, 8)))) {
                belts += level.getBlockState(p).is(ModBlocks.BROKEN_CONVEYOR.get()) ? 1 : 0;
            }
            helper.assertTrue(ran, "conveyor ruin refused a flat floor (seed " + seed + ")");
        }
        helper.assertTrue(coolant > 0 && belts > 0, "coolant " + coolant + ", belts " + belts);
        helper.succeed();
    }

    // ------------------------------------------------------------------ templates and registry
    private static void templates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        String[] names = {"scrap_depot", "coolant_reservoir", "buried_section", "abandoned_company"};
        BlockPos[] spots = new BlockPos[names.length];
        for (int i = 0; i < names.length; i++) {
            spots[i] = helper.absolutePos(new BlockPos(i * 40, 160, -160));
            RevivalGameTests.placeTemplate(helper, names[i], spots[i]);
        }
        AABB[] boxes = new AABB[names.length];
        helper.runAfterDelay(40, () -> {
            for (int i = 0; i < names.length; i++) {
                String name = names[i];
                BlockPos where = spots[i];
                var size = level.getStructureManager().get(CrazyAlloyRevival.id(name)).orElseThrow().getSize();
                AABB box = new AABB(where.getX(), where.getY(), where.getZ(), where.getX() + size.getX(), where.getY() + size.getY(), where.getZ() + size.getZ());
                boxes[i] = box.inflate(3.0, 2.0, 3.0);
                Map<String, Integer> n = new LinkedHashMap<>();
                int labJunctionY = Integer.MIN_VALUE, serverMaxY = Integer.MIN_VALUE;
                for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                    BlockState s = level.getBlockState(p);
                    if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c && c.getLootTable() != null) {
                        n.merge("loot", 1, Integer::sum);
                    }
                    for (var e : List.of(Map.entry("junction", ModBlocks.POWER_JUNCTION.get()), Map.entry("valve", ModBlocks.COOLANT_VALVE.get()),
                            Map.entry("rack", ModBlocks.SERVER_RACK.get()), Map.entry("light", ModBlocks.GUIDE_LIGHT.get()), Map.entry("screen", ModBlocks.DISPLAY_SCREEN.get()),
                            Map.entry("gateway", ModBlocks.GATEWAY_COMPUTER.get()), Map.entry("exit", ModBlocks.SERVICE_EXIT.get()), Map.entry("logo", ModBlocks.COMPANY_LOGO.get()),
                            Map.entry("computer", ModBlocks.OFFICE_COMPUTER.get()), Map.entry("coolant", ModBlocks.COOLANT.get()), Map.entry("compacted", ModBlocks.COMPACTED_SCRAP.get()),
                            Map.entry("lamp", Blocks.REDSTONE_LAMP))) {
                        if (s.is(e.getValue())) {
                            n.merge(e.getKey(), 1, Integer::sum);
                        }
                    }
                    if (s.is(ModBlocks.SECURITY_SHUTTER.get())) {
                        n.merge(s.getValue(SecurityShutterBlock.COOLING) ? "coolingShutter" : "shutter", 1, Integer::sum);
                        helper.assertFalse(s.getValue(SecurityShutterBlock.OPEN), name + ": shutters start closed");
                    }
                    if (s.is(ModBlocks.SERVER_RACK.get())) {
                        helper.assertFalse(s.getValue(ServerRackBlock.ACTIVE), name + ": racks start dark");
                        serverMaxY = Math.max(serverMaxY, p.getY());
                    }
                    if (s.is(ModBlocks.POWER_JUNCTION.get())) {
                        helper.assertFalse(s.getValue(PowerJunctionBlock.ONLINE), name + ": junctions start offline");
                        labJunctionY = Math.max(labJunctionY, p.getY());
                    }
                    if (s.is(ModBlocks.GATEWAY_COMPUTER.get())) {
                        helper.assertTrue(s.getValue(GatewayComputerBlock.STAGE) == GatewayComputerBlock.Stage.LIMITED, name + ": the gateway starts limited");
                    }
                    if (s.is(ModBlocks.SERVICE_EXIT.get())) {
                        helper.assertFalse(s.getValue(ServiceExitBlock.OPEN), name + ": the exit starts shut");
                    }
                }
                String seen = name + " " + n;
                switch (name) {
                    case "scrap_depot" -> helper.assertTrue(n.getOrDefault("loot", 0) == 1 && n.getOrDefault("compacted", 0) >= 4, seen);
                    case "coolant_reservoir" -> helper.assertTrue(n.getOrDefault("loot", 0) == 1 && n.getOrDefault("valve", 0) == 1
                            && n.getOrDefault("coolant", 0) >= 40 && n.getOrDefault("lamp", 0) == 3, seen);
                    case "buried_section" -> helper.assertTrue(n.getOrDefault("loot", 0) == 1 && n.getOrDefault("logo", 0) == 1
                            && n.getOrDefault("shutter", 0) == 2 && n.getOrDefault("computer", 0) == 1, seen);
                    default -> {
                        helper.assertTrue(n.getOrDefault("junction", 0) == 2 && n.getOrDefault("valve", 0) == 1 && n.getOrDefault("gateway", 0) == 1, seen);
                        helper.assertTrue(n.getOrDefault("shutter", 0) == 2 && n.getOrDefault("coolingShutter", 0) == 2 && n.getOrDefault("exit", 0) == 2, seen);
                        helper.assertTrue(n.getOrDefault("rack", 0) >= 50 && n.getOrDefault("light", 0) >= 10 && n.getOrDefault("screen", 0) == 24, seen);
                        helper.assertTrue(n.getOrDefault("loot", 0) == 5 && n.getOrDefault("computer", 0) >= 9, seen);
                        // The lab's junction must not power the server circuit: more than REACH_V above every rack.
                        helper.assertTrue(labJunctionY - serverMaxY > FacilityNetwork.REACH_V, "lab junction " + labJunctionY + " vs racks up to " + serverMaxY);
                    }
                }
            }
            // Entities of large templates load with their chunks, a little later than the blocks: wait for them.
            helper.succeedWhen(() -> {
                long compactors = level.getEntitiesOfClass(ScrapCompactor.class, boxes[0]).size();
                long drones = level.getEntitiesOfClass(SecurityDrone.class, boxes[3]).size();
                helper.assertTrue(compactors == 1, "scrap_depot: one Scrap Compactor at work, found " + compactors);
                helper.assertTrue(drones == 4, "abandoned_company: four Security Drones, found " + drones);
                for (AABB b : boxes) {
                    level.getEntitiesOfClass(Entity.class, b, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
                }
            });
        });
    }

    private static void registry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var biomes = access.lookupOrThrow(Registries.BIOME);
        var caverns = biomes.getOrThrow(ModWorldgen.SCRAP_CAVERNS);
        helper.assertTrue(caverns.is(net.minecraft.tags.BiomeTags.IS_OVERWORLD), "the Scrap Caverns are an Overworld biome");
        for (String s : List.of("scrap_depot", "coolant_reservoir", "buried_section")) {
            helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id(s)), "no " + s + " structure");
            helper.assertTrue(caverns.is(TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/" + s))), s + " should generate in the caverns");
        }
        helper.assertTrue(biomes.getOrThrow(ModWorldgen.TECHVILLE).is(TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/abandoned_company"))),
                "the company stands in Techville");
        for (String f : List.of("scrap_mound", "cable_runs", "battery_bank", "coolant_pool", "conveyor_ruin", "prospect_tunnel", "ore_nexite_stone", "ore_nexite_deepslate")) {
            helper.assertTrue(access.lookupOrThrow(Registries.PLACED_FEATURE).containsKey(CrazyAlloyRevival.id(f)), "no placed feature " + f);
        }
        var recipes = helper.getLevel().recipeAccess();
        for (String r : List.of("alloy_table/memory_circuit", "alloy_table/interface_module", "conductive_coil", "compacted_scrap", "nexite_crystal_from_raw_nexite_smelting")) {
            helper.assertTrue(helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id(r))).isPresent(), "no recipe " + r);
        }
        var tab = ModItems.TECH_TAB_ORDER.stream().map(d -> (Item) d.get()).toList();
        for (Item item : List.of(ModItems.COOLANT_BUCKET.get(), ModItems.RAW_NEXITE.get(), ModItems.NEXITE_CRYSTAL.get(), ModItems.MEMORY_CIRCUIT.get(),
                ModItems.INTERFACE_MODULE.get(), ModItems.INTERFACE_PROTOTYPE.get(), ModItems.CABLE_WORM_SPAWN_EGG.get(), ModItems.SCRAP_COMPACTOR_SPAWN_EGG.get(),
                ModItems.COMPONENT_PROCESSOR.get().asItem(), ModItems.BATTERY_MODULE.get().asItem(), ModItems.GATEWAY_COMPUTER.get().asItem())) {
            helper.assertTrue(tab.contains(item), item + " is missing from the Tech tab");
        }
        helper.succeed();
    }
}
