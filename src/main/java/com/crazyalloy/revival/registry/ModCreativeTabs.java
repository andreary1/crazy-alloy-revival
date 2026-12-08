package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CrazyAlloyRevival.MOD_ID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.crazyalloy_revival"))
            .icon(() -> new ItemStack(ModItems.LOLLIPOP.get()))
            .displayItems((params, output) -> ModItems.TAB_ORDER.forEach(item -> output.accept(item.get())))
            .build());

    /** Overworld content not tied to any candy "part": the Bank, its guards, money and the Mineral Converter. */
    public static final Supplier<CreativeModeTab> OVERWORLD = TABS.register("overworld", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.crazyalloy_revival.overworld"))
            .icon(() -> new ItemStack(ModItems.MONEY.get()))
            .withTabsBefore(CrazyAlloyRevival.id("main"))
            .displayItems((params, output) -> {
                ModItems.OVERWORLD_TAB_ORDER.forEach(item -> output.accept(item.get()));
                // Alloy Armor: one uniform piece per material (any mix is made at the Alloy Table).
                ModItems.ALLOY_ARMOR.forEach(item -> item.get().creativeStacks().forEach(output::accept));
            })
            .build());

    /** The enchanted part of Crazy Alloy: the Mystic Grove, its wood, the Troll, the fairies and the Ent. */
    public static final Supplier<CreativeModeTab> ENCHANTED = TABS.register("enchanted", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.crazyalloy_revival.enchanted"))
            .icon(() -> new ItemStack(ModItems.JAR_WITH_A_FAIRY.get()))
            .withTabsBefore(CrazyAlloyRevival.id("overworld"))
            .displayItems((params, output) -> ModItems.ENCHANTED_TAB_ORDER.forEach(item -> output.accept(item.get())))
            .build());

    /** The technological saga (1.0.0): Techville, its robots, drones and machines. */
    public static final Supplier<CreativeModeTab> TECH = TABS.register("tech", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.crazyalloy_revival.tech"))
            .icon(() -> new ItemStack(ModItems.MAINTENANCE_TOOL.get()))
            .withTabsBefore(CrazyAlloyRevival.id("enchanted"))
            .displayItems((params, output) -> {
                ModItems.TECH_TAB_ORDER.forEach(item -> output.accept(item.get()));
                // 1.0.0 part 2: the Aero Gardens.
                com.crazyalloy.revival.aero.AeroItems.TAB_ORDER.forEach(item -> output.accept(item.get()));
                // 1.0.0 part 6: the Corrupted Sector.
                com.crazyalloy.revival.corrupt.CorruptItems.TAB_ORDER.forEach(item -> output.accept(item.get()));
            })
            .build());

    private ModCreativeTabs() {}
}
