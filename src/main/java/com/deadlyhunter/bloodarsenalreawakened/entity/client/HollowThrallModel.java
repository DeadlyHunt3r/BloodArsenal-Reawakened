package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.HollowThrallEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class HollowThrallModel extends HierarchicalModel<HollowThrallEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("hollow_thrall"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart blood;
    private final ModelPart loincloth;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightChain;
    private final ModelPart leftChain;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public HollowThrallModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.blood = body.getChild("blood");
        this.loincloth = body.getChild("loincloth");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.rightChain = rightArm.getChild("right_chain");
        this.leftChain = leftArm.getChild("left_chain");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(24, 18).addBox(-3.5F, -11.5F, -2.0F, 7.0F, 6.5F, 4.0F)
                .texOffs(0, 31).addBox(-3.0F, -5.0F, -1.7F, 6.0F, 5.0F, 3.4F)
                .texOffs(32, 31).addBox(-3.8F, -12.0F, -2.2F, 7.6F, 1.6F, 4.4F)
                .texOffs(22, 46).addBox(-0.8F, -11.0F, 1.6F, 1.6F, 1.6F, 1.2F)
                .texOffs(30, 46).addBox(-0.7F, -8.0F, 1.4F, 1.4F, 1.4F, 1.1F)
                .texOffs(0, 51).addBox(-0.6F, -5.0F, 1.2F, 1.2F, 1.2F, 1.0F)
                .texOffs(12, 46).addBox(-1.6F, -10.4F, -2.4F, 3.2F, 3.2F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, rad(28.0F), 0.0F, 0.0F));
        body.addOrReplaceChild("blood", CubeListBuilder.create()
                .texOffs(38, 46).addBox(-1.3F, -2.6F, -0.1F, 2.6F, 2.6F, 0.2F),
                PartPose.offset(0.0F, -7.4F, -2.5F));
        body.addOrReplaceChild("loincloth", CubeListBuilder.create()
                .texOffs(20, 31).addBox(-2.5F, 0.0F, -0.4F, 5.0F, 7.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -1.9F, rad(-28.0F), 0.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-3.0F, -6.5F, -3.2F, 6.0F, 6.5F, 6.0F)
                .texOffs(0, 46).addBox(-1.2F, -0.6F, -1.5F, 2.4F, 1.4F, 2.4F),
                PartPose.offsetAndRotation(0.0F, -12.0F, -0.5F, rad(-38.0F), 0.0F, 0.0F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 15.0F, 3.0F)
                .texOffs(0, 40).addBox(-1.9F, 10.5F, -1.9F, 3.8F, 1.8F, 3.8F)
                .texOffs(6, 51).addBox(-2.2F, 13.6F, -1.7F, 1.8F, 1.6F, 0.5F)
                .texOffs(12, 51).addBox(-0.2F, 13.6F, -1.7F, 1.8F, 1.6F, 0.5F),
                PartPose.offsetAndRotation(-5.2F, -10.5F, 0.0F, rad(-20.0F), 0.0F, rad(-5.0F)));
        rightArm.addOrReplaceChild("right_chain", CubeListBuilder.create()
                .texOffs(46, 46).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.2F, 0.8F)
                .texOffs(18, 51).addBox(-0.6F, 2.0F, -0.2F, 1.2F, 1.2F, 0.4F)
                .texOffs(50, 46).addBox(-0.4F, 3.0F, -0.4F, 0.8F, 2.2F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 12.3F, 1.6F, rad(12.0F), 0.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(16, 40).addBox(-1.8F, 5.0F, -1.8F, 3.6F, 1.2F, 3.6F),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 15.0F, 3.0F)
                .texOffs(32, 40).addBox(-1.9F, 10.5F, -1.9F, 3.8F, 1.8F, 3.8F)
                .texOffs(24, 51).addBox(0.4F, 13.6F, -1.7F, 1.8F, 1.6F, 0.5F)
                .texOffs(30, 51).addBox(-1.6F, 13.6F, -1.7F, 1.8F, 1.6F, 0.5F),
                PartPose.offsetAndRotation(5.2F, -10.5F, 0.0F, rad(-20.0F), 0.0F, rad(5.0F)));
        leftArm.addOrReplaceChild("left_chain", CubeListBuilder.create()
                .texOffs(54, 46).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.2F, 0.8F)
                .texOffs(36, 51).addBox(-0.6F, 2.0F, -0.2F, 1.2F, 1.2F, 0.4F)
                .texOffs(58, 46).addBox(-0.4F, 3.0F, -0.4F, 0.8F, 2.2F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 12.3F, 1.6F, rad(12.0F), 0.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(48, 40).addBox(-1.8F, 5.0F, -1.8F, 3.6F, 1.2F, 3.6F),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(HollowThrallEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float step = limbSwing * 0.55F;
        float swing = Mth.cos(step) * 0.7F * limbAmount;
        rightLeg.xRot = swing;
        leftLeg.xRot = -swing;
        body.zRot = Mth.sin(step) * 0.06F * limbAmount;
        body.xRot += Mth.sin(age * 0.07F) * 0.03F;
        loincloth.xRot -= Math.abs(swing) * 0.5F;

        head.yRot = headYaw * Mth.DEG_TO_RAD * 0.6F + Mth.sin(age * 0.31F) * 0.05F;
        head.xRot += headPitch * Mth.DEG_TO_RAD * 0.5F;
        head.zRot = Mth.sin(age * 0.23F) * 0.06F;

        float sway = Mth.sin(age * 0.09F) * 0.05F;
        rightArm.xRot += -swing * 0.8F + sway;
        leftArm.xRot += swing * 0.8F - sway;
        if (entity.isAggressive()) {
            rightArm.xRot = rad(-75.0F) + sway;
            leftArm.xRot = rad(-70.0F) - sway;
        }
        if (attackTime > 0.0F) {
            float slam = Mth.sin(attackTime * Mth.PI);
            rightArm.xRot = Mth.lerp(slam, rightArm.xRot, rad(-140.0F));
            leftArm.xRot = Mth.lerp(slam, leftArm.xRot, rad(-140.0F));
            body.xRot += slam * 0.25F;
        }
        rightChain.xRot = -(rightArm.xRot + body.xRot) + Mth.sin(age * 0.2F) * 0.1F;
        leftChain.xRot = -(leftArm.xRot + body.xRot) + Mth.cos(age * 0.2F) * 0.1F;

        float fill = entity.fill() / (float) HollowThrallEntity.MAX_FILL;
        blood.visible = fill > 0.0F;
        blood.yScale = Math.max(0.01F, fill);
    }
}
