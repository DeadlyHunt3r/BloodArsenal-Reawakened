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

public final class LightBoltModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("light_bolt"), "main");

    private LightBoltModel() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition core = root.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-1.2F, -1.2F, -1.2F, 2.4F, 2.4F, 2.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        core.addOrReplaceChild("star", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.8F, -1.8F, -1.8F, 3.6F, 3.6F, 3.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(45.0F), rad(45.0F), 0.0F));
        core.addOrReplaceChild("star2", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1.6F, -1.6F, -1.6F, 3.2F, 3.2F, 3.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, rad(45.0F), rad(45.0F)));
        PartDefinition ring = root.addOrReplaceChild("ring", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(70.0F), 0.0F, 0.0F));
        ring.addOrReplaceChild("ring_0", CubeListBuilder.create()
                .texOffs(8, 14).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(3.4F, 0.0F, 0.0F, 0.0F, rad(-90.0F), 0.0F));
        ring.addOrReplaceChild("ring_1", CubeListBuilder.create()
                .texOffs(16, 14).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(2.751F, 0.0F, 1.998F, 0.0F, rad(-126.0F), 0.0F));
        ring.addOrReplaceChild("ring_2", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(1.051F, 0.0F, 3.234F, 0.0F, rad(-162.0F), 0.0F));
        ring.addOrReplaceChild("ring_3", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(-1.051F, 0.0F, 3.234F, 0.0F, rad(-198.0F), 0.0F));
        ring.addOrReplaceChild("ring_4", CubeListBuilder.create()
                .texOffs(8, 18).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(-2.751F, 0.0F, 1.998F, 0.0F, rad(-234.0F), 0.0F));
        ring.addOrReplaceChild("ring_5", CubeListBuilder.create()
                .texOffs(16, 18).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(-3.4F, 0.0F, 0.0F, 0.0F, rad(-270.0F), 0.0F));
        ring.addOrReplaceChild("ring_6", CubeListBuilder.create()
                .texOffs(24, 18).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(-2.751F, 0.0F, -1.998F, 0.0F, rad(-306.0F), 0.0F));
        ring.addOrReplaceChild("ring_7", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(-1.051F, 0.0F, -3.234F, 0.0F, rad(-342.0F), 0.0F));
        ring.addOrReplaceChild("ring_8", CubeListBuilder.create()
                .texOffs(8, 20).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(1.051F, 0.0F, -3.234F, 0.0F, rad(-378.0F), 0.0F));
        ring.addOrReplaceChild("ring_9", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-1.168F, -0.3F, -0.3F, 2.336F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(2.751F, 0.0F, -1.998F, 0.0F, rad(-414.0F), 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(12, 8).addBox(-0.8F, -0.8F, 1.5F, 1.6F, 1.6F, 2.5F)
                .texOffs(22, 8).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 2.5F)
                .texOffs(0, 14).addBox(-0.25F, -0.25F, 6.5F, 0.5F, 0.5F, 2.5F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public static void animate(ModelPart root, float age) {
        ModelPart core = root.getChild("core");
        core.zRot = age * 0.35F;
        core.xRot = age * 0.2F;
        root.getChild("ring").yRot = age * 0.25F;
        float flicker = 0.9F + 0.1F * Mth.sin(age * 1.7F);
        core.xScale = flicker;
        core.yScale = flicker;
        core.zScale = flicker;
    }
}
