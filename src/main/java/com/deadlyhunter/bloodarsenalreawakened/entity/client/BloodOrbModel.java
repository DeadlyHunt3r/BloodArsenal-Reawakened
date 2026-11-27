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

public final class BloodOrbModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("blood_orb"), "main");

    private BloodOrbModel() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition core = root.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        core.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.1F, -2.1F, -2.1F, 4.2F, 4.2F, 4.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(45.0F), rad(45.0F), 0.0F));
        core.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(8, 23).addBox(-1.0F, -1.0F, -2.4F, 2.0F, 2.0F, 0.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition drops = root.addOrReplaceChild("drops", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        drops.addOrReplaceChild("drop_0", CubeListBuilder.create()
                .texOffs(10, 18).addBox(-0.6F, -0.6F, -0.6F, 1.2F, 1.2F, 1.2F),
                PartPose.offset(3.8F, -1.2F, 0.0F));
        drops.addOrReplaceChild("drop_1", CubeListBuilder.create()
                .texOffs(18, 18).addBox(-0.6F, -0.6F, -0.6F, 1.2F, 1.2F, 1.2F),
                PartPose.offset(-1.9F, 0.0F, 3.291F));
        drops.addOrReplaceChild("drop_2", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-0.6F, -0.6F, -0.6F, 1.2F, 1.2F, 1.2F),
                PartPose.offset(-1.9F, 1.2F, -3.291F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(16, 10).addBox(-1.2F, -1.2F, 2.0F, 2.4F, 2.4F, 2.5F)
                .texOffs(0, 18).addBox(-0.7F, -0.7F, 4.5F, 1.4F, 1.4F, 2.5F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public static void animate(ModelPart root, float age) {
        ModelPart core = root.getChild("core");
        core.yRot = age * 0.15F;
        core.zRot = age * 0.1F;
        float beat = 1.0F + 0.08F * Math.max(0.0F, Mth.sin(age * 0.5F));
        core.xScale = beat;
        core.yScale = beat;
        core.zScale = beat;
        root.getChild("drops").zRot = age * 0.3F;
    }
}
