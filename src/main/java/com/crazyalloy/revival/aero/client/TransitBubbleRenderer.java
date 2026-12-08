package com.crazyalloy.revival.aero.client;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.aero.TransitBubble;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/**
 * Transit Bubble: a translucent, iridescent sphere (latitude/longitude mesh) around the rider, wobbling gently as it
 * travels. The texture wraps once round the sphere; its highlight sits near the top.
 */
public class TransitBubbleRenderer extends EntityRenderer<TransitBubble, TransitBubbleRenderer.State> {
    private static final RenderType TYPE = RenderTypes.entityTranslucent(CrazyAlloyRevival.id("textures/entity/transit_bubble.png"));
    private static final int RINGS = 12;
    private static final int SEGMENTS = 20;
    private static final float RADIUS = 1.15F;

    public static class State extends EntityRenderState {
        public float progress;
    }

    public TransitBubbleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TransitBubble entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.progress = entity.progress();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        float t = state.ageInTicks;
        poseStack.translate(0.0F, 1.1F, 0.0F);
        float wobble = Mth.sin(t * 0.35F) * 0.04F;
        poseStack.scale(1.0F + wobble, 1.0F - wobble, 1.0F + wobble);
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(t * 2.0F));
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, TYPE, (pose, buffer) -> {
            for (int r = 0; r < RINGS; r++) {
                float v0 = (float) r / RINGS, v1 = (float) (r + 1) / RINGS;
                float p0 = Mth.PI * v0, p1 = Mth.PI * v1;
                for (int s = 0; s < SEGMENTS; s++) {
                    float u0 = (float) s / SEGMENTS, u1 = (float) (s + 1) / SEGMENTS;
                    float a0 = Mth.TWO_PI * u0, a1 = Mth.TWO_PI * u1;
                    vertex(buffer, pose, light, p0, a0, u0, v0);
                    vertex(buffer, pose, light, p1, a0, u0, v1);
                    vertex(buffer, pose, light, p1, a1, u1, v1);
                    vertex(buffer, pose, light, p0, a1, u1, v0);
                }
            }
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int light, float polar, float azimuth, float u, float v) {
        float nx = Mth.sin(polar) * Mth.cos(azimuth);
        float ny = Mth.cos(polar);
        float nz = Mth.sin(polar) * Mth.sin(azimuth);
        buffer.addVertex(pose, nx * RADIUS, ny * RADIUS, nz * RADIUS)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
