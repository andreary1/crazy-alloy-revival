package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.entity.CardSuit;
import com.crazyalloy.revival.entity.LivingCard;
import com.crazyalloy.revival.entity.LivingDice;
import com.crazyalloy.revival.entity.RandomDiceEntity;
import com.crazyalloy.revival.entity.SlotMachine;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Game tests for the 0.9.0 Casino: its three creatures, the Throwing Cards, the Random Die and the structure. */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class CasinoGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("casino_mobs_tick_without_crashing", CasinoGameTests::mobsTick);
        TESTS.put("living_card_suits_drop_their_cards", CasinoGameTests::cardDrops);
        TESTS.put("living_card_winds_up_dashes_and_backs_off", CasinoGameTests::cardDash);
        TESTS.put("living_dice_tumbles_one_width", CasinoGameTests::diceTumble);
        TESTS.put("living_dice_slams_then_pauses", CasinoGameTests::diceSlam);
        TESTS.put("throwing_card_hits_and_is_used_up", CasinoGameTests::cardThrow);
        TESTS.put("random_dice_rolls_and_applies_its_face", CasinoGameTests::diceRoll);
        TESTS.put("random_dice_faces", CasinoGameTests::diceFaces);
        TESTS.put("slot_machine_draw_runs_once_and_stops_attacking", CasinoGameTests::slotDraw);
        TESTS.put("slot_machine_nothing_and_jackpot", CasinoGameTests::slotNothingAndJackpot);
        TESTS.put("slot_machine_threat_stays_local", CasinoGameTests::slotThreat);
        TESTS.put("slot_machine_waits_like_decoration", CasinoGameTests::slotIdle);
        TESTS.put("casino_template_mobs_spawners_and_vault", CasinoGameTests::casinoTemplate);
        TESTS.put("casino_registry_and_worldgen", CasinoGameTests::casinoRegistry);
    }

    private CasinoGameTests() {}

    private static ResourceKey<Consumer<GameTestHelper>> functionKey(String name) {
        return ResourceKey.create(Registries.TEST_FUNCTION, CrazyAlloyRevival.id(name));
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> TESTS.forEach((name, fn) -> helper.register(CrazyAlloyRevival.id(name), fn)));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("casino"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 400, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
    }

    private static List<ItemEntity> items(GameTestHelper helper, Vec3 around, double radius) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(around, around).inflate(radius));
    }

    private static int count(List<ItemEntity> items, Item item) {
        return items.stream().filter(i -> i.getItem().is(item)).mapToInt(i -> i.getItem().getCount()).sum();
    }

    // ------------------------------------------------------------------ creatures
    private static void mobsTick(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        var card = helper.spawn(ModEntities.LIVING_CARD.get(), 2, 1, 2);
        var dice = helper.spawn(ModEntities.LIVING_DICE.get(), 6, 1, 6);
        var slot = helper.spawn(ModEntities.SLOT_MACHINE.get(), 2, 1, 6);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(card.isAlive() && dice.isAlive() && slot.isAlive(), "a Casino creature died or was removed while ticking");
            helper.assertTrue(card.getMaxHealth() == 14.0F && card.getAttributeValue(Attributes.ATTACK_DAMAGE) == 4.0, "Living Card: 14 health, 4 damage");
            helper.assertTrue(dice.getMaxHealth() == 20.0F && dice.getAttributeValue(Attributes.ATTACK_DAMAGE) == 5.0, "Living Die: 20 health, 5 damage");
            helper.assertTrue(slot.getMaxHealth() == 30.0F && slot.getAttributeValue(Attributes.ATTACK_DAMAGE) == 6.0, "Slot Machine: 30 health, 6 damage");
            helper.succeed();
        });
    }

    /** Each suit is its own look and drops 1-3 Throwing Cards of the same suit. */
    private static void cardDrops(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        CardSuit[] suits = CardSuit.values();
        Vec3[] spots = new Vec3[suits.length];
        for (int i = 0; i < suits.length; i++) {
            LivingCard card = helper.spawn(ModEntities.LIVING_CARD.get(), 1 + i * 2, 1, 6);
            card.setNoAi(true);
            card.setSuit(suits[i]);
            helper.assertTrue(card.textureVariant() == i, "the suit should pick texture " + i);
            spots[i] = card.position();
            card.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 100.0F);
        }
        helper.runAfterDelay(5, () -> {
            for (int i = 0; i < suits.length; i++) {
                List<ItemEntity> near = items(helper, spots[i], 0.9);
                int own = count(near, suits[i].throwingCard());
                helper.assertTrue(own >= 1 && own <= 3, suits[i].id() + " card should drop 1-3 of its own cards, dropped " + own);
                for (CardSuit other : suits) {
                    if (other != suits[i]) {
                        helper.assertTrue(count(near, other.throwingCard()) == 0, suits[i].id() + " card dropped a " + other.id() + " card");
                    }
                }
            }
            helper.succeed();
        });
    }

    /** The card turns edge-on (the player is not hit during the wind-up), dashes and cuts, recovers and backs off. */
    private static void cardDash(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        LivingCard card = helper.spawn(ModEntities.LIVING_CARD.get(), 2, 1, 4);
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(6.5, 1, 4.5)));
        float[] atWindup = {-1.0F};
        boolean[] seen = new boolean[5];
        helper.onEachTick(() -> {
            int p = card.phase();
            seen[p] = true;
            if (p == LivingCard.PHASE_WINDUP && atWindup[0] < 0.0F) {
                atWindup[0] = player.getHealth();
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(seen[LivingCard.PHASE_WINDUP], "the card never wound up");
            helper.assertTrue(atWindup[0] == player.getMaxHealth(), "the player was hurt before the wind-up, health " + atWindup[0]);
            helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the dash never cut the player");
            helper.assertTrue(seen[LivingCard.PHASE_RECOVER] && seen[LivingCard.PHASE_RETREAT], "the card did not recover and back off after its dash");
        });
    }

    /** One tumble moves the die exactly one width along one axis and turns it a quarter (rolls + 1, facing east). */
    private static void diceTumble(GameTestHelper helper) {
        LivingDice dice = helper.spawn(ModEntities.LIVING_DICE.get(), 3, 1, 4);
        Vec3[] start = new Vec3[1];
        int[] rolls = new int[1];
        helper.runAfterDelay(10, () -> {
            start[0] = dice.position();
            rolls[0] = dice.rolls();
            dice.startTumble(Direction.EAST);
        });
        helper.runAfterDelay(10 + LivingDice.TUMBLE_TICKS + 3, () -> {
            Vec3 moved = dice.position().subtract(start[0]);
            helper.assertTrue(Math.abs(moved.x - LivingDice.SIZE) < 0.06, "the die should move one width east, moved x " + moved.x);
            helper.assertTrue(Math.abs(moved.z) < 0.02, "the die drifted sideways: z " + moved.z);
            helper.assertTrue(dice.rolls() == rolls[0] + 1, "the tumble should count one quarter turn");
            helper.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(dice.getYRot() - Direction.EAST.toYRot())) < 1.0F, "the die should face its tumble");
            helper.assertFalse(dice.isTumbling(), "the tumble should be over");
            helper.succeed();
        });
    }

    /** The die leans back, hops onto the player, then rests for a clear pause without moving. */
    private static void diceSlam(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        LivingDice dice = helper.spawn(ModEntities.LIVING_DICE.get(), 2, 1, 4);
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 4.5)));
        int[] recoverTicks = {0};
        Vec3[] recoverPos = new Vec3[1];
        boolean[] movedWhileResting = {false};
        helper.onEachTick(() -> {
            if (dice.phase() == LivingDice.PHASE_RECOVER) {
                if (recoverPos[0] == null) {
                    recoverPos[0] = dice.position();
                } else if (dice.position().multiply(1, 0, 1).distanceTo(recoverPos[0].multiply(1, 0, 1)) > 0.05) {
                    movedWhileResting[0] = true;
                }
                recoverTicks[0]++;
            }
            player.setPos(player.getX(), player.getY(), player.getZ()); // the player stands still
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the die never landed on the player");
            helper.assertTrue(recoverTicks[0] >= LivingDice.RECOVER_TICKS - 1, "the pause after the slam was too short: " + recoverTicks[0]);
            helper.assertFalse(movedWhileResting[0], "the die moved during its pause");
        });
    }

    // ------------------------------------------------------------------ items
    /** A throw uses one card and the card hurts what it hits. */
    private static void cardThrow(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        Pig pig = helper.spawn(EntityType.PIG, 2, 1, 7);
        pig.setNoAi(true);
        Vec3 eye = helper.absoluteVec(new Vec3(2.5, 1, 2.5));
        player.snapTo(eye.x, eye.y, eye.z, 0.0F, 14.0F); // aims at the middle of the pig 4.5 blocks away
        ItemStack stack = new ItemStack(ModItems.THROWING_CARD_HEARTS.get(), 5);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().getCount() == 4, "one throw should use one card");
        helper.succeedWhen(() -> helper.assertTrue(pig.getHealth() <= pig.getMaxHealth() - 4.0F, "the card did not hit the pig for 4"));
    }

    /** A thrown die rolls, stops on a face, applies it to its thrower and goes away; the die item is used up. */
    private static void diceRoll(GameTestHelper helper) {
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        Vec3 eye = helper.absoluteVec(new Vec3(2.5, 1, 2.5));
        player.snapTo(eye.x, eye.y, eye.z, -90.0F, 30.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.RANDOM_DICE.get(), 2));
        RandomDiceEntity die = RandomDiceEntity.throwFrom(helper.getLevel(), player);
        die.forceFace(RandomDiceEntity.Face.SPEED);
        player.getMainHandItem().shrink(1); // what the item's use does after the throw
        helper.succeedWhen(() -> {
            helper.assertTrue(die.face() == RandomDiceEntity.Face.SPEED, "the die did not settle on its face");
            helper.assertTrue(player.hasEffect(MobEffects.SPEED), "face 4 should give the thrower Speed");
            helper.assertTrue(die.isRemoved(), "the die should go away after showing its face");
            helper.assertTrue(player.getMainHandItem().getCount() == 1, "the throw should use one die");
        });
    }

    /** The six faces: effects on the thrower, smoke, and a weak Living Card where the die stopped. */
    private static void diceFaces(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        player.hurtServer(level, level.damageSources().generic(), 6.0F);
        float hurt = player.getHealth();
        RandomDiceEntity die = new RandomDiceEntity(ModEntities.RANDOM_DICE.get(), level);
        die.setPos(helper.absoluteVec(new Vec3(5.5, 1, 5.5)));
        die.setOwner(player.getUUID());
        level.addFreshEntity(die);
        die.apply(level, RandomDiceEntity.Face.SLOWNESS);
        die.apply(level, RandomDiceEntity.Face.RESISTANCE);
        die.apply(level, RandomDiceEntity.Face.HEAL);
        helper.assertTrue(player.hasEffect(MobEffects.SLOWNESS), "face 1 should slow the thrower");
        helper.assertTrue(player.hasEffect(MobEffects.RESISTANCE), "face 5 should give Resistance");
        helper.assertTrue(player.getHealth() >= hurt + 4.0F - 0.01F && player.hasEffect(MobEffects.REGENERATION), "face 6 should heal 4 and give Regeneration");
        AABB around = die.getBoundingBox().inflate(3.0);
        die.apply(level, RandomDiceEntity.Face.SMOKE);
        helper.assertTrue(level.getEntitiesOfClass(LivingCard.class, around).isEmpty(), "face 2 is only smoke");
        die.apply(level, RandomDiceEntity.Face.CARD);
        List<LivingCard> cards = level.getEntitiesOfClass(LivingCard.class, around);
        helper.assertTrue(cards.size() == 1 && cards.get(0).getMaxHealth() == 7.0F, "face 3 should release one weak (7 health) Living Card");
        die.discard();
        helper.succeed();
    }

    // ------------------------------------------------------------------ the Slot Machine
    /**
     * Defeated with a forced "three cherries": it is dead at once and never hits the player during the draw, the
     * prize comes out once at the reveal (no second payout later) and the machine is gone at the end.
     */
    private static void slotDraw(GameTestHelper helper) {
        var level = helper.getLevel();
        level.getServer().setDifficulty(Difficulty.NORMAL, true);
        SlotMachine machine = helper.spawn(ModEntities.SLOT_MACHINE.get(), 4, 1, 4);
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 6.0)));
        machine.setTarget(player);
        machine.forceOutcome(SlotMachine.Outcome.REWARD);
        Vec3 at = machine.position();
        machine.hurtServer(level, level.damageSources().playerAttack(player), 500.0F);
        helper.assertTrue(machine.isDeadOrDying() && machine.outcome() == SlotMachine.Outcome.REWARD, "the draw did not start with the forced result");
        Set<Item> reward = Set.of(ModItems.COIN.get(), ModItems.MONEY.get(), Items.GOLD_NUGGET, Items.EMERALD, Items.IRON_INGOT,
                ModItems.RANDOM_DICE.get(), ModItems.THROWING_CARD_HEARTS.get(), ModItems.THROWING_CARD_SPADES.get());
        int[] before = new int[1];
        helper.runAfterDelay(SlotMachine.REVEAL - 3, () -> {
            helper.assertTrue(machine.isAlive() == false && !machine.isRemoved(), "the machine should still be showing its draw");
            before[0] = items(helper, at, 4.0).stream().filter(i -> reward.contains(i.getItem().getItem())).mapToInt(i -> i.getItem().getCount()).sum();
            helper.assertTrue(before[0] == 0, "the prize came out before the reels stopped");
        });
        int[] after = new int[1];
        helper.runAfterDelay(SlotMachine.REVEAL + 4, () -> {
            after[0] = items(helper, at, 4.0).stream().filter(i -> reward.contains(i.getItem().getItem())).mapToInt(i -> i.getItem().getCount()).sum();
            helper.assertTrue(after[0] > 0, "three cherries paid nothing");
        });
        helper.runAfterDelay(SlotMachine.REMOVE + 4, () -> {
            int end = items(helper, at, 4.0).stream().filter(i -> reward.contains(i.getItem().getItem())).mapToInt(i -> i.getItem().getCount()).sum();
            helper.assertTrue(end == after[0], "the prize was paid more than once: " + after[0] + " then " + end);
            helper.assertTrue(machine.isRemoved(), "the machine did not fall apart after its draw");
            helper.assertTrue(player.getHealth() == player.getMaxHealth(), "the defeated machine hurt the player during its draw");
            helper.succeed();
        });
    }

    /** "Nothing" pays nothing beyond its parts; three sevens pay the jackpot (diamonds, gold, money). */
    private static void slotNothingAndJackpot(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = RevivalGameTests.survivalMockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        SlotMachine empty = helper.spawn(ModEntities.SLOT_MACHINE.get(), 2, 1, 6);
        SlotMachine lucky = helper.spawn(ModEntities.SLOT_MACHINE.get(), 7, 1, 6);
        empty.setNoAi(true);
        lucky.setNoAi(true);
        empty.forceOutcome(SlotMachine.Outcome.NOTHING);
        lucky.forceOutcome(SlotMachine.Outcome.JACKPOT);
        Vec3 a = empty.position(), b = lucky.position();
        empty.hurtServer(level, level.damageSources().playerAttack(player), 500.0F);
        lucky.hurtServer(level, level.damageSources().playerAttack(player), 500.0F);
        helper.runAfterDelay(SlotMachine.REVEAL + 4, () -> {
            helper.assertTrue(empty.extra(0.0F) == 0.0F, "after 'nothing' the window should go dark");
            Set<Item> parts = Set.of(Items.IRON_NUGGET, Items.REDSTONE);
            List<ItemEntity> nearEmpty = items(helper, a, 1.8);
            helper.assertTrue(nearEmpty.stream().allMatch(i -> parts.contains(i.getItem().getItem())), "'nothing' paid out " + nearEmpty);
            List<ItemEntity> nearLucky = items(helper, b, 2.5);
            helper.assertTrue(count(nearLucky, Items.DIAMOND) >= 2 && count(nearLucky, Items.GOLD_BLOCK) >= 1 && count(nearLucky, ModItems.MONEY.get()) >= 8,
                    "the jackpot should pay diamonds, gold and money");
            helper.succeed();
        });
    }

    /** Skulls: warned first, and the threat (discharge or one creature) only reaches the area of the machine. */
    private static void slotThreat(GameTestHelper helper) {
        var level = helper.getLevel();
        level.getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerPlayer near = RevivalGameTests.survivalMockPlayer(helper);
        ServerPlayer far = RevivalGameTests.survivalMockPlayer(helper);
        near.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 6.5)));
        far.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 15.5)));
        SlotMachine machine = helper.spawn(ModEntities.SLOT_MACHINE.get(), 4, 1, 4);
        machine.setNoAi(true);
        machine.forceOutcome(SlotMachine.Outcome.THREAT);
        machine.hurtServer(level, level.damageSources().playerAttack(near), 500.0F);
        AABB area = machine.getBoundingBox().inflate(4.0);
        helper.runAfterDelay(SlotMachine.REVEAL + 2, () -> {
            helper.assertTrue(near.getHealth() == near.getMaxHealth(), "the threat struck before its warning ended");
            helper.assertTrue(level.getEntitiesOfClass(LivingCard.class, area).isEmpty() && level.getEntitiesOfClass(LivingDice.class, area).isEmpty(),
                    "a creature came out before the warning ended");
        });
        helper.runAfterDelay(SlotMachine.REVEAL + SlotMachine.THREAT_DELAY + 3, () -> {
            boolean shocked = near.getHealth() < near.getMaxHealth();
            int creatures = level.getEntitiesOfClass(LivingCard.class, area).size() + level.getEntitiesOfClass(LivingDice.class, area).size();
            helper.assertTrue(shocked ^ creatures == 1, "skulls should give exactly one threat (shock " + shocked + ", creatures " + creatures + ")");
            helper.assertTrue(far.getHealth() == far.getMaxHealth(), "the threat reached a player far from the machine");
            helper.succeed();
        });
    }

    /** With nobody around it stands perfectly still; it wakes (and moves) only once it has a target. */
    private static void slotIdle(GameTestHelper helper) {
        SlotMachine machine = helper.spawn(ModEntities.SLOT_MACHINE.get(), 4, 1, 4);
        Vec3[] start = new Vec3[1];
        helper.runAfterDelay(10, () -> start[0] = machine.position());
        helper.runAfterDelay(90, () -> {
            helper.assertTrue(machine.position().distanceTo(start[0]) < 0.01, "an idle Slot Machine moved");
            helper.assertTrue(machine.phase() == SlotMachine.PHASE_NONE && !machine.isAggressive(), "an idle Slot Machine should be asleep");
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ the structure
    /** Placed creatures (one card of each suit, two dice, three machines), two spawners, storerooms and the vault. */
    private static void casinoTemplate(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos where = helper.absolutePos(new BlockPos(0, 170, 0));
        List<Entity> found = RevivalGameTests.placeTemplate(helper, "casino", where);
        var cards = found.stream().filter(e -> e instanceof LivingCard).map(e -> ((LivingCard) e).suit()).toList();
        long dice = found.stream().filter(e -> e instanceof LivingDice).count();
        long machines = found.stream().filter(e -> e instanceof SlotMachine).count();
        helper.assertTrue(cards.size() == 4 && Set.copyOf(cards).size() == 4, "expected one Living Card of each suit, found " + cards);
        helper.assertTrue(dice == 2 && machines == 3, "expected 2 Living Dice and 3 Slot Machines, found " + dice + " and " + machines);
        var size = level.getStructureManager().get(CrazyAlloyRevival.id("casino")).orElseThrow().getSize();
        int spawners = 0, storage = 0, vault = 0;
        Set<Item> vaultItems = new java.util.HashSet<>();
        for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
            var be = level.getBlockEntity(p);
            if (be instanceof SpawnerBlockEntity) {
                spawners++;
            } else if (be instanceof ChestBlockEntity chest && chest.getLootTable() != null) {
                String table = chest.getLootTable().identifier().getPath();
                if (table.equals("chests/casino_storage")) {
                    storage++;
                } else if (table.equals("chests/casino_vault")) {
                    vault++;
                    helper.assertTrue(p.getZ() - where.getZ() > size.getZ() * 3 / 4, "the vault should be at the back, chest z " + (p.getZ() - where.getZ()));
                    chest.unpackLootTable(null);
                    for (int i = 0; i < chest.getContainerSize(); i++) {
                        vaultItems.add(chest.getItem(i).getItem());
                    }
                }
            }
        }
        helper.assertTrue(spawners == 2, "expected 2 spawners (cards, dice), found " + spawners);
        helper.assertTrue(storage == 6, "expected 6 storeroom chests, found " + storage);
        helper.assertTrue(vault == 3, "expected 3 vault chests, found " + vault);
        for (Item always : List.of(Items.GOLD_INGOT, Items.EMERALD, ModItems.MONEY.get(), ModItems.RANDOM_DICE.get())) {
            helper.assertTrue(vaultItems.contains(always), "every vault should hold " + always);
        }
        helper.assertTrue(level.getBlockState(where.offset(20, 2, 38)).is(Blocks.IRON_DOOR), "no iron door on the vault");
        helper.assertTrue(level.getBlockState(where.offset(20, 2, 4)).isAir() && level.getBlockState(where.offset(17, 6, 4)).isAir(),
                "the entrance should be a wide opening");
        found.forEach(Entity::discard);
        helper.succeed();
    }

    /** The Casino is registered for Deserts and every Badlands variant, not elsewhere; the Overworld tab has the new items. */
    private static void casinoRegistry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id("casino")), "no casino structure");
        var biomes = access.lookupOrThrow(Registries.BIOME);
        var tag = net.minecraft.tags.TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/casino"));
        for (var b : List.of(net.minecraft.world.level.biome.Biomes.DESERT, net.minecraft.world.level.biome.Biomes.BADLANDS,
                net.minecraft.world.level.biome.Biomes.ERODED_BADLANDS, net.minecraft.world.level.biome.Biomes.WOODED_BADLANDS)) {
            helper.assertTrue(biomes.getOrThrow(b).is(tag), "casinos should generate in " + b.identifier());
        }
        helper.assertFalse(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS).is(tag), "no casinos in Plains");
        var overworld = ModItems.OVERWORLD_TAB_ORDER.stream().map(d -> (Item) d.get()).toList();
        for (Item item : List.of(ModItems.THROWING_CARD_SPADES.get(), ModItems.THROWING_CARD_CLUBS.get(), ModItems.THROWING_CARD_HEARTS.get(),
                ModItems.THROWING_CARD_DIAMONDS.get(), ModItems.RANDOM_DICE.get(), ModItems.LIVING_CARD_SPAWN_EGG.get(),
                ModItems.LIVING_DICE_SPAWN_EGG.get(), ModItems.SLOT_MACHINE_SPAWN_EGG.get())) {
            helper.assertTrue(overworld.contains(item), item + " is missing from the Overworld tab");
        }
        helper.succeed();
    }
}
