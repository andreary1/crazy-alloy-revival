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
 * Security Drone: a compact dark core with a lighter top plate and a light band round its middle, a lens housing
 * underneath, and four struts carrying rotor pods with spinning blades.
 * <p>
 * Animations (revival proposal): the blades spin; the drone bobs and makes small height and tilt corrections, as if
 * it had to keep itself steady; it leans into its movement. The lens turns toward where it looks; while it charges a
 * shot (stance 0 to 1) the lens pushes out and widens, and action A gives the core a little recoil. The light band's
 * colour comes from the lights layer (blue, yellow, red by state). Texture 64x32.
 */
public class SecurityDroneModel extends EntityModel<RevivalRenderState> {
    private final ModelPart core, lens;
    private final ModelPart[] blades = new ModelPart[4];

    public SecurityDroneModel(ModelPart root) {
        super(root);
        this.core = root.getChild("core");
        this.lens = core.getChild("lens");
        for (int i = 0; i < 4; i++) {
            this.blades[i] = core.getChild("strut" + i).getChild("pod").getChild("blade");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition core = root.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.0F, -4.0F, 8, 5, 8) // tex:core
                .texOffs(32, 0).addBox(-3.0F, -4.0F, -3.0F, 6, 1, 6) // tex:top
                .texOffs(0, 13).addBox(-4.5F, -1.0F, -4.5F, 9, 1, 9), // tex:band
                PartPose.offset(0.0F, 16.0F, 0.0F));
        core.addOrReplaceChild("lens", CubeListBuilder.create()
                .texOffs(36, 7).addBox(-1.5F, 0.0F, -1.5F, 3, 2, 3), // tex:lens
                PartPose.offset(0.0F, 2.0F, -0.5F));
        for (int i = 0; i < 4; i++) {
            float a = Mth.HALF_PI * i + Mth.PI / 4.0F;
            PartDefinition strut = core.addOrReplaceChild("strut" + i, CubeListBuilder.create()
                    .texOffs(48, 7).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 4), // tex:strut
                    PartPose.offsetAndRotation(0.0F, -1.5F, 0.0F, 0.0F, a, 0.0F));
            PartDefinition pod = strut.addOrReplaceChild("pod", CubeListBuilder.create()
                    .texOffs(36, 13).addBox(-1.5F, -1.0F, -1.5F, 3, 2, 3), // tex:pod
                    PartPose.offset(0.0F, 0.0F, 5.5F));
            pod.addOrReplaceChild("blade", CubeListBuilder.create()
                    .texOffs(36, 18).addBox(-3.0F, -0.5F, -0.5F, 6, 1, 1, new CubeDeformation(0.0F, -0.35F, 0.0F)), // tex:blade
                    PartPose.offset(0.0F, -1.5F, 0.0F));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float spd = Math.min(1.0F, state.walkAnimationSpeed);
        for (int i = 0; i < 4; i++) {
            blades[i].yRot = t * (1.6F + i * 0.05F) * (i % 2 == 0 ? 1.0F : -1.0F);
        }
        core.y = 16.0F + Mth.sin(t * 0.18F) * 0.8F;
        core.xRot = 0.25F * spd + Mth.sin(t * 0.11F) * 0.05F;
        core.zRot = Mth.cos(t * 0.13F) * 0.06F;
        core.yRot = 0.0F;
        lens.yRot = state.yRot * Mth.DEG_TO_RAD;
        lens.xRot = Mth.clamp(state.xRot * Mth.DEG_TO_RAD, -0.6F, 0.9F);
        float c = state.stance;
        lens.y = 2.0F + 0.8F * c;
        lens.xScale = lens.zScale = 1.0F + 0.3F * c;
        float recoil = state.ticksSince(state.actionA);
        if (recoil >= 0.0F && recoil < 8.0F) {
            core.xRot -= 0.15F * Mth.sin(recoil / 8.0F * Mth.PI);
        }
    }
}
