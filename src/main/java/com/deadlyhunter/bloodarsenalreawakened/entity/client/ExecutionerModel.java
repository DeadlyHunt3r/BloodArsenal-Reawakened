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

public class ExecutionerModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("executioner"), "main");

    private final ModelPart root;

    public ExecutionerModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition blade = root.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-3.0F, -12.0F, -0.5F, 6.0F, 10.0F, 1.0F)
                .texOffs(46, 0).addBox(-3.6F, -21.0F, -0.5F, 7.2F, 9.0F, 1.0F)
                .texOffs(26, 0).addBox(-4.4F, -30.0F, -0.5F, 8.8F, 9.0F, 1.0F)
                .texOffs(0, 28).addBox(-4.4F, -31.5F, -0.5F, 5.5F, 1.5F, 1.0F)
                .texOffs(22, 0).addBox(3.0F, -12.0F, -0.35F, 0.5F, 10.0F, 0.7F)
                .texOffs(0, 13).addBox(3.6F, -21.0F, -0.35F, 0.5F, 9.0F, 0.7F)
                .texOffs(4, 13).addBox(4.4F, -30.0F, -0.35F, 0.5F, 9.0F, 0.7F)
                .texOffs(14, 28).addBox(-5.4F, -28.0F, -0.3F, 1.1F, 1.6F, 0.6F)
                .texOffs(20, 28).addBox(-5.4F, -24.0F, -0.3F, 1.1F, 1.6F, 0.6F)
                .texOffs(26, 28).addBox(-4.6F, -20.0F, -0.3F, 1.1F, 1.6F, 0.6F)
                .texOffs(32, 28).addBox(-4.6F, -16.0F, -0.3F, 1.1F, 1.6F, 0.6F)
                .texOffs(38, 28).addBox(-4.0F, -12.0F, -0.3F, 1.1F, 1.6F, 0.6F)
                .texOffs(44, 28).addBox(-4.0F, -8.0F, -0.3F, 1.1F, 1.6F, 0.6F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        blade.addOrReplaceChild("guard", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-5.5F, 0.0F, -1.4F, 11.0F, 2.0F, 2.8F)
                .texOffs(40, 13).addBox(-6.7F, -1.6F, -0.9F, 1.4F, 3.4F, 1.8F)
                .texOffs(48, 13).addBox(5.3F, -1.6F, -0.9F, 1.4F, 3.4F, 1.8F)
                .texOffs(8, 13).addBox(-1.6F, -1.6F, -1.8F, 3.2F, 3.2F, 3.6F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        blade.addOrReplaceChild("grip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(28, 23).addBox(-1.3F, 2.0F, -1.3F, 2.6F, 1.0F, 2.6F)
                .texOffs(40, 23).addBox(-1.3F, 6.0F, -1.3F, 2.6F, 1.0F, 2.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        blade.addOrReplaceChild("pommel", CubeListBuilder.create()
                .texOffs(24, 13).addBox(-1.8F, 0.0F, -1.8F, 3.6F, 2.6F, 3.6F)
                .texOffs(50, 28).addBox(-1.0F, 0.6F, -2.0F, 2.0F, 1.4F, 0.4F)
                .texOffs(56, 28).addBox(-1.0F, 0.6F, 1.6F, 2.0F, 1.4F, 0.4F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public void render(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, consumer, light, overlay, r, g, b, a);
    }
}
