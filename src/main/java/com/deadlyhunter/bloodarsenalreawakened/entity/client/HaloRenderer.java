package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.HaloEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class HaloRenderer extends EntityRenderer<HaloEntity> {
    private static final int SEGMENTS = 20;

    public HaloRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(HaloEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        float t = entity.tickCount + partial;
        pose.pushPose();
        pose.translate(0.0D, 0.2D, 0.0D);
        pose.mulPose(Axis.XP.rotationDegrees(18.0F));
        pose.mulPose(Axis.YP.rotationDegrees(t * 24.0F));
        for (int i = 0; i < SEGMENTS; i++) {
            float a = Mth.TWO_PI * i / SEGMENTS;
            pose.pushPose();
            pose.translate(Mth.cos(a) * 0.95F, 0.0D, Mth.sin(a) * 0.95F);
            pose.mulPose(Axis.YP.rotation(-a));
            GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.07F, 0.05F, 0.17F, 1.0F, 0.86F, 0.48F, 1.0F);
            if (i % 5 == 0) {
                pose.translate(0.18D, 0.0D, 0.0D);
                GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.14F, 0.02F, 0.03F, 1.0F, 0.95F, 0.8F, 0.9F);
            }
            pose.popPose();
        }
        RiteQuads.flat(pose, buffer, RiteQuads.RING, 1.25F, 1.0F, 0.86F, 0.5F, 0.7F);
        pose.popPose();
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(HaloEntity entity) {
        return RiteQuads.RING;
    }
}
