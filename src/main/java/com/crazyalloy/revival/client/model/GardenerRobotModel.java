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
 * Gardener Robot: a low round body in white and green plates with a domed top, a simple visor in front, a water tank
 * with a cap on its back, four wide wheels, a pruning arm (right) and a watering arm with a nozzle (left).
 * <p>
 * Animations (revival proposal): the wheels roll with its speed and the body sways gently. Pruning (action A) the
 * right arm rises and the blades snip; watering (action B) the left arm tips the nozzle down. Fleeing (stance) both
 * arms fold back against the body. Refilling (phase 5) it leans forward; docked (phase 3) it sinks. Texture 64x64.
 */
public class GardenerRobotModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, pruner, nozzleArm, blades;
    private final ModelPart[] wheels = new ModelPart[4];

    public GardenerRobotModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.pruner = body.getChild("pruner");
        this.nozzleArm = body.getChild("nozzle_arm");
        this.blades = pruner.getChild("blades");
        for (int i = 0; i < 4; i++) {
            this.wheels[i] = root.getChild("wheel" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -6.0F, -5.0F, 10, 7, 10) // tex:shell
                .texOffs(0, 17).addBox(-4.0F, -8.0F, -4.0F, 8, 2, 8) // tex:dome
                .texOffs(40, 9).addBox(-3.0F, -4.5F, -5.5F, 6, 2, 1) // tex:visor
                .texOffs(40, 0).addBox(-3.0F, -7.0F, 5.0F, 6, 6, 3) // tex:tank
                .texOffs(54, 9).addBox(-1.0F, -8.0F, 6.0F, 2, 1, 1), // tex:cap
                PartPose.offset(0.0F, 20.0F, 0.0F));
        PartDefinition pruner = body.addOrReplaceChild("pruner", CubeListBuilder.create()
                .texOffs(44, 12).addBox(-1.0F, -1.0F, -6.0F, 2, 2, 6), // tex:armseg
                PartPose.offset(-5.0F, -3.0F, -1.0F));
        pruner.addOrReplaceChild("blades", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.5F, -0.5F, -2.0F, 3, 1, 2), // tex:blades
                PartPose.offset(0.0F, 0.0F, -6.0F));
        PartDefinition nozzle = body.addOrReplaceChild("nozzle_arm", CubeListBuilder.create()
                .texOffs(44, 12).addBox(-1.0F, -1.0F, -6.0F, 2, 2, 6), // tex:armseg
                PartPose.offset(5.0F, -3.0F, -1.0F));
        nozzle.addOrReplaceChild("nozzle", CubeListBuilder.create()
                .texOffs(10, 27).addBox(-0.5F, -0.5F, -2.0F, 1, 1, 2), // tex:nozzle
                PartPose.offset(0.0F, 0.0F, -6.0F));
        float[][] at = {{-5.5F, -3.0F}, {5.5F, -3.0F}, {-5.5F, 3.0F}, {5.5F, 3.0F}};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild("wheel" + i, CubeListBuilder.create()
                    .texOffs(32, 17).addBox(-1.0F, -2.0F, -2.0F, 2, 4, 4), // tex:wheel
                    PartPose.offset(at[i][0], 22.0F, at[i][1]));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float roll = state.walkAnimationPos * 1.2F;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        for (ModelPart w : wheels) {
            w.xRot = roll;
        }
        body.y = 20.0F + Mth.sin(t * 0.15F) * 0.15F;
        body.zRot = Mth.sin(state.walkAnimationPos * 0.6F) * 0.04F * spd;
        body.xRot = 0.0F;
        body.yRot = state.yRot * Mth.DEG_TO_RAD * 0.25F;
        pruner.xRot = 0.15F;
        pruner.yRot = 0.0F;
        nozzleArm.xRot = 0.15F;
        nozzleArm.yRot = 0.0F;
        blades.yRot = 0.0F;
        blades.xScale = 1.0F;

        if (state.phase == 3) {
            body.y = 21.0F;
        } else if (state.phase == 5) {
            body.xRot = 0.25F;
            nozzleArm.xRot = 0.7F;
        }
        float prune = state.ticksSince(state.actionA);
        if (prune >= 0.0F && prune < 20.0F) {
            pruner.xRot = -0.5F + Mth.sin(prune * 0.4F) * 0.15F;
            blades.xScale = 1.0F + 0.35F * Mth.sin(prune * 1.6F);
            blades.yRot = Mth.sin(prune * 1.6F) * 0.3F;
        }
        float water = state.ticksSince(state.actionB);
        if (water >= 0.0F && water < 30.0F) {
            float w = Mth.sin(Math.min(1.0F, water / 30.0F) * Mth.PI);
            nozzleArm.xRot = 0.15F + 0.65F * w;
            nozzleArm.yRot = -0.25F * w;
        }
        if (state.stance > 0.0F) {
            // Fleeing: tools folded back along the sides.
            pruner.yRot = Mth.lerp(state.stance, 0.0F, -2.6F);
            nozzleArm.yRot = Mth.lerp(state.stance, 0.0F, 2.6F);
            pruner.xRot = nozzleArm.xRot = 0.0F;
        }
    }
}
