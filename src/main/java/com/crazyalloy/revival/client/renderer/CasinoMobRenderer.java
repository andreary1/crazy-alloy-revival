package com.crazyalloy.revival.client.renderer;

import com.crazyalloy.revival.client.model.RevivalRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;

/**
 * Renderer for the Casino creatures whose death is part of their act (the Living Die's last tumble, the Slot
 * Machine's draw): no sideways death fall and no red flash while dead; the model animates the death itself.
 */
public class CasinoMobRenderer<T extends Mob, M extends EntityModel<RevivalRenderState>> extends RevivalMobRenderer<T, M> {
    public CasinoMobRenderer(EntityRendererProvider.Context context, M model, float shadow, String name, float scale) {
        super(context, model, shadow, name, scale);
    }

    @Override
    public void extractRenderState(T entity, RevivalRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hasRedOverlay = entity.hurtTime > 0 && entity.deathTime <= 0;
    }

    @Override
    protected void setupRotations(RevivalRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
        float death = state.deathTime;
        state.deathTime = 0.0F;
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        state.deathTime = death;
    }
}
