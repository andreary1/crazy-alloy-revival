package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Creatures of the Aero Gardens (1.0.0 part 2) and the Transit Bubble, on the mod's entity register. */
public final class AeroEntities {
    private AeroEntities() {}

    public static void init() {
    }

    public static final DeferredHolder<EntityType<?>, EntityType<AeroDolphin>> AERO_DOLPHIN = ModEntities.ENTITIES.registerEntityType(
            "aero_dolphin", AeroDolphin::new, MobCategory.CREATURE, b -> b.sized(1.2F, 0.7F).eyeHeight(0.4F).passengerAttachments(0.75F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<AeroFish>> AERO_FISH = ModEntities.ENTITIES.registerEntityType(
            "aero_fish", AeroFish::new, MobCategory.CREATURE, b -> b.sized(0.45F, 0.35F).eyeHeight(0.2F).clientTrackingRange(6));
    public static final DeferredHolder<EntityType<?>, EntityType<BubbleGlider>> BUBBLE_GLIDER = ModEntities.ENTITIES.registerEntityType(
            "bubble_glider", BubbleGlider::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.2F).eyeHeight(0.7F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<AeroAssistant>> AERO_ASSISTANT = ModEntities.ENTITIES.registerEntityType(
            "aero_assistant", AeroAssistant::new, MobCategory.MISC, b -> b.sized(0.6F, 0.8F).eyeHeight(0.5F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<TransitBubble>> TRANSIT_BUBBLE = ModEntities.ENTITIES.registerEntityType(
            "transit_bubble", TransitBubble::new, MobCategory.MISC, b -> b.sized(1.4F, 2.2F).noSave().clientTrackingRange(8).updateInterval(1));
}
