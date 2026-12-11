package com.crazyalloy.revival.registry;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * A fluid type for the mod's thick liquids (Melted Chocolate, Bubbaloo, Coolant) that moves entities like a slower
 * lava.
 * <p>
 * NeoForge gives a non-water-like custom fluid no movement at all unless its type overrides
 * {@link FluidType#move(LivingEntity, Vec3, double)}: an entity that entered one never moved again (no input, no
 * gravity, no swimming up), so a player in a chocolate lake was stuck for good. This type moves the entity with the
 * given acceleration and drag, lets it sink slowly, lets jumping (which adds upward speed every tick in a fluid) carry
 * it to the surface, and hops it onto the bank when it pushes against a block with free space above, as water and
 * lava do.
 */
public class ThickFluidType extends FluidType {
    private final float acceleration;
    private final double drag;

    /**
     * @param acceleration how much input moves the entity each tick (water and lava use 0.02)
     * @param drag         horizontal speed kept each tick (water 0.8, lava 0.5)
     */
    public ThickFluidType(Properties properties, float acceleration, double drag) {
        super(properties);
        this.acceleration = acceleration;
        this.drag = drag;
    }

    public float acceleration() {
        return this.acceleration;
    }

    public double drag() {
        return this.drag;
    }

    @Override
    public boolean move(LivingEntity entity, Vec3 input, double gravity) {
        boolean falling = entity.getDeltaMovement().y <= 0.0;
        double oldY = entity.getY();
        entity.moveRelative(this.acceleration, input);
        entity.move(MoverType.SELF, entity.getDeltaMovement());
        Vec3 movement = entity.getDeltaMovement().multiply(this.drag, 0.8, this.drag);
        movement = entity.getFluidFallingAdjustedMovement(gravity, falling, movement);
        if (gravity != 0.0) {
            movement = movement.add(0.0, -gravity / 4.0, 0.0);
        }
        entity.setDeltaMovement(movement);
        // Climb out at the edge, like water and lava.
        if (entity.horizontalCollision && entity.isFree(movement.x, movement.y + 0.6 - entity.getY() + oldY, movement.z)) {
            entity.setDeltaMovement(movement.x, 0.3, movement.z);
        }
        return true;
    }
}
