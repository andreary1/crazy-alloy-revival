package com.crazyalloy.revival.client.renderer;

import com.crazyalloy.revival.entity.RandomDiceEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * A thrown Random Die: the die's 3D item model (pips 1 on top, 6 below, 2 north, 5 south, 3 east, 4 west). While it
 * rolls it tumbles end over end; once it stops it is turned so the face that came up is on top.
 */
public class RandomDiceRenderer extends EntityRenderer<RandomDiceEntity, RandomDiceRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public RandomDiceRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.shadowRadius = 0.15F;
    }

    public static class State extends ThrownItemRenderState {
        public int face;
        public float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RandomDiceEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.NONE, entity);
        RandomDiceEntity.Face face = entity.face();
        state.face = face == null ? 0 : face.number();
        state.yaw = entity.getYRot();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.1875F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));
        switch (state.face) {
            case 0 -> {
                // Still rolling: tumbling about two axes.
                poseStack.mulPose(Axis.XP.rotationDegrees(state.ageInTicks * 37.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(state.ageInTicks * 23.0F));
            }
            case 2 -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            case 5 -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case 3 -> poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            case 4 -> poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
            case 6 -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            default -> {
            }
        }
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
