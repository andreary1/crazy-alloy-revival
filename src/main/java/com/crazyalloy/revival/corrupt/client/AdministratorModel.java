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
 * The Administrator: a suspended cyan core inside four jointed white plates with dark containment strips, a slowly
 * turning luminous frame ring, a crown above and a spike below, two side pylons, and one wide visor in front of the
 * core. The visor symbol and the core light come from the lights layer by command (phase: analysis, sweep warning,
 * reorganize arrows, summon, combined, off).
 * <p>
 * Summon (stance 1): the plates swing open and the core is bare, the opening to strike. Action A (a command): the
 * ring flares outward for a moment. Defeat (extra 0 to 1): plates and pylons drift apart, the ring stops and tilts,
 * the core shrinks. Texture 128x128.
 */
public class AdministratorModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, core, ring, crown, spike;
    private final ModelPart[] plates = new ModelPart[4];
    private final ModelPart[] pylons = new ModelPart[2];

    public AdministratorModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.core = body.getChild("core");
        this.ring = body.getChild("ring");
        this.crown = body.getChild("crown");
        this.spike = body.getChild("spike");
        for (int i = 0; i < 4; i++) {
            this.plates[i] = body.getChild("plate" + i);
        }
        for (int i = 0; i < 2; i++) {
            this.pylons[i] = body.getChild("pylon" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition core = body.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -5.0F, -5.0F, 10, 10, 10), // tex:core
                PartPose.ZERO);
        body.addOrReplaceChild("visor", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-8.0F, -2.0F, -1.0F, 16, 4, 2), // tex:visor
                PartPose.offset(0.0F, -1.0F, -9.5F));
        PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 4; i++) {
            ring.addOrReplaceChild("bar" + i, CubeListBuilder.create()
                    .texOffs(40, 6).addBox(-12.0F, -1.0F, -1.0F, 24, 2, 2), // tex:bar
                    PartPose.offsetAndRotation(Mth.sin(Mth.HALF_PI * i) * 12.0F, 0.0F, Mth.cos(Mth.HALF_PI * i) * 12.0F, 0.0F, Mth.HALF_PI * i, 0.0F));
        }
        // Four plates round the core at the diagonals, hinged at their outer edge.
        for (int i = 0; i < 4; i++) {
            float a = Mth.HALF_PI * i + Mth.PI / 4.0F;
            PartDefinition holder = body.addOrReplaceChild("plate" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, a, 0.0F));
            holder.addOrReplaceChild("leaf", CubeListBuilder.create()
                    .texOffs(0, 20).addBox(-7.0F, -9.0F, -2.0F, 14, 18, 2), // tex:plate
                    PartPose.offset(0.0F, 0.0F, -7.5F));
        }
        body.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(32, 20).addBox(-4.0F, -4.0F, -4.0F, 8, 4, 8), // tex:crown
                PartPose.offset(0.0F, -9.5F, 0.0F));
        body.addOrReplaceChild("spike", CubeListBuilder.create()
                .texOffs(64, 20).addBox(-2.0F, 0.0F, -2.0F, 4, 8, 4), // tex:spike
                PartPose.offset(0.0F, 9.5F, 0.0F));
        for (int i = 0; i < 2; i++) {
            float sx = i == 0 ? 1.0F : -1.0F;
            body.addOrReplaceChild("pylon" + i, CubeListBuilder.create()
                    .texOffs(80, 20).addBox(-2.0F, -5.0F, -2.0F, 4, 10, 4), // tex:pylon
                    PartPose.offset(sx * 15.0F, -2.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float d = state.extra;
        body.y = 12.0F + Mth.sin(t * 0.08F) * 0.8F + d * 6.0F;
        body.yRot = state.yRot * Mth.DEG_TO_RAD;
        float open = Math.max(state.stance, d);
        for (int i = 0; i < 4; i++) {
            ModelPart leaf = plates[i].getChild("leaf");
            leaf.xRot = 0.9F * open;
            leaf.z = -7.5F - 3.0F * d;
            leaf.y = Mth.sin(t * 0.1F + i) * 0.3F * (1.0F - d) + d * (i % 2 == 0 ? 2.0F : -2.0F);
        }
        float flare = state.ticksSince(state.actionA);
        float rs = 1.0F;
        if (flare >= 0.0F && flare < 12.0F) {
            rs = 1.0F + 0.25F * Mth.sin(flare / 12.0F * Mth.PI);
        }
        ring.xScale = ring.zScale = rs;
        ring.yRot = d > 0.0F ? 0.0F : t * 0.03F - body.yRot;
        ring.zRot = 0.35F * d;
        core.xScale = core.yScale = core.zScale = (1.0F - 0.45F * d) * (1.0F + 0.04F * Mth.sin(t * 0.3F));
        crown.y = -9.5F - 4.0F * d;
        spike.y = 9.5F + 3.0F * d;
        for (int i = 0; i < 2; i++) {
            float sx = i == 0 ? 1.0F : -1.0F;
            pylons[i].x = sx * (15.0F + 5.0F * d);
            pylons[i].y = -2.0F + Mth.sin(t * 0.12F + i * Mth.PI) * 1.0F;
            pylons[i].zRot = sx * 0.4F * d;
        }
    }
}
