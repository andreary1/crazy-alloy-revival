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
 * Cable Worm: a long body of insulated cable segments that taper toward the tail, and a connector head (a plug housing
 * with two contact prongs and a hinged lower plate).
 * <p>
 * Animations (revival proposal): it moves by a low side-to-side undulation that runs from head to tail. Dormant, it
 * lies flat (coiled or stretched out, per worm) with only a rare ripple running along it (action B), which is what gives
 * it away. Awake, the front of the body rears up (stance) with the head held level; the bite (action A) drops the lower
 * plate. Charging, the body stiffens and trembles; stunned, the head droops. The head lights and the lights that run
 * along the body while charging come from the lights layer. Texture 64x32.
 */
public class CableWormModel extends EntityModel<RevivalRenderState> {
    private final ModelPart front1, front2, head, jaw;
    private final ModelPart[] back = new ModelPart[4];

    public CableWormModel(ModelPart root) {
        super(root);
        this.front1 = root.getChild("front1");
        this.front2 = front1.getChild("front2");
        this.head = front2.getChild("head");
        this.jaw = head.getChild("jaw");
        ModelPart p = root.getChild("back0");
        for (int i = 0; i < 4; i++) {
            this.back[i] = p;
            if (i < 3) {
                p = p.getChild("back" + (i + 1));
            }
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition f1 = root.addOrReplaceChild("front1", CubeListBuilder.create()
                .texOffs(0, 9).addBox(-2.0F, -1.5F, -4.0F, 4, 3, 4), // tex:segment
                PartPose.offset(0.0F, 22.5F, 0.0F));
        PartDefinition f2 = f1.addOrReplaceChild("front2", CubeListBuilder.create()
                .texOffs(0, 9).addBox(-2.0F, -1.5F, -4.0F, 4, 3, 4), // tex:segment
                PartPose.offset(0.0F, 0.0F, -4.0F));
        PartDefinition head = f2.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -2.0F, -5.0F, 5, 4, 5) // tex:head
                .texOffs(36, 0).addBox(-2.0F, -1.0F, -7.0F, 1, 1, 2) // tex:prong
                .texOffs(36, 0).addBox(1.0F, -1.0F, -7.0F, 1, 1, 2), // tex:prong
                PartPose.offset(0.0F, -0.5F, -4.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-2.0F, 0.0F, -4.0F, 4, 1, 4), // tex:jaw
                PartPose.offset(0.0F, 2.0F, -1.0F));
        PartDefinition b0 = root.addOrReplaceChild("back0", CubeListBuilder.create()
                .texOffs(0, 9).addBox(-2.0F, -1.5F, 0.0F, 4, 3, 4), // tex:segment
                PartPose.offset(0.0F, 22.5F, 0.0F));
        PartDefinition b1 = b0.addOrReplaceChild("back1", CubeListBuilder.create()
                .texOffs(16, 9).addBox(-1.5F, -1.5F, 0.0F, 3, 3, 4), // tex:thin
                PartPose.offset(0.0F, 0.0F, 4.0F));
        PartDefinition b2 = b1.addOrReplaceChild("back2", CubeListBuilder.create()
                .texOffs(30, 9).addBox(-1.5F, -0.5F, 0.0F, 3, 2, 4), // tex:tail
                PartPose.offset(0.0F, 0.0F, 4.0F));
        b2.addOrReplaceChild("back3", CubeListBuilder.create()
                .texOffs(44, 9).addBox(-1.0F, -0.5F, 0.0F, 2, 2, 3), // tex:tip
                PartPose.offset(0.0F, 0.5F, 4.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float rise = state.stance;
        float spd = Math.min(1.0F, state.walkAnimationSpeed * 2.0F);
        float pos = state.walkAnimationPos * 0.9F + t * 0.05F;
        boolean dormant = state.phase == 0;
        boolean charging = state.phase >= 2 && state.phase <= 4;
        boolean stunned = state.phase == 5;

        // Rearing: the front two segments lift, the head stays level and looks where the worm looks.
        front1.xRot = -0.75F * rise;
        front2.xRot = -0.55F * rise;
        head.xRot = 1.3F * rise + Mth.clamp(state.xRot * Mth.DEG_TO_RAD, -0.5F, 0.5F) * rise;
        head.yRot = Mth.clamp(state.yRot * Mth.DEG_TO_RAD, -0.6F, 0.6F) * rise;
        front1.y = 22.5F;

        // Undulation, head to tail.
        float amp = dormant ? 0.0F : 0.12F + 0.32F * spd;
        front1.yRot = Mth.sin(pos) * amp * (1.0F - rise * 0.7F);
        front2.yRot = Mth.sin(pos - 0.9F) * amp * (1.0F - rise * 0.7F);
        for (int i = 0; i < 4; i++) {
            back[i].yRot = Mth.sin(pos - 1.8F - i * 0.9F) * amp * (i == 0 ? 0.8F : 1.4F);
            back[i].xRot = 0.0F;
            back[i].y = i == 0 ? 22.5F : back[i].y;
        }
        if (dormant && state.counter == 1) {
            // Lies coiled: the tail curls round toward the head.
            front1.yRot = 0.35F;
            front2.yRot = 0.55F;
            for (int i = 0; i < 4; i++) {
                back[i].yRot = -0.8F;
            }
        }

        // Dormant ripple (action B): a small bump running from the head to the tail.
        float ripple = state.ticksSince(state.actionB);
        if (ripple >= 0.0F && ripple < 20.0F) {
            float k = ripple / 20.0F * 6.0F;
            front2.xRot += -0.25F * bump(k - 0.0F);
            front1.xRot += -0.25F * bump(k - 1.0F);
            for (int i = 0; i < 4; i++) {
                back[i].xRot += -0.25F * bump(k - 2.0F - i);
            }
        }

        // Charging: stiff and trembling.
        if (charging) {
            float tremble = Mth.sin(t * 2.6F) * 0.05F;
            front1.yRot = tremble;
            front2.yRot = -tremble;
            for (int i = 0; i < 4; i++) {
                back[i].yRot = (i % 2 == 0 ? tremble : -tremble) * 1.5F;
            }
        }

        // Stunned: the head and neck sag down to the ground.
        if (stunned) {
            front1.xRot = 0.0F;
            front2.xRot = 0.15F;
            head.xRot = 0.35F + Mth.sin(t * 0.3F) * 0.05F;
        }

        // Bite: the lower plate drops and snaps shut.
        float bite = state.ticksSince(state.actionA);
        jaw.xRot = 0.15F * rise;
        if (bite >= 0.0F && bite < 8.0F) {
            jaw.xRot = 0.9F * Mth.sin(bite / 8.0F * Mth.PI);
        }
    }

    private static float bump(float x) {
        return x <= 0.0F || x >= 2.0F ? 0.0F : Mth.sin(x * Mth.HALF_PI);
    }
}
