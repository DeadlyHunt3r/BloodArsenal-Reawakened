package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public final class BloodGlobModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("blood_glob"), "main");

    private BloodGlobModel() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.8F, -1.8F, -1.8F, 3.6F, 3.6F, 3.6F)
                .texOffs(8, 8).addBox(-2.3F, -1.0F, -1.0F, 0.6F, 2.0F, 2.0F)
                .texOffs(14, 8).addBox(1.7F, -0.8F, -0.6F, 0.6F, 1.6F, 1.8F)
                .texOffs(16, 0).addBox(-1.0F, -2.3F, -1.2F, 2.0F, 0.6F, 2.2F)
                .texOffs(20, 8).addBox(-0.8F, -0.8F, -2.2F, 1.6F, 1.6F, 0.5F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("drip", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-0.9F, -0.9F, 1.8F, 1.8F, 1.8F, 1.6F)
                .texOffs(26, 8).addBox(-0.5F, -0.5F, 3.4F, 1.0F, 1.0F, 1.4F)
                .texOffs(0, 12).addBox(-0.3F, -0.3F, 4.8F, 0.6F, 0.6F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 16);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public static void animate(ModelPart root, float age) {
        ModelPart core = root.getChild("core");
        float wobble = Mth.sin(age * 0.9F) * 0.1F;
        core.xScale = 0.92F + wobble;
        core.yScale = 0.92F - wobble;
        core.zScale = 1.15F;
        core.zRot = age * 0.1F;
        root.getChild("drip").zScale = 1.0F + Mth.sin(age * 0.6F) * 0.15F;
    }
}
