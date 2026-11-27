package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SkyrayEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SkyrayModel extends HierarchicalModel<SkyrayEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("skyray"), "main");

    private final ModelPart root;
    private final ModelPart[] wingL = new ModelPart[3];
    private final ModelPart[] wingR = new ModelPart[3];
    private final ModelPart[] tail = new ModelPart[3];
    private final ModelPart finL;
    private final ModelPart finR;

    public SkyrayModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        wingL[0] = body.getChild("wing_l");
        wingL[1] = wingL[0].getChild("wing_l_mid");
        wingL[2] = wingL[1].getChild("wing_l_tip");
        wingR[0] = body.getChild("wing_r");
        wingR[1] = wingR[0].getChild("wing_r_mid");
        wingR[2] = wingR[1].getChild("wing_r_tip");
        tail[0] = body.getChild("tail_1");
        tail[1] = tail[0].getChild("tail_2");
        tail[2] = tail[1].getChild("tail_3");
        finL = body.getChild("fin_l");
        finR = body.getChild("fin_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -1.5F, -7.0F, 10.0F, 3.0F, 14.0F)
                .texOffs(0, 73).addBox(-4.0F, -1.0F, -9.5F, 8.0F, 2.0F, 2.6F)
                .texOffs(0, 56).addBox(-3.0F, -2.1F, -5.0F, 6.0F, 0.8F, 9.0F),
                PartPose.offset(0.0F, 20.0F, 0.0F));
        body.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(22, 73).addBox(-0.6F, -0.5F, -4.0F, 1.2F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, 0.0F, -9.3F, rad(-10.0F), 0.0F, 0.0F));
        PartDefinition wingR = body.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-8.0F, -1.0F, -6.5F, 8.0F, 2.0F, 12.0F),
                PartPose.offset(-5.0F, 0.0F, 0.0F));
        PartDefinition wingRMid = wingR.addOrReplaceChild("wing_r_mid", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-7.0F, -0.6F, -4.5F, 7.0F, 1.2F, 8.5F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, rad(14.0F), 0.0F));
        wingRMid.addOrReplaceChild("wing_r_tip", CubeListBuilder.create()
                .texOffs(14, 66).addBox(-6.5F, -0.3F, -2.5F, 6.5F, 0.6F, 4.5F),
                PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, rad(26.0F), 0.0F));
        body.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(34, 73).addBox(-0.6F, -0.5F, -4.0F, 1.2F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(3.0F, 0.0F, -9.3F, rad(-10.0F), 0.0F, 0.0F));
        PartDefinition wingL = body.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(0, 31).addBox(0.0F, -1.0F, -6.5F, 8.0F, 2.0F, 12.0F),
                PartPose.offset(5.0F, 0.0F, 0.0F));
        PartDefinition wingLMid = wingL.addOrReplaceChild("wing_l_mid", CubeListBuilder.create()
                .texOffs(32, 45).addBox(0.0F, -0.6F, -4.5F, 7.0F, 1.2F, 8.5F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, rad(-14.0F), 0.0F));
        wingLMid.addOrReplaceChild("wing_l_tip", CubeListBuilder.create()
                .texOffs(38, 66).addBox(0.0F, -0.3F, -2.5F, 6.5F, 0.6F, 4.5F),
                PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, rad(-26.0F), 0.0F));
        PartDefinition tail1 = body.addOrReplaceChild("tail_1", CubeListBuilder.create()
                .texOffs(30, 56).addBox(-1.0F, -0.7F, 0.0F, 2.0F, 1.4F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 7.0F));
        PartDefinition tail2 = tail1.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(46, 56).addBox(-0.7F, -0.5F, 0.0F, 1.4F, 1.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 6.0F));
        tail2.addOrReplaceChild("tail_3", CubeListBuilder.create()
                .texOffs(0, 66).addBox(-0.45F, -0.35F, 0.0F, 0.9F, 0.7F, 6.0F)
                .texOffs(46, 73).addBox(-0.8F, -0.3F, 5.5F, 1.6F, 0.6F, 1.6F),
                PartPose.offset(0.0F, 0.0F, 6.0F));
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
    public void setupAnim(SkyrayEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float phase = (entity.getId() * 3 + age) * 0.06F;
        for (int i = 0; i < 3; i++) {
            float wave = Mth.cos(phase - i * 0.7F) * (0.32F - i * 0.04F);
            wingL[i].zRot -= wave;
            wingR[i].zRot += wave;
        }
        for (int i = 0; i < 3; i++) {
            tail[i].yRot = Mth.sin(phase * 0.8F - i * 0.9F) * 0.18F;
            tail[i].xRot = Mth.cos(phase - i * 0.9F) * 0.08F;
        }
        finL.xRot += Mth.sin(phase * 1.3F) * 0.1F;
        finR.xRot += Mth.sin(phase * 1.3F + 0.5F) * 0.1F;
    }
}
