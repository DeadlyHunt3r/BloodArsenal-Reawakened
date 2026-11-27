package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.RisenDevilEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class RisenDevilModel extends HierarchicalModel<RisenDevilEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("risen_devil"), "main");
    public static final float SCALE = 1.25F;

    private final ModelPart root;
    private final ModelPart hips;
    private final ModelPart torso;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart loinFront;
    private final ModelPart loinBack;
    private final ModelPart[] tail;
    private final ModelPart thighR;
    private final ModelPart thighL;
    private final ModelPart shinR;
    private final ModelPart shinL;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart forearmR;
    private final ModelPart forearmL;
    private final ModelPart handR;
    private final ModelPart[] clawsR = new ModelPart[4];
    private final ModelPart[] clawsL = new ModelPart[4];
    private final ModelPart[] wingR;
    private final ModelPart[] wingL;

    public RisenDevilModel(ModelPart root) {
        this.root = root;
        this.hips = root.getChild("hips");
        this.torso = hips.getChild("torso");
        this.neck = torso.getChild("neck");
        this.head = neck.getChild("head");
        this.jaw = head.getChild("jaw");
        this.loinFront = hips.getChild("loin_front");
        this.loinBack = hips.getChild("loin_back");
        ModelPart t1 = hips.getChild("tail");
        ModelPart t2 = t1.getChild("tail_2");
        ModelPart t3 = t2.getChild("tail_3");
        this.tail = new ModelPart[]{t1, t2, t3};
        this.thighR = hips.getChild("thigh_r");
        this.thighL = hips.getChild("thigh_l");
        this.shinR = thighR.getChild("shin_r");
        this.shinL = thighL.getChild("shin_l");
        this.armR = torso.getChild("arm_r");
        this.armL = torso.getChild("arm_l");
        this.forearmR = armR.getChild("forearm_r");
        this.forearmL = armL.getChild("forearm_l");
        this.handR = forearmR.getChild("hand_r");
        ModelPart handL = forearmL.getChild("hand_l");
        for (int i = 0; i < 4; i++) {
            clawsR[i] = handR.getChild("claw_r" + i);
            clawsL[i] = handL.getChild("claw_l" + i);
        }
        ModelPart wr = torso.getChild("wing_r");
        ModelPart wl = torso.getChild("wing_l");
        this.wingR = new ModelPart[]{wr, wr.getChild("wing_r_mid"), wr.getChild("wing_r_mid").getChild("wing_r_tip")};
        this.wingL = new ModelPart[]{wl, wl.getChild("wing_l_mid"), wl.getChild("wing_l_mid").getChild("wing_l_tip")};
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(46, 38).addBox(-6.0F, -3.0F, -3.5F, 12.0F, 5.0F, 7.0F)
                .texOffs(188, 38).addBox(-6.4F, -3.6F, -3.9F, 12.8F, 2.2F, 7.8F),
                PartPose.offset(0.0F, -2.0F, 1.0F));
        hips.addOrReplaceChild("loin_front", CubeListBuilder.create()
                .texOffs(140, 38).addBox(-3.5F, 0.0F, -0.5F, 7.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -3.6F, rad(-5.0F), 0.0F, 0.0F));
        hips.addOrReplaceChild("loin_back", CubeListBuilder.create()
                .texOffs(92, 52).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 10.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 3.6F, rad(8.0F), 0.0F, 0.0F));
        PartDefinition thighR = hips.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(8, 21).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(90, 63).addBox(-3.3F, 1.0F, -3.4F, 6.6F, 4.0F, 2.2F),
                PartPose.offsetAndRotation(-4.0F, 1.0F, 0.0F, rad(-28.0F), 0.0F, rad(6.0F)));
        PartDefinition shinR = thighR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(200, 21).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, rad(62.0F), 0.0F, 0.0F));
        PartDefinition metaR = shinR.addOrReplaceChild("meta_r", CubeListBuilder.create()
                .texOffs(156, 38).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, rad(-48.0F), 0.0F, 0.0F));
        metaR.addOrReplaceChild("hoof_r", CubeListBuilder.create()
                .texOffs(0, 63).addBox(-2.6F, 0.0F, -3.2F, 5.2F, 2.6F, 5.4F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, rad(14.0F), 0.0F, 0.0F));
        PartDefinition thighL = hips.addOrReplaceChild("thigh_l", CubeListBuilder.create()
                .texOffs(32, 21).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(110, 63).addBox(-3.3F, 1.0F, -3.4F, 6.6F, 4.0F, 2.2F),
                PartPose.offsetAndRotation(4.0F, 1.0F, 0.0F, rad(-28.0F), 0.0F, rad(-6.0F)));
        PartDefinition shinL = thighL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(220, 21).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, rad(62.0F), 0.0F, 0.0F));
        PartDefinition metaL = shinL.addOrReplaceChild("meta_l", CubeListBuilder.create()
                .texOffs(172, 38).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, rad(-48.0F), 0.0F, 0.0F));
        metaL.addOrReplaceChild("hoof_l", CubeListBuilder.create()
                .texOffs(24, 63).addBox(-2.6F, 0.0F, -3.2F, 5.2F, 2.6F, 5.4F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, rad(14.0F), 0.0F, 0.0F));
        PartDefinition tail = hips.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(110, 52).addBox(-1.8F, 0.0F, -1.8F, 3.6F, 7.0F, 3.6F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 3.5F, rad(55.0F), 0.0F, 0.0F));
        PartDefinition tail2 = tail.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(238, 52).addBox(-1.4F, 0.0F, -1.4F, 2.8F, 7.0F, 2.8F),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, rad(15.0F), 0.0F, 0.0F));
        PartDefinition tail3 = tail2.addOrReplaceChild("tail_3", CubeListBuilder.create()
                .texOffs(82, 63).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, rad(15.0F), 0.0F, 0.0F));
        tail3.addOrReplaceChild("tail_blade", CubeListBuilder.create()
                .texOffs(72, 63).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F),
                PartPose.offset(0.0F, 5.5F, 0.0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(14, 38).addBox(-5.0F, -7.0F, -3.0F, 10.0F, 7.0F, 6.0F)
                .texOffs(52, 0).addBox(-8.0F, -17.0F, -4.5F, 16.0F, 10.0F, 9.0F)
                .texOffs(40, 72).addBox(-1.0F, -16.0F, 4.2F, 2.0F, 3.0F, 2.0F)
                .texOffs(48, 72).addBox(-1.0F, -12.0F, 4.2F, 2.0F, 3.0F, 2.0F)
                .texOffs(56, 72).addBox(-1.0F, -8.0F, 3.2F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, rad(14.0F), 0.0F, 0.0F));
        PartDefinition neck = torso.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(68, 52).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -17.0F, -1.5F, rad(-10.0F), 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(168, 21).addBox(-4.0F, -7.0F, -5.0F, 8.0F, 7.0F, 8.0F)
                .texOffs(130, 63).addBox(-2.5F, -3.5F, -7.5F, 5.0F, 3.5F, 3.0F)
                .texOffs(0, 52).addBox(-4.4F, -7.6F, -5.4F, 8.8F, 1.6F, 8.8F),
                PartPose.offsetAndRotation(0.0F, -3.5F, -0.5F, rad(-8.0F), 0.0F, 0.0F));
        head.addOrReplaceChild("spike_0", CubeListBuilder.create()
                .texOffs(194, 63).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(-3.2F, -7.6F, -4.6F, rad(-12.0F), 0.0F, rad(9.6F)));
        head.addOrReplaceChild("spike_1", CubeListBuilder.create()
                .texOffs(170, 63).addBox(-0.6F, -5.0F, -0.6F, 1.2F, 5.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -7.6F, -5.4F, rad(-12.0F), 0.0F, 0.0F));
        head.addOrReplaceChild("spike_2", CubeListBuilder.create()
                .texOffs(202, 63).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(3.2F, -7.6F, -4.6F, rad(-12.0F), 0.0F, rad(-9.6F)));
        head.addOrReplaceChild("spike_3", CubeListBuilder.create()
                .texOffs(210, 63).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(-4.0F, -7.6F, 0.0F, 0.0F, 0.0F, rad(12.0F)));
        head.addOrReplaceChild("spike_4", CubeListBuilder.create()
                .texOffs(218, 63).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(4.0F, -7.6F, 0.0F, 0.0F, 0.0F, rad(-12.0F)));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(36, 52).addBox(-3.6F, 0.0F, -8.0F, 7.2F, 2.5F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 1.0F));
        PartDefinition hornR = head.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(126, 52).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.5F, 4.0F),
                PartPose.offsetAndRotation(-3.6F, -6.0F, -1.5F, rad(-10.0F), 0.0F, rad(-62.0F)));
        PartDefinition hornR2 = hornR.addOrReplaceChild("horn_r_2", CubeListBuilder.create()
                .texOffs(142, 52).addBox(-1.6F, -6.0F, -1.6F, 3.2F, 6.3F, 3.2F),
                PartPose.offsetAndRotation(0.0F, -5.8F, 0.0F, rad(-30.0F), 0.0F, rad(35.0F)));
        PartDefinition hornR3 = hornR2.addOrReplaceChild("horn_r_3", CubeListBuilder.create()
                .texOffs(48, 63).addBox(-1.15F, -5.5F, -1.15F, 2.3F, 5.8F, 2.3F),
                PartPose.offsetAndRotation(0.0F, -5.8F, 0.0F, rad(-35.0F), 0.0F, rad(25.0F)));
        hornR3.addOrReplaceChild("horn_r_4", CubeListBuilder.create()
                .texOffs(178, 63).addBox(-0.6F, -4.5F, -0.6F, 1.2F, 4.7F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -5.3F, 0.0F, rad(-30.0F), 0.0F, rad(10.0F)));
        PartDefinition armR = torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 13.0F, 6.0F)
                .texOffs(96, 21).addBox(-4.4F, -4.2F, -4.2F, 8.8F, 5.4F, 8.4F)
                .texOffs(146, 63).addBox(-2.0F, -7.5F, -1.0F, 2.5F, 3.6F, 2.5F),
                PartPose.offsetAndRotation(-10.0F, -15.0F, 0.0F, rad(-8.0F), 0.0F, rad(10.0F)));
        PartDefinition forearmR = armR.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(194, 0).addBox(-2.8F, 0.0F, -2.8F, 5.6F, 12.0F, 5.6F)
                .texOffs(84, 38).addBox(-3.2F, 5.0F, -3.2F, 6.4F, 5.0F, 6.4F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, rad(-22.0F), 0.0F, 0.0F));
        PartDefinition handR = forearmR.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(190, 52).addBox(-3.0F, 0.0F, -2.6F, 6.0F, 4.0F, 5.2F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition clawR0 = handR.addOrReplaceChild("claw_r0", CubeListBuilder.create()
                .texOffs(226, 63).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(-2.1F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawR0.addOrReplaceChild("claw_r0_tip", CubeListBuilder.create()
                .texOffs(80, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition clawR1 = handR.addOrReplaceChild("claw_r1", CubeListBuilder.create()
                .texOffs(234, 63).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(-0.7F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawR1.addOrReplaceChild("claw_r1_tip", CubeListBuilder.create()
                .texOffs(84, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition clawR2 = handR.addOrReplaceChild("claw_r2", CubeListBuilder.create()
                .texOffs(242, 63).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(0.7F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawR2.addOrReplaceChild("claw_r2_tip", CubeListBuilder.create()
                .texOffs(88, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition clawR3 = handR.addOrReplaceChild("claw_r3", CubeListBuilder.create()
                .texOffs(0, 72).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(2.1F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawR3.addOrReplaceChild("claw_r3_tip", CubeListBuilder.create()
                .texOffs(92, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition wingR = torso.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(56, 21).addBox(-1.2F, -12.0F, -1.2F, 2.4F, 13.0F, 2.4F)
                .texOffs(240, 21).addBox(-7.0F, -12.0F, -0.4F, 6.0F, 13.0F, 0.8F),
                PartPose.offsetAndRotation(-4.5F, -14.0F, 4.2F, rad(-24.0F), rad(28.0F), rad(-48.0F)));
        PartDefinition wingRMid = wingR.addOrReplaceChild("wing_r_mid", CubeListBuilder.create()
                .texOffs(242, 0).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 15.0F, 2.0F)
                .texOffs(150, 0).addBox(-11.0F, -14.0F, -0.4F, 10.0F, 18.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, rad(-30.0F)));
        wingRMid.addOrReplaceChild("wing_r_tip", CubeListBuilder.create()
                .texOffs(80, 21).addBox(-0.8F, -13.0F, -0.8F, 1.6F, 14.0F, 1.6F)
                .texOffs(64, 72).addBox(-0.6F, -15.0F, -0.6F, 1.2F, 2.5F, 1.2F)
                .texOffs(0, 0).addBox(-13.0F, -13.0F, -0.4F, 12.0F, 20.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, rad(-32.0F)));
        PartDefinition hornL = head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(158, 52).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.5F, 4.0F),
                PartPose.offsetAndRotation(3.6F, -6.0F, -1.5F, rad(-10.0F), 0.0F, rad(62.0F)));
        PartDefinition hornL2 = hornL.addOrReplaceChild("horn_l_2", CubeListBuilder.create()
                .texOffs(174, 52).addBox(-1.6F, -6.0F, -1.6F, 3.2F, 6.3F, 3.2F),
                PartPose.offsetAndRotation(0.0F, -5.8F, 0.0F, rad(-30.0F), 0.0F, rad(-35.0F)));
        PartDefinition hornL3 = hornL2.addOrReplaceChild("horn_l_3", CubeListBuilder.create()
                .texOffs(60, 63).addBox(-1.15F, -5.5F, -1.15F, 2.3F, 5.8F, 2.3F),
                PartPose.offsetAndRotation(0.0F, -5.8F, 0.0F, rad(-35.0F), 0.0F, rad(-25.0F)));
        hornL3.addOrReplaceChild("horn_l_4", CubeListBuilder.create()
                .texOffs(186, 63).addBox(-0.6F, -4.5F, -0.6F, 1.2F, 4.7F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -5.3F, 0.0F, rad(-30.0F), 0.0F, rad(-10.0F)));
        PartDefinition armL = torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(126, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 13.0F, 6.0F)
                .texOffs(132, 21).addBox(-4.4F, -4.2F, -4.2F, 8.8F, 5.4F, 8.4F)
                .texOffs(158, 63).addBox(-0.5F, -7.5F, -1.0F, 2.5F, 3.6F, 2.5F),
                PartPose.offsetAndRotation(10.0F, -15.0F, 0.0F, rad(-8.0F), 0.0F, rad(-10.0F)));
        PartDefinition forearmL = armL.addOrReplaceChild("forearm_l", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-2.8F, 0.0F, -2.8F, 5.6F, 12.0F, 5.6F)
                .texOffs(112, 38).addBox(-3.2F, 5.0F, -3.2F, 6.4F, 5.0F, 6.4F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, rad(-22.0F), 0.0F, 0.0F));
        PartDefinition handL = forearmL.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(214, 52).addBox(-3.0F, 0.0F, -2.6F, 6.0F, 4.0F, 5.2F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition clawL0 = handL.addOrReplaceChild("claw_l0", CubeListBuilder.create()
                .texOffs(8, 72).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(-2.1F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawL0.addOrReplaceChild("claw_l0_tip", CubeListBuilder.create()
                .texOffs(96, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition clawL1 = handL.addOrReplaceChild("claw_l1", CubeListBuilder.create()
                .texOffs(16, 72).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(-0.7F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawL1.addOrReplaceChild("claw_l1_tip", CubeListBuilder.create()
                .texOffs(100, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition clawL2 = handL.addOrReplaceChild("claw_l2", CubeListBuilder.create()
                .texOffs(24, 72).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(0.7F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawL2.addOrReplaceChild("claw_l2_tip", CubeListBuilder.create()
                .texOffs(104, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition clawL3 = handL.addOrReplaceChild("claw_l3", CubeListBuilder.create()
                .texOffs(32, 72).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.5F, 1.2F),
                PartPose.offsetAndRotation(2.1F, 3.6F, -1.6F, rad(-25.0F), 0.0F, 0.0F));
        clawL3.addOrReplaceChild("claw_l3_tip", CubeListBuilder.create()
                .texOffs(108, 72).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.4F, 0.0F, rad(-35.0F), 0.0F, 0.0F));
        PartDefinition wingL = torso.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(68, 21).addBox(-1.2F, -12.0F, -1.2F, 2.4F, 13.0F, 2.4F)
                .texOffs(0, 38).addBox(1.0F, -12.0F, -0.4F, 6.0F, 13.0F, 0.8F),
                PartPose.offsetAndRotation(4.5F, -14.0F, 4.2F, rad(-24.0F), rad(-28.0F), rad(48.0F)));
        PartDefinition wingLMid = wingL.addOrReplaceChild("wing_l_mid", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 15.0F, 2.0F)
                .texOffs(172, 0).addBox(1.0F, -14.0F, -0.4F, 10.0F, 18.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, rad(30.0F)));
        wingLMid.addOrReplaceChild("wing_l_tip", CubeListBuilder.create()
                .texOffs(88, 21).addBox(-0.8F, -13.0F, -0.8F, 1.6F, 14.0F, 1.6F)
                .texOffs(72, 72).addBox(-0.6F, -15.0F, -0.6F, 1.2F, 2.5F, 1.2F)
                .texOffs(26, 0).addBox(1.0F, -13.0F, -0.4F, 12.0F, 20.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, rad(32.0F)));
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
    public void setupAnim(RisenDevilEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float partial = age - entity.tickCount;
        int action = entity.action();
        float t = entity.actionTime(partial);
        boolean flying = entity.isFlying();
        boolean wings = entity.wings();
        wingR[0].visible = wings;
        wingL[0].visible = wings;

        float breath = Mth.sin(age * 0.07F);
        turn(torso, breath * 1.8F, 0.0F, 0.0F);
        turn(neck, -breath * 0.8F, 0.0F, 0.0F);
        turn(head, headPitch, headYaw, 0.0F);
        turn(jaw, 4.0F + Mth.sin(age * 0.11F) * 3.0F, 0.0F, 0.0F);
        for (int i = 0; i < tail.length; i++) {
            turn(tail[i], Mth.sin(age * 0.07F - i * 0.6F) * 5.0F, Mth.sin(age * 0.09F - i * 0.7F) * 14.0F, 0.0F);
        }
        turn(loinFront, -limbAmount * 12.0F + Mth.sin(age * 0.08F) * 3.0F, 0.0F, 0.0F);
        turn(loinBack, limbAmount * 14.0F + Mth.sin(age * 0.08F + 1.0F) * 3.0F, 0.0F, 0.0F);
        for (int i = 0; i < 4; i++) {
            float twitch = Mth.sin(age * 0.2F + i) * 6.0F;
            turn(clawsR[i], twitch, 0.0F, 0.0F);
            turn(clawsL[i], -twitch, 0.0F, 0.0F);
        }

        float flap;
        float spread;
        if (flying) {
            turn(thighR, 26.0F + Mth.sin(age * 0.12F) * 5.0F, 0.0F, 0.0F);
            turn(thighL, 18.0F + Mth.sin(age * 0.12F + 1.0F) * 5.0F, 0.0F, 0.0F);
            turn(armR, -10.0F, 0.0F, 16.0F);
            turn(armL, -10.0F, 0.0F, -16.0F);
            flap = Mth.sin(age * 0.24F) * 32.0F;
            spread = 1.0F;
        } else {
            float swing = Mth.cos(limbSwing * 0.6662F) * 38.0F * limbAmount;
            turn(thighR, swing, 0.0F, 0.0F);
            turn(thighL, -swing, 0.0F, 0.0F);
            turn(shinR, -Math.max(0.0F, swing) * 0.4F, 0.0F, 0.0F);
            turn(shinL, -Math.max(0.0F, -swing) * 0.4F, 0.0F, 0.0F);
            turn(armR, -swing * 0.6F, 0.0F, 4.0F);
            turn(armL, swing * 0.6F, 0.0F, -4.0F);
            turn(torso, 0.0F, swing * 0.15F, 0.0F);
            flap = Mth.sin(age * 0.05F) * 4.0F;
            spread = 0.2F;
        }

        if (this.attackTime > 0.0F) {
            float s = Mth.sin(this.attackTime * Mth.PI);
            turn(armR, -110.0F * s, 0.0F, -35.0F * s);
            turn(torso, 6.0F * s, -24.0F * s, 0.0F);
        }

        float slump = 0.0F;
        switch (action) {
            case RisenDevilEntity.RISE -> {
                turn(armR, -165.0F, 0.0F, 25.0F + Mth.sin(age * 0.3F) * 6.0F);
                turn(armL, -165.0F, 0.0F, -25.0F - Mth.sin(age * 0.3F) * 6.0F);
                turn(head, -30.0F, 0.0F, 0.0F);
                turn(jaw, 24.0F, 0.0F, 0.0F);
                spread = 1.2F;
            }
            case RisenDevilEntity.SLAM -> {
                float w = RisenDevilEntity.SLAM_WINDUP;
                float k = smooth(t / (w - 4.0F));
                float s = smooth((t - w + 4.0F) / 4.0F);
                turn(armR, Mth.lerp(s, -170.0F * k, -40.0F), 0.0F, 18.0F * (1.0F - s));
                turn(armL, Mth.lerp(s, -170.0F * k, -40.0F), 0.0F, -18.0F * (1.0F - s));
                turn(torso, Mth.lerp(s, -16.0F * k, 28.0F), 0.0F, 0.0F);
                turn(jaw, 20.0F * k, 0.0F, 0.0F);
            }
            case RisenDevilEntity.NOVA -> {
                float k = smooth(t / RisenDevilEntity.NOVA_WINDUP);
                float cross = k < 0.75F ? k / 0.75F : 1.0F - (k - 0.75F) / 0.25F;
                turn(armR, -80.0F * cross, 0.0F, -50.0F * cross + 80.0F * Math.max(0.0F, k - 0.75F) * 4.0F);
                turn(armL, -80.0F * cross, 0.0F, 50.0F * cross - 80.0F * Math.max(0.0F, k - 0.75F) * 4.0F);
                turn(torso, 18.0F * cross - 14.0F * Math.max(0.0F, k - 0.75F) * 4.0F, 0.0F, 0.0F);
                turn(head, -25.0F * k, 0.0F, 0.0F);
                turn(jaw, 28.0F * k, 0.0F, 0.0F);
            }
            case RisenDevilEntity.TIDE -> {
                float k = smooth(t / RisenDevilEntity.TIDE_WINDUP);
                float push = smooth((t - RisenDevilEntity.TIDE_WINDUP) / 6.0F);
                turn(armR, Mth.lerp(push, -150.0F * k, -85.0F), 0.0F, Mth.lerp(push, 35.0F * k, 10.0F));
                turn(armL, Mth.lerp(push, -150.0F * k, -85.0F), 0.0F, Mth.lerp(push, -35.0F * k, -10.0F));
                turn(head, -20.0F * k * (1.0F - push), 0.0F, 0.0F);
                turn(jaw, 22.0F * k, 0.0F, 0.0F);
            }
            case RisenDevilEntity.CHAIN, RisenDevilEntity.CAST -> {
                float k = t < 5.0F ? smooth(t / 5.0F) : 1.0F - smooth((t - 5.0F) / 11.0F);
                turn(armR, -95.0F * k, 0.0F, -10.0F * k);
                turn(torso, 0.0F, -18.0F * k, 0.0F);
                turn(jaw, 14.0F * k, 0.0F, 0.0F);
            }
            case RisenDevilEntity.TEAR -> {
                if (t < RisenDevilEntity.TEAR_RIP - 10.0F) {
                    float k = smooth(t / 12.0F);
                    turn(armR, -165.0F * k, -30.0F * k, 30.0F * k);
                    turn(armL, -165.0F * k, 30.0F * k, -30.0F * k);
                    turn(forearmR, -50.0F * k, 0.0F, 0.0F);
                    turn(forearmL, -50.0F * k, 0.0F, 0.0F);
                    turn(torso, 10.0F * k + Mth.sin(age * 1.4F) * 2.0F, 0.0F, 0.0F);
                    turn(jaw, 18.0F * k, 0.0F, 0.0F);
                    flap = Mth.sin(age * 1.6F) * 10.0F;
                    spread = 0.6F;
                } else if (t < RisenDevilEntity.TEAR_RIP) {
                    float k = smooth((t - RisenDevilEntity.TEAR_RIP + 10.0F) / 10.0F);
                    turn(armR, Mth.lerp(k, -165.0F, -40.0F), 0.0F, Mth.lerp(k, 30.0F, 75.0F));
                    turn(armL, Mth.lerp(k, -165.0F, -40.0F), 0.0F, Mth.lerp(k, -30.0F, -75.0F));
                    turn(torso, Mth.lerp(k, 10.0F, -12.0F), 0.0F, 0.0F);
                    turn(jaw, 30.0F, 0.0F, 0.0F);
                    flap = Mth.sin(age * 2.2F) * 20.0F;
                    spread = 1.4F;
                } else {
                    float r = 1.0F - smooth((t - RisenDevilEntity.TEAR_TICKS + 12.0F) / 12.0F);
                    turn(armR, -30.0F * r, 0.0F, 70.0F * r);
                    turn(armL, -30.0F * r, 0.0F, -70.0F * r);
                    turn(head, -35.0F * r, 0.0F, 0.0F);
                    turn(torso, -12.0F * r, 0.0F, 0.0F);
                    turn(jaw, 34.0F * r, 0.0F, 0.0F);
                }
            }
            case RisenDevilEntity.ROAR -> {
                float k = t < 10.0F ? smooth(t / 10.0F) : 1.0F - smooth((t - RisenDevilEntity.ROAR_TICKS + 10.0F) / 10.0F);
                turn(armR, -40.0F * k, 0.0F, 85.0F * k);
                turn(armL, -40.0F * k, 0.0F, -85.0F * k);
                turn(head, -38.0F * k, 0.0F, 0.0F);
                turn(neck, -10.0F * k, 0.0F, 0.0F);
                turn(torso, -14.0F * k + Mth.sin(age * 1.8F) * 1.5F * k, 0.0F, 0.0F);
                turn(jaw, 36.0F * k, 0.0F, 0.0F);
            }
            case RisenDevilEntity.DEATH -> {
                slump = smooth(t / 30.0F);
                float roar = smooth((t - 20.0F) / 10.0F) * (1.0F - smooth((t - 45.0F) / 15.0F));
                turn(torso, 34.0F * slump, 0.0F, 0.0F);
                turn(head, 25.0F * slump - 45.0F * roar, 0.0F, 0.0F);
                turn(jaw, 34.0F * roar, 0.0F, 0.0F);
                turn(armR, 10.0F * slump, 0.0F, 20.0F * slump);
                turn(armL, 10.0F * slump, 0.0F, -20.0F * slump);
            }
            default -> {
            }
        }
        if (slump > 0.0F) {
            hips.y += 7.0F * slump;
            turn(thighR, -60.0F * slump, 0.0F, 10.0F * slump);
            turn(thighL, -60.0F * slump, 0.0F, -10.0F * slump);
            turn(shinR, 40.0F * slump, 0.0F, 0.0F);
            turn(shinL, 40.0F * slump, 0.0F, 0.0F);
        }

        wing(wingR, -1.0F, spread, flap);
        wing(wingL, 1.0F, spread, flap);
    }

    private static void wing(ModelPart[] parts, float side, float spread, float flap) {
        float fold = 1.0F - Mth.clamp(spread, -1.0F, 1.5F);
        turn(parts[0], -8.0F * fold, side * 20.0F * fold, side * (-35.0F * fold + flap));
        turn(parts[1], 0.0F, 0.0F, side * (-25.0F * fold + flap * 0.5F));
        turn(parts[2], 0.0F, 0.0F, side * (-25.0F * fold + flap * 0.3F));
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
