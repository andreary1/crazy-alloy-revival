package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Items of the Aero Gardens (1.0.0 part 2). They are shown at the end of the Tech tab, in this order. */
public final class AeroItems {
    public static final List<DeferredItem<? extends Item>> TAB_ORDER = new ArrayList<>();

    private AeroItems() {}

    public static void init() {
    }

    public static final DeferredItem<?> AERO_TILE = block(AeroBlocks.AERO_TILE);
    public static final DeferredItem<?> AERO_TILE_INLAY = block(AeroBlocks.AERO_TILE_INLAY);
    public static final DeferredItem<?> AERO_METAL = block(AeroBlocks.AERO_METAL);
    public static final DeferredItem<?> AERO_GLASS = block(AeroBlocks.AERO_GLASS);
    public static final DeferredItem<?> AERO_LAMP = block(AeroBlocks.AERO_LAMP);
    public static final DeferredItem<?> BUBBLE_LAMP = block(AeroBlocks.BUBBLE_LAMP);
    public static final DeferredItem<?> AERO_LOG = block(AeroBlocks.AERO_LOG);
    public static final DeferredItem<?> AERO_LEAVES = block(AeroBlocks.AERO_LEAVES);
    public static final DeferredItem<?> AERO_SAPLING = block(AeroBlocks.AERO_SAPLING);
    public static final DeferredItem<?> PALE_BLOOM = block(AeroBlocks.PALE_BLOOM);
    public static final DeferredItem<?> BROADLEAF = block(AeroBlocks.BROADLEAF);
    public static final DeferredItem<BlockItem> BUBBLE_BLOOM_SEEDS = tab(ModItems.ITEMS.registerItem("bubble_bloom_seeds",
            p -> new BlockItem(AeroBlocks.BUBBLE_BLOOM_CROP.get(), p), p -> p.useItemDescriptionPrefix()));
    public static final FoodProperties BUBBLE_BLOOM_FOOD = new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).alwaysEdible().build();
    public static final Consumable BUBBLE_BLOOM_CONSUMABLE = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 600, 0))).build();
    /** The bud of the Bubble Bloom: food (Water Breathing for 30 s) and a treat Aero Dolphins love. */
    public static final DeferredItem<Item> BUBBLE_BLOOM = tab(ModItems.ITEMS.registerSimpleItem("bubble_bloom",
            p -> p.food(BUBBLE_BLOOM_FOOD).component(DataComponents.CONSUMABLE, BUBBLE_BLOOM_CONSUMABLE)));
    /** Translucent gel gathered (in a glass bottle) from a Bubble Glider. */
    public static final DeferredItem<Item> BUBBLE_GEL = tab(ModItems.ITEMS.registerSimpleItem("bubble_gel", p -> p.stacksTo(16)));
    public static final DeferredItem<?> TRANSIT_PAD = block(AeroBlocks.TRANSIT_PAD);
    public static final DeferredItem<?> IRRIGATION_UNIT = block(AeroBlocks.IRRIGATION_UNIT);
    public static final DeferredItem<?> TOWER_CONTROL_PANEL = tab(ModItems.ITEMS.registerSimpleBlockItem(AeroBlocks.TOWER_CONTROL_PANEL, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<?> AERO_BARRIER = tab(ModItems.ITEMS.registerSimpleBlockItem(AeroBlocks.AERO_BARRIER, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<?> SUSPENDED_CURRENT = tab(ModItems.ITEMS.registerSimpleBlockItem(AeroBlocks.SUSPENDED_CURRENT, p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<?> RETURN_TERMINAL = tab(ModItems.ITEMS.registerSimpleBlockItem(AeroBlocks.RETURN_TERMINAL, p -> p.rarity(Rarity.EPIC)));
    public static final DeferredItem<SpawnEggItem> AERO_DOLPHIN_SPAWN_EGG = tab(ModItems.ITEMS.registerItem("aero_dolphin_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(AeroEntities.AERO_DOLPHIN.get()))));
    public static final DeferredItem<SpawnEggItem> AERO_FISH_SPAWN_EGG = tab(ModItems.ITEMS.registerItem("aero_fish_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(AeroEntities.AERO_FISH.get()))));
    public static final DeferredItem<SpawnEggItem> BUBBLE_GLIDER_SPAWN_EGG = tab(ModItems.ITEMS.registerItem("bubble_glider_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(AeroEntities.BUBBLE_GLIDER.get()))));
    public static final DeferredItem<SpawnEggItem> AERO_ASSISTANT_SPAWN_EGG = tab(ModItems.ITEMS.registerItem("aero_assistant_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(AeroEntities.AERO_ASSISTANT.get()))));

    private static DeferredItem<?> block(DeferredBlock<? extends Block> block) {
        return tab(ModItems.ITEMS.registerSimpleBlockItem(block));
    }

    private static <I extends Item> DeferredItem<I> tab(DeferredItem<I> item) {
        TAB_ORDER.add(item);
        return item;
    }
}
