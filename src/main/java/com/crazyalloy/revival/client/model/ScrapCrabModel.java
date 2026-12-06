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
 * Scrap Crab: a flat body under a reused casing (one of three: a low metal box, a tall old monitor, a narrow computer
 * case; only the one of its variant is shown), six jointed legs, two claws with moving lower jaws and two eyes on
 * stalks that peek out under the rim.
 * <p>
 * Animations (revival proposal): the legs scuttle; the claws snap on a hit and poke about while it rummages (extra).
 * Hiding (stance 0 to 1) the body sinks into the shell, legs and claws fold under and the eyes withdraw; peeking
 * (stance 0.6) only the eyes come out. Action A: a jolt as it bursts out. The tall monitor shell wobbles as it walks.
 * Texture 64x64, one texture per shell.
 */
public class ScrapCrabModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, rightClaw, leftClaw, rightJaw, leftJaw, rightEye, leftEye;
    private final ModelPart[] shells = new ModelPart[3];
    private final ModelPart[] legs = new ModelPart[6];

    public ScrapCrabModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.rightClaw = body.getChild("right_claw");
        this.leftClaw = body.getChild("left_claw");
        this.rightJaw = rightClaw.getChild("pincer").getChild("jaw");
        this.leftJaw = leftClaw.getChild("pincer").getChild("jaw");
        this.rightEye = body.getChild("right_eye");
        this.leftEye = body.getChild("left_eye");
        String[] names = {"shell_box", "shell_monitor", "shell_case"};
        for (int i = 0; i < 3; i++) {
            this.shells[i] = body.getChild(names[i]);
        }
        for (int i = 0; i < 6; i++) {
            this.legs[i] = body.getChild("leg" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(36, 15).addBox(-4.0F, -2.0F, -3.0F, 8, 3, 6), // tex:body
                PartPose.offset(0.0F, 20.0F, 0.0F));
        body.addOrReplaceChild("shell_box", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -8.0F, -4.5F, 10, 6, 9), // tex:box
                PartPose.ZERO);
        body.addOrReplaceChild("shell_monitor", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-4.5F, -12.0F, -4.0F, 9, 10, 9), // tex:monitor
                PartPose.ZERO);
        body.addOrReplaceChild("shell_case", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-3.0F, -11.0F, -5.0F, 6, 9, 10), // tex:case
                PartPose.ZERO);
        for (int side = -1; side <= 1; side += 2) {
            String s = side < 0 ? "right" : "left";
            PartDefinition claw = body.addOrReplaceChild(s + "_claw", CubeListBuilder.create()
                    .texOffs(38, 0).addBox(-1.0F, -1.0F, -4.0F, 2, 2, 4), // tex:clawarm
                    PartPose.offsetAndRotation(side * 3.0F, -0.5F, -3.0F, 0.0F, side * -0.3F, 0.0F));
            PartDefinition pincer = claw.addOrReplaceChild("pincer", CubeListBuilder.create()
                    .texOffs(50, 0).addBox(-1.5F, -1.5F, -3.0F, 3, 2, 3), // tex:pincer
                    PartPose.offset(0.0F, 0.0F, -4.0F));
            pincer.addOrReplaceChild("jaw", CubeListBuilder.create()
                    .texOffs(50, 5).addBox(-1.0F, 0.0F, -2.5F, 2, 1, 3), // tex:jaw
                    PartPose.offset(0.0F, 0.5F, -0.5F));
            body.addOrReplaceChild(s + "_eye", CubeListBuilder.create()
                    .texOffs(38, 6).addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1) // tex:stalk
                    .texOffs(42, 6).addBox(-1.0F, -4.5F, -1.0F, 2, 2, 2), // tex:eye
                    PartPose.offset(side * 1.5F, -1.5F, -3.5F));
        }
        float[] zs = {-1.5F, 0.5F, 2.5F};
        for (int i = 0; i < 6; i++) {
            float z = zs[i % 3];
            if (i < 3) {
                body.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                        .texOffs(38, 10).addBox(-5.0F, -0.5F, -0.5F, 5, 1, 1), // tex:legr
                        PartPose.offset(-3.5F, 0.0F, z));
            } else {
                body.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                        .texOffs(38, 12).addBox(0.0F, -0.5F, -0.5F, 5, 1, 1), // tex:legl
                        PartPose.offset(3.5F, 0.0F, z));
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        float hide = state.stance;
        float hidden = Math.min(1.0F, hide / 0.6F);       // legs and claws are in by the time it peeks
        float eyesIn = Math.max(0.0F, (hide - 0.6F) / 0.4F);
        for (int i = 0; i < 3; i++) {
            shells[i].visible = state.variant == i;
        }
        body.y = 20.0F + 5.0F * hidden;
        body.zRot = state.variant == 1 ? Mth.sin(pos * 0.8F) * 0.12F * spd + Mth.sin(t * 0.05F) * 0.02F : 0.0F;
        body.xRot = 0.0F;

        // Legs: alternate lifts while walking; folded under the shell when hidden.
        for (int i = 0; i < 6; i++) {
            boolean right = i < 3;
            float phase = (i % 2 == 0 ? 0.0F : Mth.PI) + (right ? 0.0F : Mth.PI * 0.5F);
            float lift = Math.max(0.0F, Mth.sin(pos * 1.4F + phase)) * 0.5F * spd;
            float down = 0.75F - lift;
            float sign = right ? 1.0F : -1.0F;
            legs[i].zRot = sign * Mth.lerp(hidden, -down, -1.45F);
            legs[i].yRot = sign * (i % 3 - 1) * 0.35F + Mth.cos(pos * 1.4F + phase) * 0.3F * spd;
            legs[i].xScale = 1.0F - 0.4F * hidden;
        }

        // Claws: snap on a hit, poke while rummaging, tucked in when hidden.
        float snap = state.attackAnim > 0.0F ? Mth.sin(state.attackAnim * Mth.PI) : 0.0F;
        float poke = state.extra > 0.5F ? Mth.sin(t * 0.4F) : 0.0F;
        rightClaw.xRot = -0.2F - 0.6F * snap + 0.35F * poke + 0.6F * hidden;
        leftClaw.xRot = -0.2F - 0.6F * snap - 0.35F * poke + 0.6F * hidden;
        rightClaw.z = leftClaw.z = -3.0F + 2.5F * hidden;
        rightJaw.xRot = 0.15F + 0.5F * Math.abs(Mth.sin(t * 0.3F)) * (snap + Math.abs(poke) * 0.5F);
        leftJaw.xRot = rightJaw.xRot;

        // Eyes: up and swivelling when out; only the eyes when peeking; gone when hidden.
        float look = state.yRot * Mth.DEG_TO_RAD;
        for (ModelPart eye : new ModelPart[] {rightEye, leftEye}) {
            eye.yRot = look;
            eye.y = -1.5F - 1.5F * (1.0F - hidden) + 3.5F * eyesIn - 0.0F;
            eye.visible = eyesIn < 0.95F;
        }
        rightEye.zRot = -0.12F + Mth.sin(t * 0.07F) * 0.05F;
        leftEye.zRot = 0.12F - Mth.sin(t * 0.09F) * 0.05F;

        float pop = state.ticksSince(state.actionA);
        if (pop >= 0.0F && pop < 6.0F) {
            body.y -= 1.5F * Mth.sin(pop / 6.0F * Mth.PI);
        }
    }
}
