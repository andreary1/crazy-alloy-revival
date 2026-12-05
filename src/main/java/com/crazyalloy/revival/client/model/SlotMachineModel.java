package com.crazyalloy.revival.client.model;

import com.crazyalloy.revival.entity.SlotMachine;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Slot Machine: a tall red cabinet. Lower half: a box with a big dark-grey front panel framed in red and a coin tray.
 * Upper half: red frame around a white window with three reels (each a 4-sided drum: cherry, bell, skull, seven),
 * topped by a marquee with a row of bulbs. A pale lever with a red knob sticks out of its right side.
 * Texture 128x64 (+ slot_machine_eyes.png: the bulbs and the window, drawn at full brightness while it is lit).
 */
public class SlotMachineModel extends EntityModel<RevivalRenderState> {
    private final ModelPart cabinet, lever, leverArm;
    private final ModelPart[] reels = new ModelPart[3];

    public SlotMachineModel(ModelPart root) {
        super(root);
        this.cabinet = root.getChild("cabinet");
        ModelPart upper = cabinet.getChild("upper");
        for (int i = 0; i < 3; i++) {
            this.reels[i] = upper.getChild("reel" + i);
        }
        this.lever = cabinet.getChild("lever");
        this.leverArm = lever.getChild("lever_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition cabinet = root.addOrReplaceChild("cabinet", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -14.0F, -6.0F, 14, 14, 12) // tex:lower
                .texOffs(52, 0).addBox(-4.0F, -6.0F, -8.0F, 8, 2, 2), // tex:tray
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition upper = cabinet.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-7.0F, -14.0F, -5.0F, 14, 14, 10) // tex:upper
                .texOffs(48, 26).addBox(-7.5F, -18.0F, -5.5F, 15, 4, 11), // tex:marquee
                PartPose.offset(0.0F, -14.0F, 0.0F));
        for (int i = 0; i < 3; i++) {
            upper.addOrReplaceChild("reel" + i, CubeListBuilder.create()
                    .texOffs(72, 0).addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4), // tex:reel
                    PartPose.offset(-4.5F + 4.5F * i, -8.0F, -3.2F));
        }
        // On the machine's right side (model -x).
        PartDefinition lever = cabinet.addOrReplaceChild("lever", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, -1.5F, -1.5F, 2, 3, 3), // tex:lever_hub
                PartPose.offset(-7.0F, -20.0F, 0.0F));
        lever.addOrReplaceChild("lever_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-0.5F, -9.0F, -0.5F, 1, 9, 1) // tex:lever_rod
                .texOffs(112, 0).addBox(-1.5F, -12.0F, -1.5F, 3, 3, 3), // tex:lever_knob
                PartPose.offset(-1.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RevivalRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        int[] show = {SlotMachine.SEVEN, SlotMachine.CHERRY, SlotMachine.BELL};
        float[] spin = new float[3];

        // Awake and hunting: the symbols keep changing.
        if (state.aggressive && state.deathTime <= 0.0F) {
            for (int i = 0; i < 3; i++) {
                show[i] = Math.floorMod((int) (t / 7.0F) + i * 3 + state.seed, 4);
            }
        }
        // Waking up: the reels whirl, the lever jerks and the cabinet shudders.
        float w = state.ticksSince(state.actionB);
        if (w >= 0.0F && w < SlotMachine.WAKE_TICKS) {
            float k = 1.0F - w / SlotMachine.WAKE_TICKS;
            for (int i = 0; i < 3; i++) {
                spin[i] = w * (0.9F + 0.2F * i);
            }
            leverArm.xRot = Mth.sin(w * 1.4F) * 0.5F * k;
            cabinet.zRot = Mth.sin(w * 2.6F) * 0.05F * k;
        }

        // Hop: tips forward, rises tilted back, wobbles on landing with the lever swinging late.
        float h = state.ticksSince(state.actionA);
        if (h >= 0.0F && h < 26.0F) {
            if (h < 4.0F) {
                cabinet.xRot = 0.18F * (h / 4.0F);
            } else if (h < 12.0F) {
                cabinet.xRot = Mth.lerp((h - 4.0F) / 8.0F, 0.18F, -0.08F);
            } else {
                float d = (h - 12.0F) / 14.0F;
                cabinet.xRot = -0.08F * (1.0F - d) + Mth.sin(h * 1.3F) * 0.06F * (1.0F - d);
                cabinet.zRot += Mth.sin(h * 1.1F) * 0.04F * (1.0F - d);
            }
            leverArm.xRot += Mth.sin((h - 5.0F) * 0.7F) * 0.55F * Math.max(0.0F, 1.0F - h / 26.0F);
        }

        // Attack: leans back, then slams the cabinet forward.
        cabinet.xRot += state.stance * (state.stance < 0.0F ? 0.3F : 0.4F);

        // Defeated: the draw.
        if (state.deathTime > 0.0F && state.phase >= SlotMachine.PHASE_DRAW) {
            SlotMachine.Outcome outcome = SlotMachine.Outcome.values()[state.phase - SlotMachine.PHASE_DRAW];
            int[] result = SlotMachine.reels(outcome, state.seed);
            float d = state.deathTime;
            // The lever goes all the way down and springs back.
            if (d < SlotMachine.LEVER_TICKS) {
                float k = d / SlotMachine.LEVER_TICKS;
                leverArm.xRot = (k < 0.5F ? k * 2.0F : 2.0F - k * 2.0F) * 1.8F;
            }
            int[] stops = {SlotMachine.REEL_1_STOP, SlotMachine.REEL_2_STOP, SlotMachine.REVEAL};
            for (int i = 0; i < 3; i++) {
                show[i] = result[i];
                spin[i] = 0.0F;
                if (d > SlotMachine.LEVER_TICKS && d < stops[i]) {
                    spin[i] = (stops[i] - d) * 0.85F;           // still spinning; lands exactly on its symbol
                } else if (d >= stops[i] && d < stops[i] + 6.0F) {
                    spin[i] = -Mth.sin((d - stops[i]) / 6.0F * Mth.PI) * 0.15F; // a little bounce as it stops
                }
            }
            if (d > SlotMachine.LEVER_TICKS && d < SlotMachine.REVEAL) {
                cabinet.zRot = Mth.sin(d * 2.4F) * 0.035F;     // the cabinet trembles
                cabinet.xRot = Mth.sin(d * 1.7F) * 0.02F;
            } else if (d >= SlotMachine.REVEAL) {
                float r = d - SlotMachine.REVEAL;
                switch (outcome) {
                    case NOTHING -> cabinet.xRot = Math.min(1.0F, r / 15.0F) * 0.12F;   // powers down and sags
                    case REWARD, BUFF, JACKPOT -> cabinet.y -= Math.abs(Mth.sin(r * 0.5F)) * 1.5F; // happy bounces
                    case THREAT -> cabinet.zRot = Mth.sin(r * 3.0F) * 0.05F;              // rattles angrily
                    case CONFETTI -> cabinet.zRot = Mth.sin(r * 1.2F) * 0.04F * Math.max(0.0F, 1.0F - r / 20.0F);
                }
                // Falling apart at the very end.
                float end = d - (SlotMachine.REMOVE - 6);
                if (end > 0.0F) {
                    cabinet.xRot += end * 0.05F;
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            reels[i].xRot = show[i] * Mth.HALF_PI + spin[i];
        }
    }
}
