package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

public class BloodArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("blood_transcendence_armor"), "main");

    private final List<ModelPart> helm = new ArrayList<>();
    private final List<ModelPart> chest = new ArrayList<>();
    private final List<ModelPart> legs = new ArrayList<>();
    private final List<ModelPart> boots = new ArrayList<>();

    public BloodArmorModel(ModelPart root) {
        super(root);
        helm.add(head.getChild("helm"));
        chest.add(body.getChild("chest"));
        chest.add(body.getChild("chest_cape"));
        chest.add(rightArm.getChild("chest_arm_r"));
        chest.add(leftArm.getChild("chest_arm_l"));
        legs.add(body.getChild("legs_belt"));
        legs.add(rightLeg.getChild("legs_r"));
        legs.add(leftLeg.getChild("legs_l"));
        boots.add(rightLeg.getChild("boots_r"));
        boots.add(leftLeg.getChild("boots_l"));
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        PartDefinition helm = head.addOrReplaceChild("helm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 9.0F, 9.0F, new CubeDeformation(0.1F, 0.1F, 0.1F))
                .texOffs(106, 0).addBox(-0.5F, -10.0F, -5.0F, 1.0F, 2.0F, 10.0F, new CubeDeformation(0.2F, 0.2F, -0.1F))
                .texOffs(92, 18).addBox(-4.9F, -4.8F, -4.95F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.05F, -0.2F, 0.0F))
                .texOffs(104, 18).addBox(3.9F, -4.8F, -4.95F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.05F, -0.2F, 0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition helmHornR = helm.addOrReplaceChild("helm_horn_r", CubeListBuilder.create()
                .texOffs(52, 38).addBox(-1.0F, -3.5F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.1F, -0.1F, 0.1F)),
                PartPose.offsetAndRotation(-4.4F, -7.0F, -1.0F, rad(-15.0F), 0.0F, rad(-55.0F)));
        PartDefinition helmHornR2 = helmHornR.addOrReplaceChild("helm_horn_r_2", CubeListBuilder.create()
                .texOffs(60, 38).addBox(-1.0F, -3.45F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.15F, -0.25F, -0.15F)),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, rad(-30.0F), 0.0F, rad(30.0F)));
        helmHornR2.addOrReplaceChild("helm_horn_r_3", CubeListBuilder.create()
                .texOffs(82, 38).addBox(-0.5F, -2.8F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, rad(-30.0F), 0.0F, rad(25.0F)));
        body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-4.5F, -0.6F, -3.0F, 9.0F, 8.0F, 6.0F, new CubeDeformation(0.2F, -0.2F, -0.2F))
                .texOffs(20, 18).addBox(-4.5F, 7.1F, -2.5F, 9.0F, 5.0F, 5.0F, new CubeDeformation(-0.1F, 0.1F, 0.1F))
                .texOffs(76, 29).addBox(-4.0F, -1.5F, -3.0F, 8.0F, 2.0F, 6.0F, new CubeDeformation(0.2F, 0.0F, 0.0F))
                .texOffs(110, 38).addBox(-1.0F, 2.4F, -3.45F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.2F, 0.2F, -0.2F))
                .texOffs(116, 38).addBox(-0.5F, 0.5F, 2.9F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.1F, 0.0F, 0.2F))
                .texOffs(120, 38).addBox(-0.5F, 4.0F, 2.9F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.1F, 0.0F, 0.2F))
                .texOffs(124, 38).addBox(-0.5F, 7.5F, 2.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.1F, 0.0F, 0.2F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("chest_cape", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4.5F, 0.0F, -0.15F, 9.0F, 17.0F, 1.0F, new CubeDeformation(0.1F, 0.0F, -0.15F)),
                PartPose.offsetAndRotation(0.0F, -0.5F, 3.1F, rad(6.0F), 0.0F, 0.0F));
        PartDefinition chestArmR = rightArm.addOrReplaceChild("chest_arm_r", CubeListBuilder.create()
                .texOffs(48, 18).addBox(-4.4F, -3.1F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F, 0.2F, 0.1F))
                .texOffs(30, 29).addBox(-4.1F, -1.2F, -3.5F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.1F, 0.0F, -0.2F))
                .texOffs(0, 18).addBox(-3.55F, 4.6F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(-0.05F, 0.0F, -0.05F))
                .texOffs(56, 29).addBox(-3.5F, 0.8F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(-0.15F, 0.2F, -0.15F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        chestArmR.addOrReplaceChild("chest_spike_r", CubeListBuilder.create()
                .texOffs(86, 38).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.1F, 0.2F, 0.1F)),
                PartPose.offsetAndRotation(-2.0F, -3.2F, 0.0F, 0.0F, 0.0F, rad(-25.0F)));
        chestArmR.addOrReplaceChild("chest_spike_r_2", CubeListBuilder.create()
                .texOffs(90, 38).addBox(-0.5F, -2.6F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)),
                PartPose.offsetAndRotation(-3.4F, -2.4F, 0.0F, 0.0F, 0.0F, rad(-50.0F)));
        chestArmR.addOrReplaceChild("chest_fin_r", CubeListBuilder.create()
                .texOffs(68, 38).addBox(-0.5F, -1.25F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F, -0.25F, 0.0F)),
                PartPose.offset(-3.5F, 6.0F, 0.0F));
        body.addOrReplaceChild("legs_belt", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-4.5F, 9.4F, -3.0F, 9.0F, 3.0F, 6.0F, new CubeDeformation(0.1F, -0.2F, -0.25F))
                .texOffs(20, 38).addBox(-3.5F, 12.1F, -3.1F, 7.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F, 0.1F, -0.15F))
                .texOffs(36, 38).addBox(-3.5F, 11.8F, 2.1F, 7.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F, -0.2F, -0.15F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("legs_r", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-2.5F, -0.55F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F, -0.25F, 0.05F))
                .texOffs(72, 38).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.2F, 0.0F, 0.05F))
                .texOffs(4, 44).addBox(-0.5F, 5.7F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.1F, 0.1F))
                .texOffs(104, 29).addBox(-2.925F, 0.5F, -1.5F, 1.0F, 5.0F, 3.0F, new CubeDeformation(-0.175F, 0.0F, 0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition bootsR = rightLeg.addOrReplaceChild("boots_r", CubeListBuilder.create()
                .texOffs(72, 18).addBox(-2.5F, 7.3F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F, -0.1F, 0.0F))
                .texOffs(98, 38).addBox(-2.5F, 10.25F, -3.6F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.05F, 0.2F))
                .texOffs(0, 38).addBox(-2.5F, 6.95F, -2.5F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.1F, -0.05F, 0.1F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        bootsR.addOrReplaceChild("boots_ice_r", CubeListBuilder.create()
                .texOffs(94, 38).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F, 0.0F, 0.1F)),
                PartPose.offsetAndRotation(-2.6F, 8.2F, 0.0F, 0.0F, 0.0F, rad(20.0F)));
        bootsR.addOrReplaceChild("boots_ice_r_2", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-0.5F, -1.7F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F, 0.1F, 0.0F)),
                PartPose.offsetAndRotation(-2.6F, 8.6F, -1.6F, rad(-15.0F), 0.0F, rad(35.0F)));
        PartDefinition helmHornL = helm.addOrReplaceChild("helm_horn_l", CubeListBuilder.create()
                .mirror().texOffs(52, 38).addBox(-1.0F, -3.5F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.1F, -0.1F, 0.1F)).mirror(false),
                PartPose.offsetAndRotation(4.4F, -7.0F, -1.0F, rad(-15.0F), 0.0F, rad(55.0F)));
        PartDefinition helmHornL2 = helmHornL.addOrReplaceChild("helm_horn_l_2", CubeListBuilder.create()
                .mirror().texOffs(60, 38).addBox(-1.0F, -3.45F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.15F, -0.25F, -0.15F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, rad(-30.0F), 0.0F, rad(-30.0F)));
        helmHornL2.addOrReplaceChild("helm_horn_l_3", CubeListBuilder.create()
                .mirror().texOffs(82, 38).addBox(-0.5F, -2.8F, -0.5F, 1.0F, 3.0F, 1.0F).mirror(false),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, rad(-30.0F), 0.0F, rad(-25.0F)));
        PartDefinition chestArmL = leftArm.addOrReplaceChild("chest_arm_l", CubeListBuilder.create()
                .mirror().texOffs(48, 18).addBox(-1.6F, -3.1F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F, 0.2F, 0.1F)).mirror(false)
                .mirror().texOffs(30, 29).addBox(-1.9F, -1.2F, -3.5F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.1F, 0.0F, -0.2F)).mirror(false)
                .mirror().texOffs(0, 18).addBox(-1.45F, 4.6F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(-0.05F, 0.0F, -0.05F)).mirror(false)
                .mirror().texOffs(56, 29).addBox(-1.5F, 0.8F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(-0.15F, 0.2F, -0.15F)).mirror(false),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        chestArmL.addOrReplaceChild("chest_spike_l", CubeListBuilder.create()
                .mirror().texOffs(86, 38).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.1F, 0.2F, 0.1F)).mirror(false),
                PartPose.offsetAndRotation(2.0F, -3.2F, 0.0F, 0.0F, 0.0F, rad(25.0F)));
        chestArmL.addOrReplaceChild("chest_spike_l_2", CubeListBuilder.create()
                .mirror().texOffs(90, 38).addBox(-0.5F, -2.6F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)).mirror(false),
                PartPose.offsetAndRotation(3.4F, -2.4F, 0.0F, 0.0F, 0.0F, rad(50.0F)));
        chestArmL.addOrReplaceChild("chest_fin_l", CubeListBuilder.create()
                .mirror().texOffs(68, 38).addBox(-0.5F, -1.25F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F, -0.25F, 0.0F)).mirror(false),
                PartPose.offset(3.5F, 6.0F, 0.0F));
        leftLeg.addOrReplaceChild("legs_l", CubeListBuilder.create()
                .mirror().texOffs(86, 0).addBox(-2.5F, -0.55F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F, -0.25F, 0.05F)).mirror(false)
                .mirror().texOffs(72, 38).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.2F, 0.0F, 0.05F)).mirror(false)
                .mirror().texOffs(4, 44).addBox(-0.5F, 5.7F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.1F, 0.1F)).mirror(false)
                .mirror().texOffs(104, 29).addBox(1.925F, 0.5F, -1.5F, 1.0F, 5.0F, 3.0F, new CubeDeformation(-0.175F, 0.0F, 0.0F)).mirror(false),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition bootsL = leftLeg.addOrReplaceChild("boots_l", CubeListBuilder.create()
                .mirror().texOffs(72, 18).addBox(-2.5F, 7.3F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F, -0.1F, 0.0F)).mirror(false)
                .mirror().texOffs(98, 38).addBox(-2.5F, 10.25F, -3.6F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.05F, 0.2F)).mirror(false)
                .mirror().texOffs(0, 38).addBox(-2.5F, 6.95F, -2.5F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.1F, -0.05F, 0.1F)).mirror(false),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        bootsL.addOrReplaceChild("boots_ice_l", CubeListBuilder.create()
                .mirror().texOffs(94, 38).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F, 0.0F, 0.1F)).mirror(false),
                PartPose.offsetAndRotation(2.6F, 8.2F, 0.0F, 0.0F, 0.0F, rad(-20.0F)));
        bootsL.addOrReplaceChild("boots_ice_l_2", CubeListBuilder.create()
                .mirror().texOffs(0, 44).addBox(-0.5F, -1.7F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F, 0.1F, 0.0F)).mirror(false),
                PartPose.offsetAndRotation(2.6F, 8.6F, -1.6F, rad(-15.0F), 0.0F, rad(-35.0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public BloodArmorModel show(EquipmentSlot slot) {
        helm.forEach(p -> p.visible = slot == EquipmentSlot.HEAD);
        chest.forEach(p -> p.visible = slot == EquipmentSlot.CHEST);
        legs.forEach(p -> p.visible = slot == EquipmentSlot.LEGS);
        boots.forEach(p -> p.visible = slot == EquipmentSlot.FEET);
        return this;
    }
}
