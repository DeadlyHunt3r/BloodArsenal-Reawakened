package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ScytheModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("scythe"), "main");

    private final ModelPart root;

    public ScytheModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition shaft = root.addOrReplaceChild("shaft", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.9F, -22.0F, -0.9F, 1.8F, 43.0F, 1.8F)
                .texOffs(18, 45).addBox(-1.3F, -18.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(30, 45).addBox(-1.3F, -14.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(42, 45).addBox(-1.3F, -10.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(0, 50).addBox(-1.3F, -6.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(12, 50).addBox(-1.3F, -2.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(24, 50).addBox(-1.3F, 2.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(36, 50).addBox(-1.3F, 6.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(48, 50).addBox(-1.3F, 10.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(0, 55).addBox(-1.3F, 14.0F, -1.3F, 2.6F, 1.2F, 2.6F)
                .texOffs(8, 0).addBox(-1.2F, 3.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        shaft.addOrReplaceChild("butt", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 4.0F, 1.2F)
                .texOffs(58, 55).addBox(-0.3F, 3.5F, -0.3F, 0.6F, 2.0F, 0.6F),
                PartPose.offset(0.0F, 21.0F, 0.0F));
        PartDefinition collar = shaft.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-1.9F, -3.0F, -1.9F, 3.8F, 3.2F, 3.8F)
                .texOffs(12, 55).addBox(-1.4F, 0.0F, -1.4F, 2.8F, 1.2F, 2.8F),
                PartPose.offset(0.0F, -22.0F, 0.0F));
        PartDefinition blade = collar.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(44, 0).addBox(0.0F, -2.0F, -0.4F, 9.0F, 4.0F, 0.8F)
                .texOffs(0, 60).addBox(0.0F, 1.6F, -0.25F, 9.0F, 0.6F, 0.5F),
                PartPose.offsetAndRotation(1.6F, -1.5F, 0.0F, 0.0F, 0.0F, rad(-12.0F)));
        PartDefinition bladeMid = blade.addOrReplaceChild("blade_mid", CubeListBuilder.create()
                .texOffs(0, 45).addBox(0.0F, -1.8F, -0.4F, 8.0F, 3.6F, 0.8F)
                .texOffs(20, 60).addBox(0.0F, 1.4F, -0.25F, 8.0F, 0.6F, 0.5F),
                PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(28.0F)));
        bladeMid.addOrReplaceChild("blade_tip", CubeListBuilder.create()
                .texOffs(24, 55).addBox(0.0F, -1.4F, -0.35F, 6.0F, 2.8F, 0.7F)
                .texOffs(38, 60).addBox(0.0F, 1.0F, -0.2F, 6.0F, 0.6F, 0.4F)
                .texOffs(50, 55).addBox(6.0F, -0.8F, -0.3F, 2.5F, 1.6F, 0.6F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(38.0F)));
        collar.addOrReplaceChild("spike", CubeListBuilder.create()
                .texOffs(38, 55).addBox(-5.0F, -0.7F, -0.4F, 5.0F, 1.4F, 0.8F),
                PartPose.offsetAndRotation(-1.6F, -1.5F, 0.0F, 0.0F, 0.0F, rad(20.0F)));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public void render(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, consumer, light, overlay, r, g, b, a);
    }
}
