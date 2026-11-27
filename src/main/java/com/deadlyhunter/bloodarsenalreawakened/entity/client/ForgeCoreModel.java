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

public class ForgeCoreModel extends Model {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("forge_core"), "main");

    private final ModelPart root;

    public ForgeCoreModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        parts.addOrReplaceChild("core", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.rotation(0.6155F, 0.7854F, 0.0F));
        parts.addOrReplaceChild("spike_top", CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.ZERO);
        parts.addOrReplaceChild("spike_bottom", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-1.0F, 4.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.ZERO);
        parts.addOrReplaceChild("band", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-4.5F, -0.75F, -4.5F, 9.0F, 1.5F, 9.0F),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer consumer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        root.render(pose, consumer, light, overlay, red, green, blue, alpha);
    }
}
