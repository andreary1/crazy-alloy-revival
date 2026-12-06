package com.crazyalloy.revival.block.tech;

import net.minecraft.util.StringRepresentable;

/** State of a Techville maintenance block: working (lit), sparking (damaged, orange light, sparks) or broken (dark). */
public enum Condition implements StringRepresentable {
    WORKING("working"), SPARKING("sparking"), BROKEN("broken");

    private final String name;

    Condition(String name) {
        this.name = name;
    }

    public boolean needsRepair() {
        return this != WORKING;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
