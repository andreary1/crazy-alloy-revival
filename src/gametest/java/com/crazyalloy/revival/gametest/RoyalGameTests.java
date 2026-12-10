package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.CloudFighter;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.royal.CloudKing;
import com.crazyalloy.revival.royal.CloudMass;
import com.crazyalloy.revival.royal.RoyalCloudScepterItem;
import com.crazyalloy.revival.royal.RoyalEntities;
import com.crazyalloy.revival.royal.RoyalGiant;
import com.crazyalloy.revival.royal.RoyalItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Game tests for 1.0.0 part 7, the Cloud King: he waits on his throne until a visitor crosses in front of it; the
 * scepter slam hits only its marked circle, the stomp's wave stops at its limit and misses a creature in the air, the
 * sweep spares the space at his feet and behind him, a cloud mass bursts into mist without breaking blocks, the
 * summon respects the guard limit and the court cannot hurt him; his defeat leaves the crown and the scepter in the
 * middle of the hall. The Royal Cloud Scepter's wave (arc, charge, cooldown, durability, no block damage), the Royal
 * Giant's telegraphed blow, the castle template and the registries. Each test builds its own stone floor high above
 * the test area. The Cloud Dimension itself is checked on a dedicated server.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class RoyalGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();
    private static final int Y = 70;

    static {
        SOLO.put("cloud_king_waits_seated_until_a_visitor_crosses_in_front", RoyalGameTests::kingWakes);
        SOLO.put("cloud_king_slam_hits_only_the_marked_circle", RoyalGameTests::slam);
        SOLO.put("cloud_king_stomp_wave_stops_at_its_limit_and_misses_the_air", RoyalGameTests::stomp);
        SOLO.put("cloud_king_sweep_spares_his_feet_and_his_back", RoyalGameTests::sweep);
        SOLO.put("cloud_mass_bursts_into_mist_without_breaking_blocks", RoyalGameTests::cloudMass);
        SOLO.put("cloud_king_summon_respects_the_guard_limit", RoyalGameTests::summon);
        SOLO.put("cloud_king_defeat_leaves_the_treasure_in_the_hall", RoyalGameTests::defeat);
        SOLO.put("royal_cloud_scepter_wave_arc_cooldown_and_durability", RoyalGameTests::scepter);
        SOLO.put("royal_giant_winds_up_before_it_strikes", RoyalGameTests::royalGiant);
        SOLO.put("cloud_king_castle_template_contents", RoyalGameTests::castle);
        SOLO.put("royal_registry_recipes_loot_and_tab", RoyalGameTests::registry);
    }

    private RoyalGameTests() {}

    private static ResourceKey<Consumer<GameTestHelper>> functionKey(String name) {
        return ResourceKey.create(Registries.TEST_FUNCTION, CrazyAlloyRevival.id(name));
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> SOLO.forEach((name, fn) -> helper.register(CrazyAlloyRevival.id(name), fn)));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("royal_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 900, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    // ------------------------------------------------------------------ helpers
    /** A square stone floor (top at relative y {@link #Y}) of half-size {@code r} round (4, 4), with air above it. */
    private static void floor(GameTestHelper helper, int r) {
        ServerLevel level = helper.getLevel();
        level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        BlockPos c = helper.absolutePos(new BlockPos(4, Y, 4));
        for (int cx = (c.getX() - r) >> 4; cx <= (c.getX() + r) >> 4; cx++) {
            for (int cz = (c.getZ() - r) >> 4; cz <= (c.getZ() + r) >> 4; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                level.setBlock(c.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int y = 0; y < 9; y++) {
                    level.setBlock(c.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static Vec3 at(GameTestHelper helper, double x, double y, double z) {
        return helper.absoluteVec(new Vec3(x, y, z));
    }

    /** The King at (4.5, 4.5) facing north (smaller z is "in front"); his throne is where he stands. */
    private static CloudKing king(GameTestHelper helper, boolean ai) {
        CloudKing king = helper.spawn(RoyalEntities.CLOUD_KING.get(), new Vec3(4.5, Y, 4.5));
        Vec3 p = at(helper, 4.5, Y, 4.5);
        king.snapTo(p.x, p.y, p.z, 180.0F, 0.0F);
        king.yBodyRot = 180.0F;
        king.yHeadRot = 180.0F;
        king.setHome(king.blockPosition(), 180.0F);
        king.setNoAi(!ai);
        return king;
    }

    /** A cow that stays where it is put (its AI runs, so it lands and stands, but it has no speed). */
    private static Cow still(GameTestHelper helper, double x, double y, double z) {
        Cow cow = helper.spawn(EntityType.COW, new Vec3(x, y, z));
        cow.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
        return cow;
    }

    private static boolean hurt(Cow cow) {
        return cow.isDeadOrDying() || cow.getHealth() < cow.getMaxHealth();
    }

    private static boolean whole(Cow cow) {
        return cow.isAlive() && cow.getHealth() >= cow.getMaxHealth();
    }

    private static Map<BlockPos, BlockState> snapshot(ServerLevel level, BlockPos a, BlockPos b) {
        Map<BlockPos, BlockState> m = new HashMap<>();
        for (BlockPos p : BlockPos.betweenClosed(a, b)) {
            m.put(p.immutable(), level.getBlockState(p));
        }
        return m;
    }

    private static boolean unchanged(ServerLevel level, Map<BlockPos, BlockState> before) {
        return before.entrySet().stream().allMatch(e -> level.getBlockState(e.getKey()) == e.getValue());
    }

    private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    // ------------------------------------------------------------------ the King
    private static void kingWakes(GameTestHelper helper) {
        floor(helper, 16);
        CloudKing king = king(helper, true);
        Vec3 start = king.position();
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        Vec3 behind = at(helper, 4.5, Y, 10.5);
        player.snapTo(behind.x, behind.y, behind.z, 0.0F, 0.0F);
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(king.seated(), "a visitor behind the throne does not wake him");
            Vec3 far = at(helper, 4.5, Y, -9.5);           // in front, 14 blocks away (wake radius 12)
            player.snapTo(far.x, far.y, far.z, 180.0F, 0.0F);
        });
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(king.seated(), "a visitor in front but beyond the wake radius does not wake him");
            helper.assertTrue(king.position().distanceTo(start) < 0.1, "seated, he does not move");
            Vec3 near = at(helper, 4.5, Y, -3.5);          // crossing the area in front of the throne
            player.snapTo(near.x, near.y, near.z, 180.0F, 0.0F);
        });
        helper.runAfterDelay(70, () -> helper.assertTrue(king.state() == CloudKing.RISING, "the visitor in front makes him rise: " + king.state()));
        helper.runAfterDelay(80, () -> {
            float hp = king.getHealth();
            king.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 5.0F);
            helper.assertTrue(king.getHealth() == hp, "nothing hurts him while he rises");
        });
        helper.runAfterDelay(70 + CloudKing.RISE_TICKS + 10, () -> {
            helper.assertTrue(king.state() == CloudKing.FIGHT, "after rising he fights: " + king.state());
            removePlayer(helper, player);
            king.discard();
            helper.succeed();
        });
    }

    private static void slam(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper, 10);
        CloudKing king = king(helper, false);
        Cow inCircle = still(helper, 4.5, Y, 0.5);      // 4 in front
        Cow aside = still(helper, 8.5, Y, 0.5);         // 4 to the side of the circle
        Cow behind = still(helper, 4.5, Y, 8.5);
        helper.runAfterDelay(5, () -> {
            king.startMove(level, CloudKing.SLAM, inCircle);
            Vec3 lp = king.lockedPoint();
            helper.assertTrue(Math.hypot(lp.x - inCircle.getX(), lp.z - inCircle.getZ()) < 0.5, "the slam locks on the target's spot: " + lp);
            BlockPos c = BlockPos.containing(lp);
            Map<BlockPos, BlockState> before = snapshot(level, c.offset(-3, -1, -3), c.offset(3, 2, 3));
            int hit = king.slamImpact(level);
            helper.assertTrue(hit == 1 && hurt(inCircle), "the creature inside the circle is hit: " + hit);
            helper.assertTrue(whole(aside) && whole(behind), "nothing outside the circle is hit");
            helper.assertTrue(unchanged(level, before), "the slam breaks no blocks");
            List.of(inCircle, aside, behind, king).forEach(Entity::discard);
            helper.succeed();
        });
    }

    private static void stomp(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper, 12);
        CloudKing king = king(helper, false);
        Cow near = still(helper, 4.5, Y, 1.5);          // 3 in front, on the ground
        Cow far = still(helper, 4.5, Y, 12.5);          // 8 behind: past the wave's limit
        Cow inAir = still(helper, 8.5, Y + 1.6, 4.5);    // 4 to the side, in the air
        inAir.setNoGravity(true);
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(near.onGround() && !inAir.onGround(), "one cow stands, one floats");
            helper.assertTrue(CloudKing.stompRadiusAt(CloudKing.STOMP_WAVE) == CloudKing.STOMP_RADIUS, "the wave stops at its limit");
            king.startMove(level, CloudKing.STOMP, near);
            int hits = 0;
            for (int t = 0; t <= CloudKing.STOMP_WAVE; t++) {
                hits += king.stompWave(level, t);
            }
            helper.assertTrue(hurt(near) && hits == 1, "the wave hits the creature on the ground within reach: " + hits);
            helper.assertTrue(whole(far), "beyond the limit nothing is hit");
            helper.assertTrue(whole(inAir), "a creature in the air (jumping) is missed");
            List.of(near, far, inAir, king).forEach(Entity::discard);
            helper.succeed();
        });
    }

    private static void sweep(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper, 10);
        CloudKing king = king(helper, false);
        Cow front = still(helper, 4.5, Y, -0.5);        // 5 in front
        Cow feet = still(helper, 4.5, Y, 2.7);          // 1.8 in front: inside the safe space by his body
        Cow back = still(helper, 4.5, Y, 9.5);          // 5 behind
        Cow side = still(helper, 9.5, Y, 4.5);          // 5 to his side (90 degrees)
        helper.runAfterDelay(5, () -> {
            king.startMove(level, CloudKing.SWEEP, front);
            Vec3 o = king.position();
            float yaw = king.lockedYaw();
            helper.assertTrue(CloudKing.inSweep(o, yaw, front.position()) && !CloudKing.inSweep(o, yaw, feet.position())
                    && !CloudKing.inSweep(o, yaw, back.position()) && !CloudKing.inSweep(o, yaw, side.position()), "the arc in front only");
            int hit = king.sweepImpact(level);
            helper.assertTrue(hit == 1 && hurt(front), "the creature in the arc is hit: " + hit);
            helper.assertTrue(whole(feet) && whole(back) && whole(side), "near his body, behind and beside him is safe");
            List.of(front, feet, back, side, king).forEach(Entity::discard);
            helper.succeed();
        });
    }

    private static void cloudMass(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper, 14);
        CloudKing king = king(helper, false);
        Cow target = still(helper, 4.5, Y, -3.5);       // 8 in front
        BlockPos c = BlockPos.containing(at(helper, 4.5, Y, -3.5));
        Map<BlockPos, BlockState> before = new HashMap<>();
        CloudMass[] mass = new CloudMass[1];
        helper.runAfterDelay(5, () -> {
            before.putAll(snapshot(level, c.offset(-4, -1, -4), c.offset(4, 3, 4)));
            mass[0] = king.throwMass(level, target.position());
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(mass[0] != null && mass[0].isRemoved(), "the cloud mass has landed");
            helper.assertTrue(hurt(target), "the burst hurt the creature where it landed");
            List<AreaEffectCloud> mist = level.getEntitiesOfClass(AreaEffectCloud.class, new AABB(c).inflate(4));
            helper.assertTrue(!mist.isEmpty(), "it leaves a mist behind");
            helper.assertTrue(unchanged(level, before), "the burst breaks no blocks");
            mist.forEach(Entity::discard);
            target.discard();
            king.discard();
        });
    }

    private static void summon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper, 16);
        CloudKing king = king(helper, false);
        int max = RevivalConfig.CLOUD_KING_MAX_GUARDS.get();
        int first = king.summonGuards(level, null);
        List<CloudFighter> guards = king.guards(level);
        helper.assertTrue(first == Math.min(2, max) && guards.size() == first, "two guards come (limit " + max + "): " + first + " / " + guards.size());
        Vec3 hall = king.hallCenter();
        for (CloudFighter g : guards) {
            helper.assertTrue(Math.abs(g.getZ() - hall.z) < 1.5 && Math.abs(Math.abs(g.getX() - hall.x) - 12.0) < 1.5,
                    "guards come in from the side passages, 12 blocks either side of the hall's middle: " + g.position().subtract(hall));
        }
        int second = king.summonGuards(level, null);
        helper.assertTrue(king.guards(level).size() <= max && (max > 2 || second == 0), "never more guards than the limit: " + second);
        if (!guards.isEmpty()) {
            float hp = king.getHealth();
            king.hurtServer(level, level.damageSources().mobAttack(guards.get(0)), 6.0F);
            helper.assertTrue(king.getHealth() == hp, "his court cannot hurt him");
        }
        king.guards(level).forEach(Entity::discard);
        king.discard();
        helper.succeed();
    }

    private static void defeat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper, 14);
        CloudKing king = king(helper, false);
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        Vec3 behind = at(helper, 4.5, Y, 13.5);
        player.snapTo(behind.x, behind.y, behind.z, 180.0F, 0.0F);
        Vec3 hall = king.hallCenter();
        king.hurtServer(level, level.damageSources().playerAttack(player), 5000.0F);
        helper.assertTrue(king.isDeadOrDying(), "the King falls");
        helper.runAfterDelay(CloudKing.DEATH_TICKS + 10, () -> {
            helper.assertTrue(king.isRemoved(), "he fades away");
            List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(hall, hall).inflate(1.5, 2.0, 1.5));
            boolean scepter = items.stream().anyMatch(i -> i.getItem().is(RoyalItems.ROYAL_CLOUD_SCEPTER.get()));
            boolean crown = items.stream().anyMatch(i -> i.getItem().is(RoyalItems.CLOUD_KING_CROWN.get()));
            boolean stone = items.stream().anyMatch(i -> i.getItem().is(RoyalItems.CONDENSED_CLOUD_STONE.get()));
            helper.assertTrue(scepter && crown && stone, "scepter, crown and stone lie in the middle of the hall: " + items.size());
            items.forEach(Entity::discard);
            level.getEntitiesOfClass(ItemEntity.class, new AABB(hall, hall).inflate(16)).forEach(Entity::discard);
            removePlayer(helper, player);
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ the scepter and the Royal Giant
    private static void scepter(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper, 12);
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        Vec3 p = at(helper, 4.5, Y, 4.5);
        player.snapTo(p.x, p.y, p.z, 180.0F, 0.0F);
        ItemStack stack = new ItemStack(RoyalItems.ROYAL_CLOUD_SCEPTER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        RoyalCloudScepterItem item = RoyalItems.ROYAL_CLOUD_SCEPTER.get();
        Cow front = still(helper, 4.5, Y, 1.5);         // 3 in front
        Cow beyond = still(helper, 4.5, Y, -4.5);       // 9 in front: past the wave
        Cow back = still(helper, 4.5, Y, 8.5);
        Cow side = still(helper, 9.5, Y, 4.5);          // 90 degrees: outside the arc
        helper.runAfterDelay(5, () -> {
            player.snapTo(p.x, p.y, p.z, 180.0F, 0.0F);
            BlockPos c = BlockPos.containing(p);
            Map<BlockPos, BlockState> before = snapshot(level, c.offset(-7, -1, -7), c.offset(7, 2, 7));
            int full = item.getUseDuration(stack, player);
            helper.assertFalse(item.releaseUsing(stack, level, player, full - 5), "released before the stone is charged: no wave");
            helper.assertTrue(whole(front), "no wave, no damage");
            helper.assertTrue(item.releaseUsing(stack, level, player, full - RoyalCloudScepterItem.CHARGE_TICKS - 2), "a charged release sends the wave");
            float expected = front.getMaxHealth() - RevivalConfig.SCEPTER_WAVE_DAMAGE.get().floatValue();
            helper.assertTrue(front.isDeadOrDying() || Math.abs(front.getHealth() - expected) < 0.01, "moderate damage in front: " + front.getHealth());
            helper.assertTrue(whole(beyond) && whole(back) && whole(side), "short arc in front only");
            helper.assertTrue(stack.getDamageValue() == RoyalCloudScepterItem.WAVE_DURABILITY, "the wave costs durability: " + stack.getDamageValue());
            helper.assertTrue(player.getCooldowns().isOnCooldown(stack), "then it recharges");
            helper.assertFalse(item.releaseUsing(stack, level, player, full - 30), "no second wave while recharging");
            helper.assertTrue(item.use(level, player, InteractionHand.MAIN_HAND) == InteractionResult.FAIL, "cannot even start charging while recharging");
            helper.assertTrue(unchanged(level, before), "the wave breaks no blocks");
            List.of(front, beyond, back, side).forEach(Entity::discard);
            removePlayer(helper, player);
            helper.succeed();
        });
    }

    private static void royalGiant(GameTestHelper helper) {
        floor(helper, 10);
        RoyalGiant giant = helper.spawn(RoyalEntities.ROYAL_GIANT.get(), new Vec3(4.5, Y, 4.5));
        Vec3 g = at(helper, 4.5, Y, 4.5);
        giant.snapTo(g.x, g.y, g.z, 180.0F, 0.0F);
        giant.yBodyRot = 180.0F;
        helper.assertTrue(giant.inReach(at(helper, 4.5, Y, 1.5)) && !giant.inReach(at(helper, 4.5, Y, 8.5))
                && !giant.inReach(at(helper, 4.5, Y, -1.5)), "the spoon reaches a short arc in front");
        Cow cow = still(helper, 4.5, Y, 1.5);
        helper.runAfterDelay(3, () -> giant.setTarget(cow));
        helper.runAfterDelay(14, () -> {
            helper.assertTrue(giant.phase() == RoyalGiant.PHASE_WINDUP, "it winds up first: " + giant.phase());
            helper.assertTrue(whole(cow), "no damage during the wind-up");
        });
        helper.runAfterDelay(14 + RoyalGiant.WINDUP + 4, () -> {
            helper.assertTrue(hurt(cow), "the blow lands after the wind-up");
            helper.assertTrue(giant.phase() == RoyalGiant.PHASE_RECOVER, "then it recovers (an opening): " + giant.phase());
            cow.discard();
            giant.discard();
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ worldgen and data
    private static void castle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        BlockPos where = helper.absolutePos(new BlockPos(0, 150, 420));
        RevivalGameTests.placeTemplate(helper, "cloud_king_castle", where);
        AABB box = new AABB(where.getX(), where.getY(), where.getZ(), where.getX() + 63, where.getY() + 50, where.getZ() + 110);
        List<Entity> found = new ArrayList<>();
        boolean[] checked = {false};
        BlockPos door = where.offset(23, 15, 76), lever = where.offset(24, 16, 77);
        helper.runAfterDelay(20, () -> {
            Map<String, Integer> n = new LinkedHashMap<>();
            for (BlockPos p : BlockPos.betweenClosed(where, where.offset(62, 49, 109))) {
                BlockState s = level.getBlockState(p);
                if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c && c.getLootTable() != null) {
                    n.merge("loot", 1, Integer::sum);
                }
                if (s.getBlock() instanceof FallingBlock) n.merge("falling", 1, Integer::sum);
                if (s.is(Blocks.GOLD_BLOCK)) n.merge("gold", 1, Integer::sum);
            }
            helper.assertTrue(n.getOrDefault("loot", 0) == 8, "4 chests and 4 barrels with loot: " + n);
            helper.assertTrue(n.getOrDefault("falling", 0) == 0, "no blocks that fall: " + n);
            // the throne room has no holes in its floor; the side passages' spots have floor too
            for (int x = 16; x <= 46; x++) {
                for (int z = 86; z <= 105; z++) {
                    helper.assertFalse(level.getBlockState(where.offset(x, 14, z)).isAir(), "hole in the throne room floor at " + x + "," + z);
                }
            }
            helper.assertTrue(level.getBlockState(where.offset(19, 15, 91)).isAir() && level.getBlockState(where.offset(43, 15, 91)).isAir(),
                    "room for the guards at the side passages");
            helper.assertTrue(level.getBlockState(door).is(Blocks.IRON_DOOR) && !level.getBlockState(door).getValue(DoorBlock.OPEN), "the return passage is shut");
            BlockState ls = level.getBlockState(lever);
            helper.assertTrue(ls.getBlock() instanceof LeverBlock, "the lever is in the antechamber");
            ((LeverBlock) ls.getBlock()).pull(ls, level, lever, null);
        });
        helper.runAfterDelay(26, () -> {
            helper.assertTrue(level.getBlockState(door).getValue(DoorBlock.OPEN), "the lever opens the return passage");
            // the passage comes out in the courtyard
            helper.assertTrue(level.getBlockState(where.offset(23, 11, 60)).isAir() && level.getBlockState(where.offset(23, 11, 59)).isAir(),
                    "the passage opens into the courtyard");
            checked[0] = true;
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(checked[0], "blocks and the return passage checked first");
            // (entities placed in chunks that were only just forced become visible a few ticks later)
            found.clear();
            found.addAll(level.getEntitiesOfClass(Entity.class, box, e -> !(e instanceof net.minecraft.world.entity.player.Player)));
            long kings = found.stream().filter(e -> e instanceof CloudKing).count();
            long giants = found.stream().filter(e -> e instanceof RoyalGiant).count();
            long fighters = found.stream().filter(e -> e instanceof CloudFighter).count();
            helper.assertTrue(kings == 1 && giants == 3 && fighters == 1, "1 King, 3 Royal Giants, 1 Cloud Fighter: " + kings + " " + giants + " " + fighters);
            CloudKing king = (CloudKing) found.stream().filter(e -> e instanceof CloudKing).findFirst().orElseThrow();
            helper.assertTrue(king.isPersistenceRequired() && king.seated(), "the King is seated and stays");
            helper.assertTrue(Math.abs(king.getMaxHealth() - RevivalConfig.CLOUD_KING_HEALTH.get()) < 0.01, "health from the config: " + king.getMaxHealth());
            helper.assertTrue(king.home().equals(where.offset(31, 15, 100)), "his throne: " + king.home().subtract(where));
            Vec3 hall = king.hallCenter();
            helper.assertTrue(Math.abs(hall.z - (where.getZ() + 91.5)) < 0.01 && Math.abs(hall.x - (where.getX() + 31.5)) < 0.01, "the hall's middle faces the entrance");
            double lootY = king.lootSpot(level).y - where.getY();
            helper.assertTrue(lootY == 15 || lootY == 16, "the treasure lands on the hall floor (or its carpet): " + lootY);

            found.forEach(Entity::discard);
        });
    }

    private static void registry(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        helper.assertTrue(structures.get(ResourceKey.create(Registries.STRUCTURE, CrazyAlloyRevival.id("cloud_king_castle"))).isPresent(), "castle structure");
        var sets = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        int loaded = 0;
        for (String f : List.of("rare", "normal", "common")) {
            if (sets.get(ResourceKey.create(Registries.STRUCTURE_SET, CrazyAlloyRevival.id("cloud_king_castle_" + f))).isPresent()) {
                loaded++;
            }
        }
        // only the set for the configured frequency loads (none when the castle is switched off)
        helper.assertTrue(loaded == (RevivalConfig.CLOUD_KING_CASTLE_FREQUENCY.get().name().equals("DISABLED") ? 0 : 1), "one structure set loaded: " + loaded);
        var recipes = level.getServer().getRecipeManager();
        helper.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id("royal_cloud_scepter"))).isPresent(), "scepter recipe");
        var loot = level.getServer().reloadableRegistries();
        for (String t : List.of("entities/cloud_king", "entities/royal_giant", "chests/castle_storeroom", "chests/castle_kitchen",
                "chests/castle_guard_quarters", "chests/castle_treasury")) {
            helper.assertTrue(loot.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id(t))) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "loot " + t);
        }
        List<Object> tab = new ArrayList<>();
        ModItems.ENCHANTED_TAB_ORDER.forEach(d -> tab.add(d.get()));
        for (var item : List.of(RoyalItems.ROYAL_CLOUD_SCEPTER.get(), RoyalItems.CONDENSED_CLOUD_STONE.get(), RoyalItems.CLOUD_KING_CROWN.get(),
                RoyalItems.CLOUD_KING_SPAWN_EGG.get(), RoyalItems.ROYAL_GIANT_SPAWN_EGG.get())) {
            helper.assertTrue(tab.contains(item), "in the Enchanted tab: " + item);
        }
        helper.assertFalse(tab.contains(RoyalItems.CLOUD_MASS.get()), "the cloud mass (projectile only) is not in the tab");
        helper.assertTrue(new ItemStack(RoyalItems.ROYAL_CLOUD_SCEPTER.get()).getMaxDamage() > 0, "the scepter wears out");
        helper.succeed();
    }
}
