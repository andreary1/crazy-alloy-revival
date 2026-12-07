package com.crazyalloy.revival.client.alloy;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.alloy.AlloyPiece;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * Armor models for Alloy Armor. Same shapes, sizes and part names as vanilla armor, but on a 64x64 texture where the
 * left arm (40, 32) and the left leg (0, 32) have their own texture area: vanilla mirrors the right limb's texture
 * onto the left one, so a left shoulder, leg or boot could never show a different material than the right one.
 * One model per piece, keeping only that piece's parts (like vanilla's per-slot armor models).
 */
public final class AlloyArmorModels {
    private static final Map<AlloyPiece, ModelLayerLocation> LAYERS = new EnumMap<>(AlloyPiece.class);
    private static final Map<AlloyPiece, HumanoidModel<HumanoidRenderState>> MODELS = new EnumMap<>(AlloyPiece.class);

    static {
        for (AlloyPiece piece : AlloyPiece.values()) {
            LAYERS.put(piece, new ModelLayerLocation(CrazyAlloyRevival.id("alloy_armor"), piece.id()));
        }
    }

    public static ModelLayerLocation layer(AlloyPiece piece) {
        return LAYERS.get(piece);
    }

    public static LayerDefinition create(AlloyPiece piece) {
        // Vanilla: outer armor (+1.0) for helmet, chestplate and boots; inner (+0.5) for leggings.
        CubeDeformation g = new CubeDeformation(piece == AlloyPiece.LEGGINGS ? 0.5F : 1.0F);
        MeshDefinition mesh = HumanoidModel.createMesh(g, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 32).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, g),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, g.extend(-0.1F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, g.extend(-0.1F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        switch (piece) {
            case HELMET -> root.retainPartsAndChildren(Set.of("head"));
            case CHESTPLATE -> root.retainExactParts(Set.of("body", "left_arm", "right_arm"));
            case LEGGINGS -> root.retainExactParts(Set.of("left_leg", "right_leg", "body"));
            case BOOTS -> root.retainExactParts(Set.of("left_leg", "right_leg"));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** The baked model of a piece (baked once, on first use). */
    public static HumanoidModel<HumanoidRenderState> model(AlloyPiece piece) {
        return MODELS.computeIfAbsent(piece, p -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer(p))));
    }

    public static void clear() {
        MODELS.clear();
    }

    private AlloyArmorModels() {}
}
