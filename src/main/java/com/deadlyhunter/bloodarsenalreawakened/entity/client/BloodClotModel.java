package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BloodClotEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class BloodClotModel extends HierarchicalModel<BloodClotEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("blood_clot"), "main");

    private final ModelPart root;
    private final ModelPart core;
    private final ModelPart bubbles;
    private final ModelPart shell;

    public BloodClotModel(ModelPart root) {
        this.root = root;
        this.core = root.getChild("core");
        this.bubbles = root.getChild("bubbles");
        this.shell = root.getChild("shell");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(40, 26).addBox(-2.9F, -1.0F, -1.0F, 1.2F, 2.0F, 2.0F)
                .texOffs(48, 26).addBox(1.6F, -1.5F, 0.4F, 1.4F, 2.0F, 1.6F)
                .texOffs(8, 34).addBox(-0.9F, -2.8F, -1.2F, 2.0F, 1.0F, 2.0F)
                .texOffs(56, 26).addBox(-1.0F, 1.7F, -0.6F, 2.0F, 1.2F, 1.6F)
                .texOffs(16, 34).addBox(-0.7F, -0.8F, -2.7F, 1.6F, 1.8F, 1.0F),
                PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("bubbles", CubeListBuilder.create()
                .texOffs(22, 34).addBox(2.0F, -3.0F, -2.6F, 0.8F, 0.8F, 0.8F)
                .texOffs(26, 34).addBox(-3.0F, 1.8F, 1.8F, 0.7F, 0.7F, 0.7F)
                .texOffs(30, 34).addBox(1.6F, 1.4F, 2.2F, 0.6F, 0.6F, 0.6F)
                .texOffs(34, 34).addBox(-2.6F, -2.8F, 2.4F, 0.6F, 0.6F, 0.6F),
                PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 16.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(10, 26).addBox(-2.6F, 15.3F, -2.4F, 5.0F, 0.8F, 4.6F)
                .texOffs(52, 16).addBox(3.7F, 17.5F, -2.2F, 0.8F, 4.0F, 3.8F)
                .texOffs(0, 26).addBox(-4.5F, 18.5F, -1.0F, 0.8F, 3.5F, 3.4F)
                .texOffs(30, 26).addBox(-2.2F, 17.8F, -4.6F, 3.8F, 3.6F, 0.8F)
                .texOffs(0, 16).addBox(-4.5F, 23.0F, -4.5F, 9.0F, 1.0F, 9.0F)
                .texOffs(0, 34).addBox(-2.6F, 23.4F, -2.2F, 1.1F, 1.3F, 1.1F)
                .texOffs(38, 34).addBox(1.4F, 23.4F, 1.2F, 0.9F, 1.0F, 0.9F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    public void showShell(boolean shellOnly) {
        shell.visible = shellOnly;
        core.visible = !shellOnly;
        bubbles.visible = !shellOnly;
    }

    @Override
    public void setupAnim(BloodClotEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        core.yRot = age * 0.02F;
        core.xRot = Mth.sin(age * 0.03F) * 0.25F;
        float beat = 1.0F + 0.06F * Math.max(0.0F, Mth.sin(age * 0.3F));
        core.xScale = beat;
        core.yScale = beat;
        core.zScale = beat;
        bubbles.yRot = -age * 0.015F;
        bubbles.y -= (age * 0.04F) % 1.5F;
    }
}
