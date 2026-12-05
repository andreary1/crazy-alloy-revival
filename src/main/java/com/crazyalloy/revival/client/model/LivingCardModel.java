package com.crazyalloy.revival.client.model;

import com.crazyalloy.revival.entity.LivingCard;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Living Card: one flat card, 14 x 22 pixels and 1 pixel thick, hovering 2 pixels above the floor. The face (front)
 * is white with the suit symbol big in the middle and small in two corners; the back has a red lattice pattern.
 * No limbs: every movement is the card itself swaying, turning, leaning and sliding.
 * Texture 64x32 per suit; the cube is tagged with the region tools/gen_textures_v10c.py paints.
 */
public class LivingCardModel extends EntityModel<RevivalRenderState> {
    private final ModelPart card;

    public LivingCardModel(ModelPart root) {
        super(root);
        this.card = root.getChild("card");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("card", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -22.0F, -0.5F, 14, 22, 1), // tex:card
                PartPose.offset(0.0F, 22.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float stance = state.stance;
        float edge = state.extra;

        // Hovering: a slow bob and a gentle sway, calmer once it is fighting.
        card.y += Mth.sin(t * 0.12F) * 1.0F - stance * 0.5F;
        card.zRot = Mth.sin(t * 0.07F) * 0.06F * (1.0F - 0.6F * stance);
        // It "looks" with its face: turns with the head yaw and leans in towards a target.
        card.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;
        card.xRot = 0.18F * stance;

        // Spotting a player: a quick turn to face it, overshooting a little, then the lean.
        float n = state.ticksSince(state.actionA);
        if (n >= 0.0F && n < 16.0F) {
            float k = n / 16.0F;
            card.yRot += Mth.sin(k * Mth.PI * 2.0F) * 0.6F * (1.0F - k);
            card.xRot -= Mth.sin(k * Mth.PI) * 0.25F;
        }

        // Attack: turns partly edge-on (narrow silhouette), leans back while winding up, slices forward in the dash.
        card.yRot += edge * 1.25F;
        if (state.phase == LivingCard.PHASE_WINDUP) {
            card.xRot -= 0.25F * edge;
        } else if (state.phase == LivingCard.PHASE_DASH) {
            card.xRot += 0.45F;
            card.y -= 1.5F;
        }

        // Moving: tips into the direction of travel.
        card.xRot += Math.min(1.0F, state.walkAnimationSpeed * 2.0F) * 0.15F;
    }
}
