package com.crazyalloy.revival.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Scrap Compactor: a heavy industrial robot on two tracks. A low chassis with a wide front intake (a dark mouth with
 * rollers), a compression chamber on its back with an exhaust stack and a work light on top, and two short arms with
 * pincers either side of the intake. A second, slightly larger shell of welded scrap plates covers the chassis and the
 * chamber while it is plated.
 * <p>
 * Animations (revival proposal): the body sways gently on its tracks as it drives. While working a heap (counter) the
 * arms rake toward the intake. Revving before a charge (stance) the body shakes harder and harder and leans back; the
 * ram (action A) punches the intake forward. The work light's colour (amber, red, blinking amber while it recovers)
 * comes from the lights layer. Texture 128x64.
 */
public class ScrapCompactorModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, intake, armL, armR, plates;

    public ScrapCompactorModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.intake = body.getChild("intake");
        this.armL = body.getChild("arm_left");
        this.armR = body.getChild("arm_right");
        this.plates = body.getChild("plates");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("track_left", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -3.0F, -9.0F, 4, 6, 18), // tex:track
                PartPose.offset(8.0F, 21.0F, 0.0F));
        root.addOrReplaceChild("track_right", CubeListBuilder.create()
                .texOffs(0, 0).mirror().addBox(-2.0F, -3.0F, -9.0F, 4, 6, 18), // tex:track
                PartPose.offset(-8.0F, 21.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-6.0F, -8.0F, -8.0F, 12, 8, 16) // tex:chassis
                .texOffs(0, 48).addBox(-5.0F, -15.0F, -2.0F, 10, 7, 9) // tex:chamber
                .texOffs(80, 48).addBox(2.0F, -20.0F, 4.0F, 2, 5, 2), // tex:stack
                PartPose.offset(0.0F, 18.0F, 0.0F));
        body.addOrReplaceChild("light", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.0F, -2.0F, -1.0F, 2, 2, 2), // tex:light
                PartPose.offset(0.0F, -15.0F, -0.5F));
        body.addOrReplaceChild("intake", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-6.0F, -7.0F, -3.0F, 12, 7, 3), // tex:intake
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition armL = body.addOrReplaceChild("arm_left", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-1.0F, -1.0F, -8.0F, 2, 2, 8), // tex:arm
                PartPose.offsetAndRotation(7.0F, -6.0F, -6.0F, 0.35F, 0.0F, 0.0F));
        armL.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-1.5F, -1.5F, -2.0F, 3, 3, 2), // tex:claw
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition armR = body.addOrReplaceChild("arm_right", CubeListBuilder.create()
                .texOffs(76, 0).mirror().addBox(-1.0F, -1.0F, -8.0F, 2, 2, 8), // tex:arm
                PartPose.offsetAndRotation(-7.0F, -6.0F, -6.0F, 0.35F, 0.0F, 0.0F));
        armR.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(96, 0).mirror().addBox(-1.5F, -1.5F, -2.0F, 3, 3, 2), // tex:claw
                PartPose.offset(0.0F, 0.0F, -8.0F));
        body.addOrReplaceChild("plates", CubeListBuilder.create()
                .texOffs(56, 24).addBox(-6.0F, -8.0F, -8.0F, 12, 8, 16, new CubeDeformation(0.6F)) // tex:plating
                .texOffs(40, 48).addBox(-5.0F, -15.0F, -2.0F, 10, 7, 9, new CubeDeformation(0.6F)), // tex:chamber_plating
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float spd = Math.min(1.0F, state.walkAnimationSpeed * 1.5F);
        float rev = state.stance;
        body.y = 18.0F + Mth.sin(state.walkAnimationPos * 1.2F) * 0.3F * spd;
        body.zRot = Mth.sin(state.walkAnimationPos * 0.6F) * 0.02F * spd;
        body.xRot = -0.08F * rev;
        body.x = 0.0F;
        if (rev > 0.0F) {
            float shake = Mth.sin(t * 3.1F) * 0.35F * rev;
            body.x = shake;
            body.y += Mth.cos(t * 2.7F) * 0.25F * rev;
        }
        plates.visible = state.extra > 0.5F;

        // Arms: idle sway, raking toward the intake while working a heap.
        float rake = state.counter == 1 ? Mth.sin(t * 0.35F) : 0.0F;
        armL.xRot = 0.35F + 0.35F * Math.max(0.0F, rake) + Mth.sin(t * 0.08F) * 0.03F;
        armR.xRot = 0.35F + 0.35F * Math.max(0.0F, -rake) + Mth.cos(t * 0.08F) * 0.03F;
        armL.yRot = state.counter == 1 ? 0.25F * Math.max(0.0F, rake) : 0.0F;
        armR.yRot = state.counter == 1 ? -0.25F * Math.max(0.0F, -rake) : 0.0F;
        if (state.phase == 2) {
            // Charging: arms tucked back along the chassis.
            armL.xRot = armR.xRot = 0.05F;
        }

        // Ram: the intake punches out and back.
        float ram = state.ticksSince(state.actionA);
        intake.z = -8.0F;
        if (ram >= 0.0F && ram < 10.0F) {
            intake.z -= 2.0F * Mth.sin(ram / 10.0F * Mth.PI);
        }
    }
}
