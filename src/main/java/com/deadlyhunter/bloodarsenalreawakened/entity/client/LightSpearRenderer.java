package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.LightSpearEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class LightSpearRenderer extends EntityRenderer<LightSpearEntity> {
    public LightSpearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(LightSpearEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(LightSpearEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        float t = entity.age() + partial;
        float height = entity.height(partial);
        boolean warning = t < LightSpearEntity.WARN;
        float stuck = Mth.clamp((t - LightSpearEntity.WARN - LightSpearEntity.FALL) / LightSpearEntity.STUCK, 0.0F, 1.0F);
        float alpha = 1.0F - stuck * stuck;
        pose.pushPose();
        pose.translate(0.0D, 0.05D, 0.0D);
        if (warning) {
            float k = t / LightSpearEntity.WARN;
            float pulse = 0.7F + 0.3F * Mth.sin(t * 0.8F);
            GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), (float) LightSpearEntity.RADIUS * (0.3F + 0.7F * k), 0.25F, 0.3F, 32,
                    1.0F, 0.88F, 0.5F, 0.5F + 0.5F * k * pulse);
            GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), new Vec3(0.0D, height, 0.0D), Vec3.ZERO, 0.08F,
                    1.0F, 0.95F, 0.8F, 0.1F, 0.35F * k);
        } else if (stuck < 1.0F) {
            GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), (float) LightSpearEntity.RADIUS * (1.0F + stuck * 0.5F), 0.4F, 0.0F, 32,
                    1.0F, 0.9F, 0.6F, 0.6F * alpha);
        }
        pose.popPose();
        pose.pushPose();
        pose.translate(0.0D, height, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(entity.getYRot() + t * (warning ? 6.0F : 0.0F)));
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.09F, 0.25F, 0.09F, 1.0F, 0.98F, 0.88F, alpha);
        pose.translate(0.0D, 1.55D, 0.0D);
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.12F, 1.3F, 0.12F, 1.0F, 0.8F, 0.4F, 0.35F * alpha);
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.05F, 1.3F, 0.05F, 1.0F, 0.97F, 0.85F, alpha);
        pose.translate(0.0D, 1.2D, 0.0D);
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.32F, 0.04F, 0.06F, 1.0F, 0.85F, 0.45F, alpha);
        pose.popPose();
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(LightSpearEntity entity) {
        return RiteQuads.RING;
    }
}
