package com.crazyalloy.revival.entity;

import net.minecraft.world.entity.AnimationState;

/**
 * Creatures with one-shot animations (vanilla AnimationState, started on the client by an entity event sent from
 * the server, so every player who sees the creature plays the same animation). Read by the client renderer.
 */
public interface AnimatedMob {
    /** Entity event ids used by Crazy Alloy creatures; vanilla uses 0 to 69. */
    byte EVENT_ACTION_A = 100;
    byte EVENT_ACTION_B = 101;
    byte EVENT_ACTION_C = 102;

    /** First one-shot animation: Soldier shot + reload, King ground slam. */
    AnimationState actionA();

    /** Second one-shot animation: King summoning gesture. */
    default AnimationState actionB() {
        return actionA();
    }

    /** Third one-shot animation: Cloud Fighter gale punch. */
    default AnimationState actionC() {
        return actionA();
    }

    /** A creature-specific 0 to 1 value for the model (Cloud Fighter: how loose its clouds are; Cloud Dog: fur length). */
    default float extra(float partialTick) {
        return 0.0F;
    }

    /** ARGB colour the model is multiplied by; white (-1) leaves it unchanged. */
    default int tint(float partialTick) {
        return -1;
    }

    /** A creature-specific attack phase for the model (Cloud Fighter: see CloudFighter.PHASE_*). */
    default int phase() {
        return 0;
    }

    /** A creature-specific counter for the model (Living Die: tumbles made, so it shows another face each time). */
    default int counter() {
        return 0;
    }

    /** True while the creature sits (tamed pets). */
    default boolean sitting() {
        return false;
    }

    /** 0 to 1: how far into its aiming or combat stance the creature is (smoothed on the client). */
    default float stance(float partialTick) {
        return 0.0F;
    }

    /** Sideways lean in radians (the Segway tilting into a turn); positive leans to the creature's right. */
    default float roll(float partialTick) {
        return 0.0F;
    }
}
