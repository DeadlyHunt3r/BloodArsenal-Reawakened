package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SleeperModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("sleeper"), "main");
    public static final float SCALE = 3.5F;
    public static final String[][] GROUPS = {
            {"thigh_r", "thigh_l", "shin_r", "shin_l", "foot_r", "foot_l"},
            {"hand_r", "hand_l", "thumb_r", "thumb_l", "finger_r0", "finger_r1", "finger_r2", "finger_r3", "finger_l0", "finger_l1", "finger_l2", "finger_l3",
                    "finger_r0_tip", "finger_r1_tip", "finger_r2_tip", "finger_r3_tip", "finger_l0_tip", "finger_l1_tip", "finger_l2_tip", "finger_l3_tip",
                    "forearm_r", "forearm_l", "arm_r", "arm_l"},
            {"wing_r", "wing_r_mid", "wing_l", "wing_l_mid", "wing_l_tip"},
            {"pelvis", "drape", "torso", "plate_r", "plate_l", "cape", "cape_low"},
            {"neck", "head", "jaw"}
    };

    private final ModelPart root;
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Map<ModelPart, ModelPart> parents = new HashMap<>();
    private final List<ModelPart> all = new ArrayList<>();

    public SleeperModel(ModelPart root) {
        this.root = root;
        collect(root, null);
    }

    private void collect(ModelPart part, ModelPart parent) {
        for (Map.Entry<String, ModelPart> entry : children(part).entrySet()) {
            parts.put(entry.getKey(), entry.getValue());
            parents.put(entry.getValue(), parent);
            all.add(entry.getValue());
            collect(entry.getValue(), entry.getValue());
        }
    }

    private static Map<String, ModelPart> children(ModelPart part) {
        Map<String, ModelPart> found = new HashMap<>();
        for (String name : NAMES) {
            if (part.hasChild(name)) found.put(name, part.getChild(name));
        }
        return found;
    }

    private static final String[] NAMES = {"pelvis", "drape", "thigh_r", "shin_r", "foot_r", "thigh_l", "shin_l", "foot_l", "torso", "plate_r", "plate_l", "neck", "head", "jaw", "arm_r", "forearm_r", "hand_r", "finger_r0", "finger_r0_tip", "finger_r1", "finger_r1_tip", "finger_r2", "finger_r2_tip", "finger_r3", "finger_r3_tip", "thumb_r", "arm_l", "forearm_l", "hand_l", "finger_l0", "finger_l0_tip", "finger_l1", "finger_l1_tip", "finger_l2", "finger_l2_tip", "finger_l3", "finger_l3_tip", "thumb_l", "wing_r", "wing_r_mid", "wing_l", "wing_l_mid", "wing_l_tip", "cape", "cape_low"};

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition pelvis = root.addOrReplaceChild("pelvis", CubeListBuilder.create()
                .texOffs(112, 65).addBox(-10.0F, -5.0F, -6.0F, 20.0F, 10.0F, 12.0F)
                .texOffs(154, 111).addBox(-10.5F, -6.0F, -6.5F, 21.0F, 2.5F, 13.0F),
                PartPose.offset(0.0F, -15.0F, 5.0F));
        pelvis.addOrReplaceChild("drape", CubeListBuilder.create()
                .texOffs(48, 130).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 13.0F, 1.5F),
                PartPose.offsetAndRotation(0.0F, -3.5F, -6.5F, rad(-58.0F), 0.0F, 0.0F));
        PartDefinition thighR = pelvis.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-4.5F, -4.5F, -18.0F, 9.0F, 9.0F, 20.0F),
                PartPose.offsetAndRotation(-6.0F, 2.0F, -3.0F, rad(29.0F), 0.0F, 0.0F));
        PartDefinition shinR = thighR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-4.0F, -3.5F, -1.5F, 8.0F, 7.5F, 23.0F)
                .texOffs(12, 146).addBox(-4.5F, -4.5F, -3.0F, 9.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, rad(-29.0F), 0.0F, 0.0F));
        shinR.addOrReplaceChild("foot_r", CubeListBuilder.create()
                .texOffs(210, 130).addBox(-3.5F, -7.0F, -0.5F, 7.0F, 10.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 21.0F));
        PartDefinition thighL = pelvis.addOrReplaceChild("thigh_l", CubeListBuilder.create()
                .texOffs(58, 36).addBox(-4.5F, -4.5F, -18.0F, 9.0F, 9.0F, 20.0F),
                PartPose.offsetAndRotation(6.0F, 2.0F, -3.0F, rad(29.0F), 0.0F, 0.0F));
        PartDefinition shinL = thighL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(172, 0).addBox(-4.0F, -3.5F, -1.5F, 8.0F, 7.5F, 23.0F)
                .texOffs(38, 146).addBox(-4.5F, -4.5F, -3.0F, 9.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, rad(-29.0F), 0.0F, 0.0F));
        shinL.addOrReplaceChild("foot_l", CubeListBuilder.create()
                .texOffs(232, 130).addBox(-3.5F, -7.0F, -0.5F, 7.0F, 10.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 21.0F));
        PartDefinition torso = pelvis.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 90).addBox(-9.0F, -10.0F, -5.5F, 18.0F, 10.0F, 11.0F)
                .texOffs(176, 65).addBox(-12.0F, -27.0F, 2.5F, 24.0F, 17.0F, 4.5F)
                .texOffs(164, 36).addBox(-12.0F, -27.0F, -6.0F, 4.0F, 17.0F, 8.5F)
                .texOffs(190, 36).addBox(8.0F, -27.0F, -6.0F, 4.0F, 17.0F, 8.5F)
                .texOffs(102, 90).addBox(-12.5F, -32.0F, -6.5F, 25.0F, 5.0F, 14.0F)
                .texOffs(150, 172).addBox(-8.0F, -24.0F, -4.5F, 6.0F, 1.5F, 1.5F)
                .texOffs(166, 172).addBox(2.0F, -24.0F, -4.5F, 6.0F, 1.5F, 1.5F)
                .texOffs(182, 172).addBox(-8.0F, -20.0F, -4.5F, 5.0F, 1.5F, 1.5F)
                .texOffs(196, 172).addBox(3.0F, -20.0F, -4.5F, 5.0F, 1.5F, 1.5F)
                .texOffs(210, 172).addBox(-8.0F, -16.0F, -4.5F, 3.5F, 1.5F, 1.5F)
                .texOffs(222, 172).addBox(4.5F, -16.0F, -4.5F, 3.5F, 1.5F, 1.5F)
                .texOffs(100, 166).addBox(-1.0F, -27.0F, -5.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(72, 130).addBox(-9.5F, -11.0F, -6.0F, 19.0F, 1.5F, 12.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, rad(16.0F), 0.0F, 0.0F));
        torso.addOrReplaceChild("plate_r", CubeListBuilder.create()
                .texOffs(42, 111).addBox(0.0F, 0.0F, -2.0F, 8.0F, 16.0F, 2.0F),
                PartPose.offset(-8.0F, -27.0F, -6.0F));
        torso.addOrReplaceChild("plate_l", CubeListBuilder.create()
                .texOffs(62, 111).addBox(-8.0F, 0.0F, -2.0F, 8.0F, 16.0F, 2.0F),
                PartPose.offset(8.0F, -27.0F, -6.0F));
        PartDefinition neck = torso.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(178, 130).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 6.0F, 8.0F)
                .texOffs(134, 130).addBox(-5.5F, -3.0F, -5.5F, 11.0F, 3.0F, 11.0F),
                PartPose.offset(0.0F, -32.0F, 0.5F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 65).addBox(-7.0F, -14.0F, -7.0F, 14.0F, 11.0F, 14.0F)
                .texOffs(118, 172).addBox(-7.0F, -10.0F, -8.0F, 14.0F, 2.0F, 1.5F)
                .texOffs(108, 166).addBox(-1.0F, -8.5F, -8.5F, 2.0F, 3.5F, 1.5F)
                .texOffs(192, 146).addBox(-6.5F, -18.0F, -6.0F, 2.0F, 4.5F, 2.0F)
                .texOffs(176, 146).addBox(-3.0F, -20.0F, -7.0F, 2.0F, 6.5F, 2.0F)
                .texOffs(184, 146).addBox(1.0F, -20.0F, -7.0F, 2.0F, 6.5F, 2.0F)
                .texOffs(200, 146).addBox(4.5F, -18.0F, -6.0F, 2.0F, 4.5F, 2.0F)
                .texOffs(128, 146).addBox(-1.0F, -21.5F, -7.5F, 2.0F, 8.0F, 2.0F)
                .texOffs(82, 111).addBox(-7.4F, -15.0F, -7.4F, 14.8F, 1.5F, 14.8F),
                PartPose.offsetAndRotation(0.0F, -4.0F, -1.0F, rad(30.0F), 0.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 130).addBox(-6.0F, 0.0F, -11.5F, 12.0F, 4.0F, 12.0F),
                PartPose.offset(0.0F, -3.0F, 4.5F));
        PartDefinition armR = torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(180, 90).addBox(-5.0F, -5.0F, -5.5F, 10.0F, 8.0F, 11.0F)
                .texOffs(54, 0).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 25.0F, 7.0F),
                PartPose.offsetAndRotation(-15.0F, -28.0F, 0.0F, rad(-14.0F), 0.0F, rad(-6.0F)));
        PartDefinition forearmR = armR.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(116, 36).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 23.0F, 6.0F)
                .texOffs(64, 146).addBox(-4.0F, 16.5F, -4.0F, 8.0F, 3.5F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 22.5F, 0.0F, rad(-22.0F), 0.0F, 0.0F));
        PartDefinition handR = forearmR.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(136, 146).addBox(-3.5F, 0.0F, -1.5F, 7.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 22.5F, 0.0F, rad(-62.0F), 0.0F, 0.0F));
        PartDefinition fingerR0 = handR.addOrReplaceChild("finger_r0", CubeListBuilder.create()
                .texOffs(116, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(-2.6F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerR0.addOrReplaceChild("finger_r0_tip", CubeListBuilder.create()
                .texOffs(54, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        PartDefinition fingerR1 = handR.addOrReplaceChild("finger_r1", CubeListBuilder.create()
                .texOffs(124, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(-0.85F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerR1.addOrReplaceChild("finger_r1_tip", CubeListBuilder.create()
                .texOffs(62, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        PartDefinition fingerR2 = handR.addOrReplaceChild("finger_r2", CubeListBuilder.create()
                .texOffs(132, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(0.9F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerR2.addOrReplaceChild("finger_r2_tip", CubeListBuilder.create()
                .texOffs(70, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        PartDefinition fingerR3 = handR.addOrReplaceChild("finger_r3", CubeListBuilder.create()
                .texOffs(140, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(2.65F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerR3.addOrReplaceChild("finger_r3_tip", CubeListBuilder.create()
                .texOffs(78, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        handR.addOrReplaceChild("thumb_r", CubeListBuilder.create()
                .texOffs(148, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(3.6F, 2.0F, -0.3F, rad(10.0F), 0.0F, rad(-40.0F)));
        PartDefinition armL = torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(0, 111).addBox(-5.0F, -5.0F, -5.5F, 10.0F, 8.0F, 11.0F)
                .texOffs(82, 0).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 25.0F, 7.0F),
                PartPose.offsetAndRotation(15.0F, -28.0F, 0.0F, rad(-14.0F), 0.0F, rad(6.0F)));
        PartDefinition forearmL = armL.addOrReplaceChild("forearm_l", CubeListBuilder.create()
                .texOffs(140, 36).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 23.0F, 6.0F)
                .texOffs(96, 146).addBox(-4.0F, 16.5F, -4.0F, 8.0F, 3.5F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 22.5F, 0.0F, rad(-22.0F), 0.0F, 0.0F));
        PartDefinition handL = forearmL.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(156, 146).addBox(-3.5F, 0.0F, -1.5F, 7.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 22.5F, 0.0F, rad(-62.0F), 0.0F, 0.0F));
        PartDefinition fingerL0 = handL.addOrReplaceChild("finger_l0", CubeListBuilder.create()
                .texOffs(156, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(-2.6F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerL0.addOrReplaceChild("finger_l0_tip", CubeListBuilder.create()
                .texOffs(86, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        PartDefinition fingerL1 = handL.addOrReplaceChild("finger_l1", CubeListBuilder.create()
                .texOffs(164, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(-0.85F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerL1.addOrReplaceChild("finger_l1_tip", CubeListBuilder.create()
                .texOffs(94, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        PartDefinition fingerL2 = handL.addOrReplaceChild("finger_l2", CubeListBuilder.create()
                .texOffs(172, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(0.9F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerL2.addOrReplaceChild("finger_l2_tip", CubeListBuilder.create()
                .texOffs(102, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        PartDefinition fingerL3 = handL.addOrReplaceChild("finger_l3", CubeListBuilder.create()
                .texOffs(180, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(2.65F, 5.8F, 0.0F, rad(12.0F), 0.0F, 0.0F));
        fingerL3.addOrReplaceChild("finger_l3_tip", CubeListBuilder.create()
                .texOffs(110, 172).addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, rad(18.0F), 0.0F, 0.0F));
        handL.addOrReplaceChild("thumb_l", CubeListBuilder.create()
                .texOffs(188, 166).addBox(-0.8F, 0.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(-3.6F, 2.0F, -0.3F, rad(10.0F), 0.0F, rad(40.0F)));
        PartDefinition wingR = torso.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(58, 90).addBox(-1.75F, -15.0F, -1.75F, 3.5F, 16.0F, 3.5F)
                .texOffs(36, 166).addBox(-7.5F, -14.0F, -0.6F, 6.0F, 4.0F, 1.2F)
                .texOffs(0, 166).addBox(-8.5F, -10.0F, -0.6F, 7.0F, 4.0F, 1.2F)
                .texOffs(52, 166).addBox(-7.5F, -6.0F, -0.6F, 6.0F, 4.0F, 1.2F)
                .texOffs(30, 172).addBox(-5.5F, -2.0F, -0.6F, 4.0F, 3.0F, 1.2F),
                PartPose.offsetAndRotation(-6.0F, -26.0F, 7.5F, rad(-28.0F), rad(20.0F), rad(-38.0F)));
        wingR.addOrReplaceChild("wing_r_mid", CubeListBuilder.create()
                .texOffs(0, 146).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(224, 160).addBox(-10.2F, -9.0F, -0.6F, 9.0F, 4.0F, 1.2F)
                .texOffs(172, 160).addBox(-13.2F, -5.0F, -0.6F, 12.0F, 4.0F, 1.2F)
                .texOffs(0, 172).addBox(-14.2F, -1.0F, -0.6F, 13.0F, 3.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, rad(-22.0F)));
        PartDefinition wingL = torso.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(74, 90).addBox(-1.75F, -15.0F, -1.75F, 3.5F, 16.0F, 3.5F)
                .texOffs(68, 166).addBox(1.5F, -14.0F, -0.6F, 6.0F, 4.0F, 1.2F)
                .texOffs(18, 166).addBox(1.5F, -10.0F, -0.6F, 7.0F, 4.0F, 1.2F)
                .texOffs(84, 166).addBox(1.5F, -6.0F, -0.6F, 6.0F, 4.0F, 1.2F)
                .texOffs(42, 172).addBox(1.5F, -2.0F, -0.6F, 4.0F, 3.0F, 1.2F),
                PartPose.offsetAndRotation(6.0F, -26.0F, 7.5F, rad(-28.0F), rad(-20.0F), rad(38.0F)));
        PartDefinition wingLMid = wingL.addOrReplaceChild("wing_l_mid", CubeListBuilder.create()
                .texOffs(90, 90).addBox(-1.5F, -16.0F, -1.5F, 3.0F, 17.0F, 3.0F)
                .texOffs(200, 160).addBox(1.2F, -15.0F, -0.6F, 10.0F, 4.0F, 1.2F)
                .texOffs(112, 160).addBox(1.2F, -11.0F, -0.6F, 13.0F, 4.0F, 1.2F)
                .texOffs(78, 160).addBox(1.2F, -7.0F, -0.6F, 15.0F, 4.0F, 1.2F)
                .texOffs(42, 160).addBox(1.2F, -3.0F, -0.6F, 16.0F, 4.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, rad(22.0F)));
        wingLMid.addOrReplaceChild("wing_l_tip", CubeListBuilder.create()
                .texOffs(142, 111).addBox(-1.25F, -13.0F, -1.25F, 2.5F, 14.0F, 2.5F)
                .texOffs(142, 160).addBox(1.0F, -13.0F, -0.6F, 13.0F, 4.0F, 1.2F)
                .texOffs(0, 160).addBox(1.0F, -9.0F, -0.6F, 19.0F, 4.0F, 1.2F)
                .texOffs(208, 146).addBox(1.0F, -5.0F, -0.6F, 22.0F, 4.0F, 1.2F)
                .texOffs(196, 166).addBox(1.0F, -1.0F, -0.6F, 20.0F, 3.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.0F, 0.0F, rad(25.0F)));
        PartDefinition cape = torso.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12.5F, 0.0F, 0.0F, 25.0F, 34.0F, 1.5F),
                PartPose.offsetAndRotation(0.0F, -31.0F, 7.2F, rad(2.0F), 0.0F, 0.0F));
        cape.addOrReplaceChild("cape_low", CubeListBuilder.create()
                .texOffs(56, 65).addBox(-13.0F, 0.0F, 0.0F, 26.0F, 21.0F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 34.0F, 0.0F, rad(14.0F), 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public ModelPart part(String name) {
        return parts.get(name);
    }

    public void reset() {
        for (ModelPart part : all) part.resetPose();
    }

    public void turn(String name, float x, float y, float z) {
        ModelPart part = parts.get(name);
        part.xRot += x * Mth.DEG_TO_RAD;
        part.yRot += y * Mth.DEG_TO_RAD;
        part.zRot += z * Mth.DEG_TO_RAD;
    }

    public void hide(String name, boolean hidden) {
        parts.get(name).visible = !hidden;
    }

    public void render(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        for (ModelPart part : all) part.skipDraw = false;
        root.render(pose, consumer, light, overlay, r, g, b, a);
    }

    public void renderGroup(int group, PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        for (ModelPart part : all) part.skipDraw = true;
        for (String name : GROUPS[group]) parts.get(name).skipDraw = false;
        root.render(pose, consumer, light, overlay, r, g, b, a);
        for (ModelPart part : all) part.skipDraw = false;
    }

    public Vec3 point(PoseStack pose, String name, float x, float y, float z) {
        List<ModelPart> chain = new ArrayList<>();
        for (ModelPart part = parts.get(name); part != null; part = parents.get(part)) chain.add(0, part);
        pose.pushPose();
        for (ModelPart part : chain) part.translateAndRotate(pose);
        Vector4f v = new Vector4f(x / 16.0F, y / 16.0F, z / 16.0F, 1.0F);
        v.mul(pose.last().pose());
        pose.popPose();
        return new Vec3(v.x(), v.y(), v.z());
    }
}
