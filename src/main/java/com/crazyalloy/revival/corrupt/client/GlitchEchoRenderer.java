package com.crazyalloy.revival.corrupt.client;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.client.ModModelLayers;
import com.crazyalloy.revival.client.model.RevivalRenderState;
import com.crazyalloy.revival.corrupt.GlitchEcho;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;

/**
 * Glitch Echo: a translucent copy of the Glitch that fades out. Recognisable at a glance: its own texture (inverted
 * colours, no bright eye), no stray fragment at the shoulder and the head set off to the other side.
 */
public class GlitchEchoRenderer extends EntityRenderer<GlitchEcho, RevivalRenderState> {
    private static final RenderType TYPE = RenderTypes.entityTranslucent(CrazyAlloyRevival.id("textures/entity/glitch_echo.png"));
    private final GlitchModel model;

    public GlitchEchoRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new GlitchModel(context.bakeLayer(ModModelLayers.GLITCH));
    }

    @Override
    public RevivalRenderState createRenderState() {
        return new RevivalRenderState();
    }

    @Override
    public void extractRenderState(GlitchEcho entity, RevivalRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bodyRot = entity.getYRot();
        state.yRot = 0.0F;
        state.xRot = 0.0F;
        state.phase = GlitchModel.ECHO_PHASE;
        state.seed = entity.getId();
        state.extra = 0.0F;
        state.counter = (int) (entity.fade(partialTick) * 255.0F);
    }

    @Override
    public void submit(RevivalRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.bodyRot));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        int alpha = Math.max(16, Math.min(200, state.counter));
        collector.submitModel(this.model, state, poseStack, TYPE, state.lightCoords, OverlayTexture.NO_OVERLAY,
                ARGB.color(alpha, 255, 255, 255), null, 0, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
