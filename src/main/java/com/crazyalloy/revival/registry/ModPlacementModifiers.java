package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.worldgen.AlloyOrePlacement;
import com.crazyalloy.revival.worldgen.AlloyOresBiomeModifier;
import com.crazyalloy.revival.worldgen.ConfigCountPlacement;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModPlacementModifiers {
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIERS =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, CrazyAlloyRevival.MOD_ID);

    public static final Supplier<PlacementModifierType<ConfigCountPlacement>> CONFIG_COUNT =
            PLACEMENT_MODIFIERS.register("config_count", () -> () -> ConfigCountPlacement.CODEC);

    /** Count and height of an Alloy System ore variant, from the config. */
    public static final Supplier<PlacementModifierType<AlloyOrePlacement>> ALLOY_ORE =
            PLACEMENT_MODIFIERS.register("alloy_ore", () -> () -> AlloyOrePlacement.CODEC);

    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, CrazyAlloyRevival.MOD_ID);

    /** Adds the Alloy System ores to the biomes listed in the config. */
    public static final Supplier<MapCodec<AlloyOresBiomeModifier>> ALLOY_ORES_MODIFIER =
            BIOME_MODIFIERS.register("alloy_ores", () -> AlloyOresBiomeModifier.CODEC);

    private ModPlacementModifiers() {}
}
