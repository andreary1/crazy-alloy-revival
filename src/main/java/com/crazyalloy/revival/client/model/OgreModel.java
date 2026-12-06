package com.crazyalloy.revival.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Ogre (1.0.0): a big green brute about 2.6 blocks tall. Broad shoulders, a protruding round belly, a head with ears
 * sticking out to the sides, a prominent nose, small eyes, a wide mouth with two light teeth at the corners, long
 * heavy arms and a ragged brown cloth at the waist.
 * <p>
 * Animations: heavy steps with the arms swinging and the belly bouncing; arms forward and head low while fighting;
 * a one-armed overhead smash on every hit (action A / attack swing). Texture 128x64; cubes tagged for
 * tools/gen_textures_v12.py.
 */
public class OgreModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, belly, head, rightArm, leftArm, rightLeg, leftLeg, cloth;

    public OgreModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.belly = body.getChild("belly");
        this.cloth = body.getChild("cloth");
        this.head = body.getChild("head");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -18.0F, -5.0F, 16, 18, 10), // tex:torso
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-7.0F, -11.0F, -8.0F, 14, 10, 4), // tex:belly
                PartPose.ZERO);
        body.addOrReplaceChild("cloth", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-8.5F, -2.0F, -5.5F, 17, 6, 11), // tex:cloth
                PartPose.ZERO);
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(52, 17).addBox(-6.0F, -11.0F, -6.0F, 12, 11, 11) // tex:head
                .texOffs(36, 28).addBox(-1.5F, -7.0F, -9.0F, 3, 4, 3) // tex:nose
                .texOffs(36, 36).addBox(6.0F, -8.0F, -1.5F, 3, 4, 2) // tex:ear
                .texOffs(36, 36).mirror().addBox(-9.0F, -8.0F, -1.5F, 3, 4, 2) // tex:ear
                .texOffs(24, 42).addBox(-4.5F, -2.5F, -6.6F, 1, 1, 1) // tex:tooth
                .texOffs(24, 42).addBox(3.5F, -2.5F, -6.6F, 1, 1, 1), // tex:tooth
                PartPose.offset(0.0F, -18.0F, -1.0F));

        for (int side = -1; side <= 1; side += 2) {
            body.addOrReplaceChild(side < 0 ? "right_arm" : "left_arm", CubeListBuilder.create()
                    .texOffs(98, 17).addBox(-2.5F, -1.5F, -2.5F, 5, 20, 5), // tex:arm
                    PartPose.offsetAndRotation(side * 10.5F, -16.5F, 0.0F, 0.0F, 0.0F, side * 0.1F));
            root.addOrReplaceChild(side < 0 ? "right_leg" : "left_leg", CubeListBuilder.create()
                    .texOffs(0, 42).addBox(-3.0F, 0.0F, -3.0F, 6, 12, 6), // tex:leg
                    PartPose.offset(side * 4.0F, 12.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos * 0.5F;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        float fight = state.stance;

        float swing = Mth.cos(pos) * 0.7F * spd;
        rightLeg.xRot = swing;
        leftLeg.xRot = -swing;
        float bob = Math.abs(Mth.sin(pos)) * 1.2F * spd;
        body.y = 12.0F + bob;
        rightLeg.y = leftLeg.y = 12.0F + bob * 0.3F;
        body.zRot = Mth.cos(pos) * 0.07F * spd;
        body.xRot = 0.15F * fight + Mth.sin(t * 0.05F) * 0.02F;
        belly.y = Mth.sin(pos * 2.0F) * 0.4F * spd + Mth.sin(t * 0.08F) * 0.15F;
        rightArm.xRot = -swing * 0.8F - 0.55F * fight + Mth.sin(t * 0.06F) * 0.04F;
        leftArm.xRot = swing * 0.8F - 0.55F * fight - Mth.sin(t * 0.06F) * 0.04F;
        rightArm.zRot = -0.1F - 0.05F * spd;
        leftArm.zRot = 0.1F + 0.05F * spd;
        cloth.xRot = -body.xRot * 0.5F + Math.abs(swing) * 0.15F;

        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD - 0.15F * fight + Mth.sin(pos * 2.0F) * 0.05F * spd;
        head.zRot = -body.zRot;

        // Smash: the right arm goes up overhead and comes down hard.
        float a = state.ticksSince(state.actionA);
        float raise = 0.0F;
        if (a >= 0.0F && a < 14.0F) {
            raise = a < 5.0F ? smooth(a / 5.0F) : a < 8.0F ? 1.0F - (a - 5.0F) / 3.0F * 1.2F : -0.2F * (1.0F - (a - 8.0F) / 6.0F);
        } else if (state.attackAnim > 0.0F) {
            raise = Mth.sin(state.attackAnim * Mth.PI);
        }
        if (raise != 0.0F) {
            rightArm.xRot = Mth.lerp(Math.abs(raise), rightArm.xRot, raise > 0 ? -2.8F : -0.3F);
            rightArm.zRot = -0.1F + 0.2F * raise;
            body.xRot -= 0.12F * raise;
            body.yRot = -0.15F * raise;
        } else {
            body.yRot = 0.0F;
        }
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }
}
