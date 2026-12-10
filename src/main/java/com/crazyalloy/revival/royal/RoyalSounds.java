package com.crazyalloy.revival.royal;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Sound events of the Cloud King's court (provisional re-pitched vanilla sounds, see tools/gen_royal.py). */
public final class RoyalSounds {
    private RoyalSounds() {}

    public static void init() {
    }

    public static final ModSounds.MobSounds CLOUD_KING = mob("cloud_king");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_RISE = register("entity.cloud_king.rise");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_WINDUP = register("entity.cloud_king.windup");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_SLAM = register("entity.cloud_king.slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_STOMP = register("entity.cloud_king.stomp");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_THROW = register("entity.cloud_king.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_SWEEP = register("entity.cloud_king.sweep");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_SUMMON = register("entity.cloud_king.summon");
    public static final DeferredHolder<SoundEvent, SoundEvent> KING_PANT = register("entity.cloud_king.pant");
    public static final ModSounds.MobSounds ROYAL_GIANT = mob("royal_giant");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROYAL_GIANT_SWING = register("entity.royal_giant.swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLOUD_MASS_BURST = register("entity.cloud_mass.burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCEPTER_CHARGE = register("item.royal_cloud_scepter.charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCEPTER_WAVE = register("item.royal_cloud_scepter.wave");

    private static ModSounds.MobSounds mob(String name) {
        return new ModSounds.MobSounds(register("entity." + name + ".ambient"), register("entity." + name + ".hurt"), register("entity." + name + ".death"));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return ModSounds.SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(CrazyAlloyRevival.id(name)));
    }
}
