package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.registry.ModItems;
import net.minecraft.world.item.Item;

/** The four suits of the Casino's cards: spades and clubs in black, hearts and diamonds in red. */
public enum CardSuit {
    SPADES("spades", 0x1A1A1A),
    CLUBS("clubs", 0x1A1A1A),
    HEARTS("hearts", 0xD02030),
    DIAMONDS("diamonds", 0xD02030);

    private final String id;
    private final int color;

    CardSuit(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String id() {
        return this.id;
    }

    /** RGB of the suit's symbol (impact particles). */
    public int color() {
        return this.color;
    }

    public static CardSuit byIndex(int index) {
        CardSuit[] all = values();
        return all[Math.floorMod(index, all.length)];
    }

    /** The Throwing Card of this suit (the Living Card's drop). */
    public Item throwingCard() {
        return switch (this) {
            case SPADES -> ModItems.THROWING_CARD_SPADES.get();
            case CLUBS -> ModItems.THROWING_CARD_CLUBS.get();
            case HEARTS -> ModItems.THROWING_CARD_HEARTS.get();
            case DIAMONDS -> ModItems.THROWING_CARD_DIAMONDS.get();
        };
    }
}
