// Dumps the Alloy Armor models (AlloyArmorModels, rest pose) and a plain humanoid body as JSON quads for
// render_alloy.py. Same format as ExportMeshes: per vertex [x, y, z, u, v, nx, ny, nz] in model space.
import com.mojang.blaze3d.vertex.PoseStack;
import com.crazyalloy.revival.alloy.AlloyPiece;
import com.crazyalloy.revival.client.alloy.AlloyArmorModels;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import java.io.*;

public class ExportAlloyArmor {
    static void dump(String name, ModelPart root, File out) throws Exception {
        ExportMeshes.Rec r = new ExportMeshes.Rec();
        root.render(new PoseStack(), r, 0xF000F0, 0);
        try (Writer w = new FileWriter(new File(out, name + ".json"))) { w.write("[" + r.sb + "]"); }
        System.out.println(name + " verts=" + r.n);
    }

    public static void main(String[] a) throws Exception {
        File out = new File(a[0]); out.mkdirs();
        for (AlloyPiece piece : AlloyPiece.values()) {
            dump("alloy_" + piece.id(), AlloyArmorModels.create(piece).bakeRoot(), out);
        }
        dump("humanoid_body", LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64).bakeRoot(), out);
    }
}
