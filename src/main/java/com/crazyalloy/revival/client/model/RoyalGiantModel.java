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
 * Royal Giant (1.0.0 part 7): the Giant's proportions (same boxes as GiantModel, rendered 2.4x) in castle clothes. A
 * sky-blue tunic over the torso with a short skirt, a broad leather belt with a brass buckle, a padded guard on the
 * right shoulder, tidy brown hair and leather boots. The first variant carries a huge wooden kitchen spoon.
 * <p>
 * The blow (action A, {@code RoyalGiant.WINDUP + RECOVERY} ticks): the spoon goes back over the shoulder while the
 * shoulders lean (the warning), comes down in front, then the giant straightens up slowly. Texture 128x64; cubes are
 * tagged for tools/gen_textures_royal.py.
 */
public class RoyalGiantModel extends EntityModel<RevivalRenderState> {
    private static final float WINDUP = 20.0F, STRIKE = 4.0F, RECOVER = 30.0F;
    private static final float ARM_Z = 0.26F, FOREARM_X = -0.35F;

    private final ModelPart body, head, rightLeg, leftLeg, spoon;
    private final ModelPart[] upper = new ModelPart[2], forearm = new ModelPart[2];

    public RoyalGiantModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        for (int i = 0; i < 2; i++) {
            this.upper[i] = body.getChild(i == 0 ? "right_arm" : "left_arm");
            this.forearm[i] = upper[i].getChild("forearm");
        }
        this.spoon = forearm[0].getChild("hand").getChild("spoon");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-5.5F, -11.0F, -3.0F, 11, 11, 6) // tex:torso
                .texOffs(42, 0).addBox(-5.5F, -11.0F, -3.0F, 11, 11, 6, new CubeDeformation(0.35F)) // tex:tunic
                .texOffs(72, 28).addBox(-6.0F, -1.0F, -3.5F, 12, 4, 7) // tex:skirt
                .texOffs(80, 44).addBox(-6.0F, -2.5F, -3.5F, 12, 2, 7, new CubeDeformation(0.1F)) // tex:belt
                .texOffs(80, 55).addBox(-1.5F, -2.7F, -4.0F, 3, 2, 1), // tex:buckle
                PartPose.offset(0.0F, 13.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8) // tex:head
                .texOffs(0, 28).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new CubeDeformation(0.45F)) // tex:hair
                .texOffs(66, 55).addBox(-1.0F, -4.5F, -5.5F, 2, 3, 2) // tex:nose
                .texOffs(74, 55).addBox(-5.0F, -5.0F, -1.0F, 1, 2, 2) // tex:ear
                .texOffs(74, 55).mirror().addBox(4.0F, -5.0F, -1.0F, 1, 2, 2), // tex:ear
                PartPose.offset(0.0F, -11.0F, 0.0F));
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            CubeListBuilder upperCubes = CubeListBuilder.create()
                    .texOffs(52, 28).addBox(-2.5F, -1.5F, -2.5F, 5, 7, 5); // tex:upper_arm
            if (i == 0) {
                upperCubes.texOffs(0, 55).addBox(-3.0F, -2.0F, -3.0F, 6, 3, 6); // tex:shoulder_guard
            }
            PartDefinition arm = body.addOrReplaceChild(i == 0 ? "right_arm" : "left_arm", upperCubes,
                    PartPose.offsetAndRotation(side * 8.0F, -9.5F, 0.0F, 0.0F, 0.0F, side * ARM_Z));
            PartDefinition fore = arm.addOrReplaceChild("forearm", CubeListBuilder.create()
                    .texOffs(0, 44).addBox(-2.5F, 0.0F, -2.5F, 5, 6, 5), // tex:forearm
                    PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, FOREARM_X, 0.0F, -side * 0.12F));
            PartDefinition hand = fore.addOrReplaceChild("hand", CubeListBuilder.create()
                    .texOffs(44, 55).addBox(-3.0F, 0.0F, -2.5F, 6, 3, 5), // tex:hand
                    PartPose.offset(0.0F, 6.0F, 0.0F));
            if (i == 0) {
                hand.addOrReplaceChild("spoon", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.0F, -20.0F, -1.0F, 2, 26, 2) // tex:spoon_handle
                        .texOffs(20, 44).addBox(-3.0F, -28.0F, -1.5F, 6, 8, 2) // tex:spoon_bowl
                        .texOffs(48, 44).addBox(-3.5F, -28.5F, 0.5F, 7, 9, 1), // tex:spoon_rim
                        PartPose.offset(0.0F, 1.5F, 0.0F));
            }
            root.addOrReplaceChild(i == 0 ? "right_leg" : "left_leg", CubeListBuilder.create()
                    .texOffs(32, 28).addBox(-2.5F, 0.0F, -2.5F, 5, 11, 5) // tex:leg
                    .texOffs(24, 55).addBox(-2.5F, 7.0F, -2.5F, 5, 4, 5, new CubeDeformation(0.3F)) // tex:boot
                    .texOffs(88, 55).addBox(-2.5F, 9.0F, -3.5F, 5, 2, 1), // tex:boot_toe
                    PartPose.offset(side * 2.75F, 13.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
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
        body.y = 13.0F + Math.abs(Mth.sin(pos)) * 0.7F * spd;
        body.zRot = Mth.sin(pos) * 0.08F * spd;
        body.yRot = 0.0F;
        body.xRot = 0.1F * angry + Mth.sin(t * 0.04F) * 0.012F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            upper[i].xRot = (i == 0 ? -swing : swing) * 0.6F;
            upper[i].zRot = side * (ARM_Z + Mth.sin(t * 0.04F) * 0.02F);
            forearm[i].xRot = FOREARM_X;
        }
        // The spoon is carried upright in the right hand, a little forward.
        upper[0].xRot = -0.3F - 0.2F * angry;
        forearm[0].xRot = -0.5F;

        float a = state.ticksSince(state.actionA);
        float windup = 0.0F, strike = 0.0F;
        if (a >= 0.0F && a < WINDUP + RECOVER) {
            windup = smooth(a / WINDUP) * (1.0F - smooth((a - WINDUP) / STRIKE));
            strike = smooth((a - WINDUP) / STRIKE) * (1.0F - smooth((a - WINDUP - STRIKE - 6.0F) / (RECOVER - 10.0F)));
            // Warning: spoon back over the right shoulder, shoulders leaning back and to the right.
            upper[0].xRot = Mth.lerp(windup, upper[0].xRot, -2.8F);
            upper[0].zRot = Mth.lerp(windup, upper[0].zRot, -0.45F);
            forearm[0].xRot = Mth.lerp(windup, forearm[0].xRot, -0.6F);
            body.xRot += -0.18F * windup;
            body.yRot += 0.3F * windup;
            body.zRot += -0.08F * windup;
            // Blow: down in front; then a slow straightening.
            upper[0].xRot = Mth.lerp(strike, upper[0].xRot, -1.0F);
            forearm[0].xRot = Mth.lerp(strike, forearm[0].xRot, -0.1F);
            body.xRot += 0.38F * strike;
            body.yRot += -0.2F * strike;
            upper[1].zRot += 0.4F * windup;   // the free arm out for balance
        }
        float pointing = Math.max(windup, strike);
        // Upright when carried; follows the arm (points back, then forward) during a blow.
        float upright = -(upper[0].xRot + forearm[0].xRot) - body.xRot;
        spoon.xRot = Mth.lerp(pointing, upright, 0.0F);
    }
}
