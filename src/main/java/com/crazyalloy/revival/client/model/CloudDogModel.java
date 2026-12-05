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
 * Cloud Dog (0.9.0), a komondor of cloud: a body and head almost completely hidden under long cords. A thick mop of
 * cloud covers the back and another the top of the head; cords hang from the sides, the chest and the back end down
 * to just above the ground, and a fringe of shorter cords falls over the face and hides the eyes, with only the snout
 * peeking out. Four small paws show under the cords.
 * <p>
 * Animations (revival proposal): the cords swing with a small delay behind the body and stream backwards when it
 * runs; it breathes slowly; when it sits it settles into a low mound of cloud with the cords on the ground; the bark
 * that points out an updraft (action A) lifts and drops the head. After brushing ({@code extra} = cord length) the
 * cords are short and the dog looks much less fluffy, and they grow back gradually. Texture 64x64; cubes are tagged
 * for tools/gen_textures_v10b.py.
 */
public class CloudDogModel extends EntityModel<RevivalRenderState> {
    private static final float BARK = 10.0F;
    /** x, z of each body cord (on the body's sides, chest and back end). */
    private static final float[][] CORDS = {
            {-4.6F, -5.0F}, {-4.6F, -3.0F}, {-4.6F, -1.0F}, {-4.6F, 1.0F}, {-4.6F, 3.0F}, {-4.6F, 5.0F},
            {4.6F, -5.0F}, {4.6F, -3.0F}, {4.6F, -1.0F}, {4.6F, 1.0F}, {4.6F, 3.0F}, {4.6F, 5.0F},
            {-3.0F, 6.6F}, {-1.0F, 6.6F}, {1.0F, 6.6F}, {3.0F, 6.6F},
            {-2.5F, -6.6F}, {0.0F, -6.6F}, {2.5F, -6.6F}};
    private static final float[] FACE = {-2.8F, -0.95F, 0.95F, 2.8F};

    private final ModelPart body, head;
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart[] cords = new ModelPart[CORDS.length];
    private final ModelPart[] face = new ModelPart[FACE.length];

    public CloudDogModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        for (int i = 0; i < 4; i++) {
            legs[i] = root.getChild("leg" + i);
        }
        for (int i = 0; i < CORDS.length; i++) {
            cords[i] = body.getChild("cord" + i);
        }
        for (int i = 0; i < FACE.length; i++) {
            face[i] = head.getChild("face" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.0F, -6.0F, 8, 6, 12) // tex:core
                .texOffs(0, 18).addBox(-4.5F, -4.5F, -6.5F, 9, 2, 13, new CubeDeformation(0.3F)), // tex:mop
                PartPose.offset(0.0F, 16.0F, 0.0F));
        for (int i = 0; i < CORDS.length; i++) {
            body.addOrReplaceChild("cord" + i, CubeListBuilder.create()
                    .texOffs(44, 33).addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2), // tex:cord
                    PartPose.offset(CORDS[i][0], -2.5F, CORDS[i][1]));
        }
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-3.5F, -3.0F, -5.0F, 7, 6, 6) // tex:head
                .texOffs(26, 33).addBox(-1.5F, 0.5F, -6.8F, 3, 2, 2) // tex:snout
                .texOffs(0, 45).addBox(-4.0F, -4.5F, -5.5F, 8, 3, 7, new CubeDeformation(0.3F)), // tex:head_mop
                PartPose.offset(0.0F, 14.5F, -6.0F));
        for (int i = 0; i < FACE.length; i++) {
            head.addOrReplaceChild("face" + i, CubeListBuilder.create()
                    .texOffs(52, 33).addBox(-1.0F, 0.0F, -0.5F, 2, 5, 1), // tex:face_cord
                    PartPose.offset(FACE[i], -2.5F, -5.6F));
        }
        for (int i = 0; i < 4; i++) {
            float x = i % 2 == 0 ? -2.3F : 2.3F, z = i < 2 ? -4.0F : 4.0F;
            root.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                    .texOffs(36, 33).addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2), // tex:paw
                    PartPose.offset(x, 19.0F, z));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos * 0.9F;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        float fur = 0.4F + 0.6F * state.extra;
        boolean sit = state.sitting;

        float breathe = 1.0F + Mth.sin(t * 0.08F) * 0.025F;
        body.yScale = breathe;
        body.y = sit ? 19.0F : 16.0F + Math.abs(Mth.sin(pos)) * 0.4F * spd;
        head.y = sit ? 17.5F : 14.5F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.8F;
        head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.6F;
        for (int i = 0; i < 4; i++) {
            float swing = Mth.cos(pos + (i == 0 || i == 3 ? 0.0F : Mth.PI)) * 0.9F * spd;
            legs[i].xRot = sit ? (i < 2 ? -1.4F : 1.4F) : swing;
            legs[i].y = sit ? 22.0F : 19.0F;
            legs[i].visible = !sit || i < 2;
        }
        // The cords lag behind: they swing with the step a little after it, and stream back when running.
        float lag = Mth.cos(pos - 0.8F) * 0.25F * spd;
        for (int i = 0; i < cords.length; i++) {
            ModelPart cord = cords[i];
            float back = CORDS[i][1] > 6.0F ? 1.0F : 0.0F;
            float front = CORDS[i][1] < -6.0F ? 1.0F : 0.0F;
            float sideOut = CORDS[i][0] < -4.0F ? -1.0F : CORDS[i][0] > 4.0F ? 1.0F : 0.0F;
            cord.xRot = lag + 0.45F * spd * (1.0F - front) + 0.25F * back * spd + Mth.sin(t * 0.07F + i) * 0.03F;
            cord.zRot = sideOut * (0.08F + (sit ? 0.35F : 0.0F)) + Mth.sin(t * 0.05F + i * 1.7F) * 0.02F;
            cord.yScale = sit ? fur * 0.8F : fur;
            cord.xScale = cord.zScale = 0.85F + 0.15F * fur;
        }
        for (int i = 0; i < face.length; i++) {
            face[i].xRot = -0.05F + lag * 0.5F;
            face[i].yScale = 0.7F + 0.3F * fur;
        }
        // Bark: head up, then down.
        float a = state.ticksSince(state.actionA);
        if (a >= 0.0F && a < BARK) {
            head.xRot -= Mth.sin(a / BARK * Mth.PI) * 0.5F;
        }
    }
}
