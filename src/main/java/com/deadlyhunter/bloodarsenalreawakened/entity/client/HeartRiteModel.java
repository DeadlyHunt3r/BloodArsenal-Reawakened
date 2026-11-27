package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

public class HeartRiteModel extends Model {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("heart_rite"), "main");

    private final ModelPart root;

    public HeartRiteModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        parts.addOrReplaceChild("heart", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -3.0F, -3.5F, 8.0F, 8.0F, 7.0F)
                        .texOffs(0, 16).addBox(-3.0F, 5.0F, -2.5F, 6.0F, 3.0F, 5.0F)
                        .texOffs(0, 26).addBox(-1.5F, 8.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                        .texOffs(30, 0).addBox(-5.0F, -6.0F, -3.0F, 5.0F, 4.0F, 6.0F)
                        .texOffs(30, 12).addBox(0.5F, -6.0F, -2.5F, 4.5F, 4.0F, 5.0F)
                        .texOffs(24, 24).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 5.0F, 3.0F)
                        .texOffs(40, 24).addBox(-1.5F, -11.5F, -1.5F, 5.0F, 2.0F, 3.0F)
                        .texOffs(40, 32).addBox(1.5F, -9.0F, -3.0F, 2.5F, 4.0F, 2.5F)
                        .texOffs(52, 24).addBox(-4.5F, -9.0F, 0.5F, 2.0F, 4.0F, 2.0F),
                PartPose.rotation(0.0F, 0.0F, 0.25F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer consumer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        root.render(pose, consumer, light, overlay, red, green, blue, alpha);
    }
}
