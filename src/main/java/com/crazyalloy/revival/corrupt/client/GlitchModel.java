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
 * Glitch: a tall, thin figure built from stacked segments that never quite line up (head, upper and lower torso, long
 * arms and legs, a stray fragment floating at the shoulder). The segments jump a pixel sideways now and then.
 * <p>
 * Before a shift (stance 0 to 1) the whole body compresses downward and widens, a clear warning; action A (the shift)
 * stretches it for a moment. Strike (phase 2): arms thrust forward. Stable (phase 3, its opening): it stands still and
 * slumped, no jitter at all. Death (extra 0 to 1): the segments vanish one by one. The Glitch Echo uses the same model
 * with another texture (phase 9: the stray fragment is missing and the head sits on the other side). Texture 64x64.
 */
public class GlitchModel extends EntityModel<RevivalRenderState> {
    public static final int ECHO_PHASE = 9;
    private final ModelPart torso, upper, head, shard, leftArm, rightArm, leftLeg, rightLeg;

    public GlitchModel(ModelPart root) {
        super(root);
        this.torso = root.getChild("torso");
        this.upper = torso.getChild("upper");
        this.head = upper.getChild("head");
        this.shard = upper.getChild("shard");
        this.leftArm = upper.getChild("left_arm");
        this.rightArm = upper.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-3.0F, -6.0F, -2.0F, 6, 6, 4), // tex:lower
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition upper = torso.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -6.0F, -2.0F, 8, 6, 4), // tex:upper
                PartPose.offset(0.0F, -6.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6, 6, 6), // tex:head
                PartPose.offset(0.0F, -6.5F, 0.0F));
        upper.addOrReplaceChild("shard", CubeListBuilder.create()
                .texOffs(44, 12).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2), // tex:shard
                PartPose.offset(6.5F, -7.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(20, 12).addBox(-1.0F, -1.0F, -1.5F, 3, 14, 3), // tex:arm
                PartPose.offset(4.5F, -5.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(20, 12).addBox(-2.0F, -1.0F, -1.5F, 3, 14, 3), // tex:arm
                PartPose.offset(-4.5F, -5.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(32, 12).addBox(-1.5F, 0.0F, -1.5F, 3, 14, 3), // tex:leg
                PartPose.offset(1.6F, 10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 12).addBox(-1.5F, 0.0F, -1.5F, 3, 14, 3), // tex:leg
                PartPose.offset(-1.6F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        boolean echo = state.phase == ECHO_PHASE;
        boolean stable = state.phase == 3;
        boolean strike = state.phase == 2;
        // Segment jitter: a stepped, sideways jump every few ticks (none while stable).
        int step = (int) (t / 3.0F) + state.seed;
        float jx = stable ? 0.0F : ((step * 31 + 7) % 5 == 0 ? ((step & 1) == 0 ? 0.8F : -0.8F) : 0.0F);
        float jh = stable ? 0.0F : ((step * 17 + 3) % 6 == 0 ? 0.7F : 0.0F);
        upper.x = jx;
        head.x = echo ? -1.2F : -jx * 0.5F + jh;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD + (stable ? 0.45F : 0.0F);
        shard.visible = !echo;
        shard.y = -7.0F + Mth.sin(t * 0.2F) * 0.8F;
        float swing = state.walkAnimationPos * 0.6F;
        float amount = Math.min(1.0F, state.walkAnimationSpeed);
        leftLeg.xRot = Mth.cos(swing) * 0.9F * amount;
        rightLeg.xRot = -Mth.cos(swing) * 0.9F * amount;
        leftArm.xRot = -Mth.cos(swing) * 0.6F * amount;
        rightArm.xRot = Mth.cos(swing) * 0.6F * amount;
        leftArm.zRot = -0.08F;
        rightArm.zRot = 0.08F;
        torso.xRot = stable ? 0.3F : 0.0F;
        if (strike) {
            leftArm.xRot = rightArm.xRot = -1.5F;
            torso.xRot = 0.15F;
        }
        if (stable) {
            leftArm.xRot = rightArm.xRot = 0.15F;
        }
        // Compression before a shift: lower, wider, tense.
        float c = state.stance;
        float sy = 1.0F - 0.35F * c;
        float sxz = 1.0F + 0.25F * c;
        float stretch = state.ticksSince(state.actionA);
        if (stretch >= 0.0F && stretch < 5.0F) {
            sy = 1.25F;
            sxz = 0.8F;
        }
        torso.yScale = upper.yScale = sy;
        torso.xScale = torso.zScale = sxz;
        torso.y = 10.0F + 10.0F * (1.0F - sy) * 0.6F;
        // Death: segments disappear in steps.
        float d = state.extra;
        head.visible = d < 0.25F;
        leftArm.visible = d < 0.45F;
        rightArm.visible = d < 0.6F;
        upper.visible = d < 0.75F;
        torso.visible = d < 0.9F;
        leftLeg.visible = rightLeg.visible = d < 0.95F;
    }
}
