package com.crazyalloy.revival.client.model;

import com.crazyalloy.revival.entity.CloudFighter;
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
 * Cloud Fighter and Cloud Fighter Champion (0.9.0): all the volume in the upper body. A broad chest over a narrower
 * belly, raised rounded shoulders, a head sunk between them with heavy brows over half-hidden eyes and a tuft of cloud
 * on top; thick arms in two parts ending in oversized fists. The waist narrows into a whirlwind of four stacked
 * rings, each smaller than the one above, spinning at different speeds, down to a small point at the ground.
 * The Champion's layer adds spinning bands of cloud around the forearms (its texture adds grey storm patches).
 * <p>
 * Animations (revival proposal, all readable on purpose): the whirlwind always spins; it leans into a walk and bobs
 * as if floating; combat guard with the fists up; the threat gesture (action A: arms pulled in and flexed, chest
 * puffed); the two-punch combo (action B: right, then left); the gale punch (action C: one arm drawn far back with the
 * body twisted and compressed, then thrust forward). While it recovers ({@code extra}) the arms droop and the
 * shoulders and fists shrink a little, as if the cloud were coming apart. Champion phases: a forward lean with a
 * stretched whirlwind before and during the charge; both fists raised and brought down to the ground for the wave.
 * Texture 128x64; cubes are tagged for tools/gen_textures_v10b.py.
 */
public class CloudFighterModel extends EntityModel<RevivalRenderState> {
    private static final float THREAT = 14.0F, COMBO = 20.0F, GALE = 32.0F;

    private final ModelPart body, head, funnel;
    private final ModelPart[] rings = new ModelPart[4];
    private final ModelPart[] upper = new ModelPart[2], forearm = new ModelPart[2], fist = new ModelPart[2], shoulder = new ModelPart[2];
    private final ModelPart[] band = new ModelPart[2];

    public CloudFighterModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.funnel = root.getChild("funnel");
        for (int i = 0; i < 4; i++) {
            rings[i] = i == 0 ? funnel.getChild("ring0") : rings[i - 1].getChild("ring" + i);
        }
        for (int i = 0; i < 2; i++) {
            upper[i] = body.getChild(i == 0 ? "right_arm" : "left_arm");
            shoulder[i] = upper[i].getChild("shoulder");
            forearm[i] = upper[i].getChild("forearm");
            fist[i] = forearm[i].getChild("fist");
            band[i] = forearm[i].hasChild("band") ? forearm[i].getChild("band") : null;
        }
    }

    public static LayerDefinition createBodyLayer() {
        return create(false);
    }

    public static LayerDefinition createChampionLayer() {
        return create(true);
    }

    private static LayerDefinition create(boolean champion) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // The whirlwind: ring0 is the widest, at the waist; each ring below is smaller.
        PartDefinition funnel = root.addOrReplaceChild("funnel", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition r0 = funnel.addOrReplaceChild("ring0", CubeListBuilder.create()
                .texOffs(32, 33).addBox(-4.5F, 0.0F, -4.5F, 9, 4, 9), // tex:ring0
                PartPose.ZERO);
        PartDefinition r1 = r0.addOrReplaceChild("ring1", CubeListBuilder.create()
                .texOffs(68, 33).addBox(-4.0F, 0.0F, -4.0F, 8, 5, 8), // tex:ring1
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition r2 = r1.addOrReplaceChild("ring2", CubeListBuilder.create()
                .texOffs(100, 33).addBox(-3.0F, 0.0F, -3.0F, 6, 5, 6), // tex:ring2
                PartPose.offset(0.0F, 5.0F, 0.0F));
        r2.addOrReplaceChild("ring3", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4, 4, 4), // tex:ring3
                PartPose.offset(0.0F, 5.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -14.0F, -4.5F, 16, 9, 9) // tex:chest
                .texOffs(0, 18).addBox(-5.0F, -5.0F, -3.5F, 10, 5, 7), // tex:belly
                PartPose.offset(0.0F, 6.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-4.0F, -7.0F, -4.0F, 8, 8, 8) // tex:head
                .texOffs(82, 0).addBox(-4.0F, -4.5F, -4.6F, 8, 2, 1) // tex:brows
                .texOffs(82, 4).addBox(-5.0F, -8.5F, -3.5F, 10, 3, 7, new CubeDeformation(0.2F)), // tex:tuft
                PartPose.offset(0.0F, -13.0F, -0.5F));
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            PartDefinition arm = body.addOrReplaceChild(i == 0 ? "right_arm" : "left_arm", CubeListBuilder.create()
                    .texOffs(34, 18).addBox(-3.0F, -1.0F, -3.0F, 6, 9, 6), // tex:upper_arm
                    PartPose.offset(side * 10.5F, -12.0F, 0.0F));
            arm.addOrReplaceChild("shoulder", CubeListBuilder.create()
                    .texOffs(58, 18).addBox(-4.0F, -3.0F, -4.0F, 8, 5, 8), // tex:shoulder
                    PartPose.offset(0.0F, -0.5F, 0.0F));
            PartDefinition fore = arm.addOrReplaceChild("forearm", CubeListBuilder.create()
                    .texOffs(90, 18).addBox(-3.0F, 0.0F, -3.0F, 6, 7, 6), // tex:forearm
                    PartPose.offset(0.0F, 7.5F, 0.0F));
            fore.addOrReplaceChild("fist", CubeListBuilder.create()
                    .texOffs(0, 33).addBox(-4.0F, 0.0F, -4.0F, 8, 7, 8), // tex:fist
                    PartPose.offset(0.0F, 6.0F, 0.0F));
            if (champion) {
                fore.addOrReplaceChild("band", CubeListBuilder.create()
                        .texOffs(16, 48).addBox(-3.5F, 0.0F, -3.5F, 7, 3, 7, new CubeDeformation(0.4F)), // tex:band
                        PartPose.offset(0.0F, 2.0F, 0.0F));
            }
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos * 0.5F;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        float guard = state.stance;
        float loose = state.extra;

        // The whirlwind spins all the time, faster lower down, and sways a little.
        for (int i = 0; i < 4; i++) {
            rings[i].yRot = t * (0.35F + 0.15F * i) * (i % 2 == 0 ? 1.0F : -0.8F);
            rings[i].xRot = Mth.sin(t * 0.2F + i) * 0.04F;
            rings[i].yScale = 1.0F;
        }
        // Floating bob; leans into the walk.
        float bob = Mth.sin(t * 0.12F) * 0.6F;
        body.y = 6.0F + bob;
        funnel.y = 6.0F + bob;
        body.xRot = 0.25F * spd + 0.08F * guard + 0.15F * loose;
        body.yRot = 0.0F;
        body.zRot = Mth.sin(pos) * 0.04F * spd;
        funnel.xRot = -0.15F * spd;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD - body.xRot * 0.8F;

        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            float swing = Mth.cos(pos + (i == 0 ? 0.0F : Mth.PI)) * 0.4F * spd;
            upper[i].xRot = swing * (1.0F - guard) - 0.7F * guard + 0.35F * loose;
            upper[i].yRot = 0.0F;
            upper[i].zRot = side * (0.18F + 0.25F * loose) + Mth.sin(t * 0.1F + i) * 0.03F;
            forearm[i].xRot = -0.25F - 1.0F * guard * (1.0F - loose);
            float s = 1.0F - 0.15F * loose;
            shoulder[i].xScale = shoulder[i].yScale = shoulder[i].zScale = s;
            fist[i].xScale = fist[i].yScale = fist[i].zScale = s;
            if (band[i] != null) {
                band[i].yRot = t * 0.5F * side;
                band[i].xScale = band[i].zScale = 1.0F - 0.2F * loose;
            }
        }

        // Threat: arms pulled in and flexed, chest puffed up, then released.
        float a = state.ticksSince(state.actionA);
        if (a >= 0.0F && a < THREAT) {
            float k = Mth.sin(Math.min(1.0F, a / THREAT) * Mth.PI);
            for (int i = 0; i < 2; i++) {
                float side = i == 0 ? -1.0F : 1.0F;
                upper[i].zRot += side * 0.7F * k;
                upper[i].xRot -= 0.3F * k;
                forearm[i].xRot -= 1.4F * k;
            }
            body.xRot -= 0.25F * k;
            head.xRot -= 0.2F * k;
        }
        // Combo: right punch (peak at tick 6), then left punch (peak at tick 13).
        float b = state.ticksSince(state.actionB);
        if (b >= 0.0F && b < COMBO) {
            punch(0, b, CloudFighter.COMBO_HIT_1);
            punch(1, b, CloudFighter.COMBO_HIT_2);
        }
        // Gale punch: the right arm drawn back with a twist for the wind-up, then thrust forward.
        float c = state.ticksSince(state.actionC);
        if (c >= 0.0F && c < GALE) {
            float wind = CloudFighter.GALE_WINDUP;
            if (c < wind) {
                float k = Math.min(1.0F, c / 8.0F);
                upper[0].xRot = Mth.lerp(k, upper[0].xRot, 0.9F);
                upper[0].zRot = Mth.lerp(k, upper[0].zRot, -0.5F);
                forearm[0].xRot = Mth.lerp(k, forearm[0].xRot, -1.6F);
                body.yRot = 0.45F * k;
                body.y += 1.2F * k;
                funnel.y += 0.6F * k;
            } else {
                float k = Mth.sin(Math.min(1.0F, (c - wind) / (GALE - wind)) * Mth.PI);
                upper[0].xRot = Mth.lerp(k, upper[0].xRot, -1.65F);
                upper[0].zRot = Mth.lerp(k, upper[0].zRot, -0.05F);
                forearm[0].xRot = Mth.lerp(k, forearm[0].xRot, 0.0F);
                body.yRot = -0.35F * k;
            }
        }
        // Champion moves.
        switch (state.phase) {
            case CloudFighter.PHASE_DASH_WINDUP, CloudFighter.PHASE_DASH -> {
                body.xRot += 0.45F;
                funnel.xRot -= 0.35F;
                for (ModelPart ring : rings) {
                    ring.yScale = 1.3F;
                }
                for (int i = 0; i < 2; i++) {
                    upper[i].xRot = 0.6F;
                    forearm[i].xRot = -0.4F;
                }
            }
            case CloudFighter.PHASE_WAVE_WINDUP -> {
                body.xRot -= 0.1F;
                for (int i = 0; i < 2; i++) {
                    upper[i].xRot = -2.7F;
                    upper[i].zRot *= 0.3F;
                    forearm[i].xRot = -0.3F;
                }
            }
            case CloudFighter.PHASE_WAVE -> {
                body.xRot += 0.55F;
                for (int i = 0; i < 2; i++) {
                    upper[i].xRot = -0.9F;
                    upper[i].zRot *= 0.3F;
                    forearm[i].xRot = 0.0F;
                }
            }
            default -> { }
        }
    }

    private void punch(int i, float ticks, float peak) {
        float d = ticks - peak;
        if (d < -4.0F || d > 4.0F) {
            return;
        }
        float k = d < 0 ? 1.0F + d / 4.0F : 1.0F - d / 4.0F;
        float side = i == 0 ? -1.0F : 1.0F;
        upper[i].xRot = Mth.lerp(k, upper[i].xRot, -1.55F);
        upper[i].zRot = Mth.lerp(k, upper[i].zRot, side * 0.05F);
        forearm[i].xRot = Mth.lerp(k, forearm[i].xRot, 0.0F);
        body.yRot += -side * 0.25F * k;
    }
}
