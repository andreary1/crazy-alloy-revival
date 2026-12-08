package com.crazyalloy.revival.corrupt;

import net.minecraft.world.entity.Entity;

/**
 * A creature a Parasitic Virus can attach to (revival start: Quarantine Sentinel, Glitch and Hungry Archive, one simple
 * change each). While a virus rides it, {@link #infected()} is true and the host applies its change.
 */
public interface VirusHost {
    default boolean infected() {
        for (Entity e : ((Entity) this).getPassengers()) {
            if (e instanceof ParasiticVirus) {
                return true;
            }
        }
        return false;
    }
}
