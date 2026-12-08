package com.crazyalloy.revival.aero.client;

import com.crazyalloy.revival.client.model.RevivalRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * Bubble Glider: a translucent bell with a soft rim, a gel core inside, four frilled oral arms and eight long thin
 * filaments. Drawn translucent.
 * <p>
 * Animations: the bell pulses every 50 ticks (squeezes and widens, as if pushing water), the filaments trail and
 * sway after each pulse; startled (stance 1) the bell stays squeezed and the filaments draw in. The core's glow is a
 * lights layer drawn only while it has gel (extra 1). Texture 64x64.
 */
public class BubbleGliderModel extends EntityModel<RevivalRenderState> {
    private final ModelPart bell;
    private final ModelPart[] filaments = new ModelPart[8];
    private final ModelPart[] arms = new ModelPart[4];

    public BubbleGliderModel(ModelPart root) {
        super(root, RenderTypes::entityTranslucent);
        this.bell = root.getChild("bell");
        for (int i = 0; i < 8; i++) {
            this.filaments[i] = bell.getChild("filament" + i);
        }
        for (int i = 0; i < 4; i++) {
            this.arms[i] = bell.getChild("arm" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bell = root.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -6.0F, -6.0F, 12, 7, 12) // tex:bell
                .texOffs(0, 19).addBox(-7.0F, 0.0F, -7.0F, 14, 1, 14) // tex:rim
                .texOffs(0, 34).addBox(-2.5F, -4.5F, -2.5F, 5, 5, 5), // tex:core
                PartPose.offset(0.0F, 11.0F, 0.0F));
        for (int i = 0; i < 8; i++) {
            float a = Mth.TWO_PI * i / 8.0F;
            bell.addOrReplaceChild("filament" + i, CubeListBuilder.create()
                    .texOffs(20, 34).addBox(-0.5F, 0.0F, -0.5F, 1, 10, 1), // tex:filament
                    PartPose.offsetAndRotation(Mth.sin(a) * 5.5F, 1.0F, Mth.cos(a) * 5.5F, 0.0F, a, 0.0F));
        }
        for (int i = 0; i < 4; i++) {
            float a = Mth.HALF_PI * i + Mth.PI / 4.0F;
            bell.addOrReplaceChild("arm" + i, CubeListBuilder.create()
                    .texOffs(24, 34).addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2), // tex:arm
                    PartPose.offsetAndRotation(Mth.sin(a) * 1.5F, 1.0F, Mth.cos(a) * 1.5F, 0.0F, a, 0.0F));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks + (state.seed % 50);
        float phase = (t % 50.0F) / 50.0F;
        float pulse = phase < 0.25F ? Mth.sin(phase / 0.25F * Mth.HALF_PI) : 1.0F - (phase - 0.25F) / 0.75F;
        float squeeze = Math.max(pulse, state.stance * 0.8F);
        bell.yScale = 1.0F - 0.12F * squeeze;
        bell.xScale = bell.zScale = 1.0F + 0.08F * (1.0F - squeeze) - 0.06F * squeeze;
        bell.y = 11.0F + Mth.sin(t * 0.06F) * 0.8F;
        bell.yRot = t * 0.004F;
        float drawIn = state.stance;
        for (int i = 0; i < 8; i++) {
            float sway = Mth.sin(t * 0.08F + i * 0.8F) * 0.12F;
            filaments[i].xRot = 0.1F + 0.35F * pulse * (1.0F - drawIn) + sway - 0.25F * drawIn;
            filaments[i].yScale = 1.0F - 0.3F * drawIn;
        }
        for (int i = 0; i < 4; i++) {
            arms[i].xRot = 0.15F + Mth.sin(t * 0.1F + i) * 0.08F + 0.15F * pulse;
        }
    }
}
