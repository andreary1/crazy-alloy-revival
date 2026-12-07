package com.crazyalloy.revival.alloy;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jspecify.annotations.Nullable;

/**
 * What a material's Alloy Armor points turn into (chosen per material in the config). Each type reuses an existing
 * game mechanic: the same attributes the vanilla Speed, Health Boost, Strength... effects change, or natural healing.
 * The value is worked out by {@link AlloyEffectRule} from the points; the unit depends on the type.
 */
public enum AlloyEffectType {
    /** No effect (points are still counted and shown). */
    NONE(null, null, ""),
    /** Walking speed, as a fraction of the base speed (0.2 = +20%, what Speed I gives). */
    MOVEMENT_SPEED(Attributes.MOVEMENT_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, "%"),
    /** Health healed per minute while hurt, healed once a second (Regeneration I is about 24 per minute). */
    REGENERATION(null, null, "hp_per_minute"),
    /** Extra maximum health (2 = one heart). */
    MAX_HEALTH(Attributes.MAX_HEALTH, AttributeModifier.Operation.ADD_VALUE, "hp"),
    /** Extra armor points. */
    ARMOR(Attributes.ARMOR, AttributeModifier.Operation.ADD_VALUE, ""),
    /** Extra armor toughness. */
    ARMOR_TOUGHNESS(Attributes.ARMOR_TOUGHNESS, AttributeModifier.Operation.ADD_VALUE, ""),
    /** Extra attack damage. */
    ATTACK_DAMAGE(Attributes.ATTACK_DAMAGE, AttributeModifier.Operation.ADD_VALUE, ""),
    /** Knockback resistance (1 = none). */
    KNOCKBACK_RESISTANCE(Attributes.KNOCKBACK_RESISTANCE, AttributeModifier.Operation.ADD_VALUE, ""),
    /** Mining speed, as a fraction of the base (0.2 = +20%). */
    MINING_SPEED(Attributes.BLOCK_BREAK_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, "%"),
    /** Luck (better fishing and loot rolls). */
    LUCK(Attributes.LUCK, AttributeModifier.Operation.ADD_VALUE, "");

    private final @Nullable Holder<Attribute> attribute;
    private final AttributeModifier.@Nullable Operation operation;
    private final String unit;

    AlloyEffectType(@Nullable Holder<Attribute> attribute, AttributeModifier.@Nullable Operation operation, String unit) {
        this.attribute = attribute;
        this.operation = operation;
        this.unit = unit;
    }

    public @Nullable Holder<Attribute> attribute() {
        return attribute;
    }

    public AttributeModifier.@Nullable Operation operation() {
        return operation;
    }

    /** "%" (value shown as a percentage), "hp", "hp_per_minute" or "" (plain number). */
    public String unit() {
        return unit;
    }

    public String translationKey() {
        return "alloy_effect.crazyalloy_revival." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
