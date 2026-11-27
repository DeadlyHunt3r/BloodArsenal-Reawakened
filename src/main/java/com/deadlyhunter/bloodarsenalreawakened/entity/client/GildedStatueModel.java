package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.GildedStatueEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GildedStatueModel extends HierarchicalModel<GildedStatueEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("gilded_statue"), "main");
    private static final float[][][] POSES = {
            {{0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}, {25.0F, 0.0F, 0.0F}, {-120.0F, 0.0F, 40.0F}, {-120.0F, 0.0F, -40.0F}, {0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}},
            {{12.0F, 0.0F, 0.0F}, {-12.0F, 0.0F, 0.0F}, {-15.0F, 0.0F, 0.0F}, {-95.0F, -10.0F, 0.0F}, {-85.0F, 10.0F, 0.0F}, {0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}},
            {{0.0F, -15.0F, 0.0F}, {0.0F, 0.0F, 0.0F}, {-5.0F, -20.0F, 0.0F}, {-100.0F, -15.0F, 0.0F}, {-40.0F, 0.0F, 25.0F}, {0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}},
            {{25.0F, 10.0F, 0.0F}, {-25.0F, 0.0F, 0.0F}, {-25.0F, 0.0F, 0.0F}, {-120.0F, 0.0F, -10.0F}, {-30.0F, 0.0F, 30.0F}, {-15.0F, 0.0F, 15.0F}, {-15.0F, 0.0F, -15.0F}}
    };

    private final ModelPart root;
    private final ModelPart[] parts;

    public GildedStatueModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        this.parts = new ModelPart[]{body, body.getChild("skirt"), body.getChild("head"), body.getChild("right_arm"),
                body.getChild("left_arm"), body.getChild("wing_r"), body.getChild("wing_l")};
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 12.0F, 5.0F)
                .texOffs(96, 47).addBox(-3.0F, 0.5F, -2.9F, 6.0F, 4.0F, 0.6F)
                .texOffs(70, 37).addBox(-4.3F, 9.5F, -2.8F, 8.6F, 1.4F, 5.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(50, 23).addBox(-4.5F, 0.0F, -3.0F, 9.0F, 7.0F, 6.0F)
                .texOffs(16, 23).addBox(-5.0F, 6.5F, -3.5F, 10.0F, 5.5F, 7.0F)
                .texOffs(0, 37).addBox(-5.2F, 10.8F, -3.7F, 10.4F, 1.2F, 7.4F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-3.5F, -7.5F, -3.5F, 7.0F, 7.5F, 7.0F)
                .texOffs(38, 37).addBox(-3.9F, -8.2F, -3.9F, 7.8F, 1.6F, 7.8F)
                .texOffs(80, 23).addBox(-3.9F, -7.0F, -0.3F, 7.8F, 8.0F, 4.4F)
                .texOffs(44, 47).addBox(-1.6F, 0.0F, -1.6F, 3.2F, 1.2F, 3.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-2.2F, -1.5F, -2.0F, 4.0F, 10.0F, 4.0F)
                .texOffs(100, 37).addBox(-2.4F, 7.5F, -2.2F, 4.4F, 1.2F, 4.4F)
                .texOffs(20, 47).addBox(-1.5F, 8.5F, -1.3F, 2.6F, 3.5F, 2.6F),
                PartPose.offset(-5.2F, 1.5F, 0.0F));
        body.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.6F, -9.0F, 0.0F, 5.6F, 21.0F, 1.2F)
                .texOffs(58, 0).addBox(-3.6F, -6.0F, 1.0F, 4.0F, 16.0F, 1.0F)
                .texOffs(60, 47).addBox(-5.2F, -11.0F, -0.2F, 6.4F, 2.6F, 1.6F),
                PartPose.offsetAndRotation(-2.0F, 1.5F, 2.5F, rad(14.0F), rad(-20.0F), rad(8.0F)));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-1.8F, -1.5F, -2.0F, 4.0F, 10.0F, 4.0F)
                .texOffs(0, 47).addBox(-2.0F, 7.5F, -2.2F, 4.4F, 1.2F, 4.4F)
                .texOffs(32, 47).addBox(-1.1F, 8.5F, -1.3F, 2.6F, 3.5F, 2.6F),
                PartPose.offset(5.2F, 1.5F, 0.0F));
        body.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1.0F, -9.0F, 0.0F, 5.6F, 21.0F, 1.2F)
                .texOffs(68, 0).addBox(-0.4F, -6.0F, 1.0F, 4.0F, 16.0F, 1.0F)
                .texOffs(78, 47).addBox(-1.2F, -11.0F, -0.2F, 6.4F, 2.6F, 1.6F),
                PartPose.offsetAndRotation(2.0F, 1.5F, 2.5F, rad(14.0F), rad(20.0F), rad(-8.0F)));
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
    public void setupAnim(GildedStatueEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float[][] pose = POSES[Mth.clamp(entity.statuePose(), 0, POSES.length - 1)];
        for (int i = 0; i < parts.length; i++) {
            parts[i].xRot += rad(pose[i][0]);
            parts[i].yRot += rad(pose[i][1]);
            parts[i].zRot += rad(pose[i][2]);
        }
    }
}
