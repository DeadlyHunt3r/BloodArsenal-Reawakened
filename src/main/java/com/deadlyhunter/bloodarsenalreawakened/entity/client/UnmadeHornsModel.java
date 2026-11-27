package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public final class UnmadeHornsModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("unmade_horns"), "main");

    private UnmadeHornsModel() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hornR = root.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.9F, -3.4F, -0.9F, 1.8F, 3.8F, 1.8F),
                PartPose.offsetAndRotation(-3.0F, -7.2F, -1.0F, rad(-15.0F), 0.0F, rad(-35.0F)));
        PartDefinition hornR2 = hornR.addOrReplaceChild("horn_r_2", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-0.65F, -3.2F, -0.65F, 1.3F, 3.4F, 1.3F),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, rad(-30.0F), 0.0F, rad(25.0F)));
        hornR2.addOrReplaceChild("horn_r_3", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-0.4F, -2.6F, -0.4F, 0.8F, 2.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, rad(-30.0F), 0.0F, rad(20.0F)));
        PartDefinition hornL = root.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-0.9F, -3.4F, -0.9F, 1.8F, 3.8F, 1.8F),
                PartPose.offsetAndRotation(3.0F, -7.2F, -1.0F, rad(-15.0F), 0.0F, rad(35.0F)));
        PartDefinition hornL2 = hornL.addOrReplaceChild("horn_l_2", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-0.65F, -3.2F, -0.65F, 1.3F, 3.4F, 1.3F),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, rad(-30.0F), 0.0F, rad(-25.0F)));
        hornL2.addOrReplaceChild("horn_l_3", CubeListBuilder.create()
                .texOffs(4, 6).addBox(-0.4F, -2.6F, -0.4F, 0.8F, 2.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, rad(-30.0F), 0.0F, rad(-20.0F)));
        return LayerDefinition.create(mesh, 32, 16);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }
}
