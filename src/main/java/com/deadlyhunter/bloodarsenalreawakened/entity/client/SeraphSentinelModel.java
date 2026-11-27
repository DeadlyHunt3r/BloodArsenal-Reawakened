package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SeraphSentinelEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SeraphSentinelModel extends HierarchicalModel<SeraphSentinelEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("seraph_sentinel"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart halo;
    private final ModelPart tabard;
    private final ModelPart tabardBack;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart shield;
    private final ModelPart spear;
    private final ModelPart[] wings = new ModelPart[4];

    public SeraphSentinelModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.halo = head.getChild("halo");
        this.tabard = body.getChild("tabard");
        this.tabardBack = body.getChild("tabard_back");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.rightLeg = body.getChild("right_leg");
        this.leftLeg = body.getChild("left_leg");
        this.shield = leftArm.getChild("shield");
        this.spear = rightArm.getChild("spear");
        this.wings[0] = body.getChild("wing_up_r");
        this.wings[1] = body.getChild("wing_up_l");
        this.wings[2] = body.getChild("wing_low_r");
        this.wings[3] = body.getChild("wing_low_l");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(36, 38).addBox(-4.5F, 0.0F, -2.6F, 9.0F, 7.0F, 5.2F)
                .texOffs(86, 66).addBox(-4.0F, 6.5F, -2.3F, 8.0F, 4.0F, 4.6F)
                .texOffs(8, 76).addBox(-4.6F, 10.0F, -2.8F, 9.2F, 1.8F, 5.6F)
                .texOffs(40, 76).addBox(-3.0F, -1.2F, -2.8F, 6.0F, 2.0F, 5.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tabard", CubeListBuilder.create()
                .texOffs(96, 54).addBox(-3.0F, 0.0F, -0.5F, 6.0F, 10.0F, 0.5F),
                PartPose.offset(0.0F, 11.5F, -2.7F));
        body.addOrReplaceChild("tabard_back", CubeListBuilder.create()
                .texOffs(56, 66).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 9.0F, 0.5F),
                PartPose.offset(0.0F, 11.5F, 2.7F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 9.0F, 9.0F)
                .texOffs(40, 66).addBox(-0.6F, -12.0F, -2.0F, 1.2F, 3.5F, 5.5F)
                .texOffs(112, 76).addBox(-5.0F, -5.0F, -1.0F, 0.8F, 4.0F, 3.0F)
                .texOffs(120, 76).addBox(4.2F, -5.0F, -1.0F, 0.8F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition halo = head.addOrReplaceChild("halo", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -15.5F, 1.5F, rad(-15.0F), 0.0F, 0.0F));
        halo.addOrReplaceChild("halo_0", CubeListBuilder.create()
                .texOffs(6, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(4.2F, 0.0F, 0.0F, 0.0F, rad(-90.0F), 0.0F));
        halo.addOrReplaceChild("halo_1", CubeListBuilder.create()
                .texOffs(14, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(3.398F, 0.0F, 2.469F, 0.0F, rad(-126.0F), 0.0F));
        halo.addOrReplaceChild("halo_2", CubeListBuilder.create()
                .texOffs(22, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(1.298F, 0.0F, 3.994F, 0.0F, rad(-162.0F), 0.0F));
        halo.addOrReplaceChild("halo_3", CubeListBuilder.create()
                .texOffs(30, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-1.298F, 0.0F, 3.994F, 0.0F, rad(-198.0F), 0.0F));
        halo.addOrReplaceChild("halo_4", CubeListBuilder.create()
                .texOffs(38, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-3.398F, 0.0F, 2.469F, 0.0F, rad(-234.0F), 0.0F));
        halo.addOrReplaceChild("halo_5", CubeListBuilder.create()
                .texOffs(46, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-4.2F, 0.0F, 0.0F, 0.0F, rad(-270.0F), 0.0F));
        halo.addOrReplaceChild("halo_6", CubeListBuilder.create()
                .texOffs(54, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-3.398F, 0.0F, -2.469F, 0.0F, rad(-306.0F), 0.0F));
        halo.addOrReplaceChild("halo_7", CubeListBuilder.create()
                .texOffs(62, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-1.298F, 0.0F, -3.994F, 0.0F, rad(-342.0F), 0.0F));
        halo.addOrReplaceChild("halo_8", CubeListBuilder.create()
                .texOffs(70, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(1.298F, 0.0F, -3.994F, 0.0F, rad(-378.0F), 0.0F));
        halo.addOrReplaceChild("halo_9", CubeListBuilder.create()
                .texOffs(78, 90).addBox(-1.469F, -0.4F, -0.4F, 2.939F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(3.398F, 0.0F, -2.469F, 0.0F, rad(-414.0F), 0.0F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(0, 54).addBox(-4.2F, -3.3F, -3.1F, 6.2F, 4.2F, 6.2F)
                .texOffs(64, 76).addBox(-3.8F, -4.2F, -2.6F, 5.4F, 1.2F, 5.2F)
                .texOffs(0, 66).addBox(-3.4F, 5.0F, -2.4F, 4.8F, 5.0F, 4.8F),
                PartPose.offset(-5.5F, 2.0F, 0.0F));
        body.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(66, 38).addBox(-2.4F, 5.0F, -2.6F, 4.8F, 7.2F, 5.0F)
                .texOffs(0, 85).addBox(-1.5F, 3.8F, -3.1F, 3.0F, 2.6F, 1.2F)
                .texOffs(76, 85).addBox(-2.5F, 10.5F, -3.6F, 5.0F, 1.7F, 1.4F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        PartDefinition wingUpR = body.addOrReplaceChild("wing_up_r", CubeListBuilder.create()
                .texOffs(16, 38).addBox(-2.0F, -13.0F, 0.0F, 4.0F, 14.0F, 1.0F)
                .texOffs(56, 54).addBox(-0.2F, -10.0F, 0.7F, 3.4F, 10.5F, 0.8F)
                .texOffs(112, 66).addBox(-4.6F, -7.5F, 0.5F, 2.8F, 7.5F, 0.7F),
                PartPose.offsetAndRotation(-2.0F, 2.0F, 3.0F, rad(18.0F), rad(-20.0F), rad(-32.0F)));
        wingUpR.addOrReplaceChild("wing_up_r_tip", CubeListBuilder.create()
                .texOffs(66, 54).addBox(-1.6F, -10.0F, 0.0F, 3.2F, 10.5F, 0.9F),
                PartPose.offsetAndRotation(-0.4F, -13.0F, 0.0F, rad(-18.0F), 0.0F, rad(18.0F)));
        body.addOrReplaceChild("wing_low_r", CubeListBuilder.create()
                .texOffs(106, 38).addBox(-1.8F, 0.0F, 0.0F, 3.6F, 12.0F, 0.9F)
                .texOffs(70, 66).addBox(-0.2F, 0.0F, 0.6F, 3.0F, 9.0F, 0.8F),
                PartPose.offsetAndRotation(-2.4F, 6.0F, 3.0F, rad(-8.0F), rad(12.0F), rad(28.0F)));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(28, 54).addBox(-2.0F, -3.3F, -3.1F, 6.2F, 4.2F, 6.2F)
                .texOffs(88, 76).addBox(-1.6F, -4.2F, -2.6F, 5.4F, 1.2F, 5.2F)
                .texOffs(20, 66).addBox(-1.4F, 5.0F, -2.4F, 4.8F, 5.0F, 4.8F),
                PartPose.offset(5.5F, 2.0F, 0.0F));
        body.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(86, 38).addBox(-2.4F, 5.0F, -2.6F, 4.8F, 7.2F, 5.0F)
                .texOffs(10, 85).addBox(-1.5F, 3.8F, -3.1F, 3.0F, 2.6F, 1.2F)
                .texOffs(90, 85).addBox(-2.5F, 10.5F, -3.6F, 5.0F, 1.7F, 1.4F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        PartDefinition wingUpL = body.addOrReplaceChild("wing_up_l", CubeListBuilder.create()
                .texOffs(26, 38).addBox(-2.0F, -13.0F, 0.0F, 4.0F, 14.0F, 1.0F)
                .texOffs(76, 54).addBox(-3.2F, -10.0F, 0.7F, 3.4F, 10.5F, 0.8F)
                .texOffs(120, 66).addBox(1.8F, -7.5F, 0.5F, 2.8F, 7.5F, 0.7F),
                PartPose.offsetAndRotation(2.0F, 2.0F, 3.0F, rad(18.0F), rad(20.0F), rad(32.0F)));
        wingUpL.addOrReplaceChild("wing_up_l_tip", CubeListBuilder.create()
                .texOffs(86, 54).addBox(-1.6F, -10.0F, 0.0F, 3.2F, 10.5F, 0.9F),
                PartPose.offsetAndRotation(0.4F, -13.0F, 0.0F, rad(-18.0F), 0.0F, rad(-18.0F)));
        body.addOrReplaceChild("wing_low_l", CubeListBuilder.create()
                .texOffs(116, 38).addBox(-1.8F, 0.0F, 0.0F, 3.6F, 12.0F, 0.9F)
                .texOffs(78, 66).addBox(-2.8F, 0.0F, 0.6F, 3.0F, 9.0F, 0.8F),
                PartPose.offsetAndRotation(2.4F, 6.0F, 3.0F, rad(-8.0F), rad(-12.0F), rad(-28.0F)));
        leftArm.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-4.5F, -9.0F, -1.2F, 9.0F, 16.0F, 1.2F)
                .texOffs(28, 85).addBox(-5.0F, -9.6F, -1.0F, 10.0F, 1.2F, 1.4F)
                .texOffs(52, 85).addBox(-5.0F, 6.5F, -1.0F, 10.0F, 1.2F, 1.4F)
                .texOffs(20, 85).addBox(-1.5F, -3.0F, -2.0F, 3.0F, 4.0F, 0.8F),
                PartPose.offset(1.5F, 9.0F, -2.5F));
        rightArm.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.6F, -24.0F, -0.6F, 1.2F, 36.0F, 1.2F)
                .texOffs(104, 85).addBox(-2.4F, -24.5F, -0.8F, 4.8F, 1.2F, 1.6F)
                .texOffs(0, 76).addBox(-1.3F, -32.0F, -0.35F, 2.6F, 7.5F, 0.7F)
                .texOffs(0, 90).addBox(-0.6F, -34.5F, -0.3F, 1.2F, 2.5F, 0.6F)
                .texOffs(118, 85).addBox(-0.9F, 11.5F, -0.9F, 1.8F, 2.0F, 1.8F),
                PartPose.offset(-1.0F, 10.0F, 0.0F));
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
    public void setupAnim(SeraphSentinelEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        halo.yRot = age * 0.05F;

        float walk = Mth.cos(limbSwing * 0.6662F) * 0.9F * limbAmount;
        rightLeg.xRot = walk;
        leftLeg.xRot = -walk;
        tabard.xRot = -Math.abs(walk) * 0.6F;
        tabardBack.xRot = Math.abs(walk) * 0.6F;

        float breathe = Mth.sin(age * 0.08F);
        float flutter = Mth.sin(age * 0.5F) * limbAmount * 0.12F;
        for (int i = 0; i < wings.length; i++) {
            float side = i % 2 == 0 ? -1.0F : 1.0F;
            wings[i].xRot += breathe * 0.05F;
            wings[i].zRot += side * (breathe * 0.04F + flutter);
        }

        float rArmX = rad(-15.0F) - walk * 0.3F;
        float lArmX = rad(-35.0F);
        float lArmY = rad(10.0F);
        float shieldX = rad(35.0F);
        float shieldY = rad(-10.0F);
        float bodyY = 0.0F;
        float spearX = 0.0F;
        float spearY = spear.y;

        int c = entity.thrust();
        if (c > 0) {
            float t = c + (age - entity.tickCount);
            float wind = Mth.clamp(t / SeraphSentinelEntity.WINDUP_TICKS, 0.0F, 1.0F);
            wind = wind * wind * (3.0F - 2.0F * wind);
            float strike = Mth.clamp((t - SeraphSentinelEntity.WINDUP_TICKS) / SeraphSentinelEntity.STRIKE_TICKS, 0.0F, 1.0F);
            float recover = Mth.clamp((t - SeraphSentinelEntity.WINDUP_TICKS - SeraphSentinelEntity.STRIKE_TICKS) / SeraphSentinelEntity.RECOVER_TICKS, 0.0F, 1.0F);
            float k = strike > 0.0F ? 1.0F - recover : wind;
            rArmX = Mth.lerp(k, rArmX, rad(Mth.lerp(strike, -95.0F, -100.0F)));
            spearX = Mth.lerp(k, 0.0F, rad(180.0F));
            spearY = Mth.lerp(k, spearY, Mth.lerp(strike, 4.0F, 16.0F));
            bodyY = Mth.lerp(k, 0.0F, rad(Mth.lerp(strike, 22.0F, -15.0F)));
            lArmX = Mth.lerp(k, lArmX, rad(Mth.lerp(strike, -60.0F, -50.0F)));
            lArmY = Mth.lerp(k, lArmY, rad(20.0F));
            shieldX = Mth.lerp(k, shieldX, rad(Mth.lerp(strike, 60.0F, 50.0F)));
            shieldY = Mth.lerp(k, shieldY, rad(-20.0F));
            if (strike > 0.0F) {
                rightLeg.xRot = Mth.lerp(k, rightLeg.xRot, rad(-25.0F));
                leftLeg.xRot = Mth.lerp(k, leftLeg.xRot, rad(20.0F));
            }
        }
        body.yRot = bodyY;
        rightArm.xRot = rArmX;
        leftArm.xRot = lArmX;
        leftArm.yRot = lArmY;
        shield.xRot = shieldX;
        shield.yRot = shieldY;
        spear.xRot = spearX;
        spear.y = spearY;
    }
}
