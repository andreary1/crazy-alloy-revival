package com.crazyalloy.revival.client.model;

import com.crazyalloy.revival.entity.LivingDice;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Living Die: a 14-pixel white cube with black pips (1 on top, 6 below, 2 at the front, 5 at the back, 3 and 4 on
 * the sides) and darker edges. A tumble is a quarter turn over the front bottom edge: the model turns the cube about
 * that edge while the entity slides one cube width forward, so the cube rolls on the spot it really moves through.
 * Every tumble leaves it a quarter turn further on, showing another face. Texture 64x32.
 */
public class LivingDiceModel extends EntityModel<RevivalRenderState> {
    private static final float HALF = 7.0F;
    private static final float CENTER_Y = 24.0F - HALF;
    private final ModelPart die;

    public LivingDiceModel(ModelPart root) {
        super(root);
        this.die = root.getChild("die");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("die", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -7.0F, -7.0F, 14, 14, 14), // tex:die
                PartPose.offset(0.0F, CENTER_Y, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        int base = state.counter;
        float tip = 0.0F;     // 0..1 of the current tumble
        float roll = Math.min(1.0F, state.ticksSince(state.actionA) / LivingDice.TUMBLE_TICKS);
        if (state.actionA.isStarted() && roll >= 0.0F && roll < 1.0F && state.deathTime <= 0.0F) {
            tip = roll;
            base -= 1;  // the counter already counts the tumble in progress
        }
        if (state.deathTime > 0.0F) {
            // The last tumble, then it rests showing its top face.
            tip = Mth.clamp(state.deathTime / LivingDice.TUMBLE_TICKS, 0.0F, 1.0F);
        }
        float phi = tip * Mth.HALF_PI;
        // Centre of the cube relative to the front bottom edge it pivots on (u forward, v up), minus the forward slide
        // the entity itself makes during the tumble.
        float u = HALF + (-HALF * Mth.cos(phi) + HALF * Mth.sin(phi)) - 2.0F * HALF * tip;
        float v = HALF * Mth.cos(phi) + HALF * Mth.sin(phi) - HALF;
        if (state.deathTime > 0.0F) {
            u += 2.0F * HALF * tip; // dead: no more sliding, the last tumble rolls it forward on the model alone
        }
        die.xRot = (base % 4) * Mth.HALF_PI + phi;
        die.z = -u;
        die.y = CENTER_Y - v;

        // Wind-up: it leans back over its rear edge, away from the target.
        float lean = state.stance * 0.35F;
        if (lean > 0.0F) {
            float bu = -HALF + HALF * Mth.cos(lean) - HALF * Mth.sin(lean);
            float bv = HALF * Mth.sin(lean) + HALF * Mth.cos(lean) - HALF;
            die.xRot -= lean;
            die.z -= bu;
            die.y -= bv;
        }
        // In the air on its hop it tilts forward; on landing it wobbles and settles.
        if (state.phase == LivingDice.PHASE_LEAP && !state.onGround) {
            die.xRot += 0.25F;
        }
        float land = state.ticksSince(state.actionB);
        if (land >= 0.0F && land < 14.0F) {
            float decay = 1.0F - land / 14.0F;
            die.zRot = Mth.sin(land * 1.6F) * 0.08F * decay;
            die.y += Math.abs(Mth.sin(land * 1.6F)) * -0.6F * decay;
        }
        // Chasing: a restless shiver between tumbles.
        if (state.aggressive && tip == 0.0F && state.deathTime <= 0.0F) {
            die.zRot += Mth.sin(state.ageInTicks * 2.1F) * 0.012F;
        }
    }
}
