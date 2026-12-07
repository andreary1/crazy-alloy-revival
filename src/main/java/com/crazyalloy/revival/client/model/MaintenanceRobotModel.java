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
 * Maintenance Robot: short legs with flat feet, a compact trunk of light plates with a chest plate and a back pack,
 * a small head with a glowing visor and an antenna; the right arm ends in a welding tool, the left in a two-finger
 * claw, so the silhouette tells what it does.
 * <p>
 * Animations (revival proposal): walking swings legs and arms; the head follows what it looks at. Inspecting (phase 1)
 * it leans in and tilts its head from side to side. Repairing (action A, phase 2) it raises the welder to the block and
 * jitters it. Handing over a part (action B) it holds the claw out. Docked (phase 3) it sinks a little and lowers its
 * head. In its defensive stance it raises the tool and the claw and swings the tool when it hits. Texture 64x64; cubes
 * are tagged for tools/gen_textures_v11.py.
 */
public class MaintenanceRobotModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg, tool, fingerA, fingerB;

    public MaintenanceRobotModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.tool = rightArm.getChild("tool");
        this.fingerA = leftArm.getChild("finger_a");
        this.fingerB = leftArm.getChild("finger_b");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -9.0F, -3.0F, 8, 9, 6) // tex:torso
                .texOffs(28, 11).addBox(-3.0F, -8.0F, -3.5F, 6, 4, 1) // tex:plate
                .texOffs(0, 34).addBox(-3.0F, -8.0F, 3.0F, 6, 6, 2), // tex:pack
                PartPose.offset(0.0F, 18.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-3.0F, -5.0F, -3.0F, 6, 5, 6) // tex:head
                .texOffs(42, 11).addBox(-2.5F, -3.5F, -3.5F, 5, 2, 1) // tex:visor
                .texOffs(54, 11).addBox(-0.5F, -7.0F, -0.5F, 1, 2, 1), // tex:antenna
                PartPose.offset(0.0F, -9.0F, 0.0F));
        PartDefinition right = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(30, 16).addBox(-1.5F, -1.0F, -1.5F, 3, 7, 3), // tex:arm
                PartPose.offset(-5.5F, -8.0F, 0.0F));
        right.addOrReplaceChild("tool", CubeListBuilder.create()
                .texOffs(46, 16).addBox(-1.0F, 0.0F, -1.0F, 2, 1, 2) // tex:collar
                .texOffs(42, 16).addBox(-0.5F, 1.0F, -0.5F, 1, 3, 1), // tex:welder
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition left = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(30, 16).addBox(-1.5F, -1.0F, -1.5F, 3, 7, 3), // tex:arm
                PartPose.offset(5.5F, -8.0F, 0.0F));
        left.addOrReplaceChild("finger_a", CubeListBuilder.create()
                .texOffs(54, 16).addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1), // tex:finger
                PartPose.offset(-0.8F, 6.0F, 0.0F));
        left.addOrReplaceChild("finger_b", CubeListBuilder.create()
                .texOffs(54, 16).addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1), // tex:finger
                PartPose.offset(0.8F, 6.0F, 0.0F));
        for (int side = -1; side <= 1; side += 2) {
            root.addOrReplaceChild(side < 0 ? "right_leg" : "left_leg", CubeListBuilder.create()
                    .texOffs(0, 15).addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3) // tex:leg
                    .texOffs(12, 24).addBox(-2.0F, 5.0F, -2.5F, 4, 1, 5), // tex:foot
                    PartPose.offset(side * 2.2F, 18.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        float swing = Mth.cos(pos * 0.9F) * 1.0F * spd;

        rightLeg.xRot = swing;
        leftLeg.xRot = -swing;
        rightArm.xRot = -swing * 0.6F;
        leftArm.xRot = swing * 0.6F;
        rightArm.zRot = 0.05F;
        leftArm.zRot = -0.05F;
        body.y = 18.0F + Math.abs(Mth.sin(pos * 0.9F)) * spd * 0.5F;
        body.xRot = 0.0F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        head.zRot = 0.0F;
        tool.xRot = 0.0F;
        fingerA.zRot = 0.15F;
        fingerB.zRot = -0.15F;

        switch (state.phase) {
            case 1 -> { // inspecting: lean in, tilt the head side to side
                body.xRot = 0.25F;
                head.zRot = Mth.sin(t * 0.12F) * 0.3F;
                head.xRot += 0.2F;
            }
            case 2 -> { // repairing: welder raised to the block, jittering
                body.xRot = 0.2F;
                rightArm.xRot = -1.35F + Mth.sin(t * 2.1F) * 0.06F;
                rightArm.yRot = 0.15F;
                tool.xRot = -0.3F + Mth.sin(t * 3.3F) * 0.1F;
                leftArm.xRot = -0.6F;
                fingerA.zRot = 0.4F;
                fingerB.zRot = -0.4F;
            }
            case 3 -> { // docked: sunk a little, head lowered
                body.y = 19.0F;
                head.xRot = 0.5F;
                rightArm.xRot = 0.1F;
                leftArm.xRot = 0.1F;
            }
            default -> {
            }
        }
        if (state.stance > 0.0F) {
            // Defensive stance: tool and claw raised; the tool swings on a hit.
            float s = state.stance;
            rightArm.xRot = Mth.lerp(s, rightArm.xRot, -1.1F);
            leftArm.xRot = Mth.lerp(s, leftArm.xRot, -0.9F);
            leftArm.zRot = -0.3F * s;
            body.xRot = 0.15F * s;
            fingerA.zRot = 0.5F;
            fingerB.zRot = -0.5F;
        }
        if (state.attackAnim > 0.0F) {
            float a = Mth.sin(state.attackAnim * Mth.PI);
            rightArm.xRot = -1.8F + a * 1.6F;
        }
        float give = state.ticksSince(state.actionB);
        if (give >= 0.0F && give < 30.0F) {
            float g = Mth.sin(Math.min(1.0F, give / 30.0F) * Mth.PI);
            leftArm.xRot = -1.4F * g;
            fingerA.zRot = 0.15F + 0.35F * g;
            fingerB.zRot = -0.15F - 0.35F * g;
        }
        rightArm.yRot = state.phase == 2 ? rightArm.yRot : 0.0F;
    }
}
