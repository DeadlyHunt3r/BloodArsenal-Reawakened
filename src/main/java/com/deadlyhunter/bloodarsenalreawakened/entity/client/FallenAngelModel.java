package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.FallenAngelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class FallenAngelModel extends HierarchicalModel<FallenAngelEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("fallen_angel"), "main");
    public static final float SCALE = 1.25F;

    private final ModelPart root;
    private final ModelPart hips;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart hair;
    private final ModelPart hairLow;
    private final ModelPart skirtFront;
    private final ModelPart skirtBack;
    private final ModelPart skirtR;
    private final ModelPart skirtL;
    private final ModelPart tabard;
    private final ModelPart thighR;
    private final ModelPart thighL;
    private final ModelPart shinR;
    private final ModelPart shinL;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart forearmR;
    private final ModelPart forearmL;
    private final ModelPart handR;
    private final ModelPart[] wingR;
    private final ModelPart[] wingL;
    private final ModelPart[] lowR;
    private final ModelPart[] lowL;
    private final ModelPart[] wingRoots;
    private float burn;

    public FallenAngelModel(ModelPart root) {
        this.root = root;
        this.hips = root.getChild("hips");
        this.torso = hips.getChild("torso");
        this.head = torso.getChild("head");
        this.hair = head.getChild("hair");
        this.hairLow = hair.getChild("hair_low");
        this.skirtFront = hips.getChild("skirt_front");
        this.skirtBack = hips.getChild("skirt_back");
        this.skirtR = hips.getChild("skirt_r");
        this.skirtL = hips.getChild("skirt_l");
        this.tabard = hips.getChild("tabard");
        this.thighR = hips.getChild("thigh_r");
        this.thighL = hips.getChild("thigh_l");
        this.shinR = thighR.getChild("shin_r");
        this.shinL = thighL.getChild("shin_l");
        this.armR = torso.getChild("arm_r");
        this.armL = torso.getChild("arm_l");
        this.forearmR = armR.getChild("forearm_r");
        this.forearmL = armL.getChild("forearm_l");
        this.handR = forearmR.getChild("hand_r");
        ModelPart wr = torso.getChild("wing_r");
        ModelPart wl = torso.getChild("wing_l");
        ModelPart lr = torso.getChild("wing_low_r");
        ModelPart ll = torso.getChild("wing_low_l");
        this.wingR = new ModelPart[]{wr, wr.getChild("wing_r_mid"), wr.getChild("wing_r_mid").getChild("wing_r_tip")};
        this.wingL = new ModelPart[]{wl, wl.getChild("wing_l_mid"), wl.getChild("wing_l_mid").getChild("wing_l_tip")};
        this.lowR = new ModelPart[]{lr, lr.getChild("wing_low_r_mid")};
        this.lowL = new ModelPart[]{ll, ll.getChild("wing_low_l_mid")};
        this.wingRoots = new ModelPart[]{wr, wl, lr, ll};
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(32, 47).addBox(-4.5F, -2.0F, -2.8F, 9.0F, 4.0F, 5.6F)
                .texOffs(174, 35).addBox(-5.0F, -2.5F, -3.2F, 10.0F, 2.5F, 6.4F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        hips.addOrReplaceChild("skirt_front", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-4.5F, 0.0F, -0.6F, 9.0F, 15.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, rad(-6.0F), 0.0F, 0.0F));
        hips.addOrReplaceChild("tabard", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-2.6F, 0.0F, -0.4F, 5.2F, 17.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -2.4F, -3.7F, rad(-4.0F), 0.0F, 0.0F));
        hips.addOrReplaceChild("skirt_back", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -0.6F, 10.0F, 18.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, rad(8.0F), 0.0F, 0.0F));
        hips.addOrReplaceChild("skirt_r", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-0.6F, 0.0F, -3.0F, 1.2F, 14.0F, 6.0F),
                PartPose.offsetAndRotation(-4.6F, 0.0F, 0.0F, 0.0F, 0.0F, rad(6.0F)));
        PartDefinition thighR = hips.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F)
                .texOffs(108, 35).addBox(-2.8F, 1.0F, -2.8F, 5.6F, 5.0F, 5.6F),
                PartPose.offset(-2.6F, 1.0F, 0.0F));
        PartDefinition shinR = thighR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(28, 20).addBox(-2.2F, 0.0F, -2.2F, 4.4F, 10.0F, 4.4F)
                .texOffs(60, 57).addBox(-2.6F, -1.2F, -3.0F, 5.2F, 3.2F, 2.0F)
                .texOffs(230, 47).addBox(-2.4F, 6.0F, -2.5F, 4.8F, 1.2F, 5.0F),
                PartPose.offset(0.0F, 10.5F, 0.0F));
        shinR.addOrReplaceChild("foot_r", CubeListBuilder.create()
                .texOffs(154, 47).addBox(-2.3F, 0.0F, -3.6F, 4.6F, 2.2F, 6.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        hips.addOrReplaceChild("skirt_l", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-0.6F, 0.0F, -3.0F, 1.2F, 14.0F, 6.0F),
                PartPose.offsetAndRotation(4.6F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-6.0F)));
        PartDefinition thighL = hips.addOrReplaceChild("thigh_l", CubeListBuilder.create()
                .texOffs(164, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F)
                .texOffs(132, 35).addBox(-2.8F, 1.0F, -2.8F, 5.6F, 5.0F, 5.6F),
                PartPose.offset(2.6F, 1.0F, 0.0F));
        PartDefinition shinL = thighL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(48, 20).addBox(-2.2F, 0.0F, -2.2F, 4.4F, 10.0F, 4.4F)
                .texOffs(76, 57).addBox(-2.6F, -1.2F, -3.0F, 5.2F, 3.2F, 2.0F)
                .texOffs(0, 57).addBox(-2.4F, 6.0F, -2.5F, 4.8F, 1.2F, 5.0F),
                PartPose.offset(0.0F, 10.5F, 0.0F));
        shinL.addOrReplaceChild("foot_l", CubeListBuilder.create()
                .texOffs(176, 47).addBox(-2.3F, 0.0F, -3.6F, 4.6F, 2.2F, 6.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(80, 35).addBox(-4.0F, -5.0F, -2.6F, 8.0F, 5.0F, 5.2F)
                .texOffs(108, 0).addBox(-5.5F, -14.0F, -3.2F, 11.0F, 9.0F, 6.4F)
                .texOffs(62, 47).addBox(-3.6F, -16.2F, -3.2F, 7.2F, 2.5F, 6.4F)
                .texOffs(92, 47).addBox(-5.7F, -9.2F, -3.4F, 11.4F, 1.2F, 6.8F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        PartDefinition armR = torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(124, 20).addBox(-3.4F, -2.6F, -3.6F, 6.8F, 5.0F, 7.2F)
                .texOffs(16, 35).addBox(-4.4F, 1.2F, -3.9F, 7.2F, 2.4F, 7.8F)
                .texOffs(208, 35).addBox(-3.6F, -0.4F, -3.8F, 7.2F, 1.2F, 7.6F)
                .texOffs(184, 0).addBox(-2.2F, 0.0F, -2.2F, 4.4F, 11.0F, 4.4F),
                PartPose.offsetAndRotation(-7.0F, -13.0F, 0.0F, 0.0F, 0.0F, rad(4.0F)));
        PartDefinition forearmR = armR.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(68, 20).addBox(-2.1F, 0.0F, -2.1F, 4.2F, 10.0F, 4.2F)
                .texOffs(20, 57).addBox(-2.4F, 6.5F, -2.4F, 4.8F, 1.5F, 4.8F),
                PartPose.offsetAndRotation(0.0F, 10.5F, 0.0F, rad(-10.0F), 0.0F, 0.0F));
        forearmR.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(198, 47).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition armL = torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(154, 20).addBox(-3.4F, -2.6F, -3.6F, 6.8F, 5.0F, 7.2F)
                .texOffs(48, 35).addBox(-3.2F, 1.2F, -3.9F, 7.2F, 2.4F, 7.8F)
                .texOffs(0, 47).addBox(-3.6F, -0.4F, -3.8F, 7.2F, 1.2F, 7.6F)
                .texOffs(204, 0).addBox(-2.2F, 0.0F, -2.2F, 4.4F, 11.0F, 4.4F),
                PartPose.offsetAndRotation(7.0F, -13.0F, 0.0F, 0.0F, 0.0F, rad(-4.0F)));
        PartDefinition forearmL = armL.addOrReplaceChild("forearm_l", CubeListBuilder.create()
                .texOffs(88, 20).addBox(-2.1F, 0.0F, -2.1F, 4.2F, 10.0F, 4.2F)
                .texOffs(40, 57).addBox(-2.4F, 6.5F, -2.4F, 4.8F, 1.5F, 4.8F),
                PartPose.offsetAndRotation(0.0F, 10.5F, 0.0F, rad(-10.0F), 0.0F, 0.0F));
        forearmL.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(214, 47).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F)
                .texOffs(220, 20).addBox(-3.9F, -8.6F, -3.6F, 7.8F, 3.2F, 7.6F)
                .texOffs(130, 47).addBox(-3.9F, -6.0F, 0.0F, 7.8F, 5.0F, 3.9F),
                PartPose.offset(0.0F, -16.0F, 0.0F));
        PartDefinition hair = head.addOrReplaceChild("hair", CubeListBuilder.create()
                .texOffs(184, 20).addBox(-3.6F, 0.0F, -0.8F, 7.2F, 11.0F, 1.6F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 3.6F, rad(12.0F), 0.0F, 0.0F));
        hair.addOrReplaceChild("hair_low", CubeListBuilder.create()
                .texOffs(156, 35).addBox(-3.2F, 0.0F, -0.7F, 6.4F, 9.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, rad(8.0F), 0.0F, 0.0F));
        PartDefinition wingR = torso.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F)
                .texOffs(136, 72).addBox(-5.9F, -13.0F, -0.5F, 5.0F, 3.0F, 1.0F)
                .texOffs(232, 68).addBox(-7.9F, -10.0F, -0.5F, 7.0F, 3.0F, 1.0F)
                .texOffs(0, 72).addBox(-7.9F, -7.0F, -0.5F, 7.0F, 3.0F, 1.0F)
                .texOffs(80, 72).addBox(-6.9F, -4.0F, -0.5F, 6.0F, 3.0F, 1.0F)
                .texOffs(184, 72).addBox(-4.9F, -2.0F, -0.5F, 4.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -12.0F, 3.4F, rad(-20.0F), rad(24.0F), rad(-40.0F)));
        PartDefinition wingRMid = wingR.addOrReplaceChild("wing_r_mid", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 15.0F, 2.0F)
                .texOffs(160, 68).addBox(-8.9F, -14.0F, -0.5F, 8.0F, 3.0F, 1.0F)
                .texOffs(228, 64).addBox(-11.9F, -11.0F, -0.5F, 11.0F, 3.0F, 1.0F)
                .texOffs(64, 64).addBox(-13.9F, -8.0F, -0.5F, 13.0F, 3.0F, 1.0F)
                .texOffs(92, 64).addBox(-13.9F, -5.0F, -0.5F, 13.0F, 3.0F, 1.0F)
                .texOffs(72, 68).addBox(-10.9F, -2.0F, -0.5F, 10.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -13.0F, 0.0F));
        wingRMid.addOrReplaceChild("wing_r_tip", CubeListBuilder.create()
                .texOffs(108, 20).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 13.0F, 2.0F)
                .texOffs(176, 64).addBox(-12.9F, -12.0F, -0.5F, 12.0F, 3.0F, 1.0F)
                .texOffs(168, 57).addBox(-16.9F, -9.0F, -0.5F, 16.0F, 3.0F, 1.0F)
                .texOffs(92, 57).addBox(-18.9F, -6.0F, -0.5F, 18.0F, 3.0F, 1.0F)
                .texOffs(0, 64).addBox(-15.9F, -3.0F, -0.5F, 15.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, rad(-24.0F)));
        PartDefinition wingLowR = torso.addOrReplaceChild("wing_low_r", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 10.0F, 2.0F)
                .texOffs(194, 72).addBox(-4.9F, -9.0F, -0.5F, 4.0F, 3.0F, 1.0F)
                .texOffs(94, 72).addBox(-6.9F, -6.0F, -0.5F, 6.0F, 3.0F, 1.0F)
                .texOffs(148, 72).addBox(-5.9F, -3.0F, -0.5F, 5.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -7.0F, 3.4F, rad(-6.0F), rad(38.0F), rad(-122.0F)));
        wingLowR.addOrReplaceChild("wing_low_r_mid", CubeListBuilder.create()
                .texOffs(204, 20).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(178, 68).addBox(-8.9F, -10.0F, -0.5F, 8.0F, 3.0F, 1.0F)
                .texOffs(0, 68).addBox(-11.9F, -7.0F, -0.5F, 11.0F, 3.0F, 1.0F)
                .texOffs(94, 68).addBox(-10.9F, -4.0F, -0.5F, 10.0F, 3.0F, 1.0F)
                .texOffs(16, 72).addBox(-7.9F, -2.0F, -0.5F, 7.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -9.0F, 0.0F));
        PartDefinition wingL = torso.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(232, 0).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F)
                .texOffs(160, 72).addBox(0.9F, -13.0F, -0.5F, 5.0F, 3.0F, 1.0F)
                .texOffs(32, 72).addBox(0.9F, -10.0F, -0.5F, 7.0F, 3.0F, 1.0F)
                .texOffs(48, 72).addBox(0.9F, -7.0F, -0.5F, 7.0F, 3.0F, 1.0F)
                .texOffs(108, 72).addBox(0.9F, -4.0F, -0.5F, 6.0F, 3.0F, 1.0F)
                .texOffs(204, 72).addBox(0.9F, -2.0F, -0.5F, 4.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -12.0F, 3.4F, rad(-20.0F), rad(-24.0F), rad(40.0F)));
        PartDefinition wingLMid = wingL.addOrReplaceChild("wing_l_mid", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 15.0F, 2.0F)
                .texOffs(196, 68).addBox(0.9F, -14.0F, -0.5F, 8.0F, 3.0F, 1.0F)
                .texOffs(24, 68).addBox(0.9F, -11.0F, -0.5F, 11.0F, 3.0F, 1.0F)
                .texOffs(120, 64).addBox(0.9F, -8.0F, -0.5F, 13.0F, 3.0F, 1.0F)
                .texOffs(148, 64).addBox(0.9F, -5.0F, -0.5F, 13.0F, 3.0F, 1.0F)
                .texOffs(116, 68).addBox(0.9F, -2.0F, -0.5F, 10.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -13.0F, 0.0F));
        wingLMid.addOrReplaceChild("wing_l_tip", CubeListBuilder.create()
                .texOffs(116, 20).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 13.0F, 2.0F)
                .texOffs(202, 64).addBox(0.9F, -12.0F, -0.5F, 12.0F, 3.0F, 1.0F)
                .texOffs(202, 57).addBox(0.9F, -9.0F, -0.5F, 16.0F, 3.0F, 1.0F)
                .texOffs(130, 57).addBox(0.9F, -6.0F, -0.5F, 18.0F, 3.0F, 1.0F)
                .texOffs(32, 64).addBox(0.9F, -3.0F, -0.5F, 15.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, rad(24.0F)));
        PartDefinition wingLowL = torso.addOrReplaceChild("wing_low_l", CubeListBuilder.create()
                .texOffs(8, 35).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 10.0F, 2.0F)
                .texOffs(214, 72).addBox(0.9F, -9.0F, -0.5F, 4.0F, 3.0F, 1.0F)
                .texOffs(122, 72).addBox(0.9F, -6.0F, -0.5F, 6.0F, 3.0F, 1.0F)
                .texOffs(172, 72).addBox(0.9F, -3.0F, -0.5F, 5.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -7.0F, 3.4F, rad(-6.0F), rad(-38.0F), rad(122.0F)));
        wingLowL.addOrReplaceChild("wing_low_l_mid", CubeListBuilder.create()
                .texOffs(212, 20).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(214, 68).addBox(0.9F, -10.0F, -0.5F, 8.0F, 3.0F, 1.0F)
                .texOffs(48, 68).addBox(0.9F, -7.0F, -0.5F, 11.0F, 3.0F, 1.0F)
                .texOffs(138, 68).addBox(0.9F, -4.0F, -0.5F, 10.0F, 3.0F, 1.0F)
                .texOffs(64, 72).addBox(0.9F, -2.0F, -0.5F, 7.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -9.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    private static void turn(ModelPart part, float x, float y, float z) {
        part.xRot += x * Mth.DEG_TO_RAD;
        part.yRot += y * Mth.DEG_TO_RAD;
        part.zRot += z * Mth.DEG_TO_RAD;
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(FallenAngelEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float partial = age - entity.tickCount;
        int action = entity.action();
        float t = entity.actionTime(partial);
        boolean flying = entity.isFlying();
        burn = entity.burn();

        float breath = Mth.sin(age * 0.06F);
        turn(torso, breath * 1.2F, 0.0F, 0.0F);
        turn(head, headPitch, headYaw, 0.0F);
        float wind = flying ? 1.0F : limbAmount;
        turn(hair, 4.0F + Mth.sin(age * 0.08F) * 4.0F + wind * 22.0F, 0.0F, Mth.sin(age * 0.05F) * 3.0F);
        turn(hairLow, 4.0F + Mth.sin(age * 0.08F - 0.8F) * 6.0F + wind * 14.0F, 0.0F, 0.0F);
        turn(skirtFront, -wind * 10.0F + Mth.sin(age * 0.07F) * 3.0F, 0.0F, 0.0F);
        turn(tabard, -wind * 14.0F + Mth.sin(age * 0.07F + 0.5F) * 4.0F, 0.0F, 0.0F);
        turn(skirtBack, wind * 16.0F + Mth.sin(age * 0.07F + 1.0F) * 3.0F, 0.0F, 0.0F);
        turn(skirtR, 0.0F, 0.0F, Mth.sin(age * 0.06F) * 3.0F - wind * 4.0F);
        turn(skirtL, 0.0F, 0.0F, -Mth.sin(age * 0.06F) * 3.0F + wind * 4.0F);

        float spread;
        float flap;
        if (flying) {
            turn(thighR, 14.0F + Mth.sin(age * 0.1F) * 4.0F, 0.0F, 0.0F);
            turn(thighL, 6.0F + Mth.sin(age * 0.1F + 1.0F) * 4.0F, 0.0F, 0.0F);
            turn(shinR, 22.0F, 0.0F, 0.0F);
            turn(shinL, 12.0F, 0.0F, 0.0F);
            turn(armR, 0.0F, 0.0F, 18.0F + Mth.sin(age * 0.1F) * 4.0F);
            turn(armL, 0.0F, 0.0F, -18.0F - Mth.sin(age * 0.1F) * 4.0F);
            spread = 1.0F;
            flap = Mth.sin(age * 0.3F) * 24.0F;
        } else {
            float swing = Mth.cos(limbSwing * 0.6662F) * 55.0F * limbAmount;
            turn(thighR, swing, 0.0F, 0.0F);
            turn(thighL, -swing, 0.0F, 0.0F);
            turn(shinR, Math.max(0.0F, -swing) * 0.8F, 0.0F, 0.0F);
            turn(shinL, Math.max(0.0F, swing) * 0.8F, 0.0F, 0.0F);
            turn(armR, -swing * 0.5F, 0.0F, 6.0F);
            turn(armL, swing * 0.5F, 0.0F, -6.0F);
            spread = 0.15F;
            flap = Mth.sin(age * 0.05F) * 3.0F;
        }

        if (this.attackTime > 0.0F) {
            float s = Mth.sin(this.attackTime * Mth.PI);
            turn(armR, -120.0F * s, 0.0F, -30.0F * s);
            turn(torso, 0.0F, -20.0F * s, 0.0F);
        }

        float kneel = 0.0F;
        switch (action) {
            case FallenAngelEntity.SMITE -> {
                float k = t < 8.0F ? smooth(t / 8.0F) : 1.0F - smooth((t - 8.0F) / 10.0F);
                turn(armR, -165.0F * k, 0.0F, -10.0F * k);
                turn(head, -15.0F * k, 0.0F, 0.0F);
            }
            case FallenAngelEntity.THROW -> {
                float k = smooth(t / 6.0F);
                float s = smooth((t - 6.0F) / 4.0F);
                turn(armR, Mth.lerp(s, -120.0F * k, -40.0F), 0.0F, Mth.lerp(s, 40.0F * k, -30.0F));
                turn(torso, 0.0F, Mth.lerp(s, 25.0F * k, -20.0F), 0.0F);
            }
            case FallenAngelEntity.SWEEP -> {
                float w = FallenAngelEntity.SWEEP_WINDUP;
                float k = smooth(t / w);
                float s = smooth((t - w) / 4.0F);
                float r = 1.0F - smooth((t - w - 4.0F) / 8.0F);
                turn(armR, Mth.lerp(s, -135.0F * k, -80.0F) * r, 0.0F, Mth.lerp(s, 55.0F * k, -75.0F) * r);
                turn(forearmR, Mth.lerp(s, -30.0F * k, 0.0F) * r, 0.0F, 0.0F);
                turn(torso, 6.0F * k * r, Mth.lerp(s, 28.0F * k, -38.0F) * r, 0.0F);
                turn(armL, 0.0F, 0.0F, -30.0F * k * r);
                spread = Math.max(spread, 0.6F * k * r);
            }
            case FallenAngelEntity.LUNGE -> {
                float w = FallenAngelEntity.LUNGE_WINDUP;
                float k = smooth(t / w);
                float d = smooth((t - w) / 3.0F);
                float r = 1.0F - smooth((t - w - FallenAngelEntity.LUNGE_DASH) / 8.0F);
                turn(torso, (18.0F * k + 10.0F * d) * r, 0.0F, 0.0F);
                turn(thighR, (-30.0F * k + 20.0F * d) * r, 0.0F, 0.0F);
                turn(thighL, (20.0F * k - 45.0F * d) * r, 0.0F, 0.0F);
                turn(shinR, 40.0F * k * r, 0.0F, 0.0F);
                turn(armR, Mth.lerp(d, 35.0F * k, -95.0F) * r, 0.0F, 0.0F);
                spread = Math.max(spread, 0.9F * d * r);
            }
            case FallenAngelEntity.BURST -> {
                float k = smooth(t / FallenAngelEntity.BURST_WINDUP);
                turn(armR, -70.0F * k, 0.0F, -45.0F * k);
                turn(armL, -70.0F * k, 0.0F, 45.0F * k);
                turn(torso, 10.0F * k, 0.0F, 0.0F);
                spread = Math.max(spread, -0.3F);
            }
            case FallenAngelEntity.FLASH -> {
                float k = smooth(t / 10.0F);
                turn(armR, -170.0F * k, 0.0F, 22.0F * k);
                turn(armL, -170.0F * k, 0.0F, -22.0F * k);
                turn(head, -28.0F * k, 0.0F, 0.0F);
                turn(torso, -8.0F * k, 0.0F, 0.0F);
                spread = Math.max(spread, 1.35F * k);
            }
            case FallenAngelEntity.FALL -> {
                if (t < FallenAngelEntity.FALL_PLUNGE) {
                    float k = smooth(t / 8.0F);
                    turn(head, -38.0F * k, 0.0F, 0.0F);
                    turn(armR, -20.0F * k, 0.0F, 70.0F * k + Mth.sin(age * 0.9F) * 10.0F);
                    turn(armL, -20.0F * k, 0.0F, -70.0F * k - Mth.sin(age * 0.9F) * 10.0F);
                    spread = 1.2F;
                    flap = Mth.sin(age * 0.9F) * 40.0F;
                } else if (t < FallenAngelEntity.FALL_PLUNGE + 12.0F) {
                    turn(armR, -150.0F, 0.0F, 20.0F);
                    turn(armL, -150.0F, 0.0F, -20.0F);
                    turn(thighR, -30.0F, 0.0F, 0.0F);
                    turn(shinR, 50.0F, 0.0F, 0.0F);
                    spread = 1.4F;
                    flap = 0.0F;
                } else {
                    float rise = smooth((t - FallenAngelEntity.FALL_TICKS + 10.0F) / 10.0F);
                    kneel = 1.0F - rise;
                    spread = -0.4F;
                }
            }
            case FallenAngelEntity.STUN -> {
                kneel = smooth(t / 8.0F);
                turn(head, 30.0F * kneel, 0.0F, 0.0F);
                spread = -0.7F;
            }
            case FallenAngelEntity.DESCEND -> {
                turn(armR, -10.0F, 0.0F, 55.0F);
                turn(armL, -10.0F, 0.0F, -55.0F);
                turn(head, -12.0F, 0.0F, 0.0F);
                spread = 1.25F;
            }
            case FallenAngelEntity.DEATH -> {
                kneel = smooth(t / 20.0F);
                float slump = smooth((t - 30.0F) / 40.0F);
                turn(head, 45.0F * slump, 0.0F, 0.0F);
                turn(torso, 15.0F * slump, 0.0F, 0.0F);
                spread = -0.6F - 0.6F * slump;
                flap = 0.0F;
            }
            default -> {
            }
        }

        if (kneel > 0.0F) {
            hips.y += 10.5F * kneel;
            turn(thighR, 0.0F, 0.0F, 0.0F);
            turn(shinR, 92.0F * kneel, 0.0F, 0.0F);
            turn(thighL, -88.0F * kneel, 0.0F, -6.0F * kneel);
            turn(shinL, 88.0F * kneel, 0.0F, 0.0F);
            turn(torso, 16.0F * kneel, 0.0F, 0.0F);
            turn(head, 14.0F * kneel, 0.0F, 0.0F);
            turn(armR, -38.0F * kneel, 0.0F, 8.0F * kneel);
            turn(forearmR, -50.0F * kneel, 0.0F, 0.0F);
            turn(armL, -30.0F * kneel, 0.0F, -10.0F * kneel);
            turn(forearmL, -40.0F * kneel, 0.0F, 0.0F);
            turn(skirtFront, -20.0F * kneel, 0.0F, 0.0F);
            turn(tabard, -30.0F * kneel, 0.0F, 0.0F);
        }

        wings(wingR, -1.0F, spread, flap, 1.0F);
        wings(wingL, 1.0F, spread, flap, 1.0F);
        wings(lowR, -1.0F, spread, flap * 0.7F, 0.7F);
        wings(lowL, 1.0F, spread, flap * 0.7F, 0.7F);
    }

    private static void wings(ModelPart[] parts, float side, float spread, float flap, float scale) {
        float fold = 1.0F - Mth.clamp(spread, -1.0F, 1.5F);
        turn(parts[0], -6.0F * fold, side * 22.0F * fold, side * (-32.0F * fold * scale + flap * scale));
        for (int i = 1; i < parts.length; i++) {
            turn(parts[i], 0.0F, 0.0F, side * (-20.0F * fold * scale + flap * 0.4F * scale));
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        for (ModelPart wing : wingRoots) wing.visible = false;
        root.render(pose, consumer, light, overlay, r, g, b, a);
        for (ModelPart wing : wingRoots) wing.visible = true;
        float k = 1.0F - 0.78F * burn;
        renderWings(pose, consumer, light, overlay, r * k, g * k * 0.95F, b * k * 0.9F, a);
    }

    public void renderWings(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        pose.pushPose();
        root.translateAndRotate(pose);
        hips.translateAndRotate(pose);
        torso.translateAndRotate(pose);
        for (ModelPart wing : wingRoots) wing.render(pose, consumer, light, overlay, r, g, b, a);
        pose.popPose();
    }

    public void toHead(PoseStack pose) {
        root.translateAndRotate(pose);
        hips.translateAndRotate(pose);
        torso.translateAndRotate(pose);
        head.translateAndRotate(pose);
    }

    public void toRightHand(PoseStack pose) {
        root.translateAndRotate(pose);
        hips.translateAndRotate(pose);
        torso.translateAndRotate(pose);
        armR.translateAndRotate(pose);
        forearmR.translateAndRotate(pose);
        handR.translateAndRotate(pose);
    }
}
