package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeFinalEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class UnmadeFinalModel extends HierarchicalModel<UnmadeFinalEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("unmade_final"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart head;
    private final ModelPart halo;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart wingAngel;
    private final ModelPart wingDevil;
    private final ModelPart wingDevilFore;

    public UnmadeFinalModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.tail = body.getChild("tail");
        this.head = body.getChild("head");
        this.halo = head.getChild("halo");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.wingAngel = body.getChild("wing_angel");
        this.wingDevil = body.getChild("wing_devil");
        this.wingDevilFore = wingDevil.getChild("wing_devil_fore");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.5F, -12.0F, -2.6F, 9.0F, 7.0F, 5.2F)
                .texOffs(54, 16).addBox(-3.6F, -5.0F, -2.1F, 7.2F, 5.2F, 4.2F)
                .texOffs(102, 29).addBox(-1.6F, -10.6F, -2.9F, 3.2F, 3.2F, 0.6F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-3.4F, 0.0F, -2.0F, 6.8F, 5.0F, 4.0F)
                .texOffs(22, 29).addBox(-2.6F, 5.0F, -1.6F, 5.2F, 5.0F, 3.2F)
                .texOffs(60, 29).addBox(-1.6F, 10.0F, -1.1F, 3.2F, 5.0F, 2.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(8.0F), 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(78, 43).addBox(-1.0F, -1.2F, -1.0F, 2.0F, 1.6F, 2.0F),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition horn = head.addOrReplaceChild("horn", CubeListBuilder.create()
                .texOffs(74, 29).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.4F, 2.0F),
                PartPose.offsetAndRotation(3.0F, -7.2F, -1.0F, rad(-15.0F), 0.0F, rad(35.0F)));
        PartDefinition horn2 = horn.addOrReplaceChild("horn_2", CubeListBuilder.create()
                .texOffs(94, 29).addBox(-0.7F, -3.6F, -0.7F, 1.4F, 3.8F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, rad(-30.0F), 0.0F, rad(-25.0F)));
        horn2.addOrReplaceChild("horn_3", CubeListBuilder.create()
                .texOffs(86, 43).addBox(-0.4F, -2.8F, -0.4F, 0.8F, 3.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, rad(-30.0F), 0.0F, rad(-20.0F)));
        PartDefinition halo = head.addOrReplaceChild("halo", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, rad(-14.0F), 0.0F, rad(8.0F)));
        halo.addOrReplaceChild("halo_0", CubeListBuilder.create()
                .texOffs(82, 47).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(5.5F, 0.0F, 0.0F, 0.0F, rad(-90.0F), 0.0F));
        halo.addOrReplaceChild("halo_1", CubeListBuilder.create()
                .texOffs(92, 47).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(4.763F, 0.8F, 2.75F, rad(9.6F), rad(-120.0F), rad(8.0F)));
        halo.addOrReplaceChild("halo_4", CubeListBuilder.create()
                .texOffs(102, 47).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(-2.75F, 0.8F, 4.763F, rad(9.6F), rad(-210.0F), rad(8.0F)));
        halo.addOrReplaceChild("halo_5", CubeListBuilder.create()
                .texOffs(112, 47).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(-4.763F, 0.0F, 2.75F, 0.0F, rad(-240.0F), 0.0F));
        halo.addOrReplaceChild("halo_6", CubeListBuilder.create()
                .texOffs(0, 49).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(-5.5F, 0.0F, 0.0F, 0.0F, rad(-270.0F), 0.0F));
        halo.addOrReplaceChild("halo_8", CubeListBuilder.create()
                .texOffs(10, 49).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(-2.75F, 0.8F, -4.763F, rad(9.6F), rad(-330.0F), rad(8.0F)));
        halo.addOrReplaceChild("halo_9", CubeListBuilder.create()
                .texOffs(20, 49).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -5.5F, 0.0F, rad(-360.0F), 0.0F));
        halo.addOrReplaceChild("halo_10", CubeListBuilder.create()
                .texOffs(30, 49).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(2.75F, 0.0F, -4.763F, 0.0F, rad(-390.0F), 0.0F));
        halo.addOrReplaceChild("halo_11", CubeListBuilder.create()
                .texOffs(40, 49).addBox(-1.59F, -0.45F, -0.45F, 3.18F, 0.9F, 0.9F),
                PartPose.offsetAndRotation(4.763F, 0.0F, -2.75F, 0.0F, rad(-420.0F), 0.0F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-3.0F, -1.6F, -1.8F, 3.6F, 12.0F, 3.6F)
                .texOffs(80, 16).addBox(-3.9F, -2.6F, -2.6F, 5.2F, 4.0F, 5.2F)
                .texOffs(104, 16).addBox(-3.4F, 6.0F, -2.2F, 4.4F, 4.5F, 4.4F)
                .texOffs(82, 29).addBox(-2.4F, 10.3F, -1.4F, 2.8F, 3.0F, 2.8F),
                PartPose.offsetAndRotation(-5.6F, -11.0F, 0.0F, rad(-10.0F), 0.0F, rad(10.0F)));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-0.6F, -1.6F, -1.6F, 3.4F, 12.0F, 3.2F)
                .texOffs(42, 29).addBox(-1.2F, -3.2F, -2.0F, 4.6F, 3.6F, 4.0F)
                .texOffs(112, 29).addBox(0.4F, -5.6F, -0.6F, 1.2F, 2.6F, 1.2F),
                PartPose.offsetAndRotation(5.6F, -11.0F, 0.0F, rad(-10.0F), 0.0F, rad(-10.0F)));
        leftArm.addOrReplaceChild("claw_0", CubeListBuilder.create()
                .texOffs(120, 29).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(90, 43).addBox(-0.25F, 3.2F, -0.25F, 0.5F, 1.4F, 0.5F),
                PartPose.offsetAndRotation(-0.2F, 10.4F, -1.2F, rad(-20.0F), 0.0F, 0.0F));
        leftArm.addOrReplaceChild("claw_1", CubeListBuilder.create()
                .texOffs(124, 29).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(94, 43).addBox(-0.25F, 3.2F, -0.25F, 0.5F, 1.4F, 0.5F),
                PartPose.offsetAndRotation(0.7F, 10.4F, -0.8F, rad(-20.0F), 0.0F, 0.0F));
        leftArm.addOrReplaceChild("claw_2", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(98, 43).addBox(-0.25F, 3.2F, -0.25F, 0.5F, 1.4F, 0.5F),
                PartPose.offsetAndRotation(1.6F, 10.4F, -1.2F, rad(-20.0F), 0.0F, 0.0F));
        leftArm.addOrReplaceChild("claw_3", CubeListBuilder.create()
                .texOffs(4, 38).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(102, 43).addBox(-0.25F, 3.2F, -0.25F, 0.5F, 1.4F, 0.5F),
                PartPose.offsetAndRotation(2.5F, 10.4F, -0.8F, rad(-20.0F), 0.0F, 0.0F));
        PartDefinition wingAngel = body.addOrReplaceChild("wing_angel", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-2.4F, -10.0F, 2.6F, rad(12.0F), rad(28.0F), rad(40.0F)));
        wingAngel.addOrReplaceChild("feather_0", CubeListBuilder.create()
                .texOffs(8, 38).addBox(-20.0F, -1.4F, -0.4F, 20.0F, 2.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-30.0F)));
        wingAngel.addOrReplaceChild("feather_1", CubeListBuilder.create()
                .texOffs(50, 38).addBox(-18.0F, -1.4F, -0.4F, 18.0F, 2.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.4F, 0.3F, 0.0F, 0.0F, rad(-10.0F)));
        wingAngel.addOrReplaceChild("feather_2", CubeListBuilder.create()
                .texOffs(88, 38).addBox(-15.0F, -1.4F, -0.4F, 15.0F, 2.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.8F, 0.6F, 0.0F, 0.0F, rad(10.0F)));
        wingAngel.addOrReplaceChild("feather_3", CubeListBuilder.create()
                .texOffs(0, 43).addBox(-12.0F, -1.4F, -0.4F, 12.0F, 2.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.9F, 0.0F, 0.0F, rad(30.0F)));
        PartDefinition wingDevil = body.addOrReplaceChild("wing_devil", CubeListBuilder.create()
                .texOffs(26, 43).addBox(0.0F, -0.9F, -0.9F, 11.0F, 1.8F, 1.8F),
                PartPose.offsetAndRotation(2.4F, -10.0F, 2.6F, rad(12.0F), rad(-28.0F), rad(-40.0F)));
        PartDefinition wingDevilFore = wingDevil.addOrReplaceChild("wing_devil_fore", CubeListBuilder.create()
                .texOffs(52, 43).addBox(0.0F, -0.7F, -0.7F, 11.0F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(10.0F)));
        wingDevilFore.addOrReplaceChild("finger_0", CubeListBuilder.create()
                .texOffs(0, 47).addBox(0.0F, -0.4F, -0.4F, 14.0F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-25.0F)));
        wingDevilFore.addOrReplaceChild("finger_1", CubeListBuilder.create()
                .texOffs(30, 47).addBox(0.0F, -0.4F, -0.4F, 13.0F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(10.0F)));
        wingDevilFore.addOrReplaceChild("finger_2", CubeListBuilder.create()
                .texOffs(58, 47).addBox(0.0F, -0.4F, -0.4F, 11.0F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(40.0F)));
        wingDevil.addOrReplaceChild("membrane_1", CubeListBuilder.create()
                .texOffs(30, 16).addBox(0.0F, 0.9F, -0.1F, 11.0F, 12.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingDevilFore.addOrReplaceChild("membrane_2", CubeListBuilder.create()
                .texOffs(64, 0).addBox(0.0F, 0.7F, -0.1F, 22.0F, 12.0F, 0.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(UnmadeFinalEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float partial = age - entity.tickCount;
        float kneel = entity.ending() > 0 ? Math.min(1.0F, (entity.ending() + partial) / UnmadeFinalEntity.KNEEL_TICKS) : 0.0F;
        float calm = 1.0F - kneel;

        body.y += Mth.sin(age * 0.06F) * 1.5F * calm + kneel * 9.0F;
        body.xRot += kneel * 0.45F;
        tail.xRot += Mth.sin(age * 0.08F) * 0.12F * calm + kneel * 1.1F;
        tail.zRot += Mth.cos(age * 0.07F) * 0.08F * calm;
        head.yRot = headYaw * Mth.DEG_TO_RAD * calm;
        head.xRot = headPitch * Mth.DEG_TO_RAD * calm + kneel * 0.7F;
        halo.yRot += age * 0.03F * calm;
        halo.zRot += Mth.sin(age * 0.11F) * 0.08F * calm;

        float flap = Mth.sin(age * 0.09F) * 0.12F * calm;
        wingAngel.zRot += flap - kneel * 0.9F;
        wingDevil.zRot += -Mth.sin(age * 0.09F + 1.3F) * 0.12F * calm + kneel * 0.9F;
        wingDevilFore.zRot += Mth.sin(age * 0.09F + 0.6F) * 0.1F * calm;

        rightArm.xRot += Mth.sin(age * 0.07F) * 0.06F;
        leftArm.xRot -= Mth.sin(age * 0.07F) * 0.06F;
        int cast = entity.cast();
        if (cast == UnmadeFinalEntity.CAST_BLOOD) {
            leftArm.xRot = rad(-150.0F);
            leftArm.zRot = rad(-20.0F);
        } else if (cast == UnmadeFinalEntity.CAST_LIGHT) {
            rightArm.xRot = rad(-90.0F) + headPitch * Mth.DEG_TO_RAD;
            rightArm.yRot = rad(-10.0F);
        }
        if (kneel > 0.0F) {
            rightArm.xRot = Mth.lerp(kneel, rightArm.xRot, rad(-35.0F));
            leftArm.xRot = Mth.lerp(kneel, leftArm.xRot, rad(-35.0F));
        }
    }
}
