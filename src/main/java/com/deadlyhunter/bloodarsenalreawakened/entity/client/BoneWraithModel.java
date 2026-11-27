package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BoneWraithEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class BoneWraithModel extends HierarchicalModel<BoneWraithEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("bone_wraith"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart rightFore;
    private final ModelPart leftArm;
    private final ModelPart leftFore;
    private final ModelPart bow;

    public BoneWraithModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.tail = body.getChild("tail");
        this.head = body.getChild("head");
        this.rightArm = body.getChild("right_arm");
        this.rightFore = rightArm.getChild("right_fore");
        this.leftArm = body.getChild("left_arm");
        this.leftFore = leftArm.getChild("left_fore");
        this.bow = leftFore.getChild("bow");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(20, 17).addBox(-0.8F, -10.5F, 0.6F, 1.6F, 11.0F, 1.2F)
                .texOffs(0, 68).addBox(-3.6F, -9.2F, -2.1F, 7.2F, 0.9F, 3.8F)
                .texOffs(24, 68).addBox(-3.3F, -7.2F, -2.1F, 6.6F, 0.9F, 3.8F)
                .texOffs(0, 73).addBox(-3.0F, -5.2F, -2.1F, 6.0F, 0.9F, 3.8F)
                .texOffs(20, 73).addBox(-2.7F, -3.2F, -2.1F, 5.4F, 0.9F, 3.8F)
                .texOffs(50, 43).addBox(-1.6F, -8.4F, -1.0F, 3.2F, 4.2F, 2.4F)
                .texOffs(40, 73).addBox(-2.6F, -0.4F, -1.2F, 5.2F, 1.6F, 2.4F)
                .texOffs(4, 0).addBox(-4.6F, -11.2F, 1.3F, 9.2F, 14.0F, 0.6F)
                .texOffs(8, 53).addBox(-4.4F, -11.6F, -2.4F, 8.8F, 1.6F, 4.4F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, rad(8.0F), 0.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 43).addBox(-3.2F, 0.0F, -2.2F, 6.4F, 9.0F, 0.4F)
                .texOffs(0, 31).addBox(-3.6F, 0.0F, 1.8F, 7.2F, 11.0F, 0.4F)
                .texOffs(0, 17).addBox(-3.6F, 0.0F, -2.0F, 0.4F, 9.5F, 3.8F)
                .texOffs(10, 17).addBox(3.2F, 0.0F, -2.0F, 0.4F, 9.5F, 3.8F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(28, 17).addBox(-3.0F, -6.5F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(24, 61).addBox(-2.5F, -0.8F, -2.9F, 5.0F, 1.4F, 4.0F)
                .texOffs(18, 31).addBox(-3.7F, -7.4F, -3.5F, 7.4F, 1.1F, 7.2F)
                .texOffs(16, 43).addBox(-3.7F, -6.6F, 2.9F, 7.4F, 7.2F, 0.8F)
                .texOffs(26, 0).addBox(-3.7F, -6.6F, -3.5F, 0.7F, 6.2F, 6.6F)
                .texOffs(42, 0).addBox(3.0F, -6.6F, -3.5F, 0.7F, 6.2F, 6.6F),
                PartPose.offset(0.0F, -11.5F, -0.3F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(34, 43).addBox(-0.6F, -0.5F, -0.6F, 1.2F, 6.5F, 1.2F)
                .texOffs(36, 53).addBox(-1.8F, -1.6F, -1.6F, 3.2F, 2.2F, 3.2F)
                .texOffs(16, 78).addBox(-1.2F, -3.0F, -0.5F, 1.0F, 1.8F, 1.0F),
                PartPose.offset(-4.8F, -10.0F, 0.0F));
        rightArm.addOrReplaceChild("right_fore", CubeListBuilder.create()
                .texOffs(16, 61).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(0, 78).addBox(-0.9F, 5.6F, -0.8F, 1.8F, 2.0F, 1.6F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(42, 43).addBox(-0.6F, -0.5F, -0.6F, 1.2F, 6.5F, 1.2F)
                .texOffs(0, 61).addBox(-1.4F, -1.6F, -1.6F, 3.2F, 2.2F, 3.2F)
                .texOffs(20, 78).addBox(0.2F, -3.0F, -0.5F, 1.0F, 1.8F, 1.0F),
                PartPose.offset(4.8F, -10.0F, 0.0F));
        PartDefinition leftFore = leftArm.addOrReplaceChild("left_fore", CubeListBuilder.create()
                .texOffs(20, 61).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(8, 78).addBox(-0.9F, 5.6F, -0.8F, 1.8F, 2.0F, 1.6F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition bow = leftFore.addOrReplaceChild("bow", CubeListBuilder.create()
                .texOffs(42, 61).addBox(-0.6F, -2.0F, -0.6F, 1.2F, 4.0F, 1.2F)
                .texOffs(0, 0).addBox(-0.1F, -8.0F, 3.3F, 0.2F, 16.0F, 0.2F),
                PartPose.offset(0.0F, 6.6F, 0.0F));
        bow.addOrReplaceChild("bow_up", CubeListBuilder.create()
                .texOffs(0, 53).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F)
                .texOffs(24, 78).addBox(-0.4F, -8.4F, -0.4F, 0.8F, 1.6F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, rad(-30.0F), 0.0F, 0.0F));
        bow.addOrReplaceChild("bow_down", CubeListBuilder.create()
                .texOffs(4, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F)
                .texOffs(28, 78).addBox(-0.4F, 6.8F, -0.4F, 0.8F, 1.6F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, rad(30.0F), 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 128);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(BoneWraithEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        body.y += Mth.sin(age * 0.1F) * 1.0F;
        tail.xRot = limbAmount * 0.5F + Mth.sin(age * 0.12F) * 0.06F;
        tail.zRot = Mth.cos(age * 0.09F) * 0.04F;
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;

        float idle = Mth.sin(age * 0.08F) * 0.05F;
        rightArm.xRot = rad(-10.0F) + idle;
        rightArm.zRot = rad(8.0F);
        leftArm.xRot = rad(-10.0F) - idle;
        leftArm.zRot = rad(-8.0F);
        rightFore.xRot = rad(-20.0F);
        leftFore.xRot = rad(-20.0F);

        if (entity.isAggressive()) {
            float draw = entity.isUsingItem() ? Math.min(1.0F, entity.getTicksUsingItem() / 20.0F) : 0.0F;
            if (entity.fanCharging()) draw = 1.0F;
            float shake = entity.fanCharging() ? Mth.sin(age * 2.2F) * 0.03F : 0.0F;
            body.yRot = rad(-30.0F);
            head.yRot += rad(30.0F);
            leftArm.xRot = rad(-90.0F) + headPitch * Mth.DEG_TO_RAD + shake;
            leftArm.yRot = rad(30.0F);
            leftArm.zRot = 0.0F;
            leftFore.xRot = 0.0F;
            bow.xRot = rad(90.0F);
            rightArm.xRot = rad(-95.0F) + headPitch * Mth.DEG_TO_RAD + shake;
            rightArm.yRot = rad(Mth.lerp(draw, -10.0F, -35.0F));
            rightArm.zRot = 0.0F;
            rightFore.xRot = rad(Mth.lerp(draw, -20.0F, -80.0F));
        }
    }
}
