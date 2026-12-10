package com.crazyalloy.revival.royal;

import com.crazyalloy.revival.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The Cloud King's court (1.0.0 part 7): the King, the Royal Giants and the King's cloud masses. */
public final class RoyalEntities {
    private RoyalEntities() {}

    public static void init() {
    }

    /** The Cloud King: a bigger, older Giant (model rendered 3.4x, the common Giant is 2.4x). */
    public static final DeferredHolder<EntityType<?>, EntityType<CloudKing>> CLOUD_KING = ModEntities.ENTITIES.registerEntityType(
            "cloud_king", CloudKing::new, MobCategory.MONSTER, b -> b.sized(2.4F, 6.6F).eyeHeight(5.8F).fireImmune().clientTrackingRange(16));
    /** Royal Giants keep the Giant's size (rendered 2.4x). */
    public static final DeferredHolder<EntityType<?>, EntityType<RoyalGiant>> ROYAL_GIANT = ModEntities.ENTITIES.registerEntityType(
            "royal_giant", RoyalGiant::new, MobCategory.MONSTER, b -> b.sized(1.5F, 4.4F).eyeHeight(3.9F).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<CloudMass>> CLOUD_MASS = ModEntities.ENTITIES.registerEntityType(
            "cloud_mass", CloudMass::new, MobCategory.MISC, b -> b.noLootTable().sized(1.0F, 1.0F).clientTrackingRange(10).updateInterval(2));
}
