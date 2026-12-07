package com.crazyalloy.revival.client.renderer;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.client.model.RevivalRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Full-bright lights whose texture follows the creature's phase: NAME_eyes_SUFFIX.png with one suffix per phase
 * (for the Security Drone: blue on patrol, yellow on alert and search, red on attack). While searching the lights
 * blink.
 */
public class PhaseLightsLayer<M extends EntityModel<RevivalRenderState>> extends EyesLayer<RevivalRenderState, M> {
    private final RenderType[] types;
    private final int blinkPhase;
    private int current;

    public PhaseLightsLayer(RenderLayerParent<RevivalRenderState, M> renderer, String name, int blinkPhase, String... suffixes) {
        super(renderer);
        this.types = new RenderType[suffixes.length];
        for (int i = 0; i < suffixes.length; i++) {
            this.types[i] = RenderTypes.eyes(CrazyAlloyRevival.id("textures/entity/" + name + "_eyes_" + suffixes[i] + ".png"));
        }
        this.blinkPhase = blinkPhase;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, RevivalRenderState state, float yRot, float xRot) {
        this.current = Math.max(0, Math.min(this.types.length - 1, state.phase));
        if (state.phase == this.blinkPhase && ((int) (state.ageInTicks / 5.0F)) % 2 == 1) {
            return;
        }
        super.submit(poseStack, collector, lightCoords, state, yRot, xRot);
    }

    @Override
    public RenderType renderType() {
        return this.types[this.current];
    }
}
