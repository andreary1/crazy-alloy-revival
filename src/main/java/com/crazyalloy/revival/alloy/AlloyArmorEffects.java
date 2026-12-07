package com.crazyalloy.revival.alloy;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.config.RevivalConfig;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Applies Alloy Armor effects to players (server side). Points are counted from the worn pieces
 * ({@link AlloyPoints}), turned into values by each material's {@link AlloyEffectRule}, and applied as one transient
 * attribute modifier per material with a fixed id ({@code crazyalloy_revival:alloy_effect/<material>}). Every refresh
 * sets the modifiers to exactly what the current points give, so swapping, removing or breaking a piece never leaves a
 * bonus behind and nothing can stack twice. Refreshed on every armor change and once a second (which also picks up
 * config changes, respawns and dimension changes). Regeneration heals once a second.
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class AlloyArmorEffects {
    private static final int INTERVAL = 20;

    public static Identifier modifierId(Identifier material) {
        return CrazyAlloyRevival.id("alloy_effect/" + material.getPath());
    }

    @SubscribeEvent
    static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSlot().isArmor()) {
            refresh(player);
        }
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % INTERVAL == 0) {
            regenerate(player, refresh(player));
        }
    }

    /** Heals one second's worth of the REGENERATION effects of these points (called once a second). */
    public static void regenerate(Player player, Map<Identifier, Integer> points) {
        double perMinute = 0.0;
        for (Map.Entry<Identifier, Integer> e : points.entrySet()) {
            AlloyEffectRule rule = RevivalConfig.alloyRule(e.getKey());
            if (rule.type() == AlloyEffectType.REGENERATION) {
                perMinute += rule.value(e.getValue());
            }
        }
        if (perMinute > 0.0 && player.isAlive() && player.getHealth() < player.getMaxHealth()) {
            player.heal((float) (perMinute * INTERVAL / 1200.0));
        }
    }

    @SubscribeEvent
    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            refresh(player);
        }
    }

    @SubscribeEvent
    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            refresh(player);
        }
    }

    /** Sets the player's Alloy modifiers to what the worn pieces give now; returns the points. */
    public static Map<Identifier, Integer> refresh(Player player) {
        Map<Identifier, Integer> points = AlloyPoints.equipped(player);
        for (AlloyMaterial material : AlloyMaterials.all()) {
            Identifier id = modifierId(material.id());
            AlloyEffectRule rule = RevivalConfig.alloyRule(material.id());
            double value = rule.value(points.getOrDefault(material.id(), 0));
            Map<AlloyEffectType, Double> wanted = new EnumMap<>(AlloyEffectType.class);
            if (value > 0.0 && rule.type().attribute() != null) {
                wanted.put(rule.type(), value);
            }
            for (AlloyEffectType type : AlloyEffectType.values()) {
                Holder<Attribute> attribute = type.attribute();
                if (attribute == null) {
                    continue;
                }
                AttributeInstance instance = player.getAttribute(attribute);
                if (instance == null) {
                    continue;
                }
                Double want = wanted.get(type);
                AttributeModifier current = instance.getModifier(id);
                if (want == null) {
                    if (current != null) {
                        instance.removeModifier(id);
                    }
                } else if (current == null || current.amount() != want || current.operation() != type.operation()) {
                    instance.removeModifier(id);
                    instance.addTransientModifier(new AttributeModifier(id, want, type.operation()));
                }
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        return points;
    }

    private AlloyArmorEffects() {}
}
