package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Sound events of the Aero Gardens (provisional re-pitched vanilla sounds, see tools/gen_aero.py). */
public final class AeroSounds {
    private AeroSounds() {}

    public static void init() {
    }

    public static final ModSounds.MobSounds AERO_DOLPHIN = mob("aero_dolphin");
    public static final DeferredHolder<SoundEvent, SoundEvent> AERO_DOLPHIN_PLAY = register("entity.aero_dolphin.play");
    public static final DeferredHolder<SoundEvent, SoundEvent> AERO_DOLPHIN_TIRED = register("entity.aero_dolphin.tired");
    public static final ModSounds.MobSounds AERO_FISH = mob("aero_fish");
    public static final ModSounds.MobSounds BUBBLE_GLIDER = mob("bubble_glider");
    public static final DeferredHolder<SoundEvent, SoundEvent> BUBBLE_GLIDER_GEL = register("entity.bubble_glider.gel");
    public static final ModSounds.MobSounds AERO_ASSISTANT = mob("aero_assistant");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRANSIT_BUBBLE_POP = register("entity.transit_bubble.pop");
    public static final DeferredHolder<SoundEvent, SoundEvent> AERO_AMBIENT = register("ambient.aero_gardens.additions");

    private static ModSounds.MobSounds mob(String name) {
        return new ModSounds.MobSounds(register("entity." + name + ".ambient"), register("entity." + name + ".hurt"), register("entity." + name + ".death"));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return ModSounds.SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(CrazyAlloyRevival.id(name)));
    }
}
