package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.VeinStalkerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class VeinStalkerModel extends HierarchicalModel<VeinStalkerEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("vein_stalker"), "main");
    private static final int LEGS = 4;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart sac;
    private final ModelPart[] legs = new ModelPart[LEGS * 2];

    public VeinStalkerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.sac = body.getChild("sac");
        for (int i = 0; i < LEGS; i++) {
            legs[i] = body.getChild("leg_r" + i);
            legs[LEGS + i] = body.getChild("leg_l" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-2.8F, -2.6F, -4.6F, 5.6F, 4.6F, 4.8F)
                .texOffs(26, 28).addBox(-2.2F, 1.8F, -5.0F, 1.2F, 2.6F, 1.2F)
                .texOffs(34, 28).addBox(1.0F, 1.8F, -5.0F, 1.2F, 2.6F, 1.2F),
                PartPose.offset(0.0F, 0.0F, -3.0F));
        body.addOrReplaceChild("sac", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 8.0F, 10.0F)
                .texOffs(22, 18).addBox(-0.6F, -5.2F, 0.5F, 1.2F, 1.0F, 9.0F)
                .texOffs(44, 18).addBox(-3.6F, -4.9F, 2.0F, 1.0F, 0.8F, 7.0F)
                .texOffs(0, 28).addBox(2.6F, -4.9F, 2.0F, 1.0F, 0.8F, 7.0F)
                .texOffs(16, 28).addBox(-1.2F, -1.2F, 9.6F, 2.4F, 2.4F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 2.5F, rad(18.0F), 0.0F, 0.0F));
        PartDefinition legR0 = body.addOrReplaceChild("leg_r0", CubeListBuilder.create()
                .texOffs(32, 46).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F)
                .texOffs(42, 28).addBox(-4.95F, -0.7F, -0.7F, 0.9F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(-2.8F, 0.0F, -2.2F, 0.0F, rad(-40.0F), rad(35.0F)));
        legR0.addOrReplaceChild("leg_r0_low", CubeListBuilder.create()
                .texOffs(30, 36).addBox(-15.0F, -0.4F, -0.4F, 15.0F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-110.0F)));
        PartDefinition legR1 = body.addOrReplaceChild("leg_r1", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-8.5F, -0.5F, -0.5F, 8.5F, 1.0F, 1.0F)
                .texOffs(48, 28).addBox(-4.675F, -0.7F, -0.7F, 0.85F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(-2.8F, 0.0F, -0.8F, 0.0F, rad(-15.0F), rad(35.0F)));
        legR1.addOrReplaceChild("leg_r1_low", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-14.5F, -0.4F, -0.4F, 14.5F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-8.5F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-110.0F)));
        PartDefinition legR2 = body.addOrReplaceChild("leg_r2", CubeListBuilder.create()
                .texOffs(20, 48).addBox(-8.5F, -0.5F, -0.5F, 8.5F, 1.0F, 1.0F)
                .texOffs(54, 28).addBox(-4.675F, -0.7F, -0.7F, 0.85F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(-2.8F, 0.0F, 0.8F, 0.0F, rad(15.0F), rad(35.0F)));
        legR2.addOrReplaceChild("leg_r2_low", CubeListBuilder.create()
                .texOffs(32, 40).addBox(-14.5F, -0.4F, -0.4F, 14.5F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-8.5F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-110.0F)));
        PartDefinition legR3 = body.addOrReplaceChild("leg_r3", CubeListBuilder.create()
                .texOffs(40, 48).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F)
                .texOffs(0, 36).addBox(-4.95F, -0.7F, -0.7F, 0.9F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(-2.8F, 0.0F, 2.2F, 0.0F, rad(40.0F), rad(35.0F)));
        legR3.addOrReplaceChild("leg_r3_low", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-15.0F, -0.4F, -0.4F, 15.0F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(-110.0F)));
        PartDefinition legL0 = body.addOrReplaceChild("leg_l0", CubeListBuilder.create()
                .texOffs(0, 50).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F)
                .texOffs(6, 36).addBox(4.05F, -0.7F, -0.7F, 0.9F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(2.8F, 0.0F, -2.2F, 0.0F, rad(40.0F), rad(-35.0F)));
        legL0.addOrReplaceChild("leg_l0_low", CubeListBuilder.create()
                .texOffs(32, 42).addBox(0.0F, -0.4F, -0.4F, 15.0F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(110.0F)));
        PartDefinition legL1 = body.addOrReplaceChild("leg_l1", CubeListBuilder.create()
                .texOffs(20, 50).addBox(0.0F, -0.5F, -0.5F, 8.5F, 1.0F, 1.0F)
                .texOffs(12, 36).addBox(3.825F, -0.7F, -0.7F, 0.85F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(2.8F, 0.0F, -0.8F, 0.0F, rad(15.0F), rad(-35.0F)));
        legL1.addOrReplaceChild("leg_l1_low", CubeListBuilder.create()
                .texOffs(0, 44).addBox(0.0F, -0.4F, -0.4F, 14.5F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(8.5F, 0.0F, 0.0F, 0.0F, 0.0F, rad(110.0F)));
        PartDefinition legL2 = body.addOrReplaceChild("leg_l2", CubeListBuilder.create()
                .texOffs(40, 50).addBox(0.0F, -0.5F, -0.5F, 8.5F, 1.0F, 1.0F)
                .texOffs(18, 36).addBox(3.825F, -0.7F, -0.7F, 0.85F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(2.8F, 0.0F, 0.8F, 0.0F, rad(-15.0F), rad(-35.0F)));
        legL2.addOrReplaceChild("leg_l2_low", CubeListBuilder.create()
                .texOffs(32, 44).addBox(0.0F, -0.4F, -0.4F, 14.5F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(8.5F, 0.0F, 0.0F, 0.0F, 0.0F, rad(110.0F)));
        PartDefinition legL3 = body.addOrReplaceChild("leg_l3", CubeListBuilder.create()
                .texOffs(0, 52).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F)
                .texOffs(24, 36).addBox(4.05F, -0.7F, -0.7F, 0.9F, 1.4F, 1.4F),
                PartPose.offsetAndRotation(2.8F, 0.0F, 2.2F, 0.0F, rad(-40.0F), rad(-35.0F)));
        legL3.addOrReplaceChild("leg_l3_low", CubeListBuilder.create()
                .texOffs(0, 46).addBox(0.0F, -0.4F, -0.4F, 15.0F, 0.8F, 0.8F),
                PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, rad(110.0F)));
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
    public void setupAnim(VeinStalkerEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float swell = entity.swell(age - entity.tickCount);
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;

        float pulse = 1.0F + 0.04F * Mth.sin(age * 0.25F) + swell * 0.28F;
        sac.xScale = pulse;
        sac.yScale = pulse;
        sac.zScale = 1.0F + 0.03F * Mth.sin(age * 0.25F) + swell * 0.18F;
        sac.xRot += swell * 0.25F;
        body.y += swell * 2.0F;

        float step = limbSwing * 0.6662F * 2.0F;
        for (int i = 0; i < legs.length; i++) {
            int pair = i % LEGS;
            float side = i < LEGS ? -1.0F : 1.0F;
            float phase = (pair % 2 == 0 ? 0.0F : Mth.PI) + (side < 0 ? 0.0F : Mth.PI);
            float swingY = Mth.cos(step + phase) * 0.4F * limbAmount;
            float lift = Math.abs(Mth.sin(step * 0.5F + phase)) * 0.4F * limbAmount;
            legs[i].yRot += swingY;
            legs[i].zRot += side * lift;
            if (pair == 0) legs[i].zRot -= side * swell * 0.6F;
            else legs[i].zRot += side * swell * 0.15F;
        }
        if (entity.tethering()) head.xRot += 0.2F;
    }
}
