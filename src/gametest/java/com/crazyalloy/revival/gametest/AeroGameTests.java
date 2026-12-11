package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.aero.AeroAssistant;
import com.crazyalloy.revival.aero.AeroBarrierBlock;
import com.crazyalloy.revival.aero.AeroBlocks;
import com.crazyalloy.revival.aero.AeroCurrentBlock;
import com.crazyalloy.revival.aero.AeroDolphin;
import com.crazyalloy.revival.aero.AeroEntities;
import com.crazyalloy.revival.aero.AeroFish;
import com.crazyalloy.revival.aero.AeroGardens;
import com.crazyalloy.revival.aero.AeroItems;
import com.crazyalloy.revival.aero.BubbleBloomCropBlock;
import com.crazyalloy.revival.aero.BubbleGlider;
import com.crazyalloy.revival.aero.IrrigationUnitBlock;
import com.crazyalloy.revival.aero.SuspendedWaterwayFeature;
import com.crazyalloy.revival.aero.TowerControlPanelBlock;
import com.crazyalloy.revival.aero.TransitBubble;
import com.crazyalloy.revival.aero.TransitPadBlock;
import com.crazyalloy.revival.block.tech.GatewayComputerBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModTags;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Game tests for 1.0.0 part 5, the Aero Gardens: the creatures (dolphin trust, bond and stamina, the glider's gel,
 * fish and assistant ticking), Suspended Currents, Transit Pads, Irrigation Units and Bubble Blooms, the Tower Control
 * Panel and Light Barriers, the Gateway Computer's field, the Suspended Waterway feature, the templates and the
 * registries. The dimension itself cannot be entered here (the game test server only creates the Overworld): that
 * is checked on a dedicated server.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class AeroGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    /** Tests with a mock player, a transit pad search or barriers (12-block reach) would interfere with the others. */
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();

    static {
        TESTS.put("aero_creatures_tick_and_dolphins_only_swim_outside", AeroGameTests::creaturesTick);
        TESTS.put("aero_dolphin_stamina_runs_out_and_recovers_in_water", AeroGameTests::dolphinStamina);
        TESTS.put("bubble_glider_gel_has_a_cooldown", AeroGameTests::gliderGel);
        TESTS.put("suspended_current_carries_along_its_flow", AeroGameTests::currentCarries);
        TESTS.put("bubble_bloom_grows_only_near_working_irrigation", AeroGameTests::cropNeedsIrrigation);
        TESTS.put("suspended_waterway_builds_a_readable_route", AeroGameTests::waterway);
        TESTS.put("aero_templates_contents", AeroGameTests::templates);
        TESTS.put("aero_registry_dimension_biome_recipes_and_tab", AeroGameTests::registry);
        SOLO.put("aero_dolphin_bonds_after_treats_and_carries_its_owner", AeroGameTests::dolphinBond);
        SOLO.put("bubble_glider_fills_a_bottle_with_gel", AeroGameTests::gliderBottle);
        SOLO.put("irrigation_unit_repaired_with_board_and_bucket", AeroGameTests::irrigationRepair);
        SOLO.put("tower_panel_opens_the_light_barriers", AeroGameTests::towerPanel);
        SOLO.put("transit_pad_carries_a_traveller_and_lands_it_safely", AeroGameTests::transitTrip);
        SOLO.put("transit_bubble_bursts_safely_when_blocked", AeroGameTests::transitBlocked);
        SOLO.put("linked_gateway_opens_a_data_field", AeroGameTests::gatewayField);
    }

    private AeroGameTests() {}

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
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("aero"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 900, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("aero_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 700, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    // ------------------------------------------------------------------ helpers
    private static ServerPlayer player(GameTestHelper helper, double x, double y, double z) {
        ServerPlayer p = RevivalGameTests.survivalMockPlayer(helper);
        p.snapTo(helper.absoluteVec(new Vec3(x, y, z)));
        return p;
    }

    private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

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

    private static ItemStack interact(ServerPlayer player, Entity target, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.interactOn(target, InteractionHand.MAIN_HAND, target.position());
        return player.getMainHandItem();
    }

    // ------------------------------------------------------------------ creatures
    private static void creaturesTick(GameTestHelper helper) {
        AeroDolphin dolphin = helper.spawn(AeroEntities.AERO_DOLPHIN.get(), 2, 2, 2);
        AeroFish fish = helper.spawn(AeroEntities.AERO_FISH.get(), 6, 2, 2);
        BubbleGlider glider = helper.spawn(AeroEntities.BUBBLE_GLIDER.get(), 2, 3, 6);
        AeroAssistant assistant = helper.spawn(AeroEntities.AERO_ASSISTANT.get(), 6, 2, 6);
        helper.assertFalse(dolphin.flightAllowed(), "outside the Aero Gardens the dolphin is aquatic only");
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(dolphin.isAlive() && fish.isAlive() && glider.isAlive() && assistant.isAlive(), "an Aero creature died or was removed while ticking");
            helper.assertTrue(assistant.home() != null, "the assistant keeps a home spot");
            helper.assertTrue(fish.variant() >= 0 && fish.variant() < AeroFish.VARIANTS, "fish variant " + fish.variant());
            dolphin.discard(); fish.discard(); glider.discard(); assistant.discard();
            helper.succeed();
        });
    }

    private static void dolphinStamina(GameTestHelper helper) {
        // A pool for the dolphin to rest in.
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.WATER);
                helper.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
            }
        }
        AeroDolphin dolphin = helper.spawn(AeroEntities.AERO_DOLPHIN.get(), 2, 1, 2);
        int max = AeroDolphin.maxStamina();
        dolphin.setStamina(0);
        helper.assertTrue(dolphin.exhausted() && dolphin.tired(), "empty stamina: exhausted");
        dolphin.setStamina(max / 4);
        helper.assertTrue(dolphin.exhausted(), "it stays exhausted until a third of its stamina is back");
        dolphin.setStamina(max / 3);
        helper.assertFalse(dolphin.exhausted(), "a third back: no longer exhausted");
        dolphin.setStamina(100);
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(dolphin.inWaterOrCurrent(), "the dolphin is in the pool");
            helper.assertTrue(dolphin.stamina() >= 250, "stamina comes back quickly in water: " + dolphin.stamina());
            dolphin.discard();
            for (int x = 1; x <= 4; x++) {
                for (int z = 1; z <= 4; z++) {
                    helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
                    helper.setBlock(new BlockPos(x, 1, z), Blocks.AIR);
                }
            }
            helper.succeed();
        });
    }

    private static void gliderGel(GameTestHelper helper) {
        BubbleGlider glider = helper.spawn(AeroEntities.BUBBLE_GLIDER.get(), 4, 3, 4);
        helper.assertTrue(glider.extra(0.0F) == 1.0F, "a full core glows bright");
        helper.assertTrue(glider.harvestGel(), "the first gathering works");
        helper.assertTrue(glider.gelCooldown() == RevivalConfig.BUBBLE_GEL_COOLDOWN.get(), "the cooldown starts at the configured time");
        helper.assertFalse(glider.harvestGel(), "no gel until it grows back");
        helper.assertTrue(glider.extra(0.0F) < 0.5F, "the core dims while empty");
        glider.discard();
        helper.succeed();
    }

    private static void currentCarries(GameTestHelper helper) {
        for (int x = 0; x < 9; x++) {
            helper.setBlock(new BlockPos(x, 3, 4), AeroBlocks.SUSPENDED_CURRENT.get().defaultBlockState().setValue(AeroCurrentBlock.FACING, Direction.EAST));
        }
        Cow cow = helper.spawn(net.minecraft.world.entity.EntityType.COW, new Vec3(0.5, 3.1, 4.5));
        double startX = cow.getX();
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(cow.getX() - startX > 2.0, "the current carried the cow east: moved " + (cow.getX() - startX));
            helper.assertTrue(cow.getY() > helper.absolutePos(new BlockPos(0, 2, 0)).getY() + 0.5, "a horizontal current holds it up");
            cow.discard();
            for (int x = 0; x < 9; x++) {
                helper.setBlock(new BlockPos(x, 3, 4), Blocks.AIR);
            }
            helper.succeed();
        });
    }

    private static void cropNeedsIrrigation(GameTestHelper helper) {
        BlockPos crop = new BlockPos(2, 2, 2), unit = new BlockPos(5, 2, 2);
        helper.setBlock(crop.below(), Blocks.FARMLAND);
        helper.setBlock(crop, AeroBlocks.BUBBLE_BLOOM_CROP.get().defaultBlockState());
        helper.setBlock(unit, AeroBlocks.IRRIGATION_UNIT.get().defaultBlockState().setValue(IrrigationUnitBlock.CONDITION, IrrigationUnitBlock.Condition.DRY));
        ServerLevel level = helper.getLevel();
        BubbleBloomCropBlock block = AeroBlocks.BUBBLE_BLOOM_CROP.get();
        helper.assertFalse(IrrigationUnitBlock.watered(level, helper.absolutePos(crop)), "a dry unit waters nothing");
        helper.assertFalse(block.tryGrow(level, helper.absolutePos(crop), helper.getBlockState(crop)), "no growth without working irrigation");
        helper.assertFalse(block.isValidBonemealTarget(level, helper.absolutePos(crop), helper.getBlockState(crop)), "bone meal does nothing without irrigation");
        helper.setBlock(unit, AeroBlocks.IRRIGATION_UNIT.get().defaultBlockState());
        helper.assertTrue(IrrigationUnitBlock.watered(level, helper.absolutePos(crop)), "a working unit waters within its radius");
        helper.assertTrue(block.tryGrow(level, helper.absolutePos(crop), helper.getBlockState(crop)), "it grows near working irrigation");
        helper.assertTrue(helper.getBlockState(crop).getValue(BubbleBloomCropBlock.AGE) == 1, "one stage grown");
        var drops = net.minecraft.world.level.block.Block.getDrops(helper.getBlockState(crop).setValue(BubbleBloomCropBlock.AGE, 3), level, helper.absolutePos(crop), null);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(AeroItems.BUBBLE_BLOOM.get())), "a ripe plant drops Bubble Blooms: " + drops);
        helper.succeed();
    }

    private static void waterway(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(0, 212, 200));
        // A flat floor to build on.
        for (BlockPos p : BlockPos.betweenClosed(ground.offset(-6, -1, -40), ground.offset(6, -1, 6))) {
            level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
        }
        SuspendedWaterwayFeature.build(level, ground, Direction.NORTH, 14, 10, RandomSource.create(5));
        Map<Direction, Integer> flows = new LinkedHashMap<>();
        int water = 0;
        for (BlockPos p : BlockPos.betweenClosed(ground.offset(-6, -1, -40), ground.offset(6, 16, 6))) {
            BlockState s = level.getBlockState(p);
            if (s.is(AeroBlocks.SUSPENDED_CURRENT.get())) {
                flows.merge(s.getValue(AeroCurrentBlock.FACING), 1, Integer::sum);
            } else if (s.is(Blocks.WATER)) {
                water++;
            }
        }
        helper.assertTrue(flows.getOrDefault(Direction.UP, 0) >= 9, "a rising shaft: " + flows);
        helper.assertTrue(flows.getOrDefault(Direction.NORTH, 0) >= 20, "a channel three wide along the route: " + flows);
        helper.assertTrue(flows.getOrDefault(Direction.DOWN, 0) >= 5, "a waterfall back down at the end: " + flows);
        helper.assertTrue(water >= 18, "a basin at the foot and a pool at the landing: " + water);
        for (BlockPos p : BlockPos.betweenClosed(ground.offset(-6, -1, -40), ground.offset(6, 16, 6))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ with a player
    private static void dolphinBond(GameTestHelper helper) {
        for (int x = 1; x <= 6; x++) {
            for (int z = 1; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
                helper.setBlock(new BlockPos(x, 2, z), Blocks.WATER);
            }
        }
        AeroDolphin dolphin = helper.spawn(AeroEntities.AERO_DOLPHIN.get(), 3, 1, 3);
        // Let it tick in the pool first (it only knows it is in water after a tick).
        helper.runAfterDelay(10, () -> dolphinBondInWater(helper, dolphin));
    }

    private static void dolphinBondInWater(GameTestHelper helper, AeroDolphin dolphin) {
        ServerPlayer p = player(helper, 3.5, 3, 5.5);
        int treats = RevivalConfig.AERO_DOLPHIN_BOND_TREATS.get();
        for (int i = 1; i < treats; i++) {
            interact(p, dolphin, new ItemStack(Items.COD, 2));
            helper.assertTrue(dolphin.trust() == i && !dolphin.bonded(), "treat " + i + ": trust " + dolphin.trust());
        }
        ItemStack left = interact(p, dolphin, new ItemStack(AeroItems.BUBBLE_BLOOM.get(), 1));
        helper.assertTrue(left.isEmpty(), "the treat is eaten");
        helper.assertTrue(dolphin.bonded() && dolphin.isOwner(p), "after " + treats + " treats the dolphin bonds with its giver");
        interact(p, dolphin, ItemStack.EMPTY);
        helper.assertTrue(p.getVehicle() == dolphin, "the owner rides it with an empty hand (in water outside the gardens)");
        helper.assertTrue(dolphin.getControllingPassenger() == p, "the rider steers");
        // The rider's client moves the dolphin, and the client never knows the owner's UUID: it must trust the bond.
        helper.assertTrue(AeroDolphin.steerable(true, true, false), "on the rider's client a bonded dolphin is steered by its rider");
        helper.assertFalse(AeroDolphin.steerable(false, true, false), "on the server only the owner steers");
        helper.assertFalse(AeroDolphin.steerable(true, false, false), "an unbonded dolphin is never steered");
        p.stopRiding();
        ServerPlayer other = player(helper, 4.5, 3, 5.5);
        interact(other, dolphin, ItemStack.EMPTY);
        helper.assertTrue(other.getVehicle() == null, "someone else cannot ride a bonded dolphin");
        removePlayer(helper, p);
        removePlayer(helper, other);
        dolphin.discard();
        for (int x = 1; x <= 6; x++) {
            for (int z = 1; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.AIR);
                helper.setBlock(new BlockPos(x, 2, z), Blocks.AIR);
            }
        }
        helper.succeed();
    }

    private static void gliderBottle(GameTestHelper helper) {
        BubbleGlider glider = helper.spawn(AeroEntities.BUBBLE_GLIDER.get(), 4, 2, 4);
        ServerPlayer p = player(helper, 4.5, 1, 6.0);
        ItemStack hand = interact(p, glider, new ItemStack(Items.GLASS_BOTTLE));
        helper.assertTrue(hand.is(AeroItems.BUBBLE_GEL.get()), "a glass bottle becomes Bubble Gel, got " + hand);
        hand = interact(p, glider, new ItemStack(Items.GLASS_BOTTLE));
        helper.assertTrue(hand.is(Items.GLASS_BOTTLE), "the second bottle stays empty while the gel grows back");
        helper.assertTrue(glider.isAlive(), "gathering never hurts the glider");
        removePlayer(helper, p);
        glider.discard();
        helper.succeed();
    }

    private static void irrigationRepair(GameTestHelper helper) {
        ServerPlayer p = player(helper, 4.5, 1, 6.5);
        BlockPos a = new BlockPos(2, 1, 2), b = new BlockPos(6, 1, 2);
        helper.setBlock(a, AeroBlocks.IRRIGATION_UNIT.get().defaultBlockState().setValue(IrrigationUnitBlock.CONDITION, IrrigationUnitBlock.Condition.MISSING_PART));
        helper.setBlock(b, AeroBlocks.IRRIGATION_UNIT.get().defaultBlockState().setValue(IrrigationUnitBlock.CONDITION, IrrigationUnitBlock.Condition.DRY));
        ItemStack hand = use(helper, p, a, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(helper.getBlockState(a).getValue(IrrigationUnitBlock.CONDITION) == IrrigationUnitBlock.Condition.MISSING_PART,
                "water does not replace a missing part");
        hand = use(helper, p, a, new ItemStack(ModItems.CIRCUIT_BOARD.get()));
        helper.assertTrue(helper.getBlockState(a).getValue(IrrigationUnitBlock.CONDITION) == IrrigationUnitBlock.Condition.WORKING && hand.isEmpty(),
                "a Circuit Board fixes the missing part (and is used)");
        hand = use(helper, p, b, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(helper.getBlockState(b).getValue(IrrigationUnitBlock.CONDITION) == IrrigationUnitBlock.Condition.WORKING && hand.is(Items.BUCKET),
                "a Water Bucket refills the dry reservoir and gives the bucket back");
        removePlayer(helper, p);
        helper.succeed();
    }

    private static void towerPanel(GameTestHelper helper) {
        ServerPlayer p = player(helper, 4.5, 1, 7.5);
        BlockPos panel = new BlockPos(4, 1, 4);
        helper.setBlock(panel, AeroBlocks.TOWER_CONTROL_PANEL.get().defaultBlockState());
        List<BlockPos> barriers = List.of(new BlockPos(1, 1, 1), new BlockPos(1, 2, 1), new BlockPos(7, 6, 1), new BlockPos(2, 20, 6));
        for (BlockPos b : barriers) {
            helper.setBlock(b, AeroBlocks.AERO_BARRIER.get().defaultBlockState());
            helper.assertFalse(helper.getBlockState(b).getCollisionShape(helper.getLevel(), helper.absolutePos(b)).isEmpty(), "a closed barrier blocks the way");
        }
        use(helper, p, panel, new ItemStack(Items.STICK));
        helper.assertFalse(helper.getBlockState(panel).getValue(TowerControlPanelBlock.ONLINE), "only a Circuit Board restores the panel");
        ItemStack hand = use(helper, p, panel, new ItemStack(ModItems.CIRCUIT_BOARD.get()));
        helper.assertTrue(helper.getBlockState(panel).getValue(TowerControlPanelBlock.ONLINE) && hand.isEmpty(), "the board brings the panel online");
        for (BlockPos b : barriers) {
            helper.assertTrue(helper.getBlockState(b).getValue(AeroBarrierBlock.OPEN), "every barrier of the tower opens: " + b);
            helper.assertTrue(helper.getBlockState(b).getCollisionShape(helper.getLevel(), helper.absolutePos(b)).isEmpty(), "an open barrier lets you through");
        }
        for (BlockPos b : barriers) {
            helper.setBlock(b, Blocks.AIR);
        }
        removePlayer(helper, p);
        helper.succeed();
    }

    private static void transitTrip(GameTestHelper helper) {
        BlockPos low = new BlockPos(3, 1, 3), high = new BlockPos(3, 9, 3);
        helper.setBlock(low, AeroBlocks.TRANSIT_PAD.get().defaultBlockState());
        helper.setBlock(high, AeroBlocks.TRANSIT_PAD.get().defaultBlockState().setValue(TransitPadBlock.MODE, TransitPadBlock.Mode.DOWN));
        ServerLevel level = helper.getLevel();
        helper.assertTrue(TransitPadBlock.findTarget(level, helper.absolutePos(low), TransitPadBlock.Mode.UP).orElse(null) != null, "the low pad finds the high one");
        Cow cow = helper.spawn(net.minecraft.world.entity.EntityType.COW, new Vec3(3.5, 1.3, 3.5));
        TransitBubble bubble = TransitPadBlock.tryBoard(level, helper.absolutePos(low), helper.getBlockState(low), cow);
        helper.assertTrue(bubble != null && cow.getVehicle() == bubble, "the traveller boards a bubble");
        double targetY = helper.absolutePos(high).getY();
        helper.succeedWhen(() -> {
            helper.assertTrue(bubble.isRemoved() && bubble.arrived(), "the bubble arrives and pops");
            helper.assertTrue(cow.getVehicle() == null && Math.abs(cow.getY() - (targetY + 0.3)) < 0.6, "the cow stands on the high pad, y " + cow.getY());
            // Landed: standing on the pad it arrived on does not send it straight back.
            helper.assertTrue(TransitPadBlock.tryBoard(level, helper.absolutePos(high), helper.getBlockState(high), cow) == null,
                    "no relaunch while it stays on the landing pad");
            cow.discard();
            helper.setBlock(low, Blocks.AIR);
            helper.setBlock(high, Blocks.AIR);
        });
    }

    private static void transitBlocked(GameTestHelper helper) {
        BlockPos low = new BlockPos(5, 1, 5), high = new BlockPos(5, 12, 5), wall = new BlockPos(5, 7, 5);
        helper.setBlock(low, AeroBlocks.TRANSIT_PAD.get().defaultBlockState());
        helper.setBlock(high, AeroBlocks.TRANSIT_PAD.get().defaultBlockState());
        helper.setBlock(wall, Blocks.STONE);
        ServerLevel level = helper.getLevel();
        Cow cow = helper.spawn(net.minecraft.world.entity.EntityType.COW, new Vec3(5.5, 1.3, 5.5));
        TransitBubble bubble = TransitPadBlock.tryBoard(level, helper.absolutePos(low), helper.getBlockState(low), cow);
        helper.assertTrue(bubble != null, "the trip starts");
        helper.succeedWhen(() -> {
            helper.assertTrue(bubble.isRemoved() && !bubble.arrived(), "the bubble bursts at the obstacle");
            helper.assertTrue(cow.getVehicle() == null && cow.hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING),
                    "the traveller is let out with Slow Falling");
            cow.discard();
            helper.setBlock(low, Blocks.AIR);
            helper.setBlock(high, Blocks.AIR);
            helper.setBlock(wall, Blocks.AIR);
        });
    }

    private static void gatewayField(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1.5, 1, 8.5);
        BlockPos gate = new BlockPos(4, 1, 4);
        helper.setBlock(gate, ModBlocks.GATEWAY_COMPUTER.get().defaultBlockState().setValue(GatewayComputerBlock.FACING, Direction.SOUTH)
                .setValue(GatewayComputerBlock.STAGE, GatewayComputerBlock.Stage.LINKED));
        // Something in the way: the field cannot open.
        helper.setBlock(gate.south(), Blocks.STONE);
        helper.setBlock(gate.south().above(), Blocks.STONE);
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(helper.getBlockState(gate.south()).is(Blocks.STONE), "a blocked front stays as it is");
        helper.setBlock(gate.south(), Blocks.AIR);
        helper.setBlock(gate.south().above(), Blocks.AIR);
        use(helper, p, gate, ItemStack.EMPTY);
        helper.assertTrue(helper.getBlockState(gate.south()).is(AeroBlocks.DATA_GATEWAY.get())
                && helper.getBlockState(gate.south().above()).is(AeroBlocks.DATA_GATEWAY.get()), "a two-block field opens in front of the screen");
        Vec3 out = AeroGardens.exitSpot(helper.getLevel(), helper.absolutePos(gate.south().above()));
        Vec3 expect = Vec3.atBottomCenterOf(helper.absolutePos(gate.south().south()));
        helper.assertTrue(out.distanceTo(expect) < 0.01, "travellers come out in front of the field, away from the screen: " + out + " vs " + expect);
        helper.assertTrue(AeroGardens.findGateway(helper.getLevel(), helper.absolutePos(gate), 16).isPresent(), "the field is a findable point of interest");
        helper.setBlock(gate.south(), Blocks.AIR);
        helper.setBlock(gate.south().above(), Blocks.AIR);
        helper.setBlock(gate, Blocks.AIR);
        removePlayer(helper, p);
        helper.succeed();
    }

    // ------------------------------------------------------------------ templates and registry
    private static void templates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        String[] names = {"arrival_plaza", "aquarium_tower_restorable", "aquarium_tower_functional", "glass_garden_small", "glass_garden_tall",
                          "glass_garden_elevated"};
        BlockPos[] spots = new BlockPos[names.length];
        for (int i = 0; i < names.length; i++) {
            spots[i] = helper.absolutePos(new BlockPos(i * 40, 280, -480));
            RevivalGameTests.placeTemplate(helper, names[i], spots[i]);
        }
        AABB[] boxes = new AABB[names.length];
        helper.runAfterDelay(40, () -> {
            for (int i = 0; i < names.length; i++) {
                String name = names[i];
                BlockPos where = spots[i];
                var size = level.getStructureManager().get(CrazyAlloyRevival.id(name)).orElseThrow().getSize();
                boxes[i] = new AABB(where.getX(), where.getY(), where.getZ(), where.getX() + size.getX(), where.getY() + size.getY(), where.getZ() + size.getZ()).inflate(2.0);
                Map<String, Integer> n = new LinkedHashMap<>();
                for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                    BlockState s = level.getBlockState(p);
                    if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c && c.getLootTable() != null) {
                        n.merge("loot", 1, Integer::sum);
                    }
                    if (s.is(AeroBlocks.RETURN_TERMINAL.get())) n.merge("terminal", 1, Integer::sum);
                    if (s.is(AeroBlocks.DATA_GATEWAY.get())) n.merge("field", 1, Integer::sum);
                    if (s.is(AeroBlocks.TRANSIT_PAD.get())) n.merge("pad_" + s.getValue(TransitPadBlock.MODE).getSerializedName(), 1, Integer::sum);
                    if (s.is(AeroBlocks.AERO_BARRIER.get())) n.merge(s.getValue(AeroBarrierBlock.OPEN) ? "open" : "closed", 1, Integer::sum);
                    if (s.is(AeroBlocks.TOWER_CONTROL_PANEL.get())) n.merge(s.getValue(TowerControlPanelBlock.ONLINE) ? "online" : "offline", 1, Integer::sum);
                    if (s.is(AeroBlocks.IRRIGATION_UNIT.get())) n.merge("unit_" + s.getValue(IrrigationUnitBlock.CONDITION).getSerializedName(), 1, Integer::sum);
                    if (s.is(AeroBlocks.BUBBLE_BLOOM_CROP.get())) n.merge("crop", 1, Integer::sum);
                    if (s.is(Blocks.WATER)) n.merge("water", 1, Integer::sum);
                    if (s.is(AeroBlocks.AERO_GLASS.get())) n.merge("glass", 1, Integer::sum);
                }
                String seen = name + " " + n;
                switch (name) {
                    case "arrival_plaza" -> {
                        helper.assertTrue(n.getOrDefault("terminal", 0) == 1 && n.getOrDefault("field", 0) == 2, seen);
                        helper.assertTrue(n.getOrDefault("water", 0) >= 60, seen);
                        BlockPos terminal = where.offset(12, 3, 31);
                        helper.assertTrue(AeroGardens.isPlazaTerminal(level, terminal), "the terminal sits at the south end: " + seen);
                        Vec3 out = AeroGardens.exitSpot(level, terminal.north());
                        helper.assertTrue(out.distanceTo(Vec3.atBottomCenterOf(where.offset(12, 3, 29))) < 0.01, "the exit spot is in front of the field: " + out);
                        BlockPos arrival = where.offset(AeroGardens.PLAZA_ARRIVAL);
                        helper.assertTrue(level.getBlockState(arrival).isAir() && level.getBlockState(arrival.above()).isAir()
                                && level.getBlockState(arrival.below()).isFaceSturdy(level, arrival.below(), Direction.UP), "the arrival spot is free, on solid floor");
                    }
                    case "aquarium_tower_restorable", "aquarium_tower_functional" -> {
                        boolean restorable = name.endsWith("restorable");
                        helper.assertTrue(n.getOrDefault("pad_up", 0) == 3 && n.getOrDefault("pad_down", 0) == 1, seen);
                        helper.assertTrue(n.getOrDefault("loot", 0) == 1, seen);
                        helper.assertTrue(restorable ? n.getOrDefault("offline", 0) == 1 && n.getOrDefault("closed", 0) >= 17
                                : n.getOrDefault("online", 0) == 1 && n.getOrDefault("closed", 0) == 0, seen);
                        // Every pad's route is open up to the next pad (no block with collision in the way, open barriers aside).
                        BlockPos pad = where.offset(12, 1, 12);
                        var target = TransitPadBlock.findTarget(level, pad, TransitPadBlock.Mode.UP);
                        helper.assertTrue(target.isPresent() && target.get().getY() == pad.getY() + 6 && target.get().getX() == pad.getX(), name + ": the ground pad leads one floor up");
                        BlockPos top = where.offset(12, 19, 12);
                        var down = TransitPadBlock.findTarget(level, top, TransitPadBlock.Mode.DOWN);
                        helper.assertTrue(down.isPresent() && down.get().getY() == top.getY() - 6, name + ": the terrace pad leads down");
                        for (int y = pad.getY() + 2; y < top.getY(); y++) {
                            BlockPos c = new BlockPos(pad.getX(), y, pad.getZ());
                            BlockState s = level.getBlockState(c);
                            if (s.is(AeroBlocks.TRANSIT_PAD.get()) || s.is(AeroBlocks.AERO_BARRIER.get())) {
                                continue;
                            }
                            helper.assertTrue(s.getCollisionShape(level, c).isEmpty(), name + ": the shaft is blocked at y " + (y - where.getY()) + " by " + s);
                        }
                    }
                    default -> {
                        helper.assertTrue(n.getOrDefault("loot", 0) == 1 && n.getOrDefault("crop", 0) >= 8 && n.getOrDefault("glass", 0) >= 40, seen);
                        helper.assertTrue(n.getOrDefault("unit_working", 0) == 0 && n.getOrDefault("unit_dry", 0) + n.getOrDefault("unit_missing_part", 0) == 1,
                                "every Glass Garden has an irrigation unit to restore: " + seen);
                        if (name.equals("glass_garden_elevated")) {
                            helper.assertTrue(n.getOrDefault("pad_up", 0) == 1 && n.getOrDefault("pad_down", 0) == 1, seen);
                        }
                    }
                }
            }
            helper.succeedWhen(() -> {
                long fish = level.getEntitiesOfClass(AeroFish.class, boxes[1]).size();
                long assistants = level.getEntitiesOfClass(AeroAssistant.class, boxes[4]).size();
                helper.assertTrue(fish == 10, "aquarium tower: ten fish in its two aquariums, found " + fish);
                helper.assertTrue(assistants == 1, "tall glass garden: a Digital Assistant, found " + assistants);
                for (AABB b : boxes) {
                    level.getEntitiesOfClass(Entity.class, b, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
                }
            });
        });
    }

    private static void registry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        helper.assertTrue(access.lookupOrThrow(Registries.DIMENSION_TYPE).containsKey(CrazyAlloyRevival.id("aero_gardens")), "no aero_gardens dimension type");
        var biomes = access.lookupOrThrow(Registries.BIOME);
        var aero = biomes.getOrThrow(AeroGardens.BIOME);
        helper.assertFalse(aero.is(net.minecraft.tags.BiomeTags.IS_OVERWORLD), "the Aero Gardens are not an Overworld biome");
        for (String s : List.of("glass_garden", "aquarium_tower")) {
            helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id(s)), "no " + s + " structure");
            helper.assertTrue(aero.is(TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/" + s))), s + " should generate in the Aero Gardens");
        }
        helper.assertTrue(access.lookupOrThrow(Registries.CONFIGURED_FEATURE).containsKey(CrazyAlloyRevival.id("aero_tree")), "no aero_tree feature");
        helper.assertTrue(access.lookupOrThrow(Registries.PLACED_FEATURE).containsKey(CrazyAlloyRevival.id("suspended_waterways")), "no waterway placement");
        for (String r : List.of("aero_tile", "aero_tile_inlay", "aero_glass", "bubble_lamp", "transit_pad", "irrigation_unit", "bubble_bloom_seeds")) {
            helper.assertTrue(helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id(r))).isPresent(), "no recipe " + r);
        }
        helper.assertTrue(new ItemStack(AeroItems.BUBBLE_BLOOM.get()).is(ModTags.Items.AERO_DOLPHIN_FOOD) && new ItemStack(Items.COD).is(ModTags.Items.AERO_DOLPHIN_FOOD),
                "dolphins eat Bubble Blooms and fish");
        var tab = AeroItems.TAB_ORDER.stream().map(d -> (Item) d.get()).toList();
        for (Item item : List.of(AeroItems.AERO_TILE.get(), AeroItems.TRANSIT_PAD.get(), AeroItems.BUBBLE_GEL.get(), AeroItems.BUBBLE_BLOOM_SEEDS.get(),
                AeroItems.AERO_DOLPHIN_SPAWN_EGG.get(), AeroItems.BUBBLE_GLIDER_SPAWN_EGG.get(), AeroItems.AERO_FISH_SPAWN_EGG.get())) {
            helper.assertTrue(tab.contains(item), item + " is missing from the Tech tab");
        }
        helper.succeed();
    }
}
