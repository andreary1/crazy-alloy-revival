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
 * Digital Assistant: a glossy round-cornered head with a screen face, a little antenna with a bulb, a hovering ring
 * underneath and two floating hands.
 * <p>
 * Animations: it bobs; the ring turns slowly; the hands float out of step; the head turns toward where it looks. The
 * wave (action A) raises the right hand and waggles it. The face and bulb glow (eyes layer). Texture 64x32.
 */
public class AeroAssistantModel extends EntityModel<RevivalRenderState> {
    private final ModelPart head, ring, handLeft, handRight;

    public AeroAssistantModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.ring = root.getChild("ring");
        this.handLeft = root.getChild("hand_left");
        this.handRight = root.getChild("hand_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8), // tex:head
                PartPose.offset(0.0F, 15.0F, 0.0F));
        head.addOrReplaceChild("antenna", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1) // tex:antenna
                .texOffs(44, 0).addBox(-1.0F, -5.0F, -1.0F, 2, 2, 2), // tex:bulb
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("ring", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-5.0F, -0.5F, -5.0F, 10, 1, 10), // tex:ring
                PartPose.offset(0.0F, 21.0F, 0.0F));
        root.addOrReplaceChild("hand_left", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2), // tex:hand
                PartPose.offset(6.5F, 16.0F, -1.0F));
        root.addOrReplaceChild("hand_right", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2), // tex:hand
                PartPose.offset(-6.5F, 16.0F, -1.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float bob = Mth.sin(t * 0.12F) * 0.8F;
        head.y = 15.0F + bob;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = Mth.clamp(state.xRot, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
        ring.y = 21.0F + bob * 0.5F;
        ring.yRot = t * 0.05F;
        handLeft.y = 16.0F + Mth.sin(t * 0.12F + 1.5F) * 1.2F;
        handRight.y = 16.0F + Mth.sin(t * 0.12F + 3.0F) * 1.2F;
        handRight.x = -6.5F;
        handRight.zRot = 0.0F;
        float wave = state.ticksSince(state.actionA);
        if (wave >= 0.0F && wave < 30.0F) {
            float up = Mth.sin(Math.min(1.0F, wave / 6.0F) * Mth.HALF_PI) * (wave > 24.0F ? (30.0F - wave) / 6.0F : 1.0F);
            handRight.y -= 6.0F * up;
            handRight.x = -6.5F + Mth.sin(wave * 0.9F) * 1.5F * up;
            handRight.zRot = Mth.sin(wave * 0.9F) * 0.5F * up;
        }
    }
}
