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
 * Duplicator: a hovering projector box with a round core window in front, two frame plates on its sides, an emitter
 * fin underneath and an antenna with a node on top. The original's core pulses (extra = brightness, shown by the
 * core's size and the lights layer); a copy (texture 1) has a hollow, dark core and no node. While it projects
 * (stance up to 1) the side frames slide outward and tilt open; action A gives a jolt. Texture 64x64.
 */
public class DuplicatorModel extends EntityModel<RevivalRenderState> {
    private final ModelPart body, core, left, right, fin, node;

    public DuplicatorModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.core = body.getChild("core");
        this.left = body.getChild("left_frame");
        this.right = body.getChild("right_frame");
        this.fin = body.getChild("fin");
        this.node = body.getChild("antenna").getChild("node");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -4.0F, -5.0F, 10, 8, 10), // tex:body
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-2.0F, -2.0F, -0.5F, 4, 4, 1), // tex:core
                PartPose.offset(0.0F, 0.0F, -5.3F));
        body.addOrReplaceChild("left_frame", CubeListBuilder.create()
                .texOffs(0, 18).addBox(0.0F, -4.0F, -4.0F, 1, 8, 8), // tex:frame
                PartPose.offset(5.5F, 0.0F, 0.0F));
        body.addOrReplaceChild("right_frame", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.0F, -4.0F, -4.0F, 1, 8, 8), // tex:frame
                PartPose.offset(-5.5F, 0.0F, 0.0F));
        body.addOrReplaceChild("fin", CubeListBuilder.create()
                .texOffs(18, 18).addBox(-1.0F, 0.0F, -1.0F, 2, 6, 2), // tex:fin
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition antenna = body.addOrReplaceChild("antenna", CubeListBuilder.create()
                .texOffs(26, 18).addBox(-0.5F, -4.0F, -0.5F, 1, 4, 1), // tex:antenna
                PartPose.offset(2.5F, -4.0F, 2.5F));
        antenna.addOrReplaceChild("node", CubeListBuilder.create()
                .texOffs(30, 18).addBox(-1.0F, -2.0F, -1.0F, 2, 2, 2), // tex:node
                PartPose.offset(0.0F, -4.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        boolean copy = state.variant == 1;
        body.y = 12.0F + Mth.sin(t * 0.15F + state.seed) * 1.0F;
        body.yRot = state.yRot * Mth.DEG_TO_RAD;
        body.xRot = state.xRot * Mth.DEG_TO_RAD * 0.4F;
        float c = state.stance;
        left.x = 5.5F + 2.0F * c;
        right.x = -5.5F - 2.0F * c;
        left.yRot = -0.5F * c;
        right.yRot = 0.5F * c;
        fin.yRot = t * 0.1F;
        node.visible = !copy;
        float s = copy ? 0.8F : 0.7F + 0.5F * state.extra;
        core.xScale = core.yScale = s;
        float jolt = state.ticksSince(state.actionA);
        if (jolt >= 0.0F && jolt < 6.0F) {
            body.zRot = 0.12F * Mth.sin(jolt * 2.0F);
        } else {
            body.zRot = copy ? Mth.sin(t * 0.7F) * 0.03F : 0.0F;
        }
    }
}
