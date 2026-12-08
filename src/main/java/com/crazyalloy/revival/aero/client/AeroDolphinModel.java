package com.crazyalloy.revival.aero.client;

import com.crazyalloy.revival.client.model.RevivalRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Aero Dolphin: a rounded, glossy body with a pale belly, a short snout, a swept dorsal fin, two side fins and a long
 * tail ending in a wide fluke.
 * <p>
 * Animations: the tail and fluke beat up and down (faster while boosting on a current, stance 1, and slow and heavy
 * when tired, extra 1); the body follows the dolphin's pitch, so it noses up when climbing and down when diving; the
 * side fins steer; the play animation (action A) is a full barrel roll. Tired: the fins droop. Texture 64x64.
 */
public class AeroDolphinModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, head, tail, fluke, finLeft, finRight;

    public AeroDolphinModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.tail = body.getChild("tail");
        this.fluke = tail.getChild("fluke");
        this.finLeft = body.getChild("fin_left");
        this.finRight = body.getChild("fin_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.5F, -7.0F, 8, 7, 14), // tex:body
                PartPose.offset(0.0F, 19.5F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-3.5F, -3.0F, -6.0F, 7, 6, 6) // tex:head
                .texOffs(26, 21).addBox(-1.5F, 0.5F, -9.0F, 3, 2, 3), // tex:snout
                PartPose.offset(0.0F, 0.5F, -7.0F));
        body.addOrReplaceChild("dorsal", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, -4.0F, 0.0F, 1, 4, 4), // tex:dorsal
                PartPose.offsetAndRotation(0.0F, -3.0F, -1.0F, -0.6F, 0.0F, 0.0F));
        body.addOrReplaceChild("fin_left", CubeListBuilder.create()
                .texOffs(40, 21).addBox(0.0F, -0.5F, -1.0F, 6, 1, 3), // tex:fin
                PartPose.offset(3.5F, 2.0F, -3.0F));
        body.addOrReplaceChild("fin_right", CubeListBuilder.create()
                .texOffs(40, 21).mirror().addBox(-6.0F, -0.5F, -1.0F, 6, 1, 3), // tex:fin
                PartPose.offset(-3.5F, 2.0F, -3.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-2.5F, -2.5F, 0.0F, 5, 5, 9), // tex:tail
                PartPose.offset(0.0F, -0.5F, 7.0F));
        tail.addOrReplaceChild("fluke", CubeListBuilder.create()
                .texOffs(28, 33).addBox(-5.0F, -0.5F, -1.0F, 10, 1, 5), // tex:fluke
                PartPose.offset(0.0F, 0.0F, 8.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float tired = state.extra;
        float effort = state.stance;
        float move = Math.min(1.0F, state.walkAnimationSpeed * 2.0F);
        float rate = 0.18F + 0.22F * effort + 0.15F * move - 0.08F * tired;
        float amp = 0.18F + 0.25F * move + 0.1F * effort;
        body.xRot = Mth.clamp(state.xRot, -60.0F, 60.0F) * Mth.DEG_TO_RAD + Mth.sin(t * rate * 0.5F) * 0.03F;
        body.y = 19.5F + Mth.sin(t * 0.1F) * 0.6F * (1.0F - move);
        body.zRot = 0.0F;
        tail.xRot = Mth.sin(t * rate) * amp;
        fluke.xRot = Mth.sin(t * rate - 0.9F) * amp * 1.3F;
        head.xRot = -Mth.sin(t * rate) * 0.05F;
        float droop = 0.55F * tired;
        finLeft.zRot = 0.45F + droop + Mth.sin(t * rate * 0.7F) * 0.12F;
        finRight.zRot = -0.45F - droop - Mth.sin(t * rate * 0.7F) * 0.12F;
        finLeft.yRot = 0.35F;
        finRight.yRot = -0.35F;
        float play = state.ticksSince(state.actionA);
        if (play >= 0.0F && play < 20.0F) {
            body.zRot = Mth.TWO_PI * Mth.sin(play / 20.0F * Mth.HALF_PI);
        }
    }
}
