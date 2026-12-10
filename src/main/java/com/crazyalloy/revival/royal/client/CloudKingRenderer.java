package com.crazyalloy.revival.royal.client;

import com.crazyalloy.revival.client.model.CloudKingModel;
import com.crazyalloy.revival.client.model.RevivalRenderState;
import com.crazyalloy.revival.client.renderer.RevivalMobRenderer;
import com.crazyalloy.revival.royal.CloudKing;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The Cloud King at 3.4x, with his normal and worn textures (cape and robe damaged in the final phase). He plays his
 * own defeat in the model (sitting down, the scepter falling), so the body is not tipped over on death.
 */
public class CloudKingRenderer extends RevivalMobRenderer<CloudKing, CloudKingModel> {
    public CloudKingRenderer(EntityRendererProvider.Context context, CloudKingModel model) {
        super(context, model, 0.9F, new String[] {"cloud_king", "cloud_king_worn"}, 3.4F);
    }

    @Override
    public void extractRenderState(CloudKing entity, RevivalRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.deathTime = 0.0F;
    }
}
