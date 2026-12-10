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
 * Cloud King (1.0.0 part 7): the Giant's build made older and royal, drawn at player scale and rendered 3.4 times
 * bigger (the common Giant is 2.4). Broad shoulders, heavy arms in two segments, a big belly under a royal robe with
 * a wide belt and buckle, a fur collar like thick cloud, a long dark red cape; a square head with thick brows, a big
 * nose, grey hair falling at the back and a long beard in angular locks; a tilted gold crown with wide points and
 * sky-blue stones. Wide bracelets, boots, and an oversized scepter in the right hand (a gold-ringed shaft, a metal
 * crown round a stone of condensed cloud).
 * <p>
 * Poses follow the King's phase (see CloudKing#phase): seated on the throne (10), rising (11), the moves (1 slam,
 * 2 stomp, 3 throw, 4 sweep, 5 summon, 6 rest) timed from action A, and the defeat (12, progress in extra). In the
 * final phase (stance 1) the crown hangs crooked. Texture 128x128; cubes are tagged for tools/gen_textures_royal.py.
 */
public class CloudKingModel extends EntityModel<RevivalRenderState> {
    private static final float PELVIS = 12.0F;
    private final ModelPart body, head, crown, cape, scepter;
    private final ModelPart[] upper = new ModelPart[2], forearm = new ModelPart[2], hand = new ModelPart[2];
    private final ModelPart[] thigh = new ModelPart[2], shin = new ModelPart[2];

    public CloudKingModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.crown = head.getChild("crown");
        this.cape = body.getChild("cape");
        for (int i = 0; i < 2; i++) {
            this.upper[i] = body.getChild(i == 0 ? "right_arm" : "left_arm");
            this.forearm[i] = upper[i].getChild("forearm");
            this.hand[i] = forearm[i].getChild("hand");
            this.thigh[i] = root.getChild(i == 0 ? "right_leg" : "left_leg");
            this.shin[i] = thigh[i].getChild("shin");
        }
        this.scepter = hand[0].getChild("scepter");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-6.5F, -13.0F, -4.0F, 13, 13, 8) // tex:torso
                .texOffs(20, 79).addBox(-5.5F, -8.0F, -6.0F, 11, 7, 2) // tex:belly
                .texOffs(80, 0).addBox(-6.5F, -13.0F, -4.0F, 13, 13, 8, new CubeDeformation(0.4F)) // tex:robe
                .texOffs(0, 54).addBox(-7.0F, -3.0F, -6.4F, 14, 2, 11) // tex:belt
                .texOffs(96, 90).addBox(-1.5F, -3.5F, -7.2F, 3, 3, 1) // tex:buckle
                .texOffs(0, 67).addBox(-7.5F, -14.0F, -4.5F, 15, 3, 9), // tex:collar
                PartPose.offset(0.0F, PELVIS, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-7.0F, 0.0F, 0.0F, 14, 22, 1), // tex:cape
                PartPose.offsetAndRotation(0.0F, -13.0F, 4.3F, 0.08F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-4.5F, -9.0F, -4.5F, 9, 9, 9) // tex:head
                .texOffs(36, 36).addBox(-4.5F, -9.0F, -4.5F, 9, 9, 9, new CubeDeformation(0.5F)) // tex:hair
                .texOffs(46, 79).addBox(-4.5F, -3.0F, 3.8F, 9, 6, 2) // tex:hair_back
                .texOffs(32, 97).addBox(-4.0F, -6.0F, -5.3F, 8, 1, 1) // tex:brows
                .texOffs(56, 90).addBox(-1.0F, -5.0F, -6.2F, 2, 3, 2) // tex:nose
                .texOffs(50, 97).addBox(-3.5F, -2.5F, -5.7F, 7, 1, 1) // tex:moustache
                .texOffs(32, 90).addBox(-4.5F, -2.0F, -5.2F, 9, 3, 3) // tex:beard
                .texOffs(0, 90).addBox(-3.5F, 1.0F, -5.4F, 7, 4, 3) // tex:beard2
                .texOffs(64, 90).addBox(-2.5F, 5.0F, -5.2F, 5, 3, 2) // tex:beard3
                .texOffs(104, 90).addBox(-1.5F, 8.0F, -4.9F, 3, 2, 2), // tex:beard4
                PartPose.offset(0.0F, -13.0F, -0.5F));
        head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(50, 54).addBox(-5.0F, -2.5F, -5.0F, 10, 3, 10) // tex:crown
                .texOffs(114, 90).addBox(-4.5F, -5.0F, -5.3F, 2, 3, 1) // tex:crown_point
                .texOffs(114, 90).addBox(-1.0F, -5.5F, -5.3F, 2, 3, 1) // tex:crown_point
                .texOffs(114, 90).addBox(2.5F, -5.0F, -5.3F, 2, 3, 1) // tex:crown_point
                .texOffs(114, 90).addBox(-4.5F, -5.0F, 4.3F, 2, 3, 1) // tex:crown_point
                .texOffs(114, 90).addBox(2.5F, -5.0F, 4.3F, 2, 3, 1) // tex:crown_point
                .texOffs(78, 90).addBox(-5.3F, -5.0F, -1.0F, 1, 3, 2) // tex:crown_point_side
                .texOffs(78, 90).addBox(4.3F, -5.0F, -1.0F, 1, 3, 2) // tex:crown_point_side
                .texOffs(66, 97).addBox(-0.5F, -1.5F, -5.6F, 1, 1, 1) // tex:gem
                .texOffs(66, 97).addBox(-4.0F, -1.5F, -5.6F, 1, 1, 1) // tex:gem
                .texOffs(66, 97).addBox(3.0F, -1.5F, -5.6F, 1, 1, 1), // tex:gem
                PartPose.offset(0.0F, -9.0F, 0.0F));
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            PartDefinition arm = body.addOrReplaceChild(i == 0 ? "right_arm" : "left_arm", CubeListBuilder.create()
                    .texOffs(72, 36).addBox(-3.0F, -2.0F, -3.0F, 6, 8, 6), // tex:sleeve
                    PartPose.offsetAndRotation(side * 9.5F, -11.0F, 0.0F, 0.0F, 0.0F, side * 0.18F));
            PartDefinition fore = arm.addOrReplaceChild("forearm", CubeListBuilder.create()
                    .texOffs(96, 67).addBox(-2.5F, 0.0F, -2.5F, 5, 6, 5) // tex:forearm
                    .texOffs(68, 79).addBox(-2.5F, 3.0F, -2.5F, 5, 3, 5, new CubeDeformation(0.45F)), // tex:bracelet
                    PartPose.offset(0.0F, 6.0F, 0.0F));
            PartDefinition h = fore.addOrReplaceChild("hand", CubeListBuilder.create()
                    .texOffs(88, 79).addBox(-3.0F, 0.0F, -2.5F, 6, 3, 5), // tex:hand
                    PartPose.offset(0.0F, 6.0F, 0.0F));
            if (i == 0) {
                h.addOrReplaceChild("scepter", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.0F, -26.0F, -1.0F, 2, 34, 2) // tex:shaft
                        .texOffs(0, 97).addBox(-1.5F, -27.0F, -1.5F, 3, 1, 3) // tex:gold_ring
                        .texOffs(0, 97).addBox(-1.5F, -9.0F, -1.5F, 3, 1, 3) // tex:gold_ring
                        .texOffs(84, 90).addBox(-1.5F, 7.0F, -1.5F, 3, 2, 3) // tex:ferrule
                        .texOffs(20, 90).addBox(-1.5F, -31.5F, -1.5F, 3, 4, 3) // tex:scepter_stone
                        .texOffs(0, 79).addBox(-2.5F, -32.5F, -2.5F, 5, 6, 5) // tex:scepter_cage
                        .texOffs(28, 97).addBox(-0.5F, -34.5F, -0.5F, 1, 2, 1), // tex:scepter_spike
                        PartPose.offset(0.0F, 1.5F, 0.0F));
            }
            PartDefinition leg = root.addOrReplaceChild(i == 0 ? "right_leg" : "left_leg", CubeListBuilder.create()
                    .texOffs(48, 67).addBox(-3.0F, 0.0F, -3.0F, 6, 6, 6), // tex:thigh
                    PartPose.offset(side * 3.3F, PELVIS, 0.0F));
            leg.addOrReplaceChild("shin", CubeListBuilder.create()
                    .texOffs(72, 67).addBox(-3.0F, 0.0F, -3.0F, 6, 6, 6) // tex:boot
                    .texOffs(12, 97).addBox(-3.0F, 4.0F, -5.0F, 6, 2, 2), // tex:boot_toe
                    PartPose.offset(0.0F, 6.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** 0 to 1 to 0 over [a, b], peaking at the middle. */
    private static float bump(float t, float a, float b) {
        if (t <= a || t >= b) {
            return 0.0F;
        }
        return Mth.sin((t - a) / (b - a) * Mth.PI);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos * 0.4F;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        int phase = state.phase;
        float a = state.ticksSince(state.actionA);

        // --- standing base pose: a slight stoop, slow breathing, the scepter held upright at his right side.
        float swing = Mth.cos(pos) * 0.5F * spd;
        body.y = PELVIS + Math.abs(Mth.sin(pos)) * 0.6F * spd;
        body.x = 0.0F;
        body.z = 0.0F;
        body.xRot = 0.08F + Mth.sin(t * 0.05F) * 0.015F;
        body.yRot = 0.0F;
        body.zRot = Mth.sin(pos) * 0.06F * spd;
        head.xRot = state.xRot * Mth.DEG_TO_RAD - 0.08F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.zRot = 0.0F;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            thigh[i].x = side * 3.3F;
            thigh[i].y = PELVIS;
            thigh[i].z = 0.0F;
            thigh[i].xRot = i == 0 ? swing : -swing;
            thigh[i].zRot = 0.0F;
            shin[i].xRot = Math.max(0.0F, -(i == 0 ? swing : -swing)) * 0.8F;
            upper[i].xRot = 0.0F;
            upper[i].yRot = 0.0F;
            upper[i].zRot = side * 0.18F;
            forearm[i].xRot = -0.25F;
            forearm[i].zRot = 0.0F;
        }
        // Left arm swings a little; right arm holds the scepter in front of the hip.
        upper[1].xRot = swing * 0.5F;
        upper[0].xRot = -0.35F;
        forearm[0].xRot = -0.45F;
        scepter.xRot = 0.0F;
        scepter.yRot = 0.0F;
        scepter.zRot = 0.0F;
        scepter.y = 1.5F;
        cape.xRot = 0.08F + 0.25F * spd + Mth.sin(t * 0.07F) * 0.02F;

        // --- the crown hangs crooked in the final phase.
        crown.zRot = 0.22F * state.stance;
        crown.x = 0.9F * state.stance;
        crown.y = -9.0F + 0.4F * state.stance;

        switch (phase) {
            case 10 -> seated(0.0F, t);
            case 11 -> rising(state.ticksSince(state.actionB), t);
            case 1 -> slam(a);
            case 2 -> stomp(a);
            case 3 -> throwMass(a);
            case 4 -> sweep(a);
            case 5 -> summon(a, t);
            case 6 -> rest(a, t);
            case 12 -> defeat(state.extra, t);
            default -> {
            }
        }
        // Keep the scepter upright unless a move points it somewhere: cancel the arm's rotation.
        if (phase == 0 || phase == 10 || phase == 11 || phase == 6) {
            scepter.xRot = -(upper[0].xRot + forearm[0].xRot) - body.xRot;
        }
    }

    /** Seated on the throne: pelvis back on the seat, thighs forward, shins down, a hand on the scepter and one on a knee. */
    private void seated(float rise, float t) {
        float k = 1.0F - rise;
        body.y = PELVIS + 5.5F * k;
        body.z = 5.0F * k;
        body.xRot = 0.14F * k + 0.08F * (1.0F - k) + Mth.sin(t * 0.04F) * 0.01F;
        head.xRot -= 0.1F * k;
        for (int i = 0; i < 2; i++) {
            thigh[i].y = PELVIS + 5.5F * k;
            thigh[i].z = 5.0F * k;
            thigh[i].xRot = Mth.lerp(k, thigh[i].xRot, -1.5F);
            shin[i].xRot = Mth.lerp(k, shin[i].xRot, 1.5F);
            thigh[i].zRot = (i == 0 ? -0.08F : 0.08F) * k;
        }
        // Left hand resting on the knee, right hand on the scepter planted beside the throne.
        upper[1].xRot = Mth.lerp(k, upper[1].xRot, -0.75F);
        forearm[1].xRot = Mth.lerp(k, forearm[1].xRot, -0.5F);
        upper[0].xRot = Mth.lerp(k, upper[0].xRot, -0.5F);
        upper[0].zRot = Mth.lerp(k, upper[0].zRot, -0.35F);
        forearm[0].xRot = Mth.lerp(k, forearm[0].xRot, -0.2F);
    }

    /** Rising: pushes on the scepter, leans forward, then straightens to full height. */
    private void rising(float a, float t) {
        float p = a < 0.0F ? 0.0F : Mth.clamp(a / 50.0F, 0.0F, 1.0F);
        this.seated(smooth(p), t);
        float push = bump(p, 0.15F, 0.75F);
        body.xRot += 0.35F * push;
        upper[0].xRot -= 0.3F * push;
        head.xRot -= 0.25F * push;          // keeps his eyes on the visitor
        cape.xRot += 0.2F * push;
    }

    /** Scepter slam: raised over the head (0-22), brought down in front (22-26), stuck, then pulled back out (26-54). */
    private void slam(float a) {
        if (a < 0.0F) {
            return;
        }
        float up = smooth(a / 22.0F);
        float down = smooth((a - 22.0F) / 4.0F);
        float back = smooth((a - 38.0F) / 16.0F);
        float raise = up * (1.0F - down);
        float strike = down * (1.0F - back);
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            upper[i].xRot = Mth.lerp(raise, upper[i].xRot, -2.9F);
            upper[i].xRot = Mth.lerp(strike, upper[i].xRot, -1.1F);
            upper[i].zRot = Mth.lerp(Math.max(raise, strike), upper[i].zRot, -side * 0.25F);
            forearm[i].xRot = Mth.lerp(Math.max(raise, strike), forearm[i].xRot, -0.2F);
        }
        // Over the head the scepter points up and back; after the strike it lies forward toward the floor.
        scepter.xRot = raise * 0.3F + strike * -0.6F;
        body.xRot += -0.18F * raise + 0.4F * strike;
        cape.xRot += 0.25F * strike;
    }

    /** Stomp: the right leg rises while the weight shifts to the left (0-18), comes down hard (18-22), recovery. */
    private void stomp(float a) {
        if (a < 0.0F) {
            return;
        }
        float lift = smooth(a / 18.0F) * (1.0F - smooth((a - 18.0F) / 3.0F));
        float recoil = bump(a, 18.0F, 30.0F);
        thigh[0].xRot = Mth.lerp(lift, thigh[0].xRot, -1.1F);
        shin[0].xRot = Mth.lerp(lift, shin[0].xRot, 0.9F);
        body.zRot += 0.14F * lift - 0.05F * recoil;
        body.x = -1.2F * lift;
        thigh[1].zRot = 0.06F * lift;
        body.y += 0.8F * recoil;
        upper[1].zRot += 0.5F * lift;     // the free arm out for balance
    }

    /** Throw: gathers cloud at the scepter held back over the shoulder (0-20), throws forward (20-25). */
    private void throwMass(float a) {
        if (a < 0.0F) {
            return;
        }
        float wind = smooth(a / 20.0F) * (1.0F - smooth((a - 20.0F) / 3.0F));
        float release = bump(a, 20.0F, 32.0F);
        upper[0].xRot = Mth.lerp(wind, upper[0].xRot, -2.7F);
        upper[0].xRot = Mth.lerp(release, upper[0].xRot, -1.3F);
        forearm[0].xRot = Mth.lerp(wind, forearm[0].xRot, -0.5F);
        scepter.xRot = wind * 0.6F - release * 0.4F;
        body.yRot = 0.35F * wind - 0.25F * release;
        upper[1].xRot = Mth.lerp(wind, upper[1].xRot, -1.2F);   // the other hand forward, aiming
        body.xRot += -0.1F * wind + 0.2F * release;
    }

    /** Sweep: the shoulders turn to his right first (0-26), then the scepter crosses the front horizontally (26-32). */
    private void sweep(float a) {
        if (a < 0.0F) {
            return;
        }
        float turn = smooth(a / 26.0F);
        float cross = smooth((a - 26.0F) / 6.0F);
        float settle = smooth((a - 36.0F) / 10.0F);
        float hold = turn * (1.0F - settle);
        body.yRot = Mth.lerp(cross, 0.75F * turn, -0.85F) * (1.0F - settle);
        upper[0].xRot = Mth.lerp(hold, upper[0].xRot, -1.45F);
        upper[0].zRot = Mth.lerp(hold, upper[0].zRot, -0.3F);
        forearm[0].xRot = Mth.lerp(hold, forearm[0].xRot, 0.0F);
        upper[1].xRot = Mth.lerp(hold, upper[1].xRot, -1.2F);
        upper[1].yRot = -0.5F * hold;
        scepter.zRot = 1.5F * hold;       // the shaft lies across, sideways
        scepter.xRot = -1.5F * hold;
        cape.xRot += 0.2F * cross * (1.0F - settle);
    }

    /** Summon: lifts the scepter (0-16), strikes the floor with its foot (16), stands tall calling (to 80). */
    private void summon(float a, float t) {
        if (a < 0.0F) {
            return;
        }
        float lift = smooth(a / 14.0F) * (1.0F - smooth((a - 14.0F) / 2.0F));
        float strike = bump(a, 15.0F, 24.0F);
        float call = smooth((a - 24.0F) / 10.0F) * (1.0F - smooth((a - 70.0F) / 10.0F));
        scepter.y = 1.5F - 6.0F * lift;
        upper[0].xRot = Mth.lerp(lift, upper[0].xRot, -0.9F);
        body.xRot += 0.12F * strike - 0.1F * call;
        head.xRot -= 0.35F * call;
        upper[1].xRot = Mth.lerp(call, upper[1].xRot, -1.6F);
        upper[1].zRot = Mth.lerp(call, upper[1].zRot, 0.9F);
        scepter.xRot = -(upper[0].xRot + forearm[0].xRot) - body.xRot;
    }

    /** Rest after a combo: leans on the scepter with both hands, breathing heavily. */
    private void rest(float a, float t) {
        float k = a < 0.0F ? 0.0F : smooth(a / 8.0F) * (1.0F - smooth((a - 52.0F) / 8.0F));
        float breath = Mth.sin(t * 0.35F) * k;
        body.xRot += 0.35F * k + 0.04F * breath;
        body.y += 1.2F * k + 0.4F * breath;
        head.xRot += 0.2F * k;
        upper[0].xRot = Mth.lerp(k, upper[0].xRot, -0.9F);
        upper[1].xRot = Mth.lerp(k, upper[1].xRot, -1.0F);
        upper[1].zRot = Mth.lerp(k, upper[1].zRot, -0.45F);   // the left hand reaches the scepter too
        for (int i = 0; i < 2; i++) {
            shin[i].xRot += 0.2F * k;
            thigh[i].xRot -= 0.15F * k;
        }
    }

    /** Defeat: falls back seated before the throne (0-0.4), lets the scepter go (0.4-0.6), slumps and fades. */
    private void defeat(float e, float t) {
        this.seated(1.0F - smooth(e / 0.4F), t);
        float drop = smooth((e - 0.375F) / 0.2F);
        float slump = smooth((e - 0.5F) / 0.4F);
        scepter.zRot = 1.3F * drop;
        scepter.y = 1.5F + 3.0F * drop;
        upper[0].xRot = Mth.lerp(drop, upper[0].xRot, 0.0F);
        upper[0].zRot = Mth.lerp(drop, upper[0].zRot, -0.35F);
        body.xRot += 0.45F * slump;
        head.xRot += 0.4F * slump;
        crown.zRot += 0.25F * slump;
    }
}
