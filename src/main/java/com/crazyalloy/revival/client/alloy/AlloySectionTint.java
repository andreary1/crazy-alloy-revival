package com.crazyalloy.revival.client.alloy;

import com.crazyalloy.revival.alloy.AlloyComposition;
import com.crazyalloy.revival.alloy.AlloyLayouts;
import com.crazyalloy.revival.alloy.AlloyMaterials;
import com.crazyalloy.revival.registry.ModDataComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Item model tint {@code crazyalloy_revival:alloy_section}: the palette tone of one section's material, read from the
 * stack's composition. The Alloy Armor icons are one white mask per (section, tone), so the icon is composed by the
 * normal item renderer with no textures generated at run time.
 */
public record AlloySectionTint(int section, int tone) implements ItemTintSource {
    public static final MapCodec<AlloySectionTint> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.intRange(0, 7).fieldOf("section").forGetter(AlloySectionTint::section),
            Codec.intRange(0, 4).fieldOf("tone").forGetter(AlloySectionTint::tone)
    ).apply(i, AlloySectionTint::new));

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        AlloyComposition c = stack.get(ModDataComponents.ALLOY_COMPOSITION.get());
        int[] palette = c == null ? AlloyMaterials.UNKNOWN_PALETTE : AlloyMaterials.palette(c.material(section));
        return palette[tone] | 0xFF000000;
    }

    @Override
    public MapCodec<AlloySectionTint> type() {
        return CODEC;
    }
}
