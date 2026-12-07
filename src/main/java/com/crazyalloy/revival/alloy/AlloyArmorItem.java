package com.crazyalloy.revival.alloy;

import com.crazyalloy.revival.item.ModMaterials;
import com.crazyalloy.revival.registry.ModDataComponents;
import com.crazyalloy.revival.registry.ModTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

/**
 * Alloy Helmet / Chestplate / Leggings / Boots: one item per piece; what each stack is made of is its
 * {@link AlloyComposition} component. Armor, toughness and durability come from the composition (see
 * {@link AlloyStats}), never from a fixed material, and are worked out from the stack whenever the game asks, so they
 * follow the formula even for pieces made before a change of numbers. Uses the same attribute modifier ids as vanilla
 * armor ({@code minecraft:armor.<type>}), so a piece only ever adds its own slot's values.
 */
public class AlloyArmorItem extends Item {
    /** Enchantability of every Alloy piece (a component cannot vary per stack here): about the average of the three. */
    public static final int ENCHANTABILITY = 18;
    private final AlloyPiece piece;

    public AlloyArmorItem(AlloyPiece piece, Item.Properties properties) {
        super(properties);
        this.piece = piece;
    }

    /** Item properties without fixed attributes (they come from {@link #getDefaultAttributeModifiers(ItemStack)}). */
    public static Item.Properties properties(AlloyPiece piece, Item.Properties p) {
        return p.durability(piece.armorType().getDurability(ModMaterials.JADE_ARMOR.durability()))
                .enchantable(ENCHANTABILITY)
                .component(net.minecraft.core.component.DataComponents.EQUIPPABLE, Equippable.builder(piece.slot())
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_IRON).setAsset(ModMaterials.ALLOY_ASSET).build())
                .repairable(ModTags.Items.ALLOY_ARMOR_REPAIR)
                .rarity(Rarity.UNCOMMON);
    }

    public AlloyPiece piece() {
        return piece;
    }

    public static @Nullable AlloyComposition composition(ItemStack stack) {
        return stack.getItem() instanceof AlloyArmorItem ? stack.get(ModDataComponents.ALLOY_COMPOSITION.get()) : null;
    }

    public ItemStack create(AlloyComposition composition) {
        ItemStack stack = new ItemStack(this);
        stack.set(ModDataComponents.ALLOY_COMPOSITION.get(), composition);
        return stack;
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        AlloyComposition c = stack.get(ModDataComponents.ALLOY_COMPOSITION.get());
        if (c == null) {
            return ItemAttributeModifiers.EMPTY;
        }
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(piece.slot());
        Identifier id = Identifier.withDefaultNamespace("armor." + piece.armorType().getName());
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder();
        b.add(Attributes.ARMOR, new AttributeModifier(id, AlloyStats.armor(c, piece.armorType()), AttributeModifier.Operation.ADD_VALUE), group);
        b.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, AlloyStats.toughness(c), AttributeModifier.Operation.ADD_VALUE), group);
        double kb = AlloyStats.knockbackResistance(c);
        if (kb > 0) {
            b.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, kb, AttributeModifier.Operation.ADD_VALUE), group);
        }
        return b.build();
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        AlloyComposition c = stack.get(ModDataComponents.ALLOY_COMPOSITION.get());
        return c == null ? super.getMaxDamage(stack) : AlloyStats.durability(c, piece.armorType());
    }

    /** One uniform piece per material, for the creative tab. */
    public List<ItemStack> creativeStacks() {
        List<ItemStack> list = new ArrayList<>();
        for (AlloyMaterial m : AlloyMaterials.all()) {
            list.add(create(AlloyComposition.uniform(piece, m)));
        }
        return list;
    }
}
