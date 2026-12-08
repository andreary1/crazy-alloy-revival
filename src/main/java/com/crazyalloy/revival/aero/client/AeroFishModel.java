package com.crazyalloy.revival.aero.client;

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
 * Aero Fish: a small, tall, flat body with a thin dorsal fin and a flat tail fin. The tail flicks quickly from side to
 * side and the body wags gently against it; the body tilts with the fish's pitch. Four textures (yellow, blue with
 * white stripes, orange with a white band, white with blue spots). Texture 32x16.
 */
public class AeroFishModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, tail;

    public AeroFishModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.tail = body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -2.0F, -3.0F, 2, 4, 6), // tex:body
                PartPose.offset(0.0F, 21.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(16, 0).addBox(0.0F, -2.0F, 0.0F, 0, 4, 3), // tex:tail
                PartPose.offset(0.0F, 0.0F, 3.0F));
        body.addOrReplaceChild("dorsal", CubeListBuilder.create()
                .texOffs(22, 0).addBox(0.0F, -1.0F, 0.0F, 0, 1, 3), // tex:dorsal
                PartPose.offset(0.0F, -2.0F, -1.0F));
        return LayerDefinition.create(mesh, 32, 16);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks + (state.seed % 17);
        float move = Math.min(1.0F, state.walkAnimationSpeed * 3.0F);
        float rate = 0.6F + 0.6F * move;
        tail.yRot = Mth.sin(t * rate) * (0.35F + 0.25F * move);
        body.yRot = -Mth.sin(t * rate) * 0.08F;
        body.xRot = Mth.clamp(state.xRot, -50.0F, 50.0F) * Mth.DEG_TO_RAD;
        body.y = 21.0F + Mth.sin(t * 0.15F) * 0.3F;
    }
}
