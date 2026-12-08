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
 * Parasitic Virus: a small dark capsule with magenta circuit lines and a bright core lens, a crown of short spikes and
 * four jointed clamp legs. Hovering, the legs hang and twitch; attached to a host (stance 1) they fold down and clamp;
 * stunned (phase 1) it lies tilted with the legs splayed. Action A (attaching) gives a quick squeeze. Texture 64x32.
 */
public class ParasiticVirusModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, core;
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart[] tips = new ModelPart[4];

    public ParasiticVirusModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.core = body.getChild("core");
        for (int i = 0; i < 4; i++) {
            this.legs[i] = body.getChild("leg" + i);
            this.tips[i] = legs[i].getChild("tip");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.5F, -3.0F, 6, 5, 6), // tex:body
                PartPose.offset(0.0F, 18.0F, 0.0F));
        body.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-1.0F, -1.0F, -0.5F, 2, 2, 1), // tex:core
                PartPose.offset(0.0F, 0.0F, -3.2F));
        for (int i = 0; i < 3; i++) {
            body.addOrReplaceChild("spike" + i, CubeListBuilder.create()
                    .texOffs(24, 0).addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1), // tex:spike
                    PartPose.offsetAndRotation(-1.5F + 1.5F * i, -2.5F, (i - 1) * 0.8F, (i - 1) * 0.35F, 0.0F, (1 - i) * 0.35F));
        }
        for (int i = 0; i < 4; i++) {
            float a = Mth.HALF_PI * i + Mth.PI / 4.0F;
            PartDefinition leg = body.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                    .texOffs(0, 12).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 4), // tex:leg
                    PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.3F, a, 0.0F));
            leg.addOrReplaceChild("tip", CubeListBuilder.create()
                    .texOffs(10, 12).addBox(-0.5F, 0.0F, -0.5F, 1, 4, 1), // tex:tip
                    PartPose.offsetAndRotation(0.0F, 0.0F, 3.5F, 0.6F, 0.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        boolean attached = state.stance > 0.5F;
        boolean stunned = state.phase == 1;
        body.y = attached ? 18.0F : 18.0F + Mth.sin(t * 0.25F) * 0.7F;
        body.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5F;
        body.xRot = 0.0F;
        body.zRot = stunned ? 0.5F : 0.0F;
        for (int i = 0; i < 4; i++) {
            float twitch = Mth.sin(t * 0.9F + i * 1.7F) * 0.15F;
            if (attached) {
                legs[i].xRot = 0.55F;
                tips[i].xRot = 1.25F;
            } else if (stunned) {
                legs[i].xRot = -0.05F;
                tips[i].xRot = 0.2F + twitch * 0.3F;
            } else {
                legs[i].xRot = -0.3F + twitch;
                tips[i].xRot = 0.6F - twitch;
            }
        }
        float squeeze = state.ticksSince(state.actionA);
        float s = 1.0F;
        if (squeeze >= 0.0F && squeeze < 10.0F) {
            s = 1.0F - 0.2F * Mth.sin(squeeze / 10.0F * Mth.PI);
        }
        body.xScale = body.zScale = s;
        body.yScale = 2.0F - s;
        core.xScale = core.yScale = 0.8F + 0.4F * state.extra;
    }
}
