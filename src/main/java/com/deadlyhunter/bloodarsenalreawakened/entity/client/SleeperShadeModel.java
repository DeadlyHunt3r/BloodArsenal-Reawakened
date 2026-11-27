package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperShadeEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SleeperShadeModel extends HierarchicalModel<SleeperShadeEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("sleeper_shade"), "main");

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart chain;
    private final ModelPart skirtUpper;
    private final ModelPart skirtLower;
    private final ModelPart tatterFront;
    private final ModelPart tatterBack;
    private final ModelPart tatterRight;
    private final ModelPart tatterLeft;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightFore;
    private final ModelPart leftFore;
    private float channel;

    public SleeperShadeModel(ModelPart root) {
        this.root = root;
        this.torso = root.getChild("torso");
        this.head = torso.getChild("head");
        this.chain = torso.getChild("chain");
        this.skirtUpper = torso.getChild("skirt_upper");
        this.skirtLower = skirtUpper.getChild("skirt_lower");
        this.tatterFront = skirtLower.getChild("tatter_front");
        this.tatterBack = skirtLower.getChild("tatter_back");
        this.tatterRight = skirtLower.getChild("tatter_right");
        this.tatterLeft = skirtLower.getChild("tatter_left");
        this.rightArm = torso.getChild("right_arm");
        this.leftArm = torso.getChild("left_arm");
        this.rightFore = rightArm.getChild("right_fore");
        this.leftFore = leftArm.getChild("left_fore");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -10.0F, -2.0F, 6.0F, 10.0F, 4.0F, new CubeDeformation(-0.2F, 0.0F, -0.2F))
                .texOffs(56, 37).addBox(-1.0F, -9.0F, 1.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.2F)),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, rad(20.0F), 0.0F, 0.0F));
        torso.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-6.0F, -1.0F, -3.0F, 12.0F, 3.0F, 6.0F, new CubeDeformation(0.0F, 0.0F, 0.2F)),
                PartPose.offset(0.0F, -10.5F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-3.0F, -6.5F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(0, 46).addBox(-2.0F, -7.5F, -1.25F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.0F, 0.0F, -0.25F))
                .texOffs(36, 46).addBox(-1.0F, -7.0F, 3.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -11.0F, -1.5F, rad(-8.0F), 0.0F, 0.0F));
        head.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(18, 46).addBox(-2.0F, -5.5F, -0.5F, 4.0F, 5.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -3.0F));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create()
                .texOffs(44, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F)),
                PartPose.offsetAndRotation(-2.2F, -6.0F, 1.5F, rad(-55.0F), 0.0F, rad(-22.0F)));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create()
                .mirror().texOffs(44, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F)).mirror(false),
                PartPose.offsetAndRotation(2.2F, -6.0F, 1.5F, rad(-55.0F), 0.0F, rad(22.0F)));
        PartDefinition skirtUpper = torso.addOrReplaceChild("skirt_upper", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.2F, 0.0F, 0.2F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(-20.0F), 0.0F, 0.0F));
        PartDefinition skirtLower = skirtUpper.addOrReplaceChild("skirt_lower", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-4.5F, 0.0F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.1F, 0.0F, 0.0F)),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        skirtLower.addOrReplaceChild("tatter_front", CubeListBuilder.create()
                .texOffs(36, 37).addBox(-4.5F, 0.0F, -0.5F, 9.0F, 7.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.3F)),
                PartPose.offset(0.0F, 5.0F, -3.0F));
        skirtLower.addOrReplaceChild("tatter_back", CubeListBuilder.create()
                .texOffs(20, 27).addBox(-4.5F, -0.25F, -0.5F, 9.0F, 9.0F, 1.0F, new CubeDeformation(0.0F, -0.25F, -0.3F)),
                PartPose.offset(0.0F, 5.0F, 3.0F));
        skirtLower.addOrReplaceChild("tatter_right", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, 0.0F, -3.0F, 1.0F, 7.0F, 6.0F, new CubeDeformation(-0.3F, 0.0F, 0.0F)),
                PartPose.offset(-4.6F, 5.0F, 0.0F));
        skirtLower.addOrReplaceChild("tatter_left", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-0.5F, 0.0F, -3.0F, 1.0F, 7.0F, 6.0F, new CubeDeformation(-0.3F, 0.0F, 0.0F)),
                PartPose.offset(4.6F, 5.0F, 0.0F));
        PartDefinition rightArm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 10.0F, 2.0F)
                .texOffs(14, 14).addBox(-0.5F, 0.0F, -2.2F, 1.0F, 8.0F, 4.0F, new CubeDeformation(-0.3F, 0.0F, -0.2F)),
                PartPose.offsetAndRotation(-5.0F, -9.0F, -0.5F, rad(-25.0F), 0.0F, rad(-5.0F)));
        rightArm.addOrReplaceChild("right_fore", CubeListBuilder.create()
                .texOffs(40, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(-0.2F, 0.0F, -0.2F))
                .texOffs(28, 46).addBox(-1.25F, 8.0F, -0.95F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.15F, 0.0F, -0.15F))
                .texOffs(32, 46).addBox(0.25F, 8.0F, -0.95F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.15F, 0.0F, -0.15F))
                .texOffs(48, 46).addBox(-0.5F, 8.0F, 0.05F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.15F, 0.0F, -0.15F)),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, rad(-12.0F), 0.0F, 0.0F));
        PartDefinition leftArm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .mirror().texOffs(24, 14).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 10.0F, 2.0F).mirror(false)
                .mirror().texOffs(14, 14).addBox(-0.5F, 0.0F, -2.2F, 1.0F, 8.0F, 4.0F, new CubeDeformation(-0.3F, 0.0F, -0.2F)).mirror(false),
                PartPose.offsetAndRotation(5.0F, -9.0F, -0.5F, rad(-25.0F), 0.0F, rad(5.0F)));
        leftArm.addOrReplaceChild("left_fore", CubeListBuilder.create()
                .mirror().texOffs(40, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(-0.2F, 0.0F, -0.2F)).mirror(false)
                .mirror().texOffs(28, 46).addBox(0.25F, 8.0F, -0.95F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.15F, 0.0F, -0.15F)).mirror(false)
                .mirror().texOffs(32, 46).addBox(-1.25F, 8.0F, -0.95F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.15F, 0.0F, -0.15F)).mirror(false)
                .mirror().texOffs(48, 46).addBox(-0.5F, 8.0F, 0.05F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.15F, 0.0F, -0.15F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, rad(-12.0F), 0.0F, 0.0F));
        torso.addOrReplaceChild("chain", CubeListBuilder.create()
                .texOffs(52, 46).addBox(-0.5F, 0.1F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F, 0.1F, -0.1F))
                .texOffs(0, 52).addBox(-0.5F, 2.1F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F, 0.1F, -0.3F))
                .texOffs(56, 46).addBox(-0.5F, 3.1F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F, 0.1F, -0.1F))
                .texOffs(4, 52).addBox(-0.5F, 5.1F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F, 0.1F, -0.3F))
                .texOffs(60, 46).addBox(-0.5F, 6.1F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F, 0.1F, -0.1F)),
                PartPose.offset(1.6F, -9.5F, -2.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public void setChannel(float channel) {
        this.channel = channel;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SleeperShadeEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float step = limbSwing * 0.5F;
        float swing = Mth.cos(step) * limbAmount;
        float drift = Mth.sin(age * 0.08F);

        torso.y += drift * 0.5F;
        torso.xRot += limbAmount * 0.1F;
        skirtUpper.xRot -= limbAmount * 0.1F;
        skirtLower.xRot = limbAmount * 0.2F + drift * 0.03F;

        tatterFront.xRot = -Math.abs(swing) * 0.15F + Mth.sin(age * 0.11F) * 0.08F;
        tatterBack.xRot = limbAmount * 0.55F + Mth.sin(age * 0.09F) * 0.1F;
        tatterRight.zRot = Mth.sin(age * 0.1F) * 0.1F + limbAmount * 0.15F;
        tatterLeft.zRot = -Mth.cos(age * 0.1F) * 0.1F - limbAmount * 0.15F;

        head.yRot = headYaw * Mth.DEG_TO_RAD * 0.8F;
        head.xRot += headPitch * Mth.DEG_TO_RAD * 0.6F;
        head.zRot = Mth.sin(age * 0.17F) * 0.03F;

        rightArm.xRot += swing * 0.35F + drift * 0.04F;
        leftArm.xRot += -swing * 0.35F - drift * 0.04F;
        if (entity.isAggressive()) {
            rightArm.xRot = rad(-120.0F) + drift * 0.06F;
            leftArm.xRot = rad(-113.0F) - drift * 0.06F;
            head.xRot += rad(-6.0F);
        }
        if (attackTime > 0.0F) {
            float slash = Mth.sin(attackTime * Mth.PI);
            rightArm.xRot = Mth.lerp(slash, rightArm.xRot, rad(-165.0F));
            leftArm.xRot = Mth.lerp(slash, leftArm.xRot, rad(-160.0F));
            rightFore.xRot = Mth.lerp(slash, rightFore.xRot, rad(-35.0F));
            leftFore.xRot = Mth.lerp(slash, leftFore.xRot, rad(-35.0F));
            torso.xRot += slash * 0.3F;
        }

        if (channel > 0.0F) {
            float tremble = Mth.sin(age * 1.3F) * 0.03F;
            torso.y += channel * 8.0F;
            torso.xRot = Mth.lerp(channel, torso.xRot, rad(46.0F));
            head.xRot = Mth.lerp(channel, head.xRot, rad(-26.0F));
            rightArm.xRot = Mth.lerp(channel, rightArm.xRot, rad(-137.0F) + tremble);
            leftArm.xRot = Mth.lerp(channel, leftArm.xRot, rad(-137.0F) - tremble);
            rightArm.zRot = Mth.lerp(channel, rightArm.zRot, rad(3.0F));
            leftArm.zRot = Mth.lerp(channel, leftArm.zRot, rad(-3.0F));
            rightFore.xRot = Mth.lerp(channel, rightFore.xRot, rad(-26.0F));
            leftFore.xRot = Mth.lerp(channel, leftFore.xRot, rad(-26.0F));
        }

        chain.xRot = -torso.xRot + Mth.sin(age * 0.2F) * 0.08F;
    }
}
