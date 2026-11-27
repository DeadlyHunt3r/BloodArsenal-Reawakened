package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public final class SigilVisualModels {
    public static final ModelLayerLocation WINGS = new ModelLayerLocation(BARMain.id("blood_wings"), "main");
    public static final ModelLayerLocation HALO = new ModelLayerLocation(BARMain.id("divine_halo"), "main");
    private static final int HALO_SEGMENTS = 16;
    private static final float HALO_RADIUS = 4.5F;

    private SigilVisualModels() {}

    public static LayerDefinition wings() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition wingL = root.addOrReplaceChild("wing_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.5F, 2.0F, 2.4F, 0.0F, rad(-25.0F), 0.0F));
        PartDefinition wingLArm = wingL.addOrReplaceChild("wing_l_arm", CubeListBuilder.create()
                .texOffs(56, 25).addBox(-1.3F, -1.3F, -1.3F, 2.6F, 2.6F, 2.6F)
                .texOffs(52, 33).addBox(0.0F, -0.8F, -0.8F, 9.0F, 1.6F, 1.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-20.0F)));
        PartDefinition wingLFore = wingLArm.addOrReplaceChild("wing_l_fore", CubeListBuilder.create()
                .texOffs(68, 25).addBox(-1.1F, -1.1F, -1.1F, 2.2F, 2.2F, 2.2F)
                .texOffs(0, 33).addBox(0.0F, -0.65F, -0.65F, 11.0F, 1.3F, 1.3F)
                .texOffs(36, 37).addBox(-1.6F, -2.2F, -0.5F, 1.4F, 1.4F, 1.0F),
                PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-25.0F)));
        PartDefinition wingLHand = wingLFore.addOrReplaceChild("wing_l_hand", CubeListBuilder.create()
                .texOffs(96, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(11.0F, 0.0F, 0.0F));
        wingLHand.addOrReplaceChild("wing_l_thumb", CubeListBuilder.create()
                .texOffs(52, 43).addBox(0.0F, -0.5F, -0.5F, 2.2F, 1.0F, 1.0F)
                .texOffs(68, 43).addBox(2.0F, -0.4F, -0.4F, 1.8F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -0.6F, 0.0F, 0.0F, 0.0F, rad(-55.0F)));
        PartDefinition wingLF1 = wingLHand.addOrReplaceChild("wing_l_f1", CubeListBuilder.create()
                .texOffs(48, 37).addBox(0.0F, -0.5F, -0.5F, 7.15F, 1.0F, 1.0F)
                .texOffs(0, 41).addBox(6.95F, -0.4F, -0.4F, 6.05F, 0.8F, 0.8F)
                .texOffs(112, 33).addBox(6.65F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F)
                .texOffs(74, 43).addBox(12.8F, -0.35F, -0.35F, 1.8F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(15.0F)));
        PartDefinition wingLF2 = wingLHand.addOrReplaceChild("wing_l_f2", CubeListBuilder.create()
                .texOffs(66, 37).addBox(0.0F, -0.5F, -0.5F, 7.15F, 1.0F, 1.0F)
                .texOffs(16, 41).addBox(6.95F, -0.4F, -0.4F, 6.05F, 0.8F, 0.8F)
                .texOffs(118, 33).addBox(6.65F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(50.0F)));
        PartDefinition wingLF3 = wingLHand.addOrReplaceChild("wing_l_f3", CubeListBuilder.create()
                .texOffs(32, 41).addBox(0.0F, -0.5F, -0.5F, 6.05F, 1.0F, 1.0F)
                .texOffs(96, 41).addBox(5.85F, -0.4F, -0.4F, 5.15F, 0.8F, 0.8F)
                .texOffs(0, 37).addBox(5.55F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(85.0F)));
        wingLHand.addOrReplaceChild("wing_l_f4", CubeListBuilder.create()
                .texOffs(110, 41).addBox(0.0F, -0.5F, -0.5F, 5.225F, 1.0F, 1.0F)
                .texOffs(28, 43).addBox(5.025F, -0.4F, -0.4F, 4.475F, 0.8F, 0.8F)
                .texOffs(6, 37).addBox(4.725F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(120.0F)));
        wingLF1.addOrReplaceChild("wing_l_m1", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-1.0F, -1.0F, -0.1F, 15.0F, 10.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingLF2.addOrReplaceChild("wing_l_m2", CubeListBuilder.create()
                .texOffs(64, 14).addBox(-1.0F, -1.0F, -0.05F, 15.0F, 9.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingLF3.addOrReplaceChild("wing_l_m3", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-1.0F, -1.0F, -0.1F, 13.0F, 7.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingLArm.addOrReplaceChild("wing_l_marm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -1.0F, -0.1F, 16.0F, 13.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingLFore.addOrReplaceChild("wing_l_mfore", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-2.0F, -1.0F, -0.05F, 14.0F, 11.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition wingR = root.addOrReplaceChild("wing_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.5F, 2.0F, 2.4F, 0.0F, rad(25.0F), 0.0F));
        PartDefinition wingRArm = wingR.addOrReplaceChild("wing_r_arm", CubeListBuilder.create()
                .texOffs(80, 25).addBox(-1.3F, -1.3F, -1.3F, 2.6F, 2.6F, 2.6F)
                .texOffs(74, 33).addBox(-9.0F, -0.8F, -0.8F, 9.0F, 1.6F, 1.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(20.0F)));
        PartDefinition wingRFore = wingRArm.addOrReplaceChild("wing_r_fore", CubeListBuilder.create()
                .texOffs(92, 25).addBox(-1.1F, -1.1F, -1.1F, 2.2F, 2.2F, 2.2F)
                .texOffs(26, 33).addBox(-11.0F, -0.65F, -0.65F, 11.0F, 1.3F, 1.3F)
                .texOffs(42, 37).addBox(0.2F, -2.2F, -0.5F, 1.4F, 1.4F, 1.0F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(25.0F)));
        PartDefinition wingRHand = wingRFore.addOrReplaceChild("wing_r_hand", CubeListBuilder.create()
                .texOffs(104, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-11.0F, 0.0F, 0.0F));
        wingRHand.addOrReplaceChild("wing_r_thumb", CubeListBuilder.create()
                .texOffs(60, 43).addBox(-2.2F, -0.5F, -0.5F, 2.2F, 1.0F, 1.0F)
                .texOffs(80, 43).addBox(-3.8F, -0.4F, -0.4F, 1.8F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -0.6F, 0.0F, 0.0F, 0.0F, rad(55.0F)));
        PartDefinition wingRF1 = wingRHand.addOrReplaceChild("wing_r_f1", CubeListBuilder.create()
                .texOffs(84, 37).addBox(-7.15F, -0.5F, -0.5F, 7.15F, 1.0F, 1.0F)
                .texOffs(48, 41).addBox(-13.0F, -0.4F, -0.4F, 6.05F, 0.8F, 0.8F)
                .texOffs(12, 37).addBox(-7.65F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F)
                .texOffs(86, 43).addBox(-14.6F, -0.35F, -0.35F, 1.8F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-15.0F)));
        PartDefinition wingRF2 = wingRHand.addOrReplaceChild("wing_r_f2", CubeListBuilder.create()
                .texOffs(102, 37).addBox(-7.15F, -0.5F, -0.5F, 7.15F, 1.0F, 1.0F)
                .texOffs(64, 41).addBox(-13.0F, -0.4F, -0.4F, 6.05F, 0.8F, 0.8F)
                .texOffs(18, 37).addBox(-7.65F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-50.0F)));
        PartDefinition wingRF3 = wingRHand.addOrReplaceChild("wing_r_f3", CubeListBuilder.create()
                .texOffs(80, 41).addBox(-6.05F, -0.5F, -0.5F, 6.05F, 1.0F, 1.0F)
                .texOffs(0, 43).addBox(-11.0F, -0.4F, -0.4F, 5.15F, 0.8F, 0.8F)
                .texOffs(24, 37).addBox(-6.55F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-85.0F)));
        wingRHand.addOrReplaceChild("wing_r_f4", CubeListBuilder.create()
                .texOffs(14, 43).addBox(-5.225F, -0.5F, -0.5F, 5.225F, 1.0F, 1.0F)
                .texOffs(40, 43).addBox(-9.5F, -0.4F, -0.4F, 4.475F, 0.8F, 0.8F)
                .texOffs(30, 37).addBox(-5.725F, -0.6F, -0.6F, 1.0F, 1.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-120.0F)));
        wingRF1.addOrReplaceChild("wing_r_m1", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-14.0F, -1.0F, -0.1F, 15.0F, 10.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingRF2.addOrReplaceChild("wing_r_m2", CubeListBuilder.create()
                .texOffs(96, 14).addBox(-14.0F, -1.0F, -0.05F, 15.0F, 9.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingRF3.addOrReplaceChild("wing_r_m3", CubeListBuilder.create()
                .texOffs(28, 25).addBox(-12.0F, -1.0F, -0.1F, 13.0F, 7.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingRArm.addOrReplaceChild("wing_r_marm", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-11.0F, -1.0F, -0.1F, 16.0F, 13.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingRFore.addOrReplaceChild("wing_r_mfore", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-12.0F, -1.0F, -0.05F, 14.0F, 11.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition halo() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (int i = 0; i < HALO_SEGMENTS; i++) {
            float a = (float) (i * Math.PI * 2.0D / HALO_SEGMENTS);
            root.addOrReplaceChild("segment_" + i, CubeListBuilder.create()
                            .texOffs(0, 0).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation((float) Math.cos(a) * HALO_RADIUS, 0.0F, (float) Math.sin(a) * HALO_RADIUS,
                            0.0F, (float) (a + Math.PI / 2.0D), 0.0F));
        }
        for (int i = 0; i < 4; i++) {
            float a = (float) (i * Math.PI / 2.0D + Math.PI / 4.0D);
            root.addOrReplaceChild("spike_" + i, CubeListBuilder.create()
                            .texOffs(8, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                    PartPose.offset((float) Math.cos(a) * HALO_RADIUS, -0.5F, (float) Math.sin(a) * HALO_RADIUS));
        }
        return LayerDefinition.create(mesh, 32, 32);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }
}
