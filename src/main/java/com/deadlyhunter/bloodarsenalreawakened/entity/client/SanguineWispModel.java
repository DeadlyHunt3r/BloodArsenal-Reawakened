package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.SanguineWispEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SanguineWispModel extends HierarchicalModel<SanguineWispEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BARMain.id("sanguine_wisp"), "main");
    private static final int TENDRILS = 6;
    private static final int DROPS = 4;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart heart;
    private final ModelPart crown;
    private final ModelPart drops;
    private final ModelPart[] drop = new ModelPart[DROPS];
    private final ModelPart[] tendrils = new ModelPart[TENDRILS];
    private final ModelPart[] tips = new ModelPart[TENDRILS];

    public SanguineWispModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.heart = body.getChild("heart");
        this.crown = body.getChild("crown").getChild("crown_spin");
        this.drops = body.getChild("drops");
        for (int i = 0; i < DROPS; i++) drop[i] = drops.getChild("drop_" + i);
        for (int i = 0; i < TENDRILS; i++) {
            tendrils[i] = heart.getChild("tendril_" + i);
            tips[i] = tendrils[i].getChild("tendril_" + i + "_tip");
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, rad(-12.0F)));
        PartDefinition heart = body.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.8F, -3.0F, -3.0F, 7.6F, 7.0F, 6.0F)
                .texOffs(28, 0).addBox(-3.0F, 3.8F, -2.4F, 6.0F, 2.4F, 4.8F)
                .texOffs(20, 21).addBox(-1.8F, 6.0F, -1.5F, 3.6F, 1.6F, 3.0F)
                .texOffs(56, 40).addBox(-0.8F, 7.4F, -0.7F, 1.6F, 1.0F, 1.4F)
                .texOffs(0, 13).addBox(-4.2F, -5.0F, -2.4F, 3.8F, 2.6F, 4.4F)
                .texOffs(18, 13).addBox(0.6F, -4.6F, -2.0F, 3.4F, 2.2F, 3.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition aorta = heart.addOrReplaceChild("aorta", CubeListBuilder.create()
                .texOffs(34, 13).addBox(-0.9F, -3.5F, -0.9F, 1.8F, 3.6F, 1.8F)
                .texOffs(48, 36).addBox(-0.8F, -4.6F, -0.8F, 1.6F, 1.2F, 1.6F),
                PartPose.offsetAndRotation(-0.6F, -4.2F, 0.2F, 0.0F, 0.0F, rad(18.0F)));
        aorta.addOrReplaceChild("aorta_arch", CubeListBuilder.create()
                .texOffs(42, 13).addBox(-0.8F, -3.4F, -0.8F, 1.6F, 3.4F, 1.6F),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, 0.0F, 0.0F, rad(-70.0F)));
        heart.addOrReplaceChild("vessel_b", CubeListBuilder.create()
                .texOffs(50, 13).addBox(-0.7F, -3.2F, -0.7F, 1.4F, 3.2F, 1.4F)
                .texOffs(56, 36).addBox(-0.6F, -4.2F, -0.6F, 1.2F, 1.1F, 1.2F),
                PartPose.offsetAndRotation(1.8F, -3.6F, -0.4F, 0.0F, 0.0F, rad(-25.0F)));
        heart.addOrReplaceChild("vessel_c", CubeListBuilder.create()
                .texOffs(34, 21).addBox(-0.6F, -3.0F, -0.6F, 1.2F, 3.0F, 1.2F),
                PartPose.offsetAndRotation(-2.2F, -3.2F, 1.2F, rad(-20.0F), 0.0F, rad(30.0F)));
        PartDefinition tendril0 = heart.addOrReplaceChild("tendril_0", CubeListBuilder.create()
                .texOffs(58, 13).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 4.5F, 0.7F),
                PartPose.offsetAndRotation(1.905F, 5.0F, 0.9F, rad(8.0F), 0.0F, rad(-13.856F)));
        tendril0.addOrReplaceChild("tendril_0_tip", CubeListBuilder.create()
                .texOffs(42, 21).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 4.0F, 0.6F)
                .texOffs(28, 47).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.4F, 0.0F, rad(-6.0F), 0.0F, rad(10.392F)));
        PartDefinition tendril1 = heart.addOrReplaceChild("tendril_1", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 4.5F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 1.8F, rad(16.0F), 0.0F, rad(0.0F)));
        tendril1.addOrReplaceChild("tendril_1_tip", CubeListBuilder.create()
                .texOffs(46, 21).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 4.0F, 0.6F)
                .texOffs(32, 47).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.4F, 0.0F, rad(-12.0F), 0.0F, rad(0.0F)));
        PartDefinition tendril2 = heart.addOrReplaceChild("tendril_2", CubeListBuilder.create()
                .texOffs(4, 21).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 4.5F, 0.7F),
                PartPose.offsetAndRotation(-1.905F, 5.0F, 0.9F, rad(8.0F), 0.0F, rad(13.856F)));
        tendril2.addOrReplaceChild("tendril_2_tip", CubeListBuilder.create()
                .texOffs(50, 21).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 4.0F, 0.6F)
                .texOffs(36, 47).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.4F, 0.0F, rad(-6.0F), 0.0F, rad(-10.392F)));
        PartDefinition tendril3 = heart.addOrReplaceChild("tendril_3", CubeListBuilder.create()
                .texOffs(8, 21).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 4.5F, 0.7F),
                PartPose.offsetAndRotation(-1.905F, 5.0F, -0.9F, rad(-8.0F), 0.0F, rad(13.856F)));
        tendril3.addOrReplaceChild("tendril_3_tip", CubeListBuilder.create()
                .texOffs(54, 21).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 4.0F, 0.6F)
                .texOffs(40, 47).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.4F, 0.0F, rad(6.0F), 0.0F, rad(-10.392F)));
        PartDefinition tendril4 = heart.addOrReplaceChild("tendril_4", CubeListBuilder.create()
                .texOffs(12, 21).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 4.5F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 5.0F, -1.8F, rad(-16.0F), 0.0F, rad(0.0F)));
        tendril4.addOrReplaceChild("tendril_4_tip", CubeListBuilder.create()
                .texOffs(58, 21).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 4.0F, 0.6F)
                .texOffs(44, 47).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.4F, 0.0F, rad(12.0F), 0.0F, rad(0.0F)));
        PartDefinition tendril5 = heart.addOrReplaceChild("tendril_5", CubeListBuilder.create()
                .texOffs(16, 21).addBox(-0.35F, 0.0F, -0.35F, 0.7F, 4.5F, 0.7F),
                PartPose.offsetAndRotation(1.905F, 5.0F, -0.9F, rad(-8.0F), 0.0F, rad(-13.856F)));
        tendril5.addOrReplaceChild("tendril_5_tip", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-0.3F, 0.0F, -0.3F, 0.6F, 4.0F, 0.6F)
                .texOffs(48, 47).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.4F, 0.0F, rad(6.0F), 0.0F, rad(10.392F)));
        PartDefinition crown = body.addOrReplaceChild("crown", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, rad(10.0F), 0.0F, rad(14.0F)));
        PartDefinition crownSpin = crown.addOrReplaceChild("crown_spin", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        crownSpin.addOrReplaceChild("crown_0", CubeListBuilder.create()
                .texOffs(28, 27).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(32, 40).addBox(-0.35F, -2.6F, -0.35F, 0.7F, 2.2F, 0.7F)
                .texOffs(0, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, rad(-90.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_1", CubeListBuilder.create()
                .texOffs(40, 27).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(4, 27).addBox(-0.35F, -3.8F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(6, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(5.196F, 0.0F, 3.0F, 0.0F, rad(-120.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_2", CubeListBuilder.create()
                .texOffs(52, 27).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(36, 40).addBox(-0.35F, -2.6F, -0.35F, 0.7F, 2.2F, 0.7F)
                .texOffs(12, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(3.0F, 0.0F, 5.196F, 0.0F, rad(-150.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_3", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(8, 27).addBox(-0.35F, -3.8F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(18, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.0F, rad(-180.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_4", CubeListBuilder.create()
                .texOffs(12, 32).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(40, 40).addBox(-0.35F, -2.6F, -0.35F, 0.7F, 2.2F, 0.7F)
                .texOffs(24, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(-3.0F, 0.0F, 5.196F, 0.0F, rad(-210.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_5", CubeListBuilder.create()
                .texOffs(24, 32).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(12, 27).addBox(-0.35F, -3.8F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(30, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(-5.196F, 0.0F, 3.0F, 0.0F, rad(-240.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_6", CubeListBuilder.create()
                .texOffs(36, 32).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(44, 40).addBox(-0.35F, -2.6F, -0.35F, 0.7F, 2.2F, 0.7F)
                .texOffs(36, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, rad(-270.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_7", CubeListBuilder.create()
                .texOffs(48, 32).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(16, 27).addBox(-0.35F, -3.8F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(42, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(-5.196F, 0.0F, -3.0F, 0.0F, rad(-300.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_8", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(48, 40).addBox(-0.35F, -2.6F, -0.35F, 0.7F, 2.2F, 0.7F)
                .texOffs(48, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(-3.0F, 0.0F, -5.196F, 0.0F, rad(-330.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_9", CubeListBuilder.create()
                .texOffs(12, 36).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(20, 27).addBox(-0.35F, -3.8F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(54, 44).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, rad(-360.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_10", CubeListBuilder.create()
                .texOffs(24, 36).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(52, 40).addBox(-0.35F, -2.6F, -0.35F, 0.7F, 2.2F, 0.7F)
                .texOffs(0, 47).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(3.0F, 0.0F, -5.196F, 0.0F, rad(-390.0F), 0.0F));
        crownSpin.addOrReplaceChild("crown_11", CubeListBuilder.create()
                .texOffs(36, 36).addBox(-1.721F, -0.6F, -0.6F, 3.442F, 1.2F, 1.2F)
                .texOffs(24, 27).addBox(-0.35F, -3.8F, -0.35F, 0.7F, 3.4F, 0.7F)
                .texOffs(6, 47).addBox(-0.25F, -0.3F, 0.4F, 0.5F, 0.6F, 1.2F),
                PartPose.offsetAndRotation(5.196F, 0.0F, -3.0F, 0.0F, rad(-420.0F), 0.0F));
        PartDefinition drops = body.addOrReplaceChild("drops", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        drops.addOrReplaceChild("drop_0", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-0.9F, -0.9F, -0.9F, 1.8F, 1.8F, 1.8F)
                .texOffs(12, 47).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                PartPose.offset(10.0F, 1.5F, 0.0F));
        drops.addOrReplaceChild("drop_1", CubeListBuilder.create()
                .texOffs(8, 40).addBox(-0.9F, -0.9F, -0.9F, 1.8F, 1.8F, 1.8F)
                .texOffs(16, 47).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                PartPose.offset(0.0F, -2.0F, 10.0F));
        drops.addOrReplaceChild("drop_2", CubeListBuilder.create()
                .texOffs(16, 40).addBox(-0.9F, -0.9F, -0.9F, 1.8F, 1.8F, 1.8F)
                .texOffs(20, 47).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                PartPose.offset(-10.0F, 1.5F, 0.0F));
        drops.addOrReplaceChild("drop_3", CubeListBuilder.create()
                .texOffs(24, 40).addBox(-0.9F, -0.9F, -0.9F, 1.8F, 1.8F, 1.8F)
                .texOffs(24, 47).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                PartPose.offset(0.0F, -2.0F, -10.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static float rad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    private static float bump(float x, float center) {
        float d = (x - center) / 0.06F;
        return (float) Math.exp(-d * d);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SanguineWispEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float partial = age - entity.tickCount;
        float charge = entity.chargeProgress(partial);
        float phase = entity.beat(partial) % 1.0F;
        float pulse = Math.max(bump(phase, 0.1F), 0.6F * bump(phase, 0.28F));
        body.y += Mth.sin(age * 0.1F) * 1.0F;
        body.yRot = headYaw * Mth.DEG_TO_RAD;
        float scale = 1.0F + pulse * (0.08F + charge * 0.08F) + charge * 0.22F;
        heart.xScale = scale;
        heart.yScale = scale;
        heart.zScale = scale;
        crown.yRot = age * 0.03F;
        drops.yRot = age * 0.05F + charge * charge * 3.0F;
        for (ModelPart d : drop) {
            d.x *= 1.0F - 0.45F * charge;
            d.z *= 1.0F - 0.45F * charge;
            d.y += Mth.sin(age * 0.15F + d.x) * 0.5F;
        }
        for (int i = 0; i < TENDRILS; i++) {
            tendrils[i].xRot += Mth.sin(age * 0.12F + i) * 0.12F;
            tendrils[i].zRot += Mth.cos(age * 0.1F + i) * 0.08F;
            tips[i].xRot += Mth.sin(age * 0.12F + i - 0.8F) * 0.18F + pulse * 0.1F;
        }
    }
}
