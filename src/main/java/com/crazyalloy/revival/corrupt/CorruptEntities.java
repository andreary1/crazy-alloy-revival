package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Creatures of the Corrupted Sector (1.0.0 part 6), the Glitch's false images and the data bolts. */
public final class CorruptEntities {
    private CorruptEntities() {}

    public static void init() {
    }

    public static final DeferredHolder<EntityType<?>, EntityType<ParasiticVirus>> PARASITIC_VIRUS = ModEntities.ENTITIES.registerEntityType(
            "parasitic_virus", ParasiticVirus::new, MobCategory.MONSTER, b -> b.sized(0.7F, 0.55F).eyeHeight(0.3F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<Glitch>> GLITCH = ModEntities.ENTITIES.registerEntityType(
            "glitch", Glitch::new, MobCategory.MONSTER, b -> b.sized(0.6F, 2.3F).eyeHeight(2.0F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<GlitchEcho>> GLITCH_ECHO = ModEntities.ENTITIES.registerEntityType(
            "glitch_echo", GlitchEcho::new, MobCategory.MISC, b -> b.noLootTable().sized(0.6F, 2.3F).clientTrackingRange(8).updateInterval(2).noSave());
    public static final DeferredHolder<EntityType<?>, EntityType<Duplicator>> DUPLICATOR = ModEntities.ENTITIES.registerEntityType(
            "duplicator", Duplicator::new, MobCategory.MONSTER, b -> b.sized(1.0F, 1.2F).eyeHeight(0.6F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<HungryArchive>> HUNGRY_ARCHIVE = ModEntities.ENTITIES.registerEntityType(
            "hungry_archive", HungryArchive::new, MobCategory.MONSTER, b -> b.sized(1.6F, 1.6F).eyeHeight(0.8F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<QuarantineSentinel>> QUARANTINE_SENTINEL = ModEntities.ENTITIES.registerEntityType(
            "quarantine_sentinel", QuarantineSentinel::new, MobCategory.MONSTER, b -> b.sized(1.1F, 2.6F).eyeHeight(2.25F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<Administrator>> ADMINISTRATOR = ModEntities.ENTITIES.registerEntityType(
            "administrator", Administrator::new, MobCategory.MONSTER, b -> b.sized(3.0F, 3.0F).eyeHeight(1.5F).fireImmune().clientTrackingRange(16));
    public static final DeferredHolder<EntityType<?>, EntityType<DataBolt>> DATA_BOLT = ModEntities.ENTITIES.registerEntityType(
            "data_bolt", DataBolt::new, MobCategory.MISC, b -> b.noLootTable().sized(0.35F, 0.35F).clientTrackingRange(8).updateInterval(1));
}
