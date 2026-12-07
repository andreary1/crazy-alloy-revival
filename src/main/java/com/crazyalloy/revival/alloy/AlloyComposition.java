package com.crazyalloy.revival.alloy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * What an Alloy Armor piece is made of, saved on the item (data component {@code crazyalloy_revival:alloy_composition}):
 * for each section in order (A, B, C, ...) the material id and how many grid cells it took. The cell count is saved so
 * the stats never depend on the current recipe files. Saved with the item stack, so it survives saving, moving,
 * dropping, equipping and is sent to clients like any item component.
 *
 * <pre>{ "sections": [ { "material": "crazyalloy_revival:jade", "cells": 4 }, ... ] }</pre>
 */
public record AlloyComposition(List<Section> sections) {
    public record Section(Identifier material, int cells) {
        public static final Codec<Section> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("material").forGetter(Section::material),
                Codec.intRange(1, 49).fieldOf("cells").forGetter(Section::cells)
        ).apply(i, Section::new));
        public static final StreamCodec<ByteBuf, Section> STREAM_CODEC = StreamCodec.composite(
                Identifier.STREAM_CODEC, Section::material, ByteBufCodecs.VAR_INT, Section::cells, Section::new);
    }

    public static final Codec<AlloyComposition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Section.CODEC.listOf(1, 8).fieldOf("sections").forGetter(AlloyComposition::sections)
    ).apply(i, AlloyComposition::new));
    public static final StreamCodec<ByteBuf, AlloyComposition> STREAM_CODEC =
            Section.STREAM_CODEC.apply(ByteBufCodecs.list(8)).map(AlloyComposition::new, AlloyComposition::sections);

    public AlloyComposition {
        sections = List.copyOf(sections);
    }

    /** Every section made of one material, with the cell counts of the piece's standard recipe. */
    public static AlloyComposition uniform(AlloyPiece piece, AlloyMaterial material) {
        return new AlloyComposition(AlloyLayouts.cells(piece).stream().map(n -> new Section(material.id(), n)).toList());
    }

    public Identifier material(int section) {
        return section < sections.size() ? sections.get(section).material() : AlloyLayouts.UNKNOWN;
    }

    /** Points per material: one per complete section of a known material, however many cells it has. */
    public Map<Identifier, Integer> points() {
        Map<Identifier, Integer> points = new LinkedHashMap<>();
        for (Section s : sections) {
            if (AlloyMaterials.byId(s.material()).isPresent()) {
                points.merge(s.material(), 1, Integer::sum);
            }
        }
        return points;
    }

    /** A short stable key ("jade,jade,nexite,...") used to cache the composed armor texture. */
    public String cacheKey() {
        StringBuilder b = new StringBuilder();
        for (Section s : sections) {
            if (!b.isEmpty()) {
                b.append(',');
            }
            b.append(s.material());
        }
        return b.toString();
    }
}
