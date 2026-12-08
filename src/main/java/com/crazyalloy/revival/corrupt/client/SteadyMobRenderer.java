package com.crazyalloy.revival.corrupt.client;

import com.crazyalloy.revival.client.model.RevivalRenderState;
import com.crazyalloy.revival.client.renderer.RevivalMobRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;

/**
 * A {@link RevivalMobRenderer} that does not tip the body over on death: the Glitch and the Administrator play their
 * own defeat in the model (segments vanishing, plates drifting apart).
 */
public class SteadyMobRenderer<T extends Mob, M extends EntityModel<RevivalRenderState>> extends RevivalMobRenderer<T, M> {
    public SteadyMobRenderer(EntityRendererProvider.Context context, M model, float shadow, String name, float scale) {
        super(context, model, shadow, name, scale);
    }

    @Override
    public void extractRenderState(T entity, RevivalRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.deathTime = 0.0F;
    }
}
