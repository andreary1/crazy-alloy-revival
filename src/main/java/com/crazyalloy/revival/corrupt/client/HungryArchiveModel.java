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
 * Hungry Archive: a floating storage core wrapped in four heavy plates (top, bottom, left, right) hinged at the back,
 * with loose data fragments orbiting it. Openness (stance 0 to 1) swings the plates back like
 * petals and bares the core: wide open while it absorbs, open in the exposed phase. Captured projectiles (counter, up
 * to four shown) circle the core as small bolts; while charging (phase 2) the fragments draw in close and spin fast.
 * Texture 64x64.
 */
public class HungryArchiveModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, core;
    private final ModelPart[] plates = new ModelPart[4];
    private final ModelPart[] bolts = new ModelPart[4];
    private final ModelPart[] fragments = new ModelPart[3];

    public HungryArchiveModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.core = body.getChild("core");
        for (int i = 0; i < 4; i++) {
            this.plates[i] = body.getChild("plate" + i);
            this.bolts[i] = body.getChild("bolt" + i);
        }
        for (int i = 0; i < 3; i++) {
            this.fragments[i] = body.getChild("fragment" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 0.0F));
        body.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6), // tex:core
                PartPose.ZERO);
        // Plates hinge at the back edge of the core; rotated about the Z axis into top/right/bottom/left positions.
        for (int i = 0; i < 4; i++) {
            PartDefinition holder = body.addOrReplaceChild("plate" + i, CubeListBuilder.create(),
                    PartPose.rotation(0.0F, 0.0F, Mth.HALF_PI * i));
            holder.addOrReplaceChild("leaf", CubeListBuilder.create()
                    .texOffs(0, 12).addBox(-4.0F, -2.0F, -8.0F, 8, 2, 8), // tex:plate
                    PartPose.offset(0.0F, -3.5F, 3.5F));
        }
        for (int i = 0; i < 4; i++) {
            body.addOrReplaceChild("bolt" + i, CubeListBuilder.create()
                    .texOffs(24, 0).addBox(-0.5F, -0.5F, -2.0F, 1, 1, 4), // tex:bolt
                    PartPose.ZERO);
        }
        for (int i = 0; i < 3; i++) {
            body.addOrReplaceChild("fragment" + i, CubeListBuilder.create()
                    .texOffs(34, 0).addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3), // tex:fragment
                    PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        body.y = 10.0F + Mth.sin(t * 0.1F) * 1.2F;
        body.yRot = state.yRot * Mth.DEG_TO_RAD;
        body.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F;
        float open = state.stance;
        for (int i = 0; i < 4; i++) {
            // The leaf child swings back (outward) round its hinge as the archive opens.
            plates[i].getChild("leaf").xRot = -1.1F * open;
        }
        core.xScale = core.yScale = core.zScale = 1.0F + 0.15F * open;
        boolean charging = state.phase == 2;
        for (int i = 0; i < 4; i++) {
            ModelPart b = bolts[i];
            b.visible = i < state.counter;
            float a = t * 0.25F + Mth.HALF_PI * i;
            b.x = Mth.cos(a) * 6.0F;
            b.z = Mth.sin(a) * 6.0F;
            b.y = Mth.sin(a * 2.0F) * 1.5F;
            b.yRot = -a;
        }
        for (int i = 0; i < 3; i++) {
            ModelPart f = fragments[i];
            float r = charging ? 8.0F : 12.0F;
            float a = t * (charging ? 0.35F : 0.06F) + Mth.TWO_PI * i / 3.0F;
            f.x = Mth.cos(a) * r;
            f.z = Mth.sin(a) * r;
            f.y = -3.0F + i * 3.0F + Mth.sin(t * 0.13F + i) * 1.0F;
            f.xRot = t * 0.05F * (i + 1);
            f.yRot = t * 0.04F;
        }
    }
}
