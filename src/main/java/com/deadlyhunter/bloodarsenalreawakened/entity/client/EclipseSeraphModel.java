package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseSeraphEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class EclipseSeraphModel extends HierarchicalModel<EclipseSeraphEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("eclipse_seraph"), "main");
    private static final String[] WINGS = {"wing_up", "wing_mid", "wing_low"};

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart skirt;
    private final ModelPart skirtLow;
    private final ModelPart tail;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart[][] wings = new ModelPart[3][4];

    public EclipseSeraphModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.skirt = body.getChild("skirt");
        this.skirtLow = skirt.getChild("skirt_low");
        this.tail = skirtLow.getChild("tail");
        this.armR = body.getChild("arm_r");
        this.armL = body.getChild("arm_l");
        for (int i = 0; i < WINGS.length; i++) {
            ModelPart r = body.getChild(WINGS[i] + "_r");
            ModelPart l = body.getChild(WINGS[i] + "_l");
            wings[i][0] = r;
            wings[i][1] = r.getChild(WINGS[i] + "_r_tip");
            wings[i][2] = l;
            wings[i][3] = l.getChild(WINGS[i] + "_l_tip");
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-4.0F, -12.0F, -2.5F, 8.0F, 12.0F, 5.0F)
                .texOffs(78, 32).addBox(-4.5F, -12.5F, -3.0F, 9.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(8.0F), 0.0F, 0.0F));
        PartDefinition skirt = body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(32, 18).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 6.0F, 6.0F)
                .texOffs(42, 32).addBox(-5.2F, 0.0F, -3.2F, 10.4F, 1.0F, 6.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(6.0F), 0.0F, 0.0F));
        PartDefinition skirtLow = skirt.addOrReplaceChild("skirt_low", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, rad(8.0F), 0.0F, 0.0F));
        skirtLow.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(26, 32).addBox(-2.5F, 0.0F, -1.5F, 5.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, rad(10.0F), 0.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(80, 18).addBox(-4.0F, -7.5F, -4.0F, 8.0F, 3.0F, 8.0F),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        body.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(108, 32).addBox(-1.8F, 7.0F, -1.8F, 3.6F, 2.0F, 3.6F),
                PartPose.offsetAndRotation(-5.5F, -11.0F, 0.0F, rad(-50.0F), 0.0F, rad(10.0F)));
        PartDefinition wingUpR = body.addOrReplaceChild("wing_up_r", CubeListBuilder.create()
                .texOffs(42, 0).addBox(-0.8F, -13.0F, -0.8F, 1.6F, 14.0F, 1.6F)
                .texOffs(54, 70).addBox(-7.3F, -13.0F, -0.4F, 6.5F, 2.0F, 0.8F)
                .texOffs(26, 61).addBox(-11.2F, -11.0F, -0.4F, 10.4F, 2.0F, 0.8F)
                .texOffs(84, 55).addBox(-12.5F, -9.0F, -0.4F, 11.7F, 2.0F, 0.8F)
                .texOffs(48, 64).addBox(-9.9F, -7.0F, -0.4F, 9.1F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(-2.0F, -9.0F, 2.5F, rad(-25.0F), rad(15.0F), rad(-26.0F)));
        wingUpR.addOrReplaceChild("wing_up_r_tip", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-0.7F, -10.4F, -0.7F, 1.4F, 11.4F, 1.4F)
                .texOffs(0, 58).addBox(-12.4F, -10.4F, -0.4F, 11.7F, 2.0F, 0.8F)
                .texOffs(88, 43).addBox(-15.0F, -8.4F, -0.4F, 14.3F, 2.0F, 0.8F)
                .texOffs(90, 52).addBox(-13.7F, -6.4F, -0.4F, 13.0F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, 0.0F, 0.0F, rad(-20.0F)));
        PartDefinition wingMidR = body.addOrReplaceChild("wing_mid_r", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.8F, -15.0F, -0.8F, 1.6F, 16.0F, 1.6F)
                .texOffs(106, 67).addBox(-8.3F, -15.0F, -0.4F, 7.5F, 2.0F, 0.8F)
                .texOffs(26, 58).addBox(-12.8F, -13.0F, -0.4F, 12.0F, 2.0F, 0.8F)
                .texOffs(96, 49).addBox(-14.3F, -11.0F, -0.4F, 13.5F, 2.0F, 0.8F)
                .texOffs(50, 61).addBox(-11.3F, -9.0F, -0.4F, 10.5F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(-2.0F, -9.0F, 2.5F, rad(-15.0F), rad(20.0F), rad(-68.0F)));
        wingMidR.addOrReplaceChild("wing_mid_r_tip", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-0.7F, -12.0F, -0.7F, 1.4F, 13.0F, 1.4F)
                .texOffs(0, 52).addBox(-14.2F, -12.0F, -0.4F, 13.5F, 2.0F, 0.8F)
                .texOffs(16, 43).addBox(-17.2F, -10.0F, -0.4F, 16.5F, 2.0F, 0.8F)
                .texOffs(0, 49).addBox(-15.7F, -8.0F, -0.4F, 15.0F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.0F, 0.0F, rad(-20.0F)));
        PartDefinition wingLowR = body.addOrReplaceChild("wing_low_r", CubeListBuilder.create()
                .texOffs(8, 18).addBox(-0.8F, -11.0F, -0.8F, 1.6F, 12.0F, 1.6F)
                .texOffs(86, 70).addBox(-6.3F, -11.0F, -0.4F, 5.5F, 2.0F, 0.8F)
                .texOffs(66, 67).addBox(-9.6F, -9.0F, -0.4F, 8.8F, 2.0F, 0.8F)
                .texOffs(70, 64).addBox(-10.7F, -7.0F, -0.4F, 9.9F, 2.0F, 0.8F)
                .texOffs(0, 70).addBox(-8.5F, -5.0F, -0.4F, 7.7F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(-2.0F, -9.0F, 2.5F, rad(-5.0F), rad(25.0F), rad(-112.0F)));
        wingLowR.addOrReplaceChild("wing_low_r_tip", CubeListBuilder.create()
                .texOffs(64, 18).addBox(-0.7F, -8.8F, -0.7F, 1.4F, 9.8F, 1.4F)
                .texOffs(92, 64).addBox(-10.6F, -8.8F, -0.4F, 9.9F, 2.0F, 0.8F)
                .texOffs(0, 55).addBox(-12.8F, -6.8F, -0.4F, 12.1F, 2.0F, 0.8F)
                .texOffs(74, 61).addBox(-11.7F, -4.8F, -0.4F, 11.0F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.0F, 0.0F, rad(-20.0F)));
        body.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(0, 43).addBox(-1.8F, 7.0F, -1.8F, 3.6F, 2.0F, 3.6F),
                PartPose.offsetAndRotation(5.5F, -11.0F, 0.0F, rad(-50.0F), 0.0F, rad(-10.0F)));
        PartDefinition wingUpL = body.addOrReplaceChild("wing_up_l", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-0.8F, -13.0F, -0.8F, 1.6F, 14.0F, 1.6F)
                .texOffs(70, 70).addBox(0.8F, -13.0F, -0.4F, 6.5F, 2.0F, 0.8F)
                .texOffs(98, 61).addBox(0.8F, -11.0F, -0.4F, 10.4F, 2.0F, 0.8F)
                .texOffs(52, 58).addBox(0.8F, -9.0F, -0.4F, 11.7F, 2.0F, 0.8F)
                .texOffs(0, 67).addBox(0.8F, -7.0F, -0.4F, 9.1F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(2.0F, -9.0F, 2.5F, rad(-25.0F), rad(-15.0F), rad(26.0F)));
        wingUpL.addOrReplaceChild("wing_up_l_tip", CubeListBuilder.create()
                .texOffs(16, 18).addBox(-0.7F, -10.4F, -0.7F, 1.4F, 11.4F, 1.4F)
                .texOffs(78, 58).addBox(0.7F, -10.4F, -0.4F, 11.7F, 2.0F, 0.8F)
                .texOffs(32, 49).addBox(0.7F, -8.4F, -0.4F, 14.3F, 2.0F, 0.8F)
                .texOffs(28, 55).addBox(0.7F, -6.4F, -0.4F, 13.0F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, 0.0F, 0.0F, rad(20.0F)));
        PartDefinition wingMidL = body.addOrReplaceChild("wing_mid_l", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-0.8F, -15.0F, -0.8F, 1.6F, 16.0F, 1.6F)
                .texOffs(18, 70).addBox(0.8F, -15.0F, -0.4F, 7.5F, 2.0F, 0.8F)
                .texOffs(0, 61).addBox(0.8F, -13.0F, -0.4F, 12.0F, 2.0F, 0.8F)
                .texOffs(30, 52).addBox(0.8F, -11.0F, -0.4F, 13.5F, 2.0F, 0.8F)
                .texOffs(0, 64).addBox(0.8F, -9.0F, -0.4F, 10.5F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(2.0F, -9.0F, 2.5F, rad(-15.0F), rad(-20.0F), rad(68.0F)));
        wingMidL.addOrReplaceChild("wing_mid_l_tip", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-0.7F, -12.0F, -0.7F, 1.4F, 13.0F, 1.4F)
                .texOffs(60, 52).addBox(0.7F, -12.0F, -0.4F, 13.5F, 2.0F, 0.8F)
                .texOffs(52, 43).addBox(0.7F, -10.0F, -0.4F, 16.5F, 2.0F, 0.8F)
                .texOffs(64, 49).addBox(0.7F, -8.0F, -0.4F, 15.0F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.0F, 0.0F, rad(20.0F)));
        PartDefinition wingLowL = body.addOrReplaceChild("wing_low_l", CubeListBuilder.create()
                .texOffs(24, 18).addBox(-0.8F, -11.0F, -0.8F, 1.6F, 12.0F, 1.6F)
                .texOffs(100, 70).addBox(0.8F, -11.0F, -0.4F, 5.5F, 2.0F, 0.8F)
                .texOffs(86, 67).addBox(0.8F, -9.0F, -0.4F, 8.8F, 2.0F, 0.8F)
                .texOffs(22, 67).addBox(0.8F, -7.0F, -0.4F, 9.9F, 2.0F, 0.8F)
                .texOffs(36, 70).addBox(0.8F, -5.0F, -0.4F, 7.7F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(2.0F, -9.0F, 2.5F, rad(-5.0F), rad(-25.0F), rad(112.0F)));
        wingLowL.addOrReplaceChild("wing_low_l_tip", CubeListBuilder.create()
                .texOffs(72, 18).addBox(-0.7F, -8.8F, -0.7F, 1.4F, 9.8F, 1.4F)
                .texOffs(44, 67).addBox(0.7F, -8.8F, -0.4F, 9.9F, 2.0F, 0.8F)
                .texOffs(56, 55).addBox(0.7F, -6.8F, -0.4F, 12.1F, 2.0F, 0.8F)
                .texOffs(24, 64).addBox(0.7F, -4.8F, -0.4F, 11.0F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.0F, 0.0F, rad(20.0F)));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(EclipseSeraphEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float flap = age * 0.35F + entity.getId();
        for (int i = 0; i < 3; i++) {
            float beat = Mth.sin(flap - i * 0.7F) * (16.0F - i * 3.0F) * Mth.DEG_TO_RAD;
            wings[i][0].zRot -= beat;
            wings[i][1].zRot -= beat * 0.6F;
            wings[i][2].zRot += beat;
            wings[i][3].zRot += beat * 0.6F;
            wings[i][0].yRot += beat * 0.4F;
            wings[i][2].yRot -= beat * 0.4F;
        }
        float sway = Mth.sin(age * 0.08F) * 6.0F * Mth.DEG_TO_RAD;
        skirt.xRot += sway * 0.5F;
        skirtLow.xRot += sway;
        tail.xRot += sway * 1.5F;
        skirtLow.zRot += Mth.cos(age * 0.06F) * 0.08F;
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        float cast = entity.casting() ? 1.0F : 0.0F;
        armR.xRot += -40.0F * Mth.DEG_TO_RAD * cast + Mth.sin(age * 0.1F) * 0.05F;
        armL.xRot += -40.0F * Mth.DEG_TO_RAD * cast + Mth.cos(age * 0.1F) * 0.05F;
        body.xRot += entity.diving() ? 35.0F * Mth.DEG_TO_RAD : 0.0F;
    }
}
