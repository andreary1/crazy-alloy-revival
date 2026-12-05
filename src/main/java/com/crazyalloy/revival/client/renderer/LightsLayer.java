package com.crazyalloy.revival.client.renderer;

import com.crazyalloy.revival.client.layer.GlowEyesLayer;
import com.crazyalloy.revival.client.model.RevivalRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;

/** Full-bright bulbs and window (NAME_eyes.png) drawn only while the creature's lights are on (state.extra > 0.5). */
public class LightsLayer<M extends EntityModel<RevivalRenderState>> extends GlowEyesLayer<M> {
    public LightsLayer(RenderLayerParent<RevivalRenderState, M> renderer, String name) {
        super(renderer, name);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, RevivalRenderState state, float yRot, float xRot) {
        if (state.extra > 0.5F) {
            super.submit(poseStack, collector, lightCoords, state, yRot, xRot);
        }
    }
}
