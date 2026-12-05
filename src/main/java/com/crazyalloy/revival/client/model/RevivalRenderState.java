package com.crazyalloy.revival.client.model;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/** Render state shared by the animated Crazy Alloy creatures. */
public class RevivalRenderState extends LivingEntityRenderState {
    /** Melee swing progress from 0 to 1. */
    public float attackAnim;
    /** True while the swing uses the off hand (left arm). */
    public boolean offHandSwing;
    public boolean aggressive;
    public boolean onGround;
    /** Aiming or combat stance, 0 to 1. */
    public float stance;
    /** Sideways lean in radians (see AnimatedMob#roll). */
    public float roll;
    /** Texture variant (the ice cream flavour of a FlavoredMob). */
    public int variant;
    public final AnimationState actionA = new AnimationState();
    public final AnimationState actionB = new AnimationState();
    public final AnimationState actionC = new AnimationState();
    /** See AnimatedMob#extra. */
    public float extra;
    public boolean sitting;
    public int phase;
    /** See AnimatedMob#counter. */
    public int counter;
    /** The entity's network id (Slot Machine: varies the losing reel lines). */
    public int seed;
    /** ARGB colour the model is multiplied by (white = unchanged). */
    public int tint = -1;

    /** Ticks since a one-shot animation started, or -1 when it is not running. */
    public float ticksSince(AnimationState state) {
        return state.isStarted() ? state.getTimeInMillis(this.ageInTicks) / 50.0F : -1.0F;
    }
}
