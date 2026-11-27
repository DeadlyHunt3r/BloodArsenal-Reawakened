package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SkyrayEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class SkyrayRenderer extends MobRenderer<SkyrayEntity, SkyrayModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/skyray.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/skyray_glow.png"));
    private static final float SCALE = 1.3F;

    public SkyrayRenderer(EntityRendererProvider.Context context) {
        super(context, new SkyrayModel(context.bakeLayer(SkyrayModel.LAYER)), 1.6F);
        this.addLayer(new Glow(this));
    }

    @Override
    protected void scale(SkyrayEntity entity, PoseStack pose, float partial) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected void setupRotations(SkyrayEntity entity, PoseStack pose, float bob, float yaw, float partial) {
        super.setupRotations(entity, pose, bob, yaw, partial);
        pose.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
    }

    @Override
    public ResourceLocation getTextureLocation(SkyrayEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<SkyrayEntity, SkyrayModel> {
        Glow(RenderLayerParent<SkyrayEntity, SkyrayModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
