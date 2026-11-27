package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.CherubEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class CherubModel extends HierarchicalModel<CherubEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("cherub"), "main");
    private static final String[] WINGS = {"wing_up_r", "wing_up_l", "wing_low_r", "wing_low_l"};
    private static final int FEATHERS = 3;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart halo;
    private final ModelPart ribbon;
    private final ModelPart[] wings = new ModelPart[WINGS.length];
    private final ModelPart[][] feathers = new ModelPart[WINGS.length][FEATHERS];

    public CherubModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.halo = body.getChild("halo");
        this.ribbon = body.getChild("ribbon");
        for (int i = 0; i < WINGS.length; i++) {
            wings[i] = body.getChild(WINGS[i]);
            for (int j = 0; j < FEATHERS; j++) feathers[i][j] = wings[i].getChild(WINGS[i] + "_" + j);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -4.5F, -1.2F, 7.0F, 9.0F, 2.0F)
                .texOffs(36, 18).addBox(-3.0F, -5.2F, -0.8F, 6.0F, 0.8F, 1.6F)
                .texOffs(18, 0).addBox(-3.9F, -3.5F, -0.9F, 0.5F, 6.0F, 1.4F)
                .texOffs(24, 0).addBox(3.4F, -3.5F, -0.9F, 0.5F, 6.0F, 1.4F)
                .texOffs(24, 11).addBox(-0.5F, -1.2F, -2.0F, 1.0F, 2.4F, 0.9F)
                .texOffs(24, 24).addBox(-0.5F, -7.2F, -0.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(28, 24).addBox(-2.6F, -6.4F, -0.5F, 1.0F, 1.2F, 1.0F)
                .texOffs(32, 24).addBox(1.6F, -6.4F, -0.5F, 1.0F, 1.2F, 1.0F)
                .texOffs(30, 0).addBox(-2.0F, -2.0F, 0.8F, 4.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        PartDefinition halo = body.addOrReplaceChild("halo", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -7.5F, 0.8F, rad(-10.0F), 0.0F, 0.0F));
        halo.addOrReplaceChild("halo_0", CubeListBuilder.create()
                .texOffs(36, 24).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(3.6F, 0.0F, 0.0F, 0.0F, rad(-90.0F), 0.0F));
        halo.addOrReplaceChild("halo_1", CubeListBuilder.create()
                .texOffs(44, 24).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(2.912F, 0.0F, 2.116F, 0.0F, rad(-126.0F), 0.0F));
        halo.addOrReplaceChild("halo_2", CubeListBuilder.create()
                .texOffs(52, 24).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(1.112F, 0.0F, 3.424F, 0.0F, rad(-162.0F), 0.0F));
        halo.addOrReplaceChild("halo_3", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(-1.112F, 0.0F, 3.424F, 0.0F, rad(-198.0F), 0.0F));
        halo.addOrReplaceChild("halo_4", CubeListBuilder.create()
                .texOffs(8, 27).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(-2.912F, 0.0F, 2.116F, 0.0F, rad(-234.0F), 0.0F));
        halo.addOrReplaceChild("halo_5", CubeListBuilder.create()
                .texOffs(16, 27).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(-3.6F, 0.0F, 0.0F, 0.0F, rad(-270.0F), 0.0F));
        halo.addOrReplaceChild("halo_6", CubeListBuilder.create()
                .texOffs(24, 27).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(-2.912F, 0.0F, -2.116F, 0.0F, rad(-306.0F), 0.0F));
        halo.addOrReplaceChild("halo_7", CubeListBuilder.create()
                .texOffs(32, 27).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(-1.112F, 0.0F, -3.424F, 0.0F, rad(-342.0F), 0.0F));
        halo.addOrReplaceChild("halo_8", CubeListBuilder.create()
                .texOffs(40, 27).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(1.112F, 0.0F, -3.424F, 0.0F, rad(-378.0F), 0.0F));
        halo.addOrReplaceChild("halo_9", CubeListBuilder.create()
                .texOffs(48, 27).addBox(-1.281F, -0.35F, -0.35F, 2.562F, 0.7F, 0.7F),
                PartPose.offsetAndRotation(2.912F, 0.0F, -2.116F, 0.0F, rad(-414.0F), 0.0F));
        body.addOrReplaceChild("ribbon", CubeListBuilder.create()
                .texOffs(28, 11).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 2.5F, 0.6F)
                .texOffs(44, 0).addBox(-0.8F, 2.5F, -0.8F, 1.6F, 2.2F, 1.6F),
                PartPose.offset(0.0F, 4.5F, -0.2F));
        PartDefinition wingUpR = body.addOrReplaceChild("wing_up_r", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-0.9F, -0.9F, -0.6F, 1.8F, 1.8F, 1.2F),
                PartPose.offsetAndRotation(-3.2F, -2.5F, 1.2F, 0.0F, rad(25.0F), 0.0F));
        wingUpR.addOrReplaceChild("wing_up_r_0", CubeListBuilder.create()
                .texOffs(32, 11).addBox(-10.0F, -0.9F, -0.3F, 10.0F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(35.0F)));
        wingUpR.addOrReplaceChild("wing_up_r_1", CubeListBuilder.create()
                .texOffs(22, 15).addBox(-8.5F, -0.9F, -0.3F, 8.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, 0.0F, 0.0F, rad(10.0F)));
        wingUpR.addOrReplaceChild("wing_up_r_2", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-6.5F, -0.9F, -0.3F, 6.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.0F, 0.0F, rad(-18.0F)));
        PartDefinition wingLowR = body.addOrReplaceChild("wing_low_r", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-0.9F, -0.9F, -0.6F, 1.8F, 1.8F, 1.2F),
                PartPose.offsetAndRotation(-3.2F, 2.0F, 1.2F, 0.0F, rad(15.0F), 0.0F));
        wingLowR.addOrReplaceChild("wing_low_r_0", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-7.5F, -0.9F, -0.3F, 7.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-25.0F)));
        wingLowR.addOrReplaceChild("wing_low_r_1", CubeListBuilder.create()
                .texOffs(32, 21).addBox(-6.0F, -0.9F, -0.3F, 6.0F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, 0.0F, 0.0F, rad(-50.0F)));
        wingLowR.addOrReplaceChild("wing_low_r_2", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-4.5F, -0.9F, -0.3F, 4.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.0F, 0.0F, rad(-75.0F)));
        PartDefinition wingUpL = body.addOrReplaceChild("wing_up_l", CubeListBuilder.create()
                .texOffs(8, 11).addBox(-0.9F, -0.9F, -0.6F, 1.8F, 1.8F, 1.2F),
                PartPose.offsetAndRotation(3.2F, -2.5F, 1.2F, 0.0F, rad(-25.0F), 0.0F));
        wingUpL.addOrReplaceChild("wing_up_l_0", CubeListBuilder.create()
                .texOffs(0, 15).addBox(0.0F, -0.9F, -0.3F, 10.0F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-35.0F)));
        wingUpL.addOrReplaceChild("wing_up_l_1", CubeListBuilder.create()
                .texOffs(42, 15).addBox(0.0F, -0.9F, -0.3F, 8.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, 0.0F, 0.0F, rad(-10.0F)));
        wingUpL.addOrReplaceChild("wing_up_l_2", CubeListBuilder.create()
                .texOffs(16, 21).addBox(0.0F, -0.9F, -0.3F, 6.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.0F, 0.0F, rad(18.0F)));
        PartDefinition wingLowL = body.addOrReplaceChild("wing_low_l", CubeListBuilder.create()
                .texOffs(16, 11).addBox(-0.9F, -0.9F, -0.6F, 1.8F, 1.8F, 1.2F),
                PartPose.offsetAndRotation(3.2F, 2.0F, 1.2F, 0.0F, rad(-15.0F), 0.0F));
        wingLowL.addOrReplaceChild("wing_low_l_0", CubeListBuilder.create()
                .texOffs(18, 18).addBox(0.0F, -0.9F, -0.3F, 7.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(25.0F)));
        wingLowL.addOrReplaceChild("wing_low_l_1", CubeListBuilder.create()
                .texOffs(46, 21).addBox(0.0F, -0.9F, -0.3F, 6.0F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, 0.0F, 0.0F, rad(50.0F)));
        wingLowL.addOrReplaceChild("wing_low_l_2", CubeListBuilder.create()
                .texOffs(12, 24).addBox(0.0F, -0.9F, -0.3F, 4.5F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.0F, 0.0F, rad(75.0F)));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(CherubEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean stunned = entity.stunned();
        float spread = entity.tethered() ? 1.3F : 1.0F;
        body.y += Mth.sin(age * 0.12F) * 1.0F;
        body.yRot = headYaw * Mth.DEG_TO_RAD;
        body.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;
        halo.yRot = age * 0.06F;
        ribbon.xRot = Mth.sin(age * 0.1F) * 0.2F;
        ribbon.zRot = Mth.cos(age * 0.13F) * 0.15F;
        if (stunned) {
            body.zRot = 0.45F;
            body.xRot += 0.3F;
        }
        for (int i = 0; i < WINGS.length; i++) {
            float side = i % 2 == 0 ? -1.0F : 1.0F;
            float phase = i < 2 ? 0.0F : 1.2F;
            float flap = stunned ? 0.0F : Mth.sin(age * 0.9F - phase) * 0.3F;
            wings[i].zRot += side * (flap + (stunned ? 0.6F : 0.0F));
            for (ModelPart f : feathers[i]) f.zRot *= stunned ? 0.6F : spread;
        }
    }
}
