package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Items of the Corrupted Sector (1.0.0 part 6). They are shown at the end of the Tech tab, after the Aero Gardens. */
public final class CorruptItems {
    public static final List<DeferredItem<? extends Item>> TAB_ORDER = new ArrayList<>();

    private CorruptItems() {}

    public static void init() {
    }

    public static final DeferredItem<?> CORRUPTED_TURF = block(CorruptBlocks.CORRUPTED_TURF);
    public static final DeferredItem<?> OVERSATURATED_GRASS = block(CorruptBlocks.OVERSATURATED_GRASS);
    public static final DeferredItem<?> FAULT_GRID = block(CorruptBlocks.FAULT_GRID);
    public static final DeferredItem<?> NULL_BLOCK = block(CorruptBlocks.NULL_BLOCK);
    public static final DeferredItem<?> CORRUPTED_TILE = block(CorruptBlocks.CORRUPTED_TILE);
    public static final DeferredItem<?> CORRUPTED_INLAY = block(CorruptBlocks.CORRUPTED_INLAY);
    public static final DeferredItem<?> CORRUPTED_GLASS = block(CorruptBlocks.CORRUPTED_GLASS);
    public static final DeferredItem<?> FROZEN_CURRENT = block(CorruptBlocks.FROZEN_CURRENT);
    public static final DeferredItem<?> CORRUPTED_LOG = block(CorruptBlocks.CORRUPTED_LOG);
    public static final DeferredItem<?> CORRUPTED_LEAVES = block(CorruptBlocks.CORRUPTED_LEAVES);
    public static final DeferredItem<?> CORRUPTED_SAPLING = block(CorruptBlocks.CORRUPTED_SAPLING);
    public static final DeferredItem<?> FLICKER_BLOOM = block(CorruptBlocks.FLICKER_BLOOM);
    public static final DeferredItem<?> STATIC_GRASS = block(CorruptBlocks.STATIC_GRASS);

    /** Left by Parasitic Viruses: a component for interference and control devices. */
    public static final DeferredItem<Item> VIRAL_RESIDUE = tab(ModItems.ITEMS.registerSimpleItem("viral_residue"));
    /** The unstable material of the sector, reserved for movement and projection technology. */
    public static final DeferredItem<Item> DISTORTION_FRAGMENT = tab(ModItems.ITEMS.registerSimpleItem("distortion_fragment", p -> p.rarity(Rarity.UNCOMMON)));
    /** A piece of a damaged record, for an Archive Panel. */
    public static final DeferredItem<Item> RECORD_FRAGMENT = tab(ModItems.ITEMS.registerSimpleItem("record_fragment"));
    /** An Aero Gardens component that keeps unstable energy in place. */
    public static final DeferredItem<Item> STABLE_CORE = tab(ModItems.ITEMS.registerSimpleItem("stable_core"));
    /** A casing of interface alloy, the frame of every module. */
    public static final DeferredItem<Item> INTERFACE_ALLOY_CASING = tab(ModItems.ITEMS.registerSimpleItem("interface_alloy_casing"));
    /** A stabilised distortion fragment in a casing: controls part of the distortion. */
    public static final DeferredItem<Item> DISTORTION_MODULE = tab(ModItems.ITEMS.registerSimpleItem("distortion_module", p -> p.rarity(Rarity.UNCOMMON)));
    /** The Administrator's reward: a module for advanced technology (its uses come in a later part). */
    public static final DeferredItem<Item> ADMINISTRATION_MODULE = tab(ModItems.ITEMS.registerSimpleItem("administration_module", p -> p.rarity(Rarity.EPIC).stacksTo(16)));

    public static final DeferredItem<?> FAULT_PLATFORM = tab(ModItems.ITEMS.registerSimpleBlockItem(CorruptBlocks.FAULT_PLATFORM, p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<?> FAULT_STABILIZER = block(CorruptBlocks.FAULT_STABILIZER);
    public static final DeferredItem<?> QUARANTINE_BARRIER = tab(ModItems.ITEMS.registerSimpleBlockItem(CorruptBlocks.QUARANTINE_BARRIER, p -> p.rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<?> RESTORATION_STATION = tab(ModItems.ITEMS.registerSimpleBlockItem(CorruptBlocks.RESTORATION_STATION, p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<?> QUARANTINE_GATE = tab(ModItems.ITEMS.registerSimpleBlockItem(CorruptBlocks.QUARANTINE_GATE, p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<?> ARCHIVE_PANEL = tab(ModItems.ITEMS.registerSimpleBlockItem(CorruptBlocks.ARCHIVE_PANEL, p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<?> SPIRE_RELAY = tab(ModItems.ITEMS.registerSimpleBlockItem(CorruptBlocks.SPIRE_RELAY, p -> p.rarity(Rarity.RARE)));
    public static final DeferredItem<?> ADMIN_CONSOLE = tab(ModItems.ITEMS.registerSimpleBlockItem(CorruptBlocks.ADMIN_CONSOLE, p -> p.rarity(Rarity.EPIC)));

    public static final DeferredItem<SpawnEggItem> PARASITIC_VIRUS_SPAWN_EGG = egg("parasitic_virus", () -> CorruptEntities.PARASITIC_VIRUS.get());
    public static final DeferredItem<SpawnEggItem> GLITCH_SPAWN_EGG = egg("glitch", () -> CorruptEntities.GLITCH.get());
    public static final DeferredItem<SpawnEggItem> DUPLICATOR_SPAWN_EGG = egg("duplicator", () -> CorruptEntities.DUPLICATOR.get());
    public static final DeferredItem<SpawnEggItem> HUNGRY_ARCHIVE_SPAWN_EGG = egg("hungry_archive", () -> CorruptEntities.HUNGRY_ARCHIVE.get());
    public static final DeferredItem<SpawnEggItem> QUARANTINE_SENTINEL_SPAWN_EGG = egg("quarantine_sentinel", () -> CorruptEntities.QUARANTINE_SENTINEL.get());
    public static final DeferredItem<SpawnEggItem> ADMINISTRATOR_SPAWN_EGG = egg("administrator", () -> CorruptEntities.ADMINISTRATOR.get());

    /** Projectile looks (not in the tab). */
    public static final DeferredItem<Item> DATA_BOLT = ModItems.ITEMS.registerSimpleItem("data_bolt");
    public static final DeferredItem<Item> QUARANTINE_BOLT = ModItems.ITEMS.registerSimpleItem("quarantine_bolt");

    private static DeferredItem<SpawnEggItem> egg(String name, java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type) {
        return tab(ModItems.ITEMS.registerItem(name + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get()))));
    }

    private static DeferredItem<?> block(DeferredBlock<? extends Block> block) {
        return tab(ModItems.ITEMS.registerSimpleBlockItem(block));
    }

    private static <I extends Item> DeferredItem<I> tab(DeferredItem<I> item) {
        TAB_ORDER.add(item);
        return item;
    }
}
