package com.crazyalloy.revival.corrupt.client;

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
 * Quarantine Sentinel: a tall, upright guard that walks on two legs, nothing like the small hovering Techville drones.
 * Light plates with dark stains, broad shoulders, a narrow head with one horizontal visor, a heavy shield plate on each
 * forearm and a containment core on its back behind a hinged plate. The visor and chest lights come from the lights
 * layer (amber watching, amber blinking scanning, red fighting, cyan stood down).
 * <p>
 * Barrier stance (stance 1): both forearm shields swing forward and meet in front while the back plate swings open and
 * bares the core: the side and rear opening. Action A (it locks on): the head snaps forward and the shoulders hunch.
 * Action B (local repair, standing down): it lowers its arms and bows its head. Stood down (phase 3) it stays bowed.
 * Texture 128x64.
 */
public class QuarantineSentinelModel extends EntityModel<RevivalRenderState> {
    private final ModelPart torso, head, leftArm, rightArm, leftShield, rightShield, backPlate, leftLeg, rightLeg;

    public QuarantineSentinelModel(ModelPart root) {
        super(root);
        this.torso = root.getChild("torso");
        this.head = torso.getChild("head");
        this.leftArm = torso.getChild("left_arm");
        this.rightArm = torso.getChild("right_arm");
        this.leftShield = leftArm.getChild("shield");
        this.rightShield = rightArm.getChild("shield");
        this.backPlate = torso.getChild("back_plate");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -10.0F, -3.5F, 12, 10, 7) // tex:torso
                .texOffs(68, 0).addBox(-4.0F, 0.0F, -2.5F, 8, 3, 5), // tex:pelvis
                PartPose.offset(0.0F, 7.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-4.0F, -6.0F, -3.5F, 8, 6, 7), // tex:head
                PartPose.offset(0.0F, -10.0F, 0.0F));
        head.addOrReplaceChild("visor", CubeListBuilder.create()
                .texOffs(88, 17).addBox(-4.5F, -1.0F, -0.5F, 9, 2, 1), // tex:visor
                PartPose.offset(0.0F, -3.5F, -3.6F));
        for (int side = 0; side < 2; side++) {
            float sx = side == 0 ? 1.0F : -1.0F;
            String name = side == 0 ? "left_arm" : "right_arm";
            PartDefinition arm = torso.addOrReplaceChild(name, CubeListBuilder.create()
                    .texOffs(0, 17).addBox(-2.0F, -1.0F, -2.0F, 4, 12, 4) // tex:arm
                    .texOffs(94, 0).addBox(-2.5F, -3.0F, -3.0F, 5, 4, 6), // tex:shoulder
                    PartPose.offset(sx * 8.0F, -8.0F, 0.0F));
            arm.addOrReplaceChild("shield", CubeListBuilder.create()
                    .texOffs(16, 17).addBox(-1.0F, -5.0F, -4.0F, 2, 10, 8), // tex:shield
                    PartPose.offset(sx * 2.8F, 6.0F, 0.0F));
        }
        torso.addOrReplaceChild("back_core", CubeListBuilder.create()
                .texOffs(54, 17).addBox(-3.0F, -3.0F, 0.0F, 6, 6, 2), // tex:backcore
                PartPose.offset(0.0F, -5.0F, 3.0F));
        torso.addOrReplaceChild("back_plate", CubeListBuilder.create()
                .texOffs(70, 17).addBox(-4.0F, 0.0F, 0.0F, 8, 8, 1), // tex:backplate
                PartPose.offset(0.0F, -9.5F, 5.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 17).addBox(-2.0F, 0.0F, -2.5F, 4, 14, 5), // tex:leg
                PartPose.offset(2.6F, 10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(36, 17).addBox(-2.0F, 0.0F, -2.5F, 4, 14, 5), // tex:leg
                PartPose.offset(-2.6F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float swing = state.walkAnimationPos * 0.5F;
        float amount = Math.min(1.0F, state.walkAnimationSpeed);
        leftLeg.xRot = Mth.cos(swing) * 0.7F * amount;
        rightLeg.xRot = -Mth.cos(swing) * 0.7F * amount;
        torso.y = 7.0F + Math.abs(Mth.sin(swing)) * 0.6F * amount;
        torso.xRot = 0.0F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        leftArm.xRot = -Mth.cos(swing) * 0.35F * amount;
        rightArm.xRot = Mth.cos(swing) * 0.35F * amount;
        leftArm.yRot = rightArm.yRot = 0.0F;
        leftArm.zRot = -0.05F;
        rightArm.zRot = 0.05F;
        leftShield.yRot = rightShield.yRot = 0.0F;
        // Scanning: a slow sweep of the head.
        if (state.phase == 1) {
            head.yRot += Mth.sin(state.ageInTicks * 0.2F) * 0.5F;
        }
        // Barrier: shields forward and together, back plate open.
        float b = state.stance;
        leftArm.xRot = Mth.lerp(b, leftArm.xRot, -1.35F);
        rightArm.xRot = Mth.lerp(b, rightArm.xRot, -1.35F);
        leftArm.yRot = -0.45F * b;
        rightArm.yRot = 0.45F * b;
        leftShield.yRot = 0.45F * b;
        rightShield.yRot = -0.45F * b;
        backPlate.xRot = 1.3F * b;
        float lock = state.ticksSince(state.actionA);
        if (lock >= 0.0F && lock < 8.0F) {
            float k = Mth.sin(lock / 8.0F * Mth.PI);
            head.xRot += 0.25F * k;
            torso.xRot += 0.08F * k;
        }
        // Standing down: bowed head, arms low (held while calm).
        float down = state.ticksSince(state.actionB);
        float bow = state.phase == 3 ? 1.0F : 0.0F;
        if (down >= 0.0F && down < 30.0F) {
            bow = Math.min(1.0F, down / 15.0F);
        }
        if (bow > 0.0F) {
            head.xRot = Mth.lerp(bow, head.xRot, 0.6F);
            torso.xRot += 0.12F * bow;
            leftArm.xRot = Mth.lerp(bow, leftArm.xRot, 0.1F);
            rightArm.xRot = Mth.lerp(bow, rightArm.xRot, 0.1F);
        }
    }
}
