package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.aero.AeroBarrierBlock;
import com.crazyalloy.revival.aero.AeroBlocks;
import com.crazyalloy.revival.aero.TransitPadBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.corrupt.AdminConsoleBlock;
import com.crazyalloy.revival.corrupt.Administrator;
import com.crazyalloy.revival.corrupt.ArchivePanelBlock;
import com.crazyalloy.revival.corrupt.CorruptBlocks;
import com.crazyalloy.revival.corrupt.CorruptEntities;
import com.crazyalloy.revival.corrupt.CorruptFeatures;
import com.crazyalloy.revival.corrupt.CorruptItems;
import com.crazyalloy.revival.corrupt.CorruptedSector;
import com.crazyalloy.revival.corrupt.Duplicator;
import com.crazyalloy.revival.corrupt.FaultPlatformBlock;
import com.crazyalloy.revival.corrupt.FaultStabilizerBlock;
import com.crazyalloy.revival.corrupt.Glitch;
import com.crazyalloy.revival.corrupt.HungryArchive;
import com.crazyalloy.revival.corrupt.ParasiticVirus;
import com.crazyalloy.revival.corrupt.QuarantineGateBlock;
import com.crazyalloy.revival.corrupt.QuarantineSentinel;
import com.crazyalloy.revival.corrupt.RestorationStationBlock;
import com.crazyalloy.revival.corrupt.SpireRelayBlock;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Game tests for 1.0.0 part 6, the Corrupted Sector: Fault Platforms and the stabilizer, the Parasitic Virus (attach,
 * detach, infection limit), the Glitch's safe shifts, the Duplicator's copy limit, the Hungry Archive's projectile
 * rules, the Quarantine Sentinel's barrier and stand-down, stations and the Quarantine Gate, the Archive Panel, the
 * Spire Relay, the Administrator's commands and defeat, the corruption features, the templates and the registries.
 * The dimension itself cannot be entered here (the game test server only creates the Overworld): that is checked on
 * a dedicated server.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class CorruptedGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    /** Tests with barriers, gates, sentinels or the boss (wide reach) run alone. */
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();

    static {
        TESTS.put("fault_platform_cycle_is_consistent", CorruptedGameTests::faultCycle);
        TESTS.put("hungry_archive_takes_only_defined_projectiles", CorruptedGameTests::archiveRules);
        TESTS.put("corrupted_registry_biome_recipes_and_tab", CorruptedGameTests::registry);
        TESTS.put("corrupted_templates_contents", CorruptedGameTests::templates);
        SOLO.put("fault_stabilizer_holds_platforms_in_reach", CorruptedGameTests::stabilizer);
        SOLO.put("parasitic_virus_attaches_and_a_hit_frees_the_host", CorruptedGameTests::virusAttach);
        SOLO.put("parasitic_virus_respects_the_infection_limit", CorruptedGameTests::virusLimit);
        SOLO.put("glitch_shifts_only_to_safe_reachable_spots", CorruptedGameTests::glitchBlink);
        SOLO.put("duplicator_copy_limit_and_dissolve", CorruptedGameTests::duplicator);
        SOLO.put("sentinel_barrier_and_stand_down", CorruptedGameTests::sentinel);
        SOLO.put("restored_stations_open_the_quarantine_gate", CorruptedGameTests::stationsOpenGate);
        SOLO.put("archive_panel_restores_and_opens_the_vault", CorruptedGameTests::archivePanel);
        SOLO.put("spire_relay_opens_shortcut_and_arena_door", CorruptedGameTests::relay);
        SOLO.put("administrator_commands_are_warned_and_limited", CorruptedGameTests::administratorCommands);
        SOLO.put("administrator_defeat_puts_the_spire_in_maintenance", CorruptedGameTests::administratorDefeat);
        SOLO.put("corruption_features_build", CorruptedGameTests::features);
    }

    private CorruptedGameTests() {}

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
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("corrupted"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 900, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("corrupted_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 700, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    private static BlockState barrierClosed() {
        return CorruptBlocks.QUARANTINE_BARRIER.get().defaultBlockState().setValue(AeroBarrierBlock.OPEN, false);
    }

    private static boolean open(GameTestHelper helper, BlockPos rel) {
        BlockState s = helper.getBlockState(rel);
        return s.is(CorruptBlocks.QUARANTINE_BARRIER.get()) && s.getValue(AeroBarrierBlock.OPEN);
    }

    // ------------------------------------------------------------------ fault platforms
    private static void faultCycle(GameTestHelper helper) {
        int cycle = FaultPlatformBlock.cycleTicks();
        helper.assertTrue(cycle == RevivalConfig.FAULT_CYCLE_TICKS.get(), "cycle follows the config");
        int solid = 0, fading = 0, off = 0;
        for (int t = 0; t < cycle; t++) {
            FaultPlatformBlock.State a = FaultPlatformBlock.stateAt(FaultPlatformBlock.Mode.CYCLE_A, t);
            FaultPlatformBlock.State a2 = FaultPlatformBlock.stateAt(FaultPlatformBlock.Mode.CYCLE_A, t + cycle);
            helper.assertTrue(a == a2, "the cycle repeats exactly");
            FaultPlatformBlock.State b = FaultPlatformBlock.stateAt(FaultPlatformBlock.Mode.CYCLE_B, t + cycle / 2);
            helper.assertTrue(a == b, "cycle B is cycle A half a cycle later");
            helper.assertTrue(FaultPlatformBlock.stateAt(FaultPlatformBlock.Mode.STABLE, t).solid(), "stable is always solid");
            switch (a) {
                case SOLID -> solid++;
                case FADING -> fading++;
                default -> off++;
            }
        }
        helper.assertTrue(solid == cycle * 6 / 10 && fading == cycle * 2 / 10 && off == cycle - solid - fading,
                "solid 60 %, fading 20 %, off 20 %: " + solid + "/" + fading + "/" + off);
        // A placed cycling platform follows the clock and has no collision while off.
        BlockPos p = new BlockPos(4, 2, 4);
        helper.setBlock(p, CorruptBlocks.FAULT_PLATFORM.get().defaultBlockState().setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.CYCLE_A));
        helper.runAfterDelay(cycle + 8, () -> {
            boolean[] seen = new boolean[2];
            ServerLevel level = helper.getLevel();
            BlockPos abs = helper.absolutePos(p);
            BlockState s = level.getBlockState(abs);
            FaultPlatformBlock.State expected = FaultPlatformBlock.stateAt(FaultPlatformBlock.Mode.CYCLE_A, level.getGameTime());
            helper.assertTrue(s.getValue(FaultPlatformBlock.STATE).solid() == expected.solid() || s.getValue(FaultPlatformBlock.STATE) == FaultPlatformBlock.State.FADING
                    || expected == FaultPlatformBlock.State.FADING, "the placed platform follows the clock: " + s + " vs " + expected);
            boolean empty = s.getCollisionShape(level, abs).isEmpty();
            helper.assertTrue(empty == !s.getValue(FaultPlatformBlock.STATE).solid(), "collision only while solid or fading");
            helper.setBlock(p, Blocks.AIR);
            helper.succeed();
        });
    }

    private static void stabilizer(GameTestHelper helper) {
        BlockState cyc = CorruptBlocks.FAULT_PLATFORM.get().defaultBlockState().setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.CYCLE_B)
                .setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.OFF);
        helper.setBlock(new BlockPos(2, 2, 2), cyc);
        helper.setBlock(new BlockPos(6, 3, 6), cyc);
        BlockState arena = CorruptBlocks.FAULT_PLATFORM.get().defaultBlockState().setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.ARENA_B)
                .setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.OFF);
        helper.setBlock(new BlockPos(4, 2, 7), arena);
        BlockPos st = new BlockPos(4, 1, 4);
        helper.setBlock(st, CorruptBlocks.FAULT_STABILIZER.get().defaultBlockState());
        int n = FaultStabilizerBlock.activate(helper.getLevel(), helper.absolutePos(st), helper.getBlockState(st));
        helper.assertTrue(n == 2, "two cycling platforms in reach, the arena one ignored: " + n);
        for (BlockPos p : List.of(new BlockPos(2, 2, 2), new BlockPos(6, 3, 6))) {
            BlockState s = helper.getBlockState(p);
            helper.assertTrue(s.getValue(FaultPlatformBlock.MODE) == FaultPlatformBlock.Mode.STABLE && s.getValue(FaultPlatformBlock.STATE).solid(), "stabilized: " + s);
        }
        helper.assertTrue(helper.getBlockState(new BlockPos(4, 2, 7)).getValue(FaultPlatformBlock.MODE) == FaultPlatformBlock.Mode.ARENA_B, "arena platforms are the boss's");
        helper.assertTrue(helper.getBlockState(st).getValue(FaultStabilizerBlock.ACTIVE), "the stabilizer shows it is active");
        for (BlockPos p : List.of(new BlockPos(2, 2, 2), new BlockPos(6, 3, 6), new BlockPos(4, 2, 7), st)) {
            helper.setBlock(p, Blocks.AIR);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ enemies
    private static void virusAttach(GameTestHelper helper) {
        Glitch host = helper.spawn(CorruptEntities.GLITCH.get(), 2, 2, 2);
        host.setNoAi(true);
        ParasiticVirus virus = helper.spawn(CorruptEntities.PARASITIC_VIRUS.get(), 2, 4, 3);
        helper.succeedWhen(() -> {
            helper.assertTrue(virus.host() == host, "the virus finds the Glitch and latches on");
            helper.assertTrue(host.infected(), "the host shows it is infected");
            Cow hitter = helper.spawn(EntityType.COW, 6, 2, 6);
            virus.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(hitter), 1.0F);
            helper.assertTrue(virus.host() == null && !virus.isPassenger(), "a hit frees the host");
            helper.assertTrue(virus.stun() > 0, "the virus is stunned on the ground");
            helper.assertFalse(host.infected(), "the host is no longer infected");
            virus.discard(); host.discard(); hitter.discard();
        });
    }

    private static void virusLimit(GameTestHelper helper) {
        int max = RevivalConfig.VIRUS_MAX_INFECTIONS.get();
        ServerLevel level = helper.getLevel();
        java.util.List<net.minecraft.world.entity.Entity> made = new java.util.ArrayList<>();
        for (int i = 0; i < max; i++) {
            Glitch g = helper.spawn(CorruptEntities.GLITCH.get(), 1 + i * 2, 2, 1);
            g.setNoAi(true);
            ParasiticVirus v = helper.spawn(CorruptEntities.PARASITIC_VIRUS.get(), 1 + i * 2, 5, 1);
            helper.assertTrue(v.startRiding(g, true, true), "infection " + i);
            made.add(g); made.add(v);
        }
        helper.assertTrue(CorruptedSector.infectionsNear(level, helper.absolutePos(new BlockPos(4, 2, 4))) == max, "infections counted");
        Glitch free = helper.spawn(CorruptEntities.GLITCH.get(), 6, 2, 7);
        free.setNoAi(true);
        ParasiticVirus extra = helper.spawn(CorruptEntities.PARASITIC_VIRUS.get(), 6, 4, 6);
        made.add(free); made.add(extra);
        helper.runAfterDelay(100, () -> {
            helper.assertFalse(free.infected(), "at the limit no further host is taken");
            made.forEach(net.minecraft.world.entity.Entity::discard);
            helper.succeed();
        });
    }

    private static void glitchBlink(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Glitch glitch = helper.spawn(CorruptEntities.GLITCH.get(), 1, 2, 1);
        glitch.setNoAi(true);
        Cow target = helper.spawn(EntityType.COW, 5, 2, 5);
        target.setNoAi(true);
        int range = RevivalConfig.GLITCH_BLINK_RANGE.get();
        for (int i = 0; i < 20; i++) {
            Vec3 spot = glitch.pickDestination(level, target);
            if (spot != null) {
                BlockPos feet = BlockPos.containing(spot);
                helper.assertTrue(Glitch.standable(level, feet), "lands on solid floor with room: " + feet);
                helper.assertTrue(spot.distanceTo(glitch.position()) <= range + 0.01, "within the shift range");
                helper.assertTrue(spot.distanceTo(target.position()) <= 3.5, "beside the target");
            }
        }
        // Boxed in: a ceiling right over the target's area leaves no room for a 2.3-block body.
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 3, z), Blocks.GLASS);
            }
        }
        for (int i = 0; i < 10; i++) {
            helper.assertTrue(glitch.pickDestination(level, target) == null, "no shift where there is no room to stand");
        }
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 3, z), Blocks.AIR);
            }
        }
        helper.assertTrue(Glitch.blinkCooldown(true) < Glitch.blinkCooldown(false), "an infected Glitch shifts more often");
        glitch.discard(); target.discard();
        helper.succeed();
    }

    private static void duplicator(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Duplicator original = helper.spawn(CorruptEntities.DUPLICATOR.get(), 4, 3, 4);
        original.setNoAi(true);
        int max = RevivalConfig.DUPLICATOR_MAX_COPIES.get();
        for (int i = 0; i < max; i++) {
            helper.assertTrue(original.project(level) != null, "copy " + i);
        }
        List<Duplicator> copies = original.copies(level);
        helper.assertTrue(copies.size() == max, "copies: " + copies.size());
        for (Duplicator c : copies) {
            helper.assertTrue(c.isCopy() && c.getMaxHealth() == Duplicator.COPY_HEALTH, "copies are fragile");
            helper.assertTrue(c.project(level) == null, "copies never copy");
        }
        helper.assertTrue(original.project(level) == null && original.copies(level).size() == max, "no copy past the limit");
        original.kill(level);
        helper.runAfterDelay(5, () -> {
            for (Duplicator c : copies) {
                helper.assertTrue(c.isRemoved(), "killing the original dissolves the copies");
            }
            helper.succeed();
        });
    }

    private static void archiveRules(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(HungryArchive.absorbable(new Arrow(EntityType.ARROW, level)), "arrows are absorbed");
        helper.assertFalse(HungryArchive.absorbable(new ThrownTrident(EntityType.TRIDENT, level)), "tridents are never absorbed");
        helper.assertFalse(HungryArchive.absorbable(new ItemEntity(level, 0, 0, 0, new ItemStack(Items.STONE))), "items are never absorbed");
        HungryArchive archive = helper.spawn(CorruptEntities.HUNGRY_ARCHIVE.get(), 4, 3, 4);
        helper.assertTrue(archive.boltCount() >= 1 && archive.boltCount() <= RevivalConfig.HUNGRY_ARCHIVE_MAX_BOLTS.get(), "bolt count within its cap");
        archive.discard();
        helper.succeed();
    }

    private static void sentinel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        QuarantineSentinel s = helper.spawn(CorruptEntities.QUARANTINE_SENTINEL.get(), 1, 2, 4);
        s.setNoAi(true);
        Cow target = helper.spawn(EntityType.COW, 7, 2, 4);
        target.setNoAi(true);
        int placed = s.raiseBarrier(level, target);
        helper.assertTrue(placed > 0 && s.barrierUp(), "the barrier goes up: " + placed);
        int fields = 0;
        for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 1, 0)), helper.absolutePos(new BlockPos(8, 4, 8)))) {
            if (level.getBlockState(p).is(CorruptBlocks.QUARANTINE_FIELD.get())) {
                fields++;
            }
        }
        helper.assertTrue(fields == placed, "fields placed between them: " + fields);
        helper.assertTrue(s.hostileToPlayers(), "a watching sentinel is hostile");
        helper.assertTrue(s.calm(), "a local repair stands it down");
        helper.assertFalse(s.calm(), "only once");
        helper.assertTrue(s.isCalm() && s.sentinelState() == QuarantineSentinel.STABLE && !s.hostileToPlayers(), "calm: stable state, no longer hostile");
        helper.assertFalse(s.barrierUp(), "standing down lowers the barrier");
        // The fields clear themselves.
        helper.runAfterDelay(RevivalConfig.SENTINEL_BARRIER_TICKS.get() + 30, () -> {
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 1, 0)), helper.absolutePos(new BlockPos(8, 4, 8)))) {
                helper.assertFalse(level.getBlockState(p).is(CorruptBlocks.QUARANTINE_FIELD.get()), "the barrier fades: " + p);
            }
            s.discard(); target.discard();
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ systems
    private static void stationsOpenGate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos gate = new BlockPos(4, 1, 4);
        helper.setBlock(gate, CorruptBlocks.QUARANTINE_GATE.get().defaultBlockState().setValue(QuarantineGateBlock.FACING, Direction.NORTH));
        helper.setBlock(new BlockPos(4, 1, 3), barrierClosed());
        BlockPos[] stations = {new BlockPos(1, 1, 7), new BlockPos(4, 1, 7), new BlockPos(7, 1, 7)};
        QuarantineSentinel guard = helper.spawn(CorruptEntities.QUARANTINE_SENTINEL.get(), 1, 2, 1);
        guard.setNoAi(true);
        for (BlockPos p : stations) {
            helper.setBlock(p, CorruptBlocks.RESTORATION_STATION.get().defaultBlockState().setValue(RestorationStationBlock.GUARDED, true));
        }
        for (int i = 0; i < 3; i++) {
            BlockPos abs = helper.absolutePos(stations[i]);
            int calmed = RestorationStationBlock.restore(level, abs, level.getBlockState(abs));
            if (i == 0) {
                helper.assertTrue(calmed == 1 && guard.isCalm(), "the first repair calms the sentinel nearby");
            }
            BlockState g = helper.getBlockState(gate);
            helper.assertTrue(g.getValue(QuarantineGateBlock.RESTORED) == i + 1, "the gate counts " + (i + 1) + ": " + g);
            helper.assertTrue(g.getValue(QuarantineGateBlock.OPEN) == (i == 2), "opens only at three");
        }
        helper.assertTrue(open(helper, new BlockPos(4, 1, 3)), "the door barrier opens");
        guard.discard();
        for (BlockPos p : stations) {
            helper.setBlock(p, Blocks.AIR);
        }
        helper.setBlock(gate, Blocks.AIR);
        helper.setBlock(new BlockPos(4, 1, 3), Blocks.AIR);
        helper.succeed();
    }

    private static void archivePanel(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 1.5)));
        BlockPos panel = new BlockPos(4, 1, 4);
        helper.setBlock(panel, CorruptBlocks.ARCHIVE_PANEL.get().defaultBlockState());
        helper.setBlock(new BlockPos(2, 1, 6), barrierClosed());
        helper.setBlock(new BlockPos(6, 2, 6), barrierClosed());
        ArchivePanelBlock.complete(helper.getLevel(), helper.absolutePos(panel), player);
        helper.assertTrue(open(helper, new BlockPos(2, 1, 6)) && open(helper, new BlockPos(6, 2, 6)), "the vault and exit open");
        helper.getLevel().getServer().getPlayerList().remove(player);
        for (BlockPos p : List.of(panel, new BlockPos(2, 1, 6), new BlockPos(6, 2, 6))) {
            helper.setBlock(p, Blocks.AIR);
        }
        helper.succeed();
    }

    private static void relay(GameTestHelper helper) {
        BlockPos relay = new BlockPos(4, 3, 4);
        helper.setBlock(relay, CorruptBlocks.SPIRE_RELAY.get().defaultBlockState());
        helper.setBlock(new BlockPos(1, 1, 1), barrierClosed());
        helper.setBlock(new BlockPos(7, 4, 7), barrierClosed());
        // An Aero Light Barrier is not part of the quarantine and stays closed.
        helper.setBlock(new BlockPos(4, 1, 7), AeroBlocks.AERO_BARRIER.get().defaultBlockState().setValue(AeroBarrierBlock.OPEN, false));
        int n = SpireRelayBlock.activate(helper.getLevel(), helper.absolutePos(relay), helper.getBlockState(relay));
        helper.assertTrue(n == 2 && open(helper, new BlockPos(1, 1, 1)) && open(helper, new BlockPos(7, 4, 7)), "both quarantine barriers open: " + n);
        helper.assertFalse(helper.getBlockState(new BlockPos(4, 1, 7)).getValue(AeroBarrierBlock.OPEN), "other barriers are left alone");
        helper.assertTrue(helper.getBlockState(relay).getValue(SpireRelayBlock.USED), "the relay is used");
        for (BlockPos p : List.of(relay, new BlockPos(1, 1, 1), new BlockPos(7, 4, 7), new BlockPos(4, 1, 7))) {
            helper.setBlock(p, Blocks.AIR);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ the Administrator
    private static Administrator boss(GameTestHelper helper, BlockPos consoleRel) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(consoleRel, CorruptBlocks.ADMIN_CONSOLE.get().defaultBlockState().setValue(AdminConsoleBlock.FACING, Direction.NORTH));
        BlockPos abs = helper.absolutePos(consoleRel);
        Administrator boss = AdminConsoleBlock.start(level, abs, level.getBlockState(abs));
        helper.assertTrue(boss != null, "the console assembles the Administrator");
        helper.assertTrue(level.getBlockState(abs).getValue(AdminConsoleBlock.STATUS) == AdminConsoleBlock.Status.ACTIVE, "console active");
        helper.assertTrue(boss.arenaCenter().equals(abs.relative(Direction.SOUTH, AdminConsoleBlock.CENTER_DISTANCE)), "arena middle behind the console");
        boss.setNoAi(true);
        return boss;
    }

    private static void administratorCommands(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Console at z -7 (outside the platform), arena middle at (4, 1, 4).
        Administrator boss = boss(helper, new BlockPos(4, 1, -7));
        BlockPos c = boss.arenaCenter();
        Cow inLine = helper.spawn(EntityType.COW, 4, 1, 4);
        Cow aside = helper.spawn(EntityType.COW, 4, 1, 8);
        inLine.setNoAi(true); aside.setNoAi(true);
        boss.warnSweep(inLine, true);
        helper.assertTrue(boss.warnedStrips() == 1, "one strip warned");
        float before = aside.getHealth();
        int hit = boss.fireSweep(level);
        helper.assertTrue(hit == 1, "only the creature in the warned strip is hit: " + hit);
        helper.assertTrue(aside.getHealth() == before, "out of the strip: unharmed");
        // Reorganization: warned first, then swapped.
        BlockState a = CorruptBlocks.FAULT_PLATFORM.get().defaultBlockState().setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.ARENA_A);
        BlockState b = CorruptBlocks.FAULT_PLATFORM.get().defaultBlockState().setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.ARENA_B)
                .setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.OFF);
        helper.setBlock(new BlockPos(1, 0, 1), a);
        helper.setBlock(new BlockPos(7, 0, 1), b);
        boss.beginReorganize(level);
        helper.assertTrue(helper.getBlockState(new BlockPos(1, 0, 1)).getValue(FaultPlatformBlock.STATE) == FaultPlatformBlock.State.FADING, "a solid one warns by fading");
        helper.assertTrue(helper.getBlockState(new BlockPos(7, 0, 1)).getValue(FaultPlatformBlock.STATE) == FaultPlatformBlock.State.INCOMING, "a missing one shows its outline");
        helper.assertTrue(boss.finishReorganize(level) == 2, "both swap");
        helper.assertTrue(helper.getBlockState(new BlockPos(1, 0, 1)).getValue(FaultPlatformBlock.STATE) == FaultPlatformBlock.State.OFF
                && helper.getBlockState(new BlockPos(7, 0, 1)).getValue(FaultPlatformBlock.STATE) == FaultPlatformBlock.State.SOLID, "swapped");
        // Summons stay within the limit.
        int max = RevivalConfig.ADMINISTRATOR_MAX_SENTINELS.get();
        for (int i = 0; i < max + 3; i++) {
            boss.summonOne(level);
        }
        helper.assertTrue(boss.summoned(level).size() <= max, "summoned sentinels within the limit: " + boss.summoned(level).size());
        boss.summoned(level).forEach(net.minecraft.world.entity.Entity::discard);
        boss.discard(); inLine.discard(); aside.discard();
        for (BlockPos p : List.of(new BlockPos(1, 0, 1), new BlockPos(7, 0, 1))) {
            helper.setBlock(p, Blocks.SMOOTH_STONE);
        }
        helper.setBlock(new BlockPos(4, 1, -7), Blocks.AIR);
        helper.succeed();
    }

    private static void administratorDefeat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Administrator boss = boss(helper, new BlockPos(4, 1, -7));
        helper.setBlock(new BlockPos(1, 1, 7), barrierClosed());
        BlockState b = CorruptBlocks.FAULT_PLATFORM.get().defaultBlockState().setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.ARENA_B)
                .setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.OFF);
        helper.setBlock(new BlockPos(7, 0, 7), b);
        QuarantineSentinel s = boss.summonOne(level);
        float hp = boss.getHealth();
        boss.hurtServer(level, level.damageSources().generic(), 10.0F);
        helper.assertTrue(hp - boss.getHealth() < 10.0F, "plates closed: most of the hit is taken by the plates");
        boss.kill(level);
        helper.runAfterDelay(Administrator.DEATH_TICKS + 10, () -> {
            helper.assertTrue(boss.isRemoved(), "the core shuts down");
            helper.assertTrue(helper.getBlockState(new BlockPos(4, 1, -7)).getValue(AdminConsoleBlock.STATUS) == AdminConsoleBlock.Status.MAINTENANCE, "console in maintenance");
            helper.assertTrue(open(helper, new BlockPos(1, 1, 7)), "the spire's barriers open");
            BlockState p = helper.getBlockState(new BlockPos(7, 0, 7));
            helper.assertTrue(p.getValue(FaultPlatformBlock.MODE) == FaultPlatformBlock.Mode.STABLE && p.getValue(FaultPlatformBlock.STATE).solid(), "arena platforms settle");
            if (s != null) {
                helper.assertTrue(s.isCalm(), "summoned sentinels stand down");
                s.discard();
            }
            helper.setBlock(new BlockPos(7, 0, 7), Blocks.SMOOTH_STONE);
            helper.setBlock(new BlockPos(1, 1, 7), Blocks.AIR);
            helper.setBlock(new BlockPos(4, 1, -7), Blocks.AIR);
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ worldgen and data
    private static void features(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(0, 120, -200));
        // A flat field of corrupted turf to build on.
        for (int x = -24; x <= 24; x++) {
            for (int z = -24; z <= 24; z++) {
                level.setBlock(base.offset(x, -1, z), CorruptBlocks.CORRUPTED_TURF.get().defaultBlockState(), 2);
            }
        }
        RandomSource random = RandomSource.create(6);
        var gen = level.getChunkSource().getGenerator();
        Map<String, Integer> placed = new LinkedHashMap<>();
        for (var f : List.of(CorruptFeatures.FLOATING_FRAGMENTS.get(), CorruptFeatures.ECHO_TREES.get(), CorruptFeatures.GRID_PATCH.get(), CorruptFeatures.BROKEN_WATERWAY.get())) {
            int ok = 0;
            for (int i = 0; i < 4; i++) {
                if (f.place(NoneFeatureConfiguration.INSTANCE, level, gen, random, base.offset(-12 + i * 8, 0, -12 + i * 8))) {
                    ok++;
                }
            }
            placed.put(f.toString(), ok);
        }
        int logs = 0, grid = 0, frozen = 0, fragments = 0;
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-24, -2, -24), base.offset(24, 24, 24))) {
            BlockState s = level.getBlockState(p);
            if (s.is(CorruptBlocks.CORRUPTED_LOG.get())) logs++;
            if (s.is(CorruptBlocks.FAULT_GRID.get())) grid++;
            if (s.is(CorruptBlocks.FROZEN_CURRENT.get())) frozen++;
            if (p.getY() > base.getY() + 3 && (s.is(CorruptBlocks.CORRUPTED_TURF.get()) || s.is(CorruptBlocks.CORRUPTED_TILE.get()))) fragments++;
        }
        helper.assertTrue(logs >= 8, "repeated trees: " + logs + " " + placed);
        helper.assertTrue(grid >= 6, "grid patches and fragment undersides: " + grid);
        helper.assertTrue(frozen >= 4, "a frozen fountain: " + frozen + " " + placed);
        helper.assertTrue(fragments >= 4, "floating fragments: " + fragments);
        helper.succeed();
    }

    private static void templates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        String[] names = {"fragmented_archive", "quarantine_spire"};
        BlockPos[] spots = {helper.absolutePos(new BlockPos(0, 120, 200)), helper.absolutePos(new BlockPos(40, 120, 200))};
        for (int i = 0; i < names.length; i++) {
            RevivalGameTests.placeTemplate(helper, names[i], spots[i]);
        }
        AABB[] boxes = new AABB[names.length];
        helper.runAfterDelay(40, () -> {
            for (int i = 0; i < names.length; i++) {
                BlockPos where = spots[i];
                var size = level.getStructureManager().get(CrazyAlloyRevival.id(names[i])).orElseThrow().getSize();
                Map<String, Integer> n = new LinkedHashMap<>();
                BlockPos console = null;
                for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                    BlockState s = level.getBlockState(p);
                    if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c && c.getLootTable() != null) {
                        n.merge("loot", 1, Integer::sum);
                    }
                    if (s.is(CorruptBlocks.ARCHIVE_PANEL.get())) n.merge("panel", 1, Integer::sum);
                    if (s.is(CorruptBlocks.QUARANTINE_BARRIER.get())) n.merge("barrier", 1, Integer::sum);
                    if (s.is(CorruptBlocks.FAULT_PLATFORM.get())) n.merge("platform_" + s.getValue(FaultPlatformBlock.MODE).getSerializedName(), 1, Integer::sum);
                    if (s.is(CorruptBlocks.FAULT_STABILIZER.get())) n.merge("stabilizer", 1, Integer::sum);
                    if (s.is(CorruptBlocks.RESTORATION_STATION.get())) n.merge("station", 1, Integer::sum);
                    if (s.is(CorruptBlocks.QUARANTINE_GATE.get())) n.merge("gate", 1, Integer::sum);
                    if (s.is(CorruptBlocks.SPIRE_RELAY.get())) n.merge("relay", 1, Integer::sum);
                    if (s.is(AeroBlocks.TRANSIT_PAD.get())) n.merge("pad_" + s.getValue(TransitPadBlock.MODE).getSerializedName(), 1, Integer::sum);
                    if (s.is(CorruptBlocks.ADMIN_CONSOLE.get())) {
                        n.merge("console", 1, Integer::sum);
                        console = p.immutable();
                    }
                }
                List<net.minecraft.world.entity.Entity> mobs = level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,
                        new AABB(where).expandTowards(size.getX(), size.getY(), size.getZ()), e -> CorruptedSector.isCorruptedCreature(e));
                String seen = names[i] + " " + n + " mobs " + mobs.size();
                if (i == 0) {
                    helper.assertTrue(n.getOrDefault("panel", 0) == 1 && n.getOrDefault("loot", 0) == 4, "panel, three caches and a vault: " + seen);
                    helper.assertTrue(n.getOrDefault("barrier", 0) >= 6 && n.getOrDefault("stabilizer", 0) == 1 && n.getOrDefault("platform_cycle_a", 0) == 1, seen);
                } else {
                    helper.assertTrue(n.getOrDefault("station", 0) == 3 && n.getOrDefault("gate", 0) == 1 && n.getOrDefault("relay", 0) == 1, seen);
                    helper.assertTrue(n.getOrDefault("console", 0) == 1 && n.getOrDefault("pad_up", 0) == 2 && n.getOrDefault("pad_down", 0) == 2, seen);
                    helper.assertTrue(n.getOrDefault("platform_arena_a", 0) >= 30 && n.getOrDefault("platform_arena_b", 0) >= 30, seen);
                    helper.assertTrue(n.getOrDefault("stabilizer", 0) == 4 && n.getOrDefault("loot", 0) == 2, seen);
                    BlockState cs = level.getBlockState(console);
                    BlockPos center = AdminConsoleBlock.arenaCenter(console, cs);
                    helper.assertTrue(center.equals(where.offset(20, 42, 20)), "the console faces the arena middle: " + center.subtract(where));
                    helper.assertTrue(level.getBlockState(center.below()).isFaceSturdy(level, center.below(), Direction.UP), "the arena middle is solid floor");
                    // Shortcut: the prep room pad finds the ground floor pad, and the exit pad finds the plaza pad.
                    var down = TransitPadBlock.findTarget(level, where.offset(24, 33, 20), TransitPadBlock.Mode.DOWN);
                    helper.assertTrue(down.isPresent() && down.get().equals(where.offset(24, 1, 20)), "shortcut pads pair up: " + down);
                    var exit = TransitPadBlock.findTarget(level, where.offset(20, 41, 31), TransitPadBlock.Mode.DOWN);
                    helper.assertTrue(exit.isPresent() && exit.get().equals(where.offset(20, 1, 31)), "exit pads pair up: " + exit);
                }
                boxes[i] = new AABB(where).expandTowards(size.getX(), size.getY(), size.getZ());
            }
            // Entities of large templates arrive late: poll for them.
            helper.succeedWhen(() -> {
                for (int i = 0; i < names.length; i++) {
                    List<net.minecraft.world.entity.Entity> mobs = level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, boxes[i], CorruptedGameTests::guard);
                    helper.assertTrue(mobs.size() == 3, names[i] + ": three guards placed, saw " + mobs.size());
                }
                for (AABB box : boxes) {
                    level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, box, CorruptedGameTests::guard).forEach(net.minecraft.world.entity.Entity::discard);
                }
            });
        });
    }

    private static boolean guard(net.minecraft.world.entity.Entity e) {
        return CorruptedSector.isCorruptedCreature(e) || e instanceof QuarantineSentinel;
    }

    private static void registry(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.get(CorruptedSector.BIOME).isPresent(), "the Corrupted Sector biome is registered");
        var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (String s : List.of("fragmented_archive", "quarantine_spire", "corrupted_ruin")) {
            helper.assertTrue(structures.get(ResourceKey.create(Registries.STRUCTURE, CrazyAlloyRevival.id(s))).isPresent(), "structure " + s);
        }
        var recipes = level.getServer().getRecipeManager();
        for (String r : List.of("stable_core", "interface_alloy_casing", "distortion_module", "fault_stabilizer", "corrupted_tile")) {
            helper.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id(r))).isPresent(), "recipe " + r);
        }
        helper.assertTrue(CorruptItems.TAB_ORDER.size() >= 30, "items in the Tech tab: " + CorruptItems.TAB_ORDER.size());
        helper.assertTrue(CorruptBlocks.CORRUPTED_TURF.get().defaultBlockState().is(net.minecraft.tags.BlockTags.SUPPORTS_VEGETATION), "plants grow on the turf");
        helper.succeed();
    }
}
