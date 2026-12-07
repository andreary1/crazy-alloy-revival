package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.alloy.AlloyArmorEffects;
import com.crazyalloy.revival.alloy.AlloyArmorItem;
import com.crazyalloy.revival.alloy.AlloyComposition;
import com.crazyalloy.revival.alloy.AlloyEffectType;
import com.crazyalloy.revival.alloy.AlloyLayouts;
import com.crazyalloy.revival.alloy.AlloyMaterial;
import com.crazyalloy.revival.alloy.AlloyMaterials;
import com.crazyalloy.revival.alloy.AlloyPiece;
import com.crazyalloy.revival.alloy.AlloyPoints;
import com.crazyalloy.revival.alloy.AlloyStats;
import com.crazyalloy.revival.alloy.AlloyTextureComposer;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.menu.AlloyTableMenu;
import com.crazyalloy.revival.recipe.AlloyArmorRecipe;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModDataComponents;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModRecipes;
import com.crazyalloy.revival.registry.ModTags;
import io.netty.buffer.Unpooled;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Game tests for Alloy Armor (1.0.0): sectioned Alloy Table recipes, the saved composition, weighted stats,
 * cumulative points and their effects, and the composed textures.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class AlloyArmorGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();
    private static final int RESULT = AlloyTableMenu.RESULT_SLOT;
    private static final int GRID = AlloyTableMenu.GRID_START;

    static {
        TESTS.put("alloy_armor_registry_recipes_and_layouts", AlloyArmorGameTests::registry);
        TESTS.put("alloy_armor_composition_codecs_and_moves", AlloyArmorGameTests::persistence);
        TESTS.put("alloy_armor_weighted_stats", AlloyArmorGameTests::stats);
        TESTS.put("alloy_armor_textures_compose_by_section", AlloyArmorGameTests::textures);
        SOLO.put("alloy_armor_uniform_recipes_for_every_piece_and_material", AlloyArmorGameTests::uniformRecipes);
        SOLO.put("alloy_armor_mixed_recipe_keeps_each_section", AlloyArmorGameTests::mixedRecipe);
        SOLO.put("alloy_armor_rejects_bad_sections", AlloyArmorGameTests::rejects);
        SOLO.put("alloy_armor_consumes_ingredients_without_duplicates", AlloyArmorGameTests::consumption);
        SOLO.put("alloy_armor_points_add_up_over_worn_pieces", AlloyArmorGameTests::points);
        SOLO.put("alloy_armor_effects_follow_the_worn_pieces", AlloyArmorGameTests::effects);
        SOLO.put("alloy_armor_regeneration_and_configurable_effect", AlloyArmorGameTests::regenerationAndConfig);
        SOLO.put("alloy_armor_effects_update_on_their_own", AlloyArmorGameTests::effectsByEvents);
        SOLO.put("alloy_armor_pickup_from_the_ground", AlloyArmorGameTests::pickup);
    }

    private AlloyArmorGameTests() {}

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
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(CrazyAlloyRevival.id("alloy_armor"));
        TESTS.keySet().forEach(name -> event.registerTest(CrazyAlloyRevival.id(name),
                new FunctionGameTestInstance(functionKey(name), new TestData<>(env, PLATFORM, 400, 0, true, Rotation.NONE, false, 1, 1, true, 0))));
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("alloy_armor_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 400, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    // ------------------------------------------------------------------------------------------------- helpers
    private static AlloyArmorItem item(AlloyPiece piece) {
        return switch (piece) {
            case HELMET -> ModItems.ALLOY_HELMET.get();
            case CHESTPLATE -> ModItems.ALLOY_CHESTPLATE.get();
            case LEGGINGS -> ModItems.ALLOY_LEGGINGS.get();
            case BOOTS -> ModItems.ALLOY_BOOTS.get();
        };
    }

    private static ServerPlayer player(GameTestHelper helper) {
        return RevivalGameTests.survivalMockPlayer(helper);
    }

    private static void remove(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static AlloyTableMenu menu(GameTestHelper helper, ServerPlayer player) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.ALLOY_TABLE.get());
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 1, 6.5)));
        return new AlloyTableMenu(1, player.getInventory(),
                net.minecraft.world.inventory.ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(pos)));
    }

    /** Fills the grid from a pattern: section letter -> material ingredient, {@code perSlot} items per cell. */
    private static void fill(AlloyTableMenu menu, List<String> pattern, Map<Character, Item> materials, int perSlot) {
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 7; col++) {
                char c = pattern.get(row).charAt(col);
                Item item = materials.get(c);
                menu.getSlot(GRID + row * 7 + col).set(item == null ? ItemStack.EMPTY : new ItemStack(item, perSlot));
            }
        }
    }

    private static Map<Character, Item> uniform(AlloyPiece piece, AlloyMaterial m) {
        Map<Character, Item> map = new LinkedHashMap<>();
        for (int s = 0; s < piece.sections(); s++) {
            map.put((char) ('A' + s), m.ingredient().get());
        }
        return map;
    }

    private static Map<Character, Item> mix(AlloyMaterial... perSection) {
        Map<Character, Item> map = new LinkedHashMap<>();
        for (int s = 0; s < perSection.length; s++) {
            map.put((char) ('A' + s), perSection[s].ingredient().get());
        }
        return map;
    }

    private static int gridCount(AlloyTableMenu menu) {
        int n = 0;
        for (int i = 0; i < 49; i++) {
            n += menu.getSlot(GRID + i).getItem().getCount();
        }
        return n;
    }

    private static int countInInventory(ServerPlayer player, Item item) {
        int n = 0;
        for (ItemStack s : player.getInventory()) {
            if (s.is(item)) {
                n += s.getCount();
            }
        }
        return n;
    }

    private static double attr(ItemStack stack, Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        ItemAttributeModifiers mods = stack.getAttributeModifiers();
        return mods.modifiers().stream().filter(e -> e.attribute().equals(attribute)).mapToDouble(e -> e.modifier().amount()).sum();
    }

    private static List<Identifier> ids(AlloyComposition c) {
        return c.sections().stream().map(AlloyComposition.Section::material).toList();
    }

    private static AlloyComposition comp(AlloyPiece piece, AlloyMaterial... perSection) {
        List<Integer> cells = AlloyLayouts.cells(piece);
        List<AlloyComposition.Section> list = new ArrayList<>();
        for (int s = 0; s < perSection.length; s++) {
            list.add(new AlloyComposition.Section(perSection[s].id(), cells.get(s)));
        }
        return new AlloyComposition(list);
    }

    // ------------------------------------------------------------------------------------------------ registry
    private static void registry(GameTestHelper helper) {
        var recipes = helper.getLevel().getServer().getRecipeManager();
        int sections = 0;
        for (AlloyPiece piece : AlloyPiece.values()) {
            var holder = recipes.byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id("alloy_table/alloy_" + piece.id())));
            helper.assertTrue(holder.isPresent(), "no Alloy Armor recipe for " + piece);
            helper.assertTrue(holder.get().value() instanceof AlloyArmorRecipe, piece + " recipe has the wrong type");
            AlloyArmorRecipe r = (AlloyArmorRecipe) holder.get().value();
            helper.assertValueEqual(r.pattern(), AlloyLayouts.pattern(piece), piece + " recipe pattern (must match AlloyLayouts)");
            helper.assertTrue(r.resultItem() == item(piece), piece + " recipe gives " + r.resultItem());
            helper.assertValueEqual(r.sections(), piece.sections(), piece + " sections");
            sections += r.sections();
        }
        helper.assertValueEqual(sections, 19, "sections in a full set");
        helper.assertValueEqual(AlloyLayouts.cells(AlloyPiece.HELMET), List.of(4, 6, 4, 6, 6), "helmet cells per section");
        helper.assertValueEqual(AlloyLayouts.cells(AlloyPiece.CHESTPLATE), List.of(6, 6, 6, 10, 10), "chestplate cells per section");
        helper.assertValueEqual(AlloyLayouts.cells(AlloyPiece.LEGGINGS), List.of(8, 6, 8, 6, 6), "leggings cells per section");
        helper.assertValueEqual(AlloyLayouts.cells(AlloyPiece.BOOTS), List.of(6, 6, 6, 6), "boots cells per section");
        // The existing Jade and Tourmaline armor and their crafting recipes are untouched.
        for (String r : List.of("jade_helmet", "jade_chestplate", "jade_leggings", "jade_boots", "tourmaline_helmet", "tourmaline_chestplate",
                "tourmaline_leggings", "tourmaline_boots", "alloy_table/alloy_picker")) {
            helper.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id(r))).isPresent(), "missing old recipe " + r);
        }
        helper.assertTrue(AlloyPoints.of(new ItemStack(ModItems.JADE_HELMET.get())).isEmpty(), "an old Jade Helmet must not give Alloy points");
        helper.assertValueEqual(attr(new ItemStack(ModItems.JADE_CHESTPLATE.get()), Attributes.ARMOR), 6.0, "Jade Chestplate armor (unchanged)");
        helper.assertValueEqual(attr(new ItemStack(ModItems.TOURMALINE_CHESTPLATE.get()), Attributes.ARMOR), 7.0, "Tourmaline Chestplate armor (unchanged)");
        // Creative tab: one uniform piece per material; materials accepted; repair tag.
        helper.assertValueEqual(ModItems.ALLOY_ARMOR.size(), 4, "Alloy Armor items");
        for (AlloyPiece piece : AlloyPiece.values()) {
            List<ItemStack> stacks = item(piece).creativeStacks();
            helper.assertValueEqual(stacks.size(), AlloyMaterials.all().size(), piece + " creative stacks");
            for (ItemStack s : stacks) {
                helper.assertTrue(AlloyArmorItem.composition(s) != null, "creative " + piece + " without composition");
            }
            helper.assertTrue(new ItemStack(item(piece)).has(DataComponents.EQUIPPABLE), piece + " is not equippable");
        }
        for (AlloyMaterial m : AlloyMaterials.all()) {
            helper.assertTrue(new ItemStack(m.ingredient().get()).is(ModTags.Items.ALLOY_ARMOR_REPAIR), m.id() + " does not repair Alloy Armor");
        }
        helper.assertTrue(AlloyMaterials.byIngredient(new ItemStack(ModItems.NEXITE_CRYSTAL.get())).orElseThrow() == AlloyMaterials.NEXITE, "Nexite Crystal is the Nexite material");
        helper.assertTrue(AlloyMaterials.byIngredient(new ItemStack(ModItems.JADE_ORE.get())).isEmpty(), "ores are not Alloy materials");
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------ data
    private static void persistence(GameTestHelper helper) {
        AlloyComposition c = comp(AlloyPiece.CHESTPLATE, AlloyMaterials.JADE, AlloyMaterials.JADE, AlloyMaterials.TOURMALINE,
                AlloyMaterials.TOURMALINE, AlloyMaterials.NEXITE);
        ItemStack stack = ModItems.ALLOY_CHESTPLATE.get().create(c);
        stack.setDamageValue(17);
        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        Tag saved = ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
        helper.assertTrue(saved.toString().contains("crazyalloy_revival:alloy_composition"), "the composition is not saved with the item: " + saved);
        ItemStack loaded = ItemStack.CODEC.parse(ops, saved).getOrThrow();
        helper.assertValueEqual(loaded.get(ModDataComponents.ALLOY_COMPOSITION.get()), c, "composition after save and load");
        helper.assertValueEqual(loaded.getDamageValue(), 17, "damage after save and load");
        helper.assertTrue(ItemStack.isSameItemSameComponents(stack, loaded), "the loaded stack differs");
        // Network (what multiplayer clients receive).
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        ItemStack.STREAM_CODEC.encode(buf, stack);
        ItemStack received = ItemStack.STREAM_CODEC.decode(buf);
        helper.assertValueEqual(received.get(ModDataComponents.ALLOY_COMPOSITION.get()), c, "composition sent over the network");
        // Moving between containers and copying keeps it.
        SimpleContainer chest = new SimpleContainer(27);
        chest.setItem(5, stack.copy());
        SimpleContainer other = new SimpleContainer(9);
        other.setItem(0, chest.removeItem(5, 1));
        helper.assertValueEqual(other.getItem(0).get(ModDataComponents.ALLOY_COMPOSITION.get()), c, "composition after moving between containers");
        // Pieces with different compositions never stack or merge.
        ItemStack otherMix = ModItems.ALLOY_CHESTPLATE.get().create(AlloyComposition.uniform(AlloyPiece.CHESTPLATE, AlloyMaterials.JADE));
        helper.assertFalse(ItemStack.isSameItemSameComponents(stack, otherMix), "two different compositions look the same");
        helper.assertValueEqual(stack.getMaxStackSize(), 1, "Alloy Armor stack size");
        // A stack without composition (e.g. /give without data) gives nothing and does not crash.
        ItemStack bare = new ItemStack(ModItems.ALLOY_HELMET.get());
        helper.assertTrue(AlloyPoints.of(bare).isEmpty(), "a bare piece gives points");
        helper.assertValueEqual(attr(bare, Attributes.ARMOR), 0.0, "a bare piece's armor");
        // An unknown material id (e.g. removed later) is kept, gives no points and counts as weak.
        AlloyComposition odd = new AlloyComposition(List.of(new AlloyComposition.Section(Identifier.parse("othermod:gone"), 6),
                new AlloyComposition.Section(AlloyMaterials.JADE.id(), 6), new AlloyComposition.Section(AlloyMaterials.JADE.id(), 4),
                new AlloyComposition.Section(AlloyMaterials.JADE.id(), 6), new AlloyComposition.Section(AlloyMaterials.JADE.id(), 4)));
        helper.assertValueEqual(odd.points(), Map.of(AlloyMaterials.JADE.id(), 4), "points with an unknown material");
        helper.succeed();
    }

    private static void stats(GameTestHelper helper) {
        // Uniform pieces equal their material's own armor piece.
        for (AlloyPiece piece : AlloyPiece.values()) {
            for (AlloyMaterial m : AlloyMaterials.all()) {
                ItemStack s = item(piece).create(AlloyComposition.uniform(piece, m));
                helper.assertValueEqual(attr(s, Attributes.ARMOR), (double) m.defense(piece.armorType()), piece + " " + m.id() + " armor");
                helper.assertValueEqual(attr(s, Attributes.ARMOR_TOUGHNESS), (double) m.stats().toughness(), piece + " " + m.id() + " toughness");
                helper.assertValueEqual(s.getMaxDamage(), m.durability(piece.armorType()), piece + " " + m.id() + " durability");
            }
        }
        ItemStack jadeHelmet = new ItemStack(ModItems.JADE_HELMET.get());
        ItemStack alloyJadeHelmet = ModItems.ALLOY_HELMET.get().create(AlloyComposition.uniform(AlloyPiece.HELMET, AlloyMaterials.JADE));
        helper.assertValueEqual(alloyJadeHelmet.getMaxDamage(), jadeHelmet.getMaxDamage(), "all-Jade Alloy Helmet vs Jade Helmet durability");
        // Mixed chestplate: A,B Tourmaline (12 cells), C,D Jade (16), E Nexite (10). Chest armor 7/6/6, toughness 1/0.5/1.5,
        // durability 22*16 / 20*16 / 21*16.
        AlloyComposition c = comp(AlloyPiece.CHESTPLATE, AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE, AlloyMaterials.JADE,
                AlloyMaterials.JADE, AlloyMaterials.NEXITE);
        ItemStack mixed = ModItems.ALLOY_CHESTPLATE.get().create(c);
        double armor = (12 * 7 + 16 * 6 + 10 * 6) / 38.0;                    // 6.32 -> 6.5
        double tough = (12 * 1.0 + 16 * 0.5 + 10 * 1.5) / 38.0;              // 0.92 -> 0.9
        int dur = (int) Math.round((12 * 352 + 16 * 320 + 10 * 336) / 38.0);  // 334
        helper.assertValueEqual(attr(mixed, Attributes.ARMOR), Math.round(armor * 2) / 2.0, "mixed chestplate armor");
        helper.assertValueEqual(attr(mixed, Attributes.ARMOR_TOUGHNESS), Math.round(tough * 10) / 10.0, "mixed chestplate toughness");
        helper.assertValueEqual(mixed.getMaxDamage(), dur, "mixed chestplate durability");
        helper.assertTrue(attr(mixed, Attributes.ARMOR) <= 7 && attr(mixed, Attributes.ARMOR) >= 6, "a mix must stay between its materials");
        // The attribute modifier uses the vanilla slot id, so one piece only ever adds its own slot's value.
        var mods = mixed.getAttributeModifiers().modifiers().stream().filter(e -> e.attribute().equals(Attributes.ARMOR)).toList();
        helper.assertValueEqual(mods.size(), 1, "armor modifiers on one piece");
        helper.assertValueEqual(mods.get(0).modifier().id(), Identifier.withDefaultNamespace("armor.chestplate"), "armor modifier id");
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------ table
    private static void uniformRecipes(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AlloyTableMenu menu = menu(helper, player);
        for (AlloyPiece piece : AlloyPiece.values()) {
            for (AlloyMaterial m : AlloyMaterials.all()) {
                fill(menu, AlloyLayouts.pattern(piece), uniform(piece, m), 1);
                ItemStack out = menu.getSlot(RESULT).getItem();
                helper.assertTrue(out.is(item(piece)), "uniform " + m.id() + " " + piece + " gave " + out);
                AlloyComposition c = AlloyArmorItem.composition(out);
                helper.assertValueEqual(c, AlloyComposition.uniform(piece, m), "uniform " + m.id() + " " + piece + " composition");
                helper.assertValueEqual(c.points(), Map.of(m.id(), piece.sections()), "uniform " + piece + " points");
            }
        }
        menu.removed(player);
        remove(helper, player);
        helper.succeed();
    }

    private static void mixedRecipe(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AlloyTableMenu menu = menu(helper, player);
        // Helmet: A Jade, B Tourmaline, C Nexite, D Tourmaline, E Jade.
        fill(menu, AlloyLayouts.HELMET, mix(AlloyMaterials.JADE, AlloyMaterials.TOURMALINE, AlloyMaterials.NEXITE, AlloyMaterials.TOURMALINE, AlloyMaterials.JADE), 1);
        AlloyComposition c = AlloyArmorItem.composition(menu.getSlot(RESULT).getItem());
        helper.assertTrue(c != null, "the mixed helmet did not craft");
        helper.assertValueEqual(ids(c), List.of(AlloyMaterials.JADE.id(), AlloyMaterials.TOURMALINE.id(), AlloyMaterials.NEXITE.id(),
                AlloyMaterials.TOURMALINE.id(), AlloyMaterials.JADE.id()), "section order A..E");
        helper.assertValueEqual(c.sections().stream().map(AlloyComposition.Section::cells).toList(), List.of(4, 6, 4, 6, 6), "cells per section");
        helper.assertValueEqual(c.points(), Map.of(AlloyMaterials.JADE.id(), 2, AlloyMaterials.TOURMALINE.id(), 2, AlloyMaterials.NEXITE.id(), 1), "mixed helmet points");
        // Chestplate with 2 Jade and 3 Tourmaline sections: 2 + 3 points, whatever the section sizes.
        fill(menu, AlloyLayouts.CHESTPLATE, mix(AlloyMaterials.JADE, AlloyMaterials.JADE, AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE), 1);
        c = AlloyArmorItem.composition(menu.getSlot(RESULT).getItem());
        helper.assertValueEqual(c.points(), Map.of(AlloyMaterials.JADE.id(), 2, AlloyMaterials.TOURMALINE.id(), 3), "2 Jade + 3 Tourmaline chestplate points");
        // Left and right differ: boots A (left shaft) Nexite, B (right shaft) Jade.
        fill(menu, AlloyLayouts.BOOTS, mix(AlloyMaterials.NEXITE, AlloyMaterials.JADE, AlloyMaterials.TOURMALINE, AlloyMaterials.JADE), 1);
        c = AlloyArmorItem.composition(menu.getSlot(RESULT).getItem());
        helper.assertValueEqual(ids(c), List.of(AlloyMaterials.NEXITE.id(), AlloyMaterials.JADE.id(), AlloyMaterials.TOURMALINE.id(), AlloyMaterials.JADE.id()), "asymmetric boots");
        menu.removed(player);
        remove(helper, player);
        helper.succeed();
    }

    private static void rejects(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AlloyTableMenu menu = menu(helper, player);
        var recipe = (AlloyArmorRecipe) helper.getLevel().getServer().getRecipeManager()
                .byKey(ResourceKey.create(Registries.RECIPE, CrazyAlloyRevival.id("alloy_table/alloy_helmet"))).orElseThrow().value();
        Map<Character, Item> jade = uniform(AlloyPiece.HELMET, AlloyMaterials.JADE);
        fill(menu, AlloyLayouts.HELMET, jade, 1);
        helper.assertTrue(menu.getSlot(RESULT).hasItem(), "the full helmet should craft");
        // Section A (cells 0,1,7,8) with one Tourmaline: mixed.
        menu.getSlot(GRID + 8).set(new ItemStack(ModItems.TOURMALINE.get()));
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "a section with two materials must not craft");
        helper.assertValueEqual(recipe.check(menu.input()).sections().get(0).state(), AlloyArmorRecipe.State.MIXED, "state of the mixed section");
        // A non-alloy item.
        menu.getSlot(GRID + 8).set(new ItemStack(Items.IRON_INGOT));
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "an Iron Ingot in a section must not craft");
        helper.assertValueEqual(recipe.check(menu.input()).sections().get(0).state(), AlloyArmorRecipe.State.INVALID, "state with an Iron Ingot");
        // The ore block is not the material.
        menu.getSlot(GRID + 8).set(new ItemStack(ModItems.JADE_ORE.get()));
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "Jade Ore must not count as Jade");
        // A missing cell.
        menu.getSlot(GRID + 8).set(ItemStack.EMPTY);
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "an incomplete section must not craft");
        helper.assertValueEqual(recipe.check(menu.input()).sections().get(0).state(), AlloyArmorRecipe.State.INCOMPLETE, "state of the incomplete section");
        menu.getSlot(GRID + 8).set(new ItemStack(ModItems.JADE.get()));
        helper.assertTrue(menu.getSlot(RESULT).hasItem(), "restored helmet should craft again");
        // An item in a cell that must stay empty (row 3, column 3: the face opening).
        menu.getSlot(GRID + 2 * 7 + 3).set(new ItemStack(ModItems.JADE.get()));
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "an item in an empty cell must not craft");
        helper.assertValueEqual(recipe.check(menu.input()).strayCells(), List.of(2 * 7 + 3), "stray cells");
        menu.getSlot(GRID + 2 * 7 + 3).set(ItemStack.EMPTY);
        // The helmet pattern moved down one row is not accepted (fixed position).
        List<String> shifted = new ArrayList<>(List.of("......."));
        shifted.addAll(AlloyLayouts.HELMET.subList(0, 6));
        fill(menu, shifted, jade, 1);
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "a shifted pattern must not craft");
        // Completely empty section.
        fill(menu, AlloyLayouts.HELMET, jade, 1);
        for (int i : new int[] {0, 1, 7, 8}) {
            menu.getSlot(GRID + i).set(ItemStack.EMPTY);
        }
        helper.assertValueEqual(recipe.check(menu.input()).sections().get(0).state(), AlloyArmorRecipe.State.EMPTY, "state of an empty section");
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "a missing section must not craft");
        menu.removed(player);
        remove(helper, player);
        helper.succeed();
    }

    private static void consumption(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AlloyTableMenu menu = menu(helper, player);
        // 3 items per cell; chestplate = 38 cells, 2 Jade + 3 Tourmaline sections (12 Jade cells, 26 Tourmaline cells).
        fill(menu, AlloyLayouts.CHESTPLATE, mix(AlloyMaterials.JADE, AlloyMaterials.JADE, AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE), 3);
        helper.assertValueEqual(gridCount(menu), 38 * 3, "items placed");
        // Plain click: one piece on the cursor, one item used from every cell.
        menu.clicked(RESULT, 0, ContainerInput.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(ModItems.ALLOY_CHESTPLATE.get()), "clicking the result should pick the chestplate up");
        helper.assertValueEqual(gridCount(menu), 38 * 2, "items left after one craft");
        helper.assertTrue(menu.getSlot(RESULT).getItem().is(ModItems.ALLOY_CHESTPLATE.get()), "the result is offered again");
        // Clicking again while holding a piece does nothing (armor does not stack).
        menu.clicked(RESULT, 0, ContainerInput.PICKUP, player);
        helper.assertValueEqual(gridCount(menu), 38 * 2, "a second click with a full cursor must not use items");
        player.getInventory().add(menu.getCarried().copy());
        menu.setCarried(ItemStack.EMPTY);
        // Shift-click: crafts while the grid still makes the same piece (2 more), into the inventory.
        menu.clicked(RESULT, 0, ContainerInput.QUICK_MOVE, player);
        helper.assertValueEqual(countInInventory(player, ModItems.ALLOY_CHESTPLATE.get()), 3, "chestplates after shift-click");
        helper.assertValueEqual(gridCount(menu), 0, "grid after shift-click");
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "an empty grid gives nothing");
        helper.assertValueEqual(countInInventory(player, ModItems.JADE.get()) + countInInventory(player, ModItems.TOURMALINE.get()), 0,
                "no material should come back");
        for (ItemStack s : player.getInventory()) {
            if (s.is(ModItems.ALLOY_CHESTPLATE.get())) {
                helper.assertValueEqual(AlloyArmorItem.composition(s).points(), Map.of(AlloyMaterials.JADE.id(), 2, AlloyMaterials.TOURMALINE.id(), 3), "crafted composition");
            }
        }
        // Uneven stacks: the craft stops when the first cell runs out; leftovers go back on close.
        fill(menu, AlloyLayouts.BOOTS, uniform(AlloyPiece.BOOTS, AlloyMaterials.NEXITE), 2);
        menu.getSlot(GRID + 2 * 7 + 1).set(new ItemStack(ModItems.NEXITE_CRYSTAL.get(), 1));
        menu.clicked(RESULT, 0, ContainerInput.QUICK_MOVE, player);
        helper.assertValueEqual(countInInventory(player, ModItems.ALLOY_BOOTS.get()), 1, "boots made from uneven stacks");
        helper.assertValueEqual(gridCount(menu), 23, "Nexite left in the grid (24 cells, 2 each, one cell had 1)");
        helper.assertFalse(menu.getSlot(RESULT).hasItem(), "one cell is now empty: no result");
        menu.removed(player);
        helper.assertValueEqual(countInInventory(player, ModItems.NEXITE_CRYSTAL.get()), 23, "closing the table returns the leftovers");
        remove(helper, player);
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------ points & effects
    private static void points(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        ItemStack chest = ModItems.ALLOY_CHESTPLATE.get().create(comp(AlloyPiece.CHESTPLATE, AlloyMaterials.JADE, AlloyMaterials.JADE,
                AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE));
        ItemStack helmet = ModItems.ALLOY_HELMET.get().create(comp(AlloyPiece.HELMET, AlloyMaterials.JADE, AlloyMaterials.NEXITE,
                AlloyMaterials.JADE, AlloyMaterials.NEXITE, AlloyMaterials.NEXITE));
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        helper.assertValueEqual(AlloyPoints.equipped(player), Map.of(AlloyMaterials.JADE.id(), 2, AlloyMaterials.TOURMALINE.id(), 3), "chestplate only");
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        helper.assertValueEqual(AlloyPoints.equipped(player), Map.of(AlloyMaterials.JADE.id(), 4, AlloyMaterials.TOURMALINE.id(), 3, AlloyMaterials.NEXITE.id(), 3),
                "chestplate + helmet");
        // Only worn pieces count: in the hand or in the inventory it adds nothing.
        player.setItemSlot(EquipmentSlot.MAINHAND, ModItems.ALLOY_BOOTS.get().create(AlloyComposition.uniform(AlloyPiece.BOOTS, AlloyMaterials.JADE)));
        player.getInventory().add(ModItems.ALLOY_LEGGINGS.get().create(AlloyComposition.uniform(AlloyPiece.LEGGINGS, AlloyMaterials.JADE)));
        helper.assertValueEqual(AlloyPoints.equipped(player).get(AlloyMaterials.JADE.id()), 4, "held or carried pieces must not count");
        // A piece forced into the wrong slot does not count either.
        player.setItemSlot(EquipmentSlot.FEET, helmet.copy());
        helper.assertValueEqual(AlloyPoints.equipped(player).get(AlloyMaterials.JADE.id()), 4, "a helmet in the feet slot must not count");
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        // Full set: 19 sections.
        for (AlloyPiece piece : AlloyPiece.values()) {
            player.setItemSlot(piece.slot(), item(piece).create(AlloyComposition.uniform(piece, AlloyMaterials.TOURMALINE)));
        }
        helper.assertValueEqual(AlloyPoints.equipped(player), Map.of(AlloyMaterials.TOURMALINE.id(), 19), "full Tourmaline set");
        // Comparison used by the tooltip: replacing the helmet with a Jade one.
        ItemStack jadeHelmet = ModItems.ALLOY_HELMET.get().create(AlloyComposition.uniform(AlloyPiece.HELMET, AlloyMaterials.JADE));
        helper.assertValueEqual(AlloyPoints.equippedReplacing(player, EquipmentSlot.HEAD, jadeHelmet),
                Map.of(AlloyMaterials.TOURMALINE.id(), 14, AlloyMaterials.JADE.id(), 5), "points if the helmet were replaced");
        // Armor attribute of the whole set equals the sum of the pieces (2+7+5+2 for Tourmaline).
        // Mock players are not ticked by the server; tick it by hand so the game applies the equipment attributes.
        for (int i = 0; i < 3; i++) {
            player.doTick();
        }
        helper.assertValueEqual((double) player.getArmorValue(), 16.0, "armor of a full Tourmaline Alloy set");
        // Swapping pieces several times never adds armor twice.
        for (int i = 0; i < 3; i++) {
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            player.doTick();
            player.setItemSlot(EquipmentSlot.HEAD, ModItems.ALLOY_HELMET.get().create(AlloyComposition.uniform(AlloyPiece.HELMET, AlloyMaterials.TOURMALINE)));
            player.doTick();
        }
        helper.assertValueEqual((double) player.getArmorValue(), 16.0, "armor after swapping the helmet three times");
        remove(helper, player);
        helper.succeed();
    }

    private static AttributeInstance speed(ServerPlayer p) {
        return p.getAttribute(Attributes.MOVEMENT_SPEED);
    }

    private static long count(AttributeInstance inst, Identifier id) {
        return inst.getModifiers().stream().filter(m -> m.id().equals(id)).count();
    }

    private static void effects(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Identifier jadeId = AlloyArmorEffects.modifierId(AlloyMaterials.JADE.id());
        var rule = RevivalConfig.alloyRule(AlloyMaterials.JADE.id());
        helper.assertValueEqual(rule.type(), AlloyEffectType.MOVEMENT_SPEED, "Jade effect type (default config)");
        ItemStack chest = ModItems.ALLOY_CHESTPLATE.get().create(comp(AlloyPiece.CHESTPLATE, AlloyMaterials.JADE, AlloyMaterials.JADE,
                AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE, AlloyMaterials.TOURMALINE));
        ItemStack helmet = ModItems.ALLOY_HELMET.get().create(comp(AlloyPiece.HELMET, AlloyMaterials.JADE, AlloyMaterials.JADE,
                AlloyMaterials.NEXITE, AlloyMaterials.NEXITE, AlloyMaterials.NEXITE));
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        AlloyArmorEffects.refresh(player);
        helper.assertValueEqual(speed(player).getModifier(jadeId).amount(), rule.value(2), "speed with 2 Jade points");
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        for (int i = 0; i < 5; i++) {
            AlloyArmorEffects.refresh(player);  // refreshing again and again must not stack
        }
        helper.assertValueEqual(count(speed(player), jadeId), 1L, "Jade speed modifiers after repeated refreshes");
        helper.assertValueEqual(speed(player).getModifier(jadeId).amount(), rule.value(4), "speed with 4 Jade points");
        // Nexite has no effect yet: no modifier anywhere.
        Identifier nexiteId = AlloyArmorEffects.modifierId(AlloyMaterials.NEXITE.id());
        for (AlloyEffectType t : AlloyEffectType.values()) {
            if (t.attribute() != null && player.getAttribute(t.attribute()) != null) {
                helper.assertTrue(player.getAttribute(t.attribute()).getModifier(nexiteId) == null, "Nexite must not change " + t);
            }
        }
        // Replacing the helmet with a Tourmaline one lowers Jade back to 2.
        player.setItemSlot(EquipmentSlot.HEAD, ModItems.ALLOY_HELMET.get().create(AlloyComposition.uniform(AlloyPiece.HELMET, AlloyMaterials.TOURMALINE)));
        AlloyArmorEffects.refresh(player);
        helper.assertValueEqual(speed(player).getModifier(jadeId).amount(), rule.value(2), "speed after replacing the helmet");
        // Taking everything off removes the bonus completely.
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        AlloyArmorEffects.refresh(player);
        helper.assertTrue(speed(player).getModifier(jadeId) == null, "a speed bonus was left behind");
        helper.assertValueEqual(speed(player).getValue(), speed(player).getBaseValue(), "speed back to base");
        // Full Jade set reaches the cap.
        for (AlloyPiece piece : AlloyPiece.values()) {
            player.setItemSlot(piece.slot(), item(piece).create(AlloyComposition.uniform(piece, AlloyMaterials.JADE)));
        }
        AlloyArmorEffects.refresh(player);
        helper.assertValueEqual(speed(player).getModifier(jadeId).amount(), Math.min(rule.max(), rule.perPoint() * 19), "full Jade set speed");
        // Old Jade armor gives no Alloy effect.
        for (AlloyPiece piece : AlloyPiece.values()) {
            player.setItemSlot(piece.slot(), ItemStack.EMPTY);
        }
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.JADE_HELMET.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JADE_CHESTPLATE.get()));
        AlloyArmorEffects.refresh(player);
        helper.assertTrue(speed(player).getModifier(jadeId) == null, "old Jade armor gave an Alloy bonus");
        remove(helper, player);
        helper.succeed();
    }

    private static void regenerationAndConfig(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (AlloyPiece piece : AlloyPiece.values()) {
            player.setItemSlot(piece.slot(), item(piece).create(AlloyComposition.uniform(piece, AlloyMaterials.TOURMALINE)));
        }
        var rule = RevivalConfig.alloyRule(AlloyMaterials.TOURMALINE.id());
        helper.assertValueEqual(rule.type(), AlloyEffectType.REGENERATION, "Tourmaline effect type (default config)");
        player.setHealth(10.0F);
        var points = AlloyArmorEffects.refresh(player);
        for (int i = 0; i < 30; i++) {
            AlloyArmorEffects.regenerate(player, points);  // 30 seconds
        }
        double expected = rule.value(19) / 2.0;  // per minute -> half a minute
        helper.assertTrue(Math.abs(player.getHealth() - 10.0 - expected) < 0.01, "30 s of Tourmaline regeneration healed " + (player.getHealth() - 10.0) + ", expected " + expected);
        // No Tourmaline, no healing.
        for (AlloyPiece piece : AlloyPiece.values()) {
            player.setItemSlot(piece.slot(), item(piece).create(AlloyComposition.uniform(piece, AlloyMaterials.JADE)));
        }
        float before = player.getHealth();
        AlloyArmorEffects.regenerate(player, AlloyArmorEffects.refresh(player));
        helper.assertValueEqual(player.getHealth(), before, "Jade must not heal");
        // The conversion is configurable: give Nexite MAX_HEALTH (2 per point, max 6), then switch it off again.
        var cfg = RevivalConfig.ALLOY_EFFECTS.get("nexite");
        var oldType = cfg.type().get();
        double oldPer = cfg.perPoint().get(), oldMax = cfg.max().get();
        int oldMin = cfg.minPoints().get();
        try {
            cfg.type().set(AlloyEffectType.MAX_HEALTH);
            cfg.perPoint().set(2.0);
            cfg.max().set(6.0);
            cfg.minPoints().set(2);
            player.setItemSlot(EquipmentSlot.HEAD, ModItems.ALLOY_HELMET.get().create(comp(AlloyPiece.HELMET, AlloyMaterials.NEXITE,
                    AlloyMaterials.JADE, AlloyMaterials.JADE, AlloyMaterials.JADE, AlloyMaterials.JADE)));
            AlloyArmorEffects.refresh(player);
            Identifier nexiteId = AlloyArmorEffects.modifierId(AlloyMaterials.NEXITE.id());
            var health = player.getAttribute(Attributes.MAX_HEALTH);
            helper.assertTrue(health.getModifier(nexiteId) == null, "1 Nexite point is below minPoints 2");
            player.setItemSlot(EquipmentSlot.HEAD, ModItems.ALLOY_HELMET.get().create(AlloyComposition.uniform(AlloyPiece.HELMET, AlloyMaterials.NEXITE)));
            AlloyArmorEffects.refresh(player);
            helper.assertValueEqual(health.getModifier(nexiteId).amount(), 6.0, "5 Nexite points capped at 6 health");
            helper.assertValueEqual(player.getMaxHealth(), 26.0F, "max health with the Nexite bonus");
            player.setHealth(26.0F);
            cfg.type().set(AlloyEffectType.NONE);
            AlloyArmorEffects.refresh(player);
            helper.assertTrue(health.getModifier(nexiteId) == null, "switching the effect off must remove it");
            helper.assertValueEqual(player.getHealth(), 20.0F, "health is clamped to the new maximum");
        } finally {
            cfg.type().set(oldType);
            cfg.perPoint().set(oldPer);
            cfg.max().set(oldMax);
            cfg.minPoints().set(oldMin);
        }
        remove(helper, player);
        helper.succeed();
    }

    /** Without calling refresh: equipping and unequipping updates the bonus through the game's own events. */
    private static void effectsByEvents(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Identifier jadeId = AlloyArmorEffects.modifierId(AlloyMaterials.JADE.id());
        // Mock players are not ticked by the server: tick it by hand (the real player tick, with its equipment-change
        // detection and tick events), and never call refresh here.
        player.setItemSlot(EquipmentSlot.FEET, ModItems.ALLOY_BOOTS.get().create(AlloyComposition.uniform(AlloyPiece.BOOTS, AlloyMaterials.JADE)));
        player.doTick();
        helper.assertTrue(speed(player).getModifier(jadeId) != null, "putting on Jade boots gave no speed bonus");
        helper.assertValueEqual(speed(player).getModifier(jadeId).amount(), RevivalConfig.alloyRule(AlloyMaterials.JADE.id()).value(4), "Jade boots speed");
        for (int i = 0; i < 45; i++) {
            player.doTick();  // two once-a-second refreshes on top
        }
        helper.assertValueEqual(count(speed(player), jadeId), 1L, "speed modifiers after 45 ticks");
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        player.doTick();
        helper.assertTrue(speed(player).getModifier(jadeId) == null, "taking the boots off left the bonus");
        // Breaking the boots (they vanish from the slot) also removes it.
        ItemStack boots = ModItems.ALLOY_BOOTS.get().create(AlloyComposition.uniform(AlloyPiece.BOOTS, AlloyMaterials.JADE));
        player.setItemSlot(EquipmentSlot.FEET, boots);
        player.doTick();
        boots.shrink(1);
        player.doTick();
        helper.assertTrue(speed(player).getModifier(jadeId) == null, "broken boots left the bonus");
        remove(helper, player);
        helper.succeed();
    }

    private static void pickup(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 1, 2.5)));
        AlloyComposition c = comp(AlloyPiece.LEGGINGS, AlloyMaterials.NEXITE, AlloyMaterials.JADE, AlloyMaterials.TOURMALINE, AlloyMaterials.JADE, AlloyMaterials.NEXITE);
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 1.2, 2.5));
        ItemEntity drop = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, ModItems.ALLOY_LEGGINGS.get().create(c));
        drop.setNoPickUpDelay();
        helper.getLevel().addFreshEntity(drop);
        helper.assertValueEqual(drop.getItem().get(ModDataComponents.ALLOY_COMPOSITION.get()), c, "dropped item composition");
        drop.playerTouch(player);
        helper.assertTrue(drop.isRemoved() || drop.getItem().isEmpty(), "the player did not pick the leggings up");
        ItemStack got = ItemStack.EMPTY;
        for (ItemStack s : player.getInventory()) {
            if (s.is(ModItems.ALLOY_LEGGINGS.get())) {
                got = s;
            }
        }
        helper.assertValueEqual(got.get(ModDataComponents.ALLOY_COMPOSITION.get()), c, "composition after picking up");
        // Throwing it again keeps it too.
        ItemEntity thrown = player.drop(got.copy(), false);
        helper.assertTrue(thrown != null && thrown.getItem().get(ModDataComponents.ALLOY_COMPOSITION.get()).equals(c), "composition after throwing");
        remove(helper, player);
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------ textures
    private static int[] readIndex(GameTestHelper helper, String piece, int[] size) {
        String path = "/assets/crazyalloy_revival/textures/alloy_armor/" + piece + "_index.png";
        try (InputStream in = AlloyArmorGameTests.class.getResourceAsStream(path)) {
            helper.assertTrue(in != null, "missing " + path);
            BufferedImage img = ImageIO.read(in);
            size[0] = img.getWidth();
            size[1] = img.getHeight();
            return img.getRGB(0, 0, size[0], size[1], null, 0, size[0]);
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void textures(GameTestHelper helper) {
        for (AlloyPiece piece : AlloyPiece.values()) {
            int[] size = new int[2];
            int[] index = readIndex(helper, piece.id(), size);
            helper.assertValueEqual(size[0], 128, piece + " index width");
            Set<Integer> sections = new HashSet<>();
            boolean seams = false;
            for (int p : index) {
                if ((p >>> 24) < 128) {
                    continue;
                }
                if ((p & 0xFF) > 127) {
                    seams = true;
                } else {
                    sections.add(Math.round(((p >> 16) & 0xFF) / 32.0F));
                }
            }
            Set<Integer> expected = new HashSet<>();
            for (int s = 0; s < piece.sections(); s++) {
                expected.add(s);
            }
            helper.assertValueEqual(sections, expected, piece + " worn index map sections (every section must show)");
            helper.assertTrue(seams, piece + " has no seams between sections");
            // Paint with a different material per section and check the colors land in the right places.
            AlloyMaterial[] mats = {AlloyMaterials.JADE, AlloyMaterials.TOURMALINE, AlloyMaterials.NEXITE, AlloyMaterials.TOURMALINE, AlloyMaterials.JADE};
            List<Identifier> ids = new ArrayList<>();
            for (int s = 0; s < piece.sections(); s++) {
                ids.add(mats[s].id());
            }
            int[] out = AlloyTextureComposer.compose(index, ids);
            for (int i = 0; i < index.length; i++) {
                int p = index[i];
                if ((p >>> 24) < 128) {
                    helper.assertValueEqual(out[i], 0, piece + " transparent pixel painted");
                } else if ((p & 0xFF) > 127) {
                    helper.assertValueEqual(out[i], AlloyTextureComposer.SEAM, piece + " seam pixel");
                } else {
                    int s = Math.round(((p >> 16) & 0xFF) / 32.0F);
                    int t = Math.round(((p >> 8) & 0xFF) / 48.0F);
                    helper.assertValueEqual(out[i], mats[s].palette()[t], piece + " pixel of section " + s + " tone " + t);
                }
            }
        }
        // Left and right have their own texture areas: chestplate section A (left shoulder = wearer's right arm, UV 40,16)
        // and B (right shoulder = wearer's left arm, UV 40,32 in the Alloy model).
        int[] size = new int[2];
        int[] chest = readIndex(helper, "chestplate", size);
        helper.assertValueEqual(sectionAt(chest, size[0], 2 * 45, 2 * 25), 0, "chestplate wearer's right arm front");
        helper.assertValueEqual(sectionAt(chest, size[0], 2 * 45, 2 * 41), 1, "chestplate wearer's left arm front");
        int[] boots = readIndex(helper, "boots", size);
        helper.assertValueEqual(sectionAt(boots, size[0], 2 * 5 + 1, 2 * 27 + 1), 0, "boots wearer's right shaft");
        helper.assertValueEqual(sectionAt(boots, size[0], 2 * 5 + 1, 2 * 43 + 1), 1, "boots wearer's left shaft");
        helper.assertValueEqual(sectionAt(boots, size[0], 2 * 5 + 1, 2 * 30 + 1), 2, "boots wearer's right foot");
        helper.assertValueEqual(sectionAt(boots, size[0], 2 * 5 + 1, 2 * 46 + 1), 3, "boots wearer's left foot");
        // Inventory icons: every (section, tone) mask exists, and every section has visible pixels.
        for (AlloyPiece piece : AlloyPiece.values()) {
            for (int s = 0; s < piece.sections(); s++) {
                int pixels = 0;
                for (int t = 0; t < 5; t++) {
                    String path = "/assets/crazyalloy_revival/textures/item/alloy_armor/" + piece.id() + "_r" + s + "_t" + t + ".png";
                    try (InputStream in = AlloyArmorGameTests.class.getResourceAsStream(path)) {
                        helper.assertTrue(in != null, "missing " + path);
                        BufferedImage img = ImageIO.read(in);
                        for (int p : img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth())) {
                            if ((p >>> 24) > 0) {
                                pixels++;
                            }
                        }
                    } catch (java.io.IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                helper.assertTrue(pixels >= 12, piece + " icon section " + s + " has only " + pixels + " pixels");
            }
        }
        helper.succeed();
    }

    /** Section at a pixel of an index map, or -1 if transparent or a seam. */
    private static int sectionAt(int[] index, int width, int x, int y) {
        int p = index[y * width + x];
        if ((p >>> 24) < 128 || (p & 0xFF) > 127) {
            return -1;
        }
        return Math.round(((p >> 16) & 0xFF) / 32.0F);
    }
}
