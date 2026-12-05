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
 * Giant (0.9.0): a broad humanoid drawn at player scale and rendered 2.4 times bigger. A square head with short,
 * messy brown hair over the forehead (a slightly larger shell with gaps), thick brows, small eyes, a big nose and small
 * ears; a wide torso under an open brown sleeveless vest (a shell left open down the front); thick arms in two
 * segments with an angle at the elbow, held out from the body, ending in wide hands; legs in very dark ragged trousers
 * (a shell with a torn hem) over bare legs, and bare feet with the toes sticking out in front.
 * <p>
 * Animations (revival proposal): slow, heavy steps with the body rocking from side to side and the arms swinging wide;
 * the roar when it gets angry (action A: head thrown back, arms spread); the two-handed overhead smash (action B).
 * Texture 128x64; cubes are tagged for tools/gen_textures_v10.py.
 */
public class GiantModel extends EntityModel<RevivalRenderState> {
    private static final float ROAR = 30.0F, SMASH = 14.0F;
    private static final float ARM_Z = 0.28F, FOREARM_X = -0.35F;

    private final ModelPart body, head, rightLeg, leftLeg;
    private final ModelPart[] upper = new ModelPart[2], forearm = new ModelPart[2];

    public GiantModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        for (int i = 0; i < 2; i++) {
            this.upper[i] = body.getChild(i == 0 ? "right_arm" : "left_arm");
            this.forearm[i] = upper[i].getChild("forearm");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.5F, -11.0F, -3.0F, 11, 11, 6) // tex:torso
                .texOffs(0, 17).addBox(-5.5F, -11.0F, -3.0F, 11, 11, 6, new CubeDeformation(0.35F)), // tex:vest
                PartPose.offset(0.0F, 13.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8) // tex:head
                .texOffs(36, 16).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new CubeDeformation(0.45F)) // tex:hair
                .texOffs(70, 0).addBox(-1.0F, -4.5F, -5.5F, 2, 3, 2) // tex:nose
                .texOffs(70, 6).addBox(-5.0F, -5.0F, -1.0F, 1, 2, 2) // tex:ear
                .texOffs(70, 6).mirror().addBox(4.0F, -5.0F, -1.0F, 1, 2, 2), // tex:ear
                PartPose.offset(0.0F, -11.0F, 0.0F));
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            PartDefinition arm = body.addOrReplaceChild(i == 0 ? "right_arm" : "left_arm", CubeListBuilder.create()
                    .texOffs(80, 0).addBox(-2.5F, -1.5F, -2.5F, 5, 7, 5), // tex:upper_arm
                    PartPose.offsetAndRotation(side * 8.0F, -9.5F, 0.0F, 0.0F, 0.0F, side * ARM_Z));
            PartDefinition fore = arm.addOrReplaceChild("forearm", CubeListBuilder.create()
                    .texOffs(80, 12).addBox(-2.5F, 0.0F, -2.5F, 5, 6, 5), // tex:forearm
                    PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, FOREARM_X, 0.0F, -side * 0.12F));
            fore.addOrReplaceChild("hand", CubeListBuilder.create()
                    .texOffs(102, 0).addBox(-3.0F, 0.0F, -2.5F, 6, 3, 5), // tex:hand
                    PartPose.offset(0.0F, 6.0F, 0.0F));
            root.addOrReplaceChild(i == 0 ? "right_leg" : "left_leg", CubeListBuilder.create()
                    .texOffs(0, 34).addBox(-2.5F, 0.0F, -2.5F, 5, 11, 5) // tex:leg
                    .texOffs(20, 34).addBox(-2.5F, 0.0F, -2.5F, 5, 7, 5, new CubeDeformation(0.3F)) // tex:pants
                    .texOffs(102, 8).addBox(-2.5F, 9.0F, -3.5F, 5, 2, 1), // tex:toes
                    PartPose.offset(side * 2.75F, 13.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos * 0.45F;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        float angry = state.stance;

        float swing = Mth.cos(pos) * 0.55F * spd;
        rightLeg.xRot = swing;
        leftLeg.xRot = -swing;
        // Heavy steps: the body sinks on each step and rocks toward the leg that carries it; slow breathing at rest.
        body.y = 13.0F + Math.abs(Mth.sin(pos)) * 0.7F * spd;
        body.zRot = Mth.sin(pos) * 0.08F * spd;
        body.xRot = 0.12F * angry + Mth.sin(t * 0.04F) * 0.012F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD - 0.1F * angry;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            float armSwing = (i == 0 ? -swing : swing) * 0.7F;
            upper[i].xRot = armSwing - 0.25F * angry;
            upper[i].zRot = side * (ARM_Z + Mth.sin(t * 0.04F) * 0.02F + 0.1F * angry);
            forearm[i].xRot = FOREARM_X - 0.25F * angry;
        }

        // Roar: head back, arms spread wide and a little raised, then back down.
        float a = state.ticksSince(state.actionA);
        if (a >= 0.0F && a < ROAR) {
            float k = Mth.sin(Math.min(1.0F, a / ROAR) * Mth.PI);
            head.xRot -= 0.6F * k;
            body.xRot -= 0.15F * k;
            for (int i = 0; i < 2; i++) {
                float side = i == 0 ? -1.0F : 1.0F;
                upper[i].zRot += side * 0.9F * k;
                upper[i].xRot -= 0.3F * k;
                forearm[i].xRot -= 0.4F * k;
            }
        }
        // Smash: both fists up over the head, then down hard in front.
        float b = state.ticksSince(state.actionB);
        if (b >= 0.0F && b < SMASH) {
            float s = b / SMASH;
            float up = s < 0.45F ? s / 0.45F : 1.0F - (s - 0.45F) / 0.55F;
            float down = s < 0.45F ? 0.0F : Mth.sin((s - 0.45F) / 0.55F * Mth.PI);
            for (int i = 0; i < 2; i++) {
                float side = i == 0 ? -1.0F : 1.0F;
                upper[i].xRot = Mth.lerp(up, upper[i].xRot, -2.8F) + 0.6F * down;
                upper[i].zRot = Mth.lerp(up, upper[i].zRot, side * 0.15F);
                forearm[i].xRot = Mth.lerp(up, forearm[i].xRot, -0.3F);
            }
            body.xRot += -0.2F * up + 0.4F * down;
        }
    }
}
