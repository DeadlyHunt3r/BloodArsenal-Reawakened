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

public class ConvergenceScaleModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("convergence_scale"), "main");
    public static final float PIVOT = 2.65F;
    public static final float ARM = 3.0F;

    private final ModelPart pole;
    private final ModelPart beam;
    private final ModelPart pan;

    public ConvergenceScaleModel(ModelPart root) {
        this.pole = root.getChild("pole");
        this.beam = root.getChild("beam");
        this.pan = root.getChild("pan");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        parts.addOrReplaceChild("pole", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 2.0F, 12.0F)
                        .texOffs(0, 14).addBox(-4.0F, 2.0F, -4.0F, 8.0F, 2.0F, 8.0F)
                        .texOffs(48, 0).addBox(-1.5F, 4.0F, -1.5F, 3.0F, 36.0F, 3.0F)
                        .texOffs(0, 24).addBox(-2.5F, 40.0F, -2.5F, 5.0F, 4.0F, 5.0F),
                PartPose.ZERO);
        parts.addOrReplaceChild("beam", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-48.0F, -1.0F, -1.5F, 96.0F, 2.0F, 3.0F)
                        .texOffs(0, 48).addBox(-50.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F)
                        .texOffs(20, 48).addBox(46.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F)
                        .texOffs(40, 48).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.ZERO);
        parts.addOrReplaceChild("pan", CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-10.0F, 0.0F, -10.0F, 20.0F, 1.5F, 20.0F)
                        .texOffs(64, 0).addBox(-10.0F, 1.5F, -10.0F, 20.0F, 2.0F, 1.5F)
                        .texOffs(64, 4).addBox(-10.0F, 1.5F, 8.5F, 20.0F, 2.0F, 1.5F)
                        .texOffs(64, 8).addBox(-10.0F, 1.5F, -8.5F, 1.5F, 2.0F, 17.0F)
                        .texOffs(64, 28).addBox(8.5F, 1.5F, -8.5F, 1.5F, 2.0F, 17.0F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public void renderPole(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        pole.render(pose, consumer, light, overlay, r, g, b, a);
    }

    public void renderBeam(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        beam.render(pose, consumer, light, overlay, r, g, b, a);
    }

    public void renderPan(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        pan.render(pose, consumer, light, overlay, r, g, b, a);
    }
}
