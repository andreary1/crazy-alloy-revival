package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.classic.MinerLightBlock;
import com.crazyalloy.revival.block.classic.OnionCropBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.classic.GingerbreadMinion;
import com.crazyalloy.revival.entity.classic.Ogre;
import com.crazyalloy.revival.entity.projectile.CottonCandyHook;
import com.crazyalloy.revival.entity.projectile.GingerbreadShell;
import com.crazyalloy.revival.event.ClassicsEvents;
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
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Game tests for the 1.0.0 "classics" batch: Ogre and Ogre House, Onion crop, Gnome Statue, Jade equipment, Dwarven
 * Base and Miner's Hat (Mystic tab); Gingerbread Longsword, Gingerbread Cannon and its minions, and the Cotton Candy
 * Grappling Hook (Candy tab). The tornado harvest is tested in RevivalGameTests (tornadoCatch).
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class ClassicsGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    /** Tests with a mock player or a hostile mob, or that place big templates: run alone. */
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();

    static {
        TESTS.put("classics_registry_tabs_recipes_and_structures", ClassicsGameTests::registry);
        TESTS.put("classics_jade_and_longsword_stats", ClassicsGameTests::stats);
        TESTS.put("onion_crop_drops_and_stages", ClassicsGameTests::onionCrop);
        TESTS.put("gnome_statue_faces_and_drops_itself", ClassicsGameTests::gnome);
        TESTS.put("classics_loot_king_ogre_house_and_dwarven_base", ClassicsGameTests::loot);
        TESTS.put("miner_light_removes_itself_without_a_wearer", ClassicsGameTests::lightCleansUp);
        TESTS.put("cotton_candy_hook_pulls_and_lands_on_a_free_spot", ClassicsGameTests::hookPull);
        SOLO.put("ogre_attacks_players_but_not_the_donkey", ClassicsGameTests::ogreTargets);
        SOLO.put("gingerbread_minions_serve_their_owner_and_respect_the_limit", ClassicsGameTests::minions);
        SOLO.put("gingerbread_cannon_uses_ammo_and_summons_minions", ClassicsGameTests::cannon);
        SOLO.put("miner_hat_light_follows_the_wearer", ClassicsGameTests::minerHat);
        SOLO.put("cotton_candy_hook_item_throws_and_cancels", ClassicsGameTests::hookItem);
        SOLO.put("classics_templates_contents", ClassicsGameTests::templates);
    }

    private ClassicsGameTests() {}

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
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("classics"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 600, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("classics_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 900, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    private static ServerPlayer player(GameTestHelper helper, double x, double y, double z) {
        ServerPlayer p = RevivalGameTests.survivalMockPlayer(helper);
        p.snapTo(helper.absoluteVec(new Vec3(x, y, z)));
        return p;
    }

    private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static double bonus(Item item, Holder<Attribute> attribute) {
        ItemAttributeModifiers mods = new ItemStack(item).getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return mods.modifiers().stream().filter(e -> e.attribute().equals(attribute)).mapToDouble(e -> e.modifier().amount()).sum();
    }

    private static int count(List<ItemStack> drops, Item item) {
        return drops.stream().filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    // ------------------------------------------------------------------ registry and stats
    private static void registry(GameTestHelper helper) {
        var enchanted = ModItems.ENCHANTED_TAB_ORDER.stream().map(d -> (Item) d.get()).toList();
        for (Item item : List.of(ModItems.ONION.get(), ModItems.ONION_SEEDS.get(), ModItems.GNOME_STATUE.get(), ModItems.MINER_HAT.get(),
                ModItems.JADE_SWORD.get(), ModItems.JADE_BOOTS.get(), ModItems.OGRE_SPAWN_EGG.get())) {
            helper.assertTrue(enchanted.contains(item), item + " is missing from the Mystic (Enchanted) tab");
        }
        var candy = ModItems.TAB_ORDER.stream().map(d -> (Item) d.get()).toList();
        for (Item item : List.of(ModItems.GINGERBREAD_LONGSWORD.get(), ModItems.GINGERBREAD_CANNON.get(), ModItems.COTTON_CANDY_HOOK.get())) {
            helper.assertTrue(candy.contains(item), item + " is missing from the Candy tab");
        }
        var access = helper.getLevel().registryAccess();
        var biomes = access.lookupOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.getOrThrow(ModWorldgen.MYSTIC_GROVE).is(TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/ogre_house"))),
                "the Ogre House stands in the Mystic Grove");
        helper.assertTrue(biomes.getOrThrow(ModWorldgen.MUSHROOM_DEPTHS).is(TagKey.create(Registries.BIOME, CrazyAlloyRevival.id("has_structure/dwarven_base"))),
                "the Dwarven Base is in the Mushroom Depths");
        for (String s : List.of("ogre_house", "dwarven_base")) {
            helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).containsKey(CrazyAlloyRevival.id(s)), "no " + s + " structure");
        }
        for (String r : List.of("jade_sword", "jade_pickaxe", "jade_axe", "jade_shovel", "jade_hoe", "jade_helmet", "jade_chestplate", "jade_leggings", "jade_boots")) {
            helper.assertTrue(helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id(r))).isPresent(), "no recipe " + r);
        }
        helper.assertTrue(ModItems.ONION.get().components().has(DataComponents.FOOD), "the onion is food");
        var food = ModItems.ONION.get().components().get(DataComponents.FOOD);
        helper.assertTrue(food.nutrition() == 3, "onion nutrition 3 (revival number), got " + food.nutrition());
        helper.succeed();
    }

    private static void stats(GameTestHelper helper) {
        // Total attack damage = 1 (hand) + the item's bonus.
        double longsword = 1.0 + bonus(ModItems.GINGERBREAD_LONGSWORD.get(), Attributes.ATTACK_DAMAGE);
        helper.assertTrue(Math.abs(longsword - 15.0) < 1.0E-6, "Gingerbread Longsword should deal 15, deals " + longsword);
        double jadeSword = 1.0 + bonus(ModItems.JADE_SWORD.get(), Attributes.ATTACK_DAMAGE);
        double tourmalineSword = 1.0 + bonus(ModItems.TOURMALINE_SWORD.get(), Attributes.ATTACK_DAMAGE);
        helper.assertTrue(jadeSword >= tourmalineSword - 1.0E-6 && jadeSword > 1.0, "jade sword " + jadeSword + " vs tourmaline " + tourmalineSword);
        double armor = bonus(ModItems.JADE_HELMET.get(), Attributes.ARMOR) + bonus(ModItems.JADE_CHESTPLATE.get(), Attributes.ARMOR)
                + bonus(ModItems.JADE_LEGGINGS.get(), Attributes.ARMOR) + bonus(ModItems.JADE_BOOTS.get(), Attributes.ARMOR);
        helper.assertTrue(Math.abs(armor - 15.0) < 1.0E-6, "the Jade set should give 15 armor (2/6/5/2), gives " + armor);
        helper.assertTrue(bonus(ModItems.MINER_HAT.get(), Attributes.ARMOR) == 1.0, "the Miner's Hat gives 1 armor");
        helper.assertTrue(new ItemStack(ModItems.JADE_PICKAXE.get()).getMaxDamage() == 750, "jade tools 750 uses");
        helper.assertTrue(new ItemStack(ModItems.COTTON_CANDY_HOOK.get()).getMaxDamage() == 128, "hook 128 uses");
        helper.assertTrue(new ItemStack(ModItems.GINGERBREAD_CANNON.get()).getMaxDamage() == 300, "cannon 300 uses");
        helper.assertTrue(new ItemStack(ModItems.JADE_SWORD.get()).isValidRepairItem(new ItemStack(ModItems.JADE.get())), "jade repairs jade gear");
        helper.succeed();
    }

    // ------------------------------------------------------------------ blocks
    private static void onionCrop(GameTestHelper helper) {
        OnionCropBlock crop = ModBlocks.ONION_CROP.get();
        helper.assertTrue(OnionCropBlock.stage(0) == 0 && OnionCropBlock.stage(3) == 1 && OnionCropBlock.stage(5) == 2 && OnionCropBlock.stage(7) == 3,
                "crop looks: shoots, leaves, tall leaves, ripe");
        helper.assertTrue(((net.minecraft.world.item.BlockItem) ModItems.ONION_SEEDS.get()).getBlock() == crop, "onion seeds plant the onion crop");
        BlockPos soil = new BlockPos(2, 1, 2);
        helper.setBlock(soil, Blocks.FARMLAND);
        BlockPos at = soil.above();
        helper.setBlock(at, crop.getStateForAge(7));
        BlockPos abs = helper.absolutePos(at);
        List<ItemStack> ripe = Block.getDrops(crop.getStateForAge(7), helper.getLevel(), abs, null);
        helper.assertTrue(count(ripe, ModItems.ONION.get()) >= 1 && count(ripe, ModItems.ONION.get()) <= 3, "ripe: 1-3 onions " + ripe);
        helper.assertTrue(count(ripe, ModItems.ONION_SEEDS.get()) >= 1 && count(ripe, ModItems.ONION_SEEDS.get()) <= 2, "ripe: 1-2 seeds " + ripe);
        List<ItemStack> young = Block.getDrops(crop.getStateForAge(3), helper.getLevel(), abs, null);
        helper.assertTrue(count(young, ModItems.ONION.get()) == 0 && count(young, ModItems.ONION_SEEDS.get()) == 1, "unripe: the seed back " + young);
        helper.assertTrue(crop.getStateForAge(0).canSurvive(helper.getLevel(), abs), "the crop grows on farmland");
        helper.succeed();
    }

    private static void gnome(GameTestHelper helper) {
        BlockState state = ModBlocks.GNOME_STATUE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        BlockPos at = new BlockPos(3, 1, 3);
        helper.setBlock(at, state);
        BlockPos abs = helper.absolutePos(at);
        helper.assertTrue(helper.getLevel().getBlockState(abs).getValue(HorizontalDirectionalBlock.FACING) == Direction.EAST, "the gnome keeps its facing");
        List<ItemStack> drops = Block.getDrops(state, helper.getLevel(), abs, null);
        helper.assertTrue(count(drops, ModItems.GNOME_STATUE.get()) == 1, "the gnome drops itself " + drops);
        helper.assertTrue(state.rotate(Rotation.CLOCKWISE_90).getValue(HorizontalDirectionalBlock.FACING) == Direction.SOUTH, "the gnome turns with the structure");
        helper.succeed();
    }

    private static void lightCleansUp(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at, ModBlocks.MINER_LIGHT.get().defaultBlockState().setValue(MinerLightBlock.LEVEL, 12));
        BlockPos abs = helper.absolutePos(at);
        helper.assertTrue(helper.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, abs) >= 0, "light placed");
        helper.assertTrue(helper.getLevel().getBlockState(abs).getLightEmission(helper.getLevel(), abs) == 12, "the lamp gives light 12");
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getBlockState(abs).isAir()
                && !helper.getLevel().getBlockState(abs).is(ModBlocks.MINER_LIGHT.get()), "a lamp with no wearer near should remove itself"));
    }

    private static void loot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var tables = level.getServer().reloadableRegistries();
        var pig = helper.spawn(EntityType.PIG, 1, 1, 1);
        LootParams entity = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, pig)
                .withParameter(LootContextParams.ORIGIN, helper.absoluteVec(new Vec3(1, 1, 1)))
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic()).create(LootContextParamSets.ENTITY);
        LootParams chest = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, helper.absoluteVec(new Vec3(1, 1, 1)))
                .create(LootContextParamSets.CHEST);
        for (int i = 0; i < 5; i++) {
            List<ItemStack> king = tables.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("entities/gingerbread_king"))).getRandomItems(entity);
            helper.assertTrue(count(king, ModItems.GINGERBREAD_LONGSWORD.get()) == 1 && count(king, ModItems.GINGERBREAD_CANNON.get()) == 1,
                    "the King drops the Longsword and the Cannon " + king);
            List<ItemStack> house = tables.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("chests/ogre_house"))).getRandomItems(chest);
            helper.assertTrue(count(house, ModItems.GNOME_STATUE.get()) == 1 && count(house, ModItems.ONION.get()) >= 3
                    && count(house, ModItems.ONION_SEEDS.get()) >= 2, "Ogre House chest: gnome, onions, seeds " + house);
            List<ItemStack> lookout = tables.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("chests/dwarven_base_lookout"))).getRandomItems(chest);
            helper.assertTrue(count(lookout, ModItems.MINER_HAT.get()) == 1, "the stilt room chest holds the Miner's Hat " + lookout);
        }
        pig.discard();
        helper.succeed();
    }

    // ------------------------------------------------------------------ creatures
    private static void ogreTargets(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        Ogre ogre = helper.spawn(ModEntities.OGRE.get(), 4, 1, 4);
        var donkey = helper.spawn(EntityType.DONKEY, 5, 1, 6);
        helper.assertTrue(ogre.getMaxHealth() == 50.0F && ogre.getAttributeValue(Attributes.ATTACK_DAMAGE) == 8.0, "Ogre 50 health, 8 damage");
        helper.assertFalse(ogre.canAttack(donkey), "the Ogre must not attack the donkey");
        ogre.setTarget(donkey);
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(donkey.isAlive() && donkey.getHealth() == donkey.getMaxHealth(), "the donkey was hurt by the Ogre");
            ServerPlayer player = player(helper, 4.5, 1, 1.5);
            helper.assertTrue(ogre.canAttack(player), "the Ogre attacks players");
            helper.succeedWhen(() -> {
                helper.assertTrue(ogre.getTarget() == player, "the Ogre should go for the player, target " + ogre.getTarget());
                removePlayer(helper, player);
                donkey.discard();
                ogre.discard();
            });
        });
    }

    private static void minions(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerLevel level = helper.getLevel();
        ServerPlayer owner = player(helper, 1.5, 1, 1.5);
        int made = GingerbreadShell.summon(level, owner, helper.absoluteVec(new Vec3(4.5, 1, 4.5)), 2);
        helper.assertTrue(made == 2, "two minions per shot, made " + made);
        AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12);
        List<GingerbreadMinion> mine = level.getEntitiesOfClass(GingerbreadMinion.class, area);
        helper.assertTrue(mine.size() == 2, "found " + mine.size() + " minions");
        for (GingerbreadMinion m : mine) {
            helper.assertTrue(owner.getUUID().equals(m.getOwnerUUID()), "the minion belongs to the shooter");
            helper.assertFalse(m.canAttack(owner), "a minion never attacks its owner");
            m.setTarget(owner);
            helper.assertTrue(m.getTarget() == null, "a minion refuses its owner as target");
            helper.assertTrue(level.noCollision(m), "minions appear in free positions");
        }
        helper.assertFalse(mine.get(0).canAttack(mine.get(1)), "minions of the same owner are friends");
        // The limit: summoning more than the maximum makes the oldest crumble.
        int max = RevivalConfig.GINGERBREAD_MINION_MAX.get();
        for (int i = 0; i < max; i++) {
            GingerbreadShell.summon(level, owner, helper.absoluteVec(new Vec3(4.5, 1, 4.5)), 1);
        }
        long alive = level.getEntitiesOfClass(GingerbreadMinion.class, area, e -> !e.isRemoved()).size();
        helper.assertTrue(alive == max, "at most " + max + " minions per player, found " + alive);
        // They defend: a zombie nearby becomes their target.
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 7, 1, 7);
        zombie.setTarget(null);
        helper.succeedWhen(() -> {
            long fighting = level.getEntitiesOfClass(GingerbreadMinion.class, area, m -> m.getTarget() == zombie).size();
            helper.assertTrue(fighting > 0 || !zombie.isAlive(), "the minions should go for the zombie");
            level.getEntitiesOfClass(GingerbreadMinion.class, area).forEach(Entity::discard);
            zombie.discard();
            removePlayer(helper, owner);
        });
    }

    private static void cannon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper, 4.5, 1, 4.5);
        player.setXRot(80.0F);
        player.setYRot(0.0F);
        ItemStack cannon = new ItemStack(ModItems.GINGERBREAD_CANNON.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, cannon);
        // Without Gingerbread it does nothing.
        player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND);
        AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12);
        helper.assertTrue(level.getEntitiesOfClass(GingerbreadShell.class, area).isEmpty(), "no shot without Gingerbread");
        player.getInventory().add(new ItemStack(ModItems.GINGERBREAD.get(), 3));
        player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getInventory().countItem(ModItems.GINGERBREAD.get()) == 2, "one Gingerbread per shot");
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "one use of durability per shot");
        helper.assertTrue(player.getCooldowns().isOnCooldown(player.getMainHandItem()), "the cannon cools down after a shot");
        helper.succeedWhen(() -> {
            long minions = level.getEntitiesOfClass(GingerbreadMinion.class, area, m -> player.getUUID().equals(m.getOwnerUUID())).size();
            helper.assertTrue(minions >= 1, "the shot should call minions for the shooter");
            level.getEntitiesOfClass(GingerbreadMinion.class, area).forEach(Entity::discard);
            removePlayer(helper, player);
        });
    }

    // ------------------------------------------------------------------ gear
    private static void minerHat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper, 2.5, 1, 2.5);
        helper.assertTrue(ClassicsEvents.updateLamp(level, player) == null, "no lamp without the hat");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.MINER_HAT.get()));
        BlockPos first = ClassicsEvents.updateLamp(level, player);
        helper.assertTrue(first != null && level.getBlockState(first).is(ModBlocks.MINER_LIGHT.get()), "wearing the hat lights a lamp at the head");
        helper.assertTrue(level.getBlockState(first).getValue(MinerLightBlock.LEVEL) == RevivalConfig.MINER_HAT_LIGHT_LEVEL.get(), "configured light level");
        player.snapTo(helper.absoluteVec(new Vec3(6.5, 1, 6.5)));
        BlockPos second = ClassicsEvents.updateLamp(level, player);
        helper.assertTrue(second != null && !second.equals(first) && level.getBlockState(second).is(ModBlocks.MINER_LIGHT.get()), "the lamp moves with the wearer");
        helper.assertFalse(level.getBlockState(first).is(ModBlocks.MINER_LIGHT.get()), "the old lamp is removed (no trail)");
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        helper.assertTrue(ClassicsEvents.updateLamp(level, player) == null, "taking the hat off");
        helper.assertFalse(level.getBlockState(second).is(ModBlocks.MINER_LIGHT.get()), "taking the hat off removes the lamp");
        removePlayer(helper, player);
        helper.succeed();
    }

    private static void hookPull(GameTestHelper helper) {
        // Server players move from their client, so the pull is tested on an armor stand (any living thing can hold the thread).
        ServerLevel level = helper.getLevel();
        for (int y = 1; y <= 3; y++) {
            for (int z = 0; z <= 8; z++) {
                helper.setBlock(new BlockPos(8, y, z), Blocks.STONE);
            }
        }
        ArmorStand stand = helper.spawn(EntityType.ARMOR_STAND, 1, 1, 4);
        CottonCandyHook hook = new CottonCandyHook(level, stand, ItemStack.EMPTY);
        Vec3 from = stand.getEyePosition();
        hook.setPos(from.x, from.y, from.z);
        hook.setDeltaMovement(1.5, 0.0, 0.0);
        level.addFreshEntity(hook);
        double startX = stand.getX();
        helper.succeedWhen(() -> {
            helper.assertTrue(hook.isRemoved(), "the hook is still pulling");
            helper.assertTrue(stand.getX() - startX > 4.0, "the stand should be pulled toward the wall, moved " + (stand.getX() - startX));
            helper.assertTrue(level.noCollision(stand), "the stand ended inside a block");
            helper.assertTrue(stand.getX() < helper.absolutePos(new BlockPos(8, 1, 4)).getX(), "the stand went through the wall");
            helper.assertTrue(stand.fallDistance == 0.0, "no fall distance after the pull");
            stand.discard();
        });
    }

    private static void hookItem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper, 2.5, 1, 4.5);
        player.setYRot(-90.0F);
        player.setXRot(0.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.COTTON_CANDY_HOOK.get()));
        player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND);
        AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(40);
        List<CottonCandyHook> hooks = level.getEntitiesOfClass(CottonCandyHook.class, area);
        helper.assertTrue(hooks.size() == 1 && hooks.get(0).ownedBy(player), "using the hook throws one thread");
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "one use of durability per throw");
        player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(player.getMainHandItem()));
        player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(hooks.get(0).isRemoved(), "using it again lets go (cancel)");
        helper.assertTrue(level.getEntitiesOfClass(CottonCandyHook.class, area, h -> !h.isRemoved()).isEmpty(), "cancel throws no new thread");
        removePlayer(helper, player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ templates
    private static void templates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        String[] names = {"ogre_house", "dwarven_base"};
        BlockPos[] spots = new BlockPos[names.length];
        AABB[] boxes = new AABB[names.length];
        for (int i = 0; i < names.length; i++) {
            spots[i] = helper.absolutePos(new BlockPos(i * 48, 240, -260));
            RevivalGameTests.placeTemplate(helper, names[i], spots[i]);
        }
        helper.runAfterDelay(40, () -> {
            for (int i = 0; i < names.length; i++) {
                String name = names[i];
                BlockPos where = spots[i];
                var size = level.getStructureManager().get(CrazyAlloyRevival.id(name)).orElseThrow().getSize();
                boxes[i] = new AABB(where.getX(), where.getY(), where.getZ(), where.getX() + size.getX(), where.getY() + size.getY(), where.getZ() + size.getZ())
                        .inflate(3.0, 2.0, 3.0);
                Map<String, Integer> n = new LinkedHashMap<>();
                for (BlockPos p : BlockPos.betweenClosed(where, where.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                    BlockState s = level.getBlockState(p);
                    if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c && c.getLootTable() != null) {
                        n.merge("loot:" + c.getLootTable().identifier().getPath(), 1, Integer::sum);
                    }
                    for (var e : List.of(Map.entry("campfire", Blocks.CAMPFIRE), Map.entry("door", Blocks.DARK_OAK_DOOR), Map.entry("bed", Blocks.RED_BED),
                            Map.entry("furnace", Blocks.FURNACE), Map.entry("crafting", Blocks.CRAFTING_TABLE), Map.entry("lantern", Blocks.LANTERN),
                            Map.entry("torch", Blocks.WALL_TORCH), Map.entry("moss", Blocks.MOSS_BLOCK), Map.entry("leaves", Blocks.AZALEA_LEAVES),
                            Map.entry("farmland", Blocks.FARMLAND), Map.entry("water", Blocks.WATER), Map.entry("warped", Blocks.WARPED_PLANKS),
                            Map.entry("stem", Blocks.WARPED_STEM), Map.entry("ladder", Blocks.LADDER), Map.entry("onion", ModBlocks.ONION_CROP.get()),
                            Map.entry("pane", Blocks.GLASS_PANE), Map.entry("gate", Blocks.DARK_OAK_FENCE_GATE))) {
                        if (s.is(e.getValue())) {
                            n.merge(e.getKey(), 1, Integer::sum);
                        }
                    }
                    if (s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock && s.getValue(net.minecraft.world.level.block.DoorBlock.HALF)
                            == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER) {
                        // A door with a matching door on its placer's left must hinge right, and one with a door on its
                        // right must hinge left, or the pair is two loose doors instead of one double door.
                        Direction facing = s.getValue(net.minecraft.world.level.block.DoorBlock.FACING);
                        var hinge = s.getValue(net.minecraft.world.level.block.DoorBlock.HINGE);
                        BlockState above = level.getBlockState(p.above());
                        helper.assertTrue(above.is(s.getBlock()) && above.getValue(net.minecraft.world.level.block.DoorBlock.HALF)
                                == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER && above.getValue(net.minecraft.world.level.block.DoorBlock.HINGE) == hinge
                                && above.getValue(net.minecraft.world.level.block.DoorBlock.FACING) == facing, name + ": door at " + p + " has a mismatched upper half");
                        for (boolean left : new boolean[] {true, false}) {
                            BlockState side = level.getBlockState(p.relative(left ? facing.getCounterClockWise() : facing.getClockWise()));
                            if (side.getBlock() instanceof net.minecraft.world.level.block.DoorBlock && side.getValue(net.minecraft.world.level.block.DoorBlock.FACING) == facing
                                    && side.getValue(net.minecraft.world.level.block.DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER) {
                                n.merge("double_door_halves", 1, Integer::sum);
                                helper.assertTrue(hinge == (left ? net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT
                                        : net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT), name + ": door at " + p + " facing " + facing
                                        + " hinges " + hinge + ", so it does not join its neighbour as a double door");
                            }
                        }
                    }
                    if (s.is(Blocks.CAMPFIRE)) {
                        helper.assertTrue(s.getValue(net.minecraft.world.level.block.CampfireBlock.LIT), name + ": the campfire is lit (smoke)");
                    }
                }
                String seen = name + " " + n;
                if (name.equals("ogre_house")) {
                    helper.assertTrue(n.getOrDefault("loot:chests/ogre_house", 0) == 2, seen);
                    helper.assertTrue(n.getOrDefault("campfire", 0) == 1 && n.getOrDefault("door", 0) == 4 && n.getOrDefault("bed", 0) == 2, seen);
                    helper.assertTrue(n.getOrDefault("double_door_halves", 0) == 2, "Ogre House: the front doors form one double door " + seen);
                    helper.assertTrue(n.getOrDefault("furnace", 0) == 1 && n.getOrDefault("crafting", 0) == 1 && n.getOrDefault("lantern", 0) == 1, seen);
                    helper.assertTrue(n.getOrDefault("torch", 0) >= 4 && n.getOrDefault("moss", 0) >= 50 && n.getOrDefault("leaves", 0) >= 30, seen);
                } else {
                    helper.assertTrue(n.getOrDefault("loot:chests/dwarven_base", 0) == 4 && n.getOrDefault("loot:chests/dwarven_base_lookout", 0) == 1, seen);
                    helper.assertTrue(n.getOrDefault("campfire", 0) == 1 && n.getOrDefault("door", 0) == 4 && n.getOrDefault("ladder", 0) == 5, seen);
                    helper.assertTrue(n.getOrDefault("farmland", 0) >= 30 && n.getOrDefault("water", 0) >= 8 && n.getOrDefault("warped", 0) >= 20, seen);
                    helper.assertTrue(n.getOrDefault("stem", 0) >= 12 && n.getOrDefault("onion", 0) >= 4 && n.getOrDefault("gate", 0) == 1, seen);
                    helper.assertTrue(n.getOrDefault("lantern", 0) >= 10, seen);
                }
            }
            helper.succeedWhen(() -> {
                List<Ogre> ogres = level.getEntitiesOfClass(Ogre.class, boxes[0]);
                var donkeys = level.getEntitiesOfClass(net.minecraft.world.entity.animal.equine.Donkey.class, boxes[0]);
                helper.assertTrue(ogres.size() == 1 && donkeys.size() == 1, "Ogre House: one Ogre and one donkey, found " + ogres.size() + "/" + donkeys.size());
                helper.assertTrue(ogres.get(0).isFromStructure(), "the house Ogre is marked as from the structure");
                helper.assertTrue(level.noCollision(ogres.get(0)) && level.noCollision(donkeys.get(0)), "Ogre and donkey stand in free positions");
                var sheep = level.getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, boxes[1]);
                var chickens = level.getEntitiesOfClass(net.minecraft.world.entity.animal.chicken.Chicken.class, boxes[1]);
                helper.assertTrue(sheep.size() == 2 && chickens.size() == 3, "Dwarven Base pen: 2 sheep and 3 chickens, found " + sheep.size() + "/" + chickens.size());
                for (AABB b : boxes) {
                    level.getEntitiesOfClass(Entity.class, b, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
                }
            });
        });
    }
}
