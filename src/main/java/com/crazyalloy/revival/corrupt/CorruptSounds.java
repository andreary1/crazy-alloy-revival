package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Sound events of the Corrupted Sector (provisional re-pitched vanilla sounds, see tools/gen_corrupted.py). Every
 * enemy has its own signal, so threats can be told apart from the sector's background noise.
 */
public final class CorruptSounds {
    private CorruptSounds() {}

    public static void init() {
    }

    public static final ModSounds.MobSounds PARASITIC_VIRUS = mob("parasitic_virus");
    public static final DeferredHolder<SoundEvent, SoundEvent> VIRUS_ATTACH = register("entity.parasitic_virus.attach");
    public static final DeferredHolder<SoundEvent, SoundEvent> VIRUS_DETACH = register("entity.parasitic_virus.detach");
    public static final ModSounds.MobSounds GLITCH = mob("glitch");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLITCH_BLINK = register("entity.glitch.blink");
    public static final ModSounds.MobSounds DUPLICATOR = mob("duplicator");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUPLICATOR_PROJECT = register("entity.duplicator.project");
    public static final ModSounds.MobSounds HUNGRY_ARCHIVE = mob("hungry_archive");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARCHIVE_ABSORB = register("entity.hungry_archive.absorb");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARCHIVE_FIRE = register("entity.hungry_archive.fire");
    public static final ModSounds.MobSounds QUARANTINE_SENTINEL = mob("quarantine_sentinel");
    public static final DeferredHolder<SoundEvent, SoundEvent> SENTINEL_SCAN = register("entity.quarantine_sentinel.scan");
    public static final DeferredHolder<SoundEvent, SoundEvent> SENTINEL_SHOOT = register("entity.quarantine_sentinel.shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> SENTINEL_BARRIER = register("entity.quarantine_sentinel.barrier");
    public static final DeferredHolder<SoundEvent, SoundEvent> SENTINEL_CALM = register("entity.quarantine_sentinel.calm");
    public static final ModSounds.MobSounds ADMINISTRATOR = mob("administrator");
    public static final DeferredHolder<SoundEvent, SoundEvent> ADMIN_COMMAND = register("entity.administrator.command");
    public static final DeferredHolder<SoundEvent, SoundEvent> ADMIN_SWEEP = register("entity.administrator.sweep");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORRUPTED_AMBIENT = register("ambient.corrupted_sector.additions");

    private static ModSounds.MobSounds mob(String name) {
        return new ModSounds.MobSounds(register("entity." + name + ".ambient"), register("entity." + name + ".hurt"), register("entity." + name + ".death"));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return ModSounds.SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(CrazyAlloyRevival.id(name)));
    }
}
