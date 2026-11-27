package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.BloodGeyserEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BloodGeyserRenderer extends EntityRenderer<BloodGeyserEntity> {
    public BloodGeyserRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(BloodGeyserEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(BloodGeyserEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        float t = entity.age() + partial;
        pose.pushPose();
        pose.translate(0.0D, 0.05D, 0.0D);
        if (t < BloodGeyserEntity.WARN) {
            float k = t / BloodGeyserEntity.WARN;
            float pulse = 0.7F + 0.3F * Mth.sin(t * 0.9F);
            GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), (float) BloodGeyserEntity.RADIUS * (0.4F + 0.6F * k), 0.3F, 0.4F * k, 32,
                    0.9F, 0.08F, 0.06F, 0.5F + 0.4F * k * pulse);
            pose.popPose();
            super.render(entity, yaw, partial, pose, buffer, light);
            return;
        }
        float e = (t - BloodGeyserEntity.WARN) / BloodGeyserEntity.BURST;
        float rise = Mth.clamp(e * 4.0F, 0.0F, 1.0F);
        float fall = 1.0F - Mth.clamp((e - 0.6F) / 0.4F, 0.0F, 1.0F);
        float height = (float) BloodGeyserEntity.HEIGHT * rise * (0.6F + 0.4F * fall);
        pose.translate(0.0D, height * 0.5D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(t * 12.0F));
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.75F * fall, height * 0.5F, 0.75F * fall, 0.8F, 0.04F, 0.05F, 0.55F);
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.35F * fall, height * 0.52F, 0.35F * fall, 1.0F, 0.3F, 0.2F, 0.9F);
        pose.popPose();
        pose.pushPose();
        pose.translate(0.0D, 0.05D, 0.0D);
        GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), (float) BloodGeyserEntity.RADIUS * (1.0F + e), 0.5F, 0.3F, 32, 0.8F, 0.05F, 0.05F, 0.7F * fall);
        pose.popPose();
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BloodGeyserEntity entity) {
        return RiteQuads.RING;
    }
}
