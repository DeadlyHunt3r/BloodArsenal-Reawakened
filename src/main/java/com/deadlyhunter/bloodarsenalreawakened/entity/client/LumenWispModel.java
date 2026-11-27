package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.LumenWispEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LumenWispModel extends HierarchicalModel<LumenWispEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("lumen_wisp"), "main");
    private static final int SHARDS = 4;
    private static final int FEATHERS = 3;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart ringA;
    private final ModelPart ringB;
    private final ModelPart shards;
    private final ModelPart tail;
    private final ModelPart[] shard = new ModelPart[SHARDS];
    private final ModelPart[] feathers = new ModelPart[FEATHERS * 2];

    public LumenWispModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.ringA = body.getChild("ring_a").getChild("ring_a_spin");
        this.ringB = body.getChild("ring_b").getChild("ring_b_spin");
        this.shards = body.getChild("shards");
        this.tail = body.getChild("tail");
        for (int i = 0; i < SHARDS; i++) shard[i] = shards.getChild("shard_" + i);
        for (int i = 0; i < FEATHERS; i++) {
            feathers[i] = body.getChild("wing_l").getChild("wing_l_" + i);
            feathers[FEATHERS + i] = body.getChild("wing_r").getChild("wing_r_" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -3.5F, -3.5F, 7.0F, 7.0F, 7.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("facets", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-3.2F, -3.2F, -3.0F, 6.4F, 6.4F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(45.0F)));
        PartDefinition wingL = body.addOrReplaceChild("wing_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.0F, -1.5F, 2.0F, 0.0F, rad(-35.0F), 0.0F));
        wingL.addOrReplaceChild("wing_l_0", CubeListBuilder.create()
                .texOffs(0, 22).addBox(0.0F, -0.9F, -0.4F, 9.0F, 1.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-62.0F)));
        wingL.addOrReplaceChild("wing_l_1", CubeListBuilder.create()
                .texOffs(40, 22).addBox(0.0F, -0.9F, -0.4F, 8.0F, 1.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.3F, 0.0F, 0.0F, rad(-38.0F)));
        wingL.addOrReplaceChild("wing_l_2", CubeListBuilder.create()
                .texOffs(18, 25).addBox(0.0F, -0.9F, -0.4F, 6.5F, 1.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.6F, 0.0F, 0.0F, rad(-14.0F)));
        PartDefinition wingR = body.addOrReplaceChild("wing_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.0F, -1.5F, 2.0F, 0.0F, rad(35.0F), 0.0F));
        wingR.addOrReplaceChild("wing_r_0", CubeListBuilder.create()
                .texOffs(20, 22).addBox(-9.0F, -0.9F, -0.4F, 9.0F, 1.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(62.0F)));
        wingR.addOrReplaceChild("wing_r_1", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-8.0F, -0.9F, -0.4F, 8.0F, 1.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.3F, 0.0F, 0.0F, rad(38.0F)));
        wingR.addOrReplaceChild("wing_r_2", CubeListBuilder.create()
                .texOffs(34, 25).addBox(-6.5F, -0.9F, -0.4F, 6.5F, 1.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.6F, 0.0F, 0.0F, rad(14.0F)));
        PartDefinition ringA = body.addOrReplaceChild("ring_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(14.0F), 0.0F, rad(8.0F)));
        PartDefinition ringASpin = ringA.addOrReplaceChild("ring_a_spin", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        ringASpin.addOrReplaceChild("ring_a_0", CubeListBuilder.create()
                .texOffs(50, 25).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(9.5F, 0.0F, 0.0F, 0.0F, rad(-90.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_1", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(8.777F, 0.0F, 3.635F, 0.0F, rad(-112.5F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_2", CubeListBuilder.create()
                .texOffs(12, 28).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(6.718F, 0.0F, 6.718F, 0.0F, rad(-135.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_3", CubeListBuilder.create()
                .texOffs(24, 28).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.635F, 0.0F, 8.777F, 0.0F, rad(-157.5F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_4", CubeListBuilder.create()
                .texOffs(36, 28).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 9.5F, 0.0F, rad(-180.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_5", CubeListBuilder.create()
                .texOffs(48, 28).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.635F, 0.0F, 8.777F, 0.0F, rad(-202.5F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_6", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-6.718F, 0.0F, 6.718F, 0.0F, rad(-225.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_7", CubeListBuilder.create()
                .texOffs(12, 30).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-8.777F, 0.0F, 3.635F, 0.0F, rad(-247.5F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_8", CubeListBuilder.create()
                .texOffs(24, 30).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-9.5F, 0.0F, 0.0F, 0.0F, rad(-270.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_9", CubeListBuilder.create()
                .texOffs(36, 30).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-8.777F, 0.0F, -3.635F, 0.0F, rad(-292.5F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_10", CubeListBuilder.create()
                .texOffs(48, 30).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-6.718F, 0.0F, -6.718F, 0.0F, rad(-315.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_11", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.635F, 0.0F, -8.777F, 0.0F, rad(-337.5F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_12", CubeListBuilder.create()
                .texOffs(12, 32).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -9.5F, 0.0F, rad(-360.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_13", CubeListBuilder.create()
                .texOffs(24, 32).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.635F, 0.0F, -8.777F, 0.0F, rad(-382.5F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_14", CubeListBuilder.create()
                .texOffs(36, 32).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(6.718F, 0.0F, -6.718F, 0.0F, rad(-405.0F), 0.0F));
        ringASpin.addOrReplaceChild("ring_a_15", CubeListBuilder.create()
                .texOffs(48, 32).addBox(-2.015F, -0.5F, -0.5F, 4.031F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(8.777F, 0.0F, -3.635F, 0.0F, rad(-427.5F), 0.0F));
        PartDefinition ringB = body.addOrReplaceChild("ring_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, rad(70.0F), rad(25.0F), 0.0F));
        PartDefinition ringBSpin = ringB.addOrReplaceChild("ring_b_spin", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_0", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(7.5F, 0.0F, 0.0F, 0.0F, rad(-90.0F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_1", CubeListBuilder.create()
                .texOffs(10, 34).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(6.757F, 0.0F, 3.254F, 0.0F, rad(-115.714F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_2", CubeListBuilder.create()
                .texOffs(20, 34).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(4.676F, 0.0F, 5.864F, 0.0F, rad(-141.429F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_3", CubeListBuilder.create()
                .texOffs(30, 34).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.669F, 0.0F, 7.312F, 0.0F, rad(-167.143F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_4", CubeListBuilder.create()
                .texOffs(40, 34).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.669F, 0.0F, 7.312F, 0.0F, rad(-192.857F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_5", CubeListBuilder.create()
                .texOffs(50, 34).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-4.676F, 0.0F, 5.864F, 0.0F, rad(-218.571F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_6", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-6.757F, 0.0F, 3.254F, 0.0F, rad(-244.286F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_7", CubeListBuilder.create()
                .texOffs(10, 36).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-7.5F, 0.0F, 0.0F, 0.0F, rad(-270.0F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_8", CubeListBuilder.create()
                .texOffs(20, 36).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-6.757F, 0.0F, -3.254F, 0.0F, rad(-295.714F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_9", CubeListBuilder.create()
                .texOffs(30, 36).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-4.676F, 0.0F, -5.864F, 0.0F, rad(-321.429F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_10", CubeListBuilder.create()
                .texOffs(40, 36).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.669F, 0.0F, -7.312F, 0.0F, rad(-347.143F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_11", CubeListBuilder.create()
                .texOffs(50, 36).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.669F, 0.0F, -7.312F, 0.0F, rad(-372.857F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_12", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(4.676F, 0.0F, -5.864F, 0.0F, rad(-398.571F), 0.0F));
        ringBSpin.addOrReplaceChild("ring_b_13", CubeListBuilder.create()
                .texOffs(10, 38).addBox(-1.833F, -0.5F, -0.5F, 3.666F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(6.757F, 0.0F, -3.254F, 0.0F, rad(-424.286F), 0.0F));
        PartDefinition shards = body.addOrReplaceChild("shards", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        shards.addOrReplaceChild("shard_0", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-0.9F, -2.8F, -0.9F, 1.8F, 5.6F, 1.8F),
                PartPose.offsetAndRotation(12.5F, 1.5F, 0.0F, 0.0F, 0.0F, rad(45.0F)));
        shards.addOrReplaceChild("shard_1", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-0.9F, -2.8F, -0.9F, 1.8F, 5.6F, 1.8F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 12.5F, 0.0F, rad(-90.0F), rad(45.0F)));
        shards.addOrReplaceChild("shard_2", CubeListBuilder.create()
                .texOffs(8, 14).addBox(-0.9F, -2.8F, -0.9F, 1.8F, 5.6F, 1.8F),
                PartPose.offsetAndRotation(-12.5F, 1.5F, 0.0F, 0.0F, rad(-180.0F), rad(45.0F)));
        shards.addOrReplaceChild("shard_3", CubeListBuilder.create()
                .texOffs(16, 14).addBox(-0.9F, -2.8F, -0.9F, 1.8F, 5.6F, 1.8F),
                PartPose.offsetAndRotation(0.0F, -1.5F, -12.5F, 0.0F, rad(-270.0F), rad(45.0F)));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.5F, 3.0F)
                .texOffs(36, 14).addBox(-1.0F, 2.5F, -1.0F, 2.0F, 2.5F, 2.0F)
                .texOffs(44, 14).addBox(-0.5F, 5.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.5F, 0.0F, 0.0F, rad(45.0F), 0.0F));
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
    public void setupAnim(LumenWispEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float charge = entity.chargeProgress(age - entity.tickCount);
        float surge = charge * charge;
        body.y += Mth.sin(age * 0.1F) * 1.2F;
        body.yRot = headYaw * Mth.DEG_TO_RAD;
        body.xRot = headPitch * Mth.DEG_TO_RAD;
        ringA.yRot = age * 0.06F + surge * 6.0F;
        ringB.yRot = -(age * 0.08F + surge * 8.0F);
        shards.yRot = age * 0.03F + surge * 4.0F;
        for (ModelPart s : shard) {
            s.x *= 1.0F - 0.5F * charge;
            s.z *= 1.0F - 0.5F * charge;
        }
        for (int i = 0; i < feathers.length; i++) {
            ModelPart f = feathers[i];
            float sign = Math.signum(f.zRot);
            f.zRot += f.zRot * 0.35F * charge + sign * Mth.sin(age * 0.15F + (i % FEATHERS) * 0.5F) * 0.06F;
        }
        tail.xRot = Mth.sin(age * 0.12F) * 0.15F;
        tail.zRot = Mth.cos(age * 0.1F) * 0.1F;
    }
}
