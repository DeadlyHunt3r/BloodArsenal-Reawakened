package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.BloodPoolEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BloodPoolRenderer extends EntityRenderer<BloodPoolEntity> {
    public BloodPoolRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(BloodPoolEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(BloodPoolEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        float t = entity.age() + partial;
        float grow = Mth.clamp(t / 8.0F, 0.0F, 1.0F);
        float fade = 1.0F - Mth.clamp((t - BloodPoolEntity.LIFE + 30.0F) / 30.0F, 0.0F, 1.0F);
        float radius = BloodPoolEntity.RADIUS * grow;
        pose.pushPose();
        pose.translate(0.0D, 0.03D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(t * 0.5F));
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, radius * 1.15F, 0.35F, 0.01F, 0.03F, 0.95F * fade);
        pose.translate(0.0D, 0.01D, 0.0D);
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, radius, 0.6F, 0.03F, 0.05F, 0.6F * fade);
        pose.popPose();
        for (int i = 0; i < 5; i++) {
            float phase = (t * 0.05F + i * 0.37F) % 1.0F;
            float a = i * 2.4F;
            float r = radius * (0.2F + 0.15F * i);
            pose.pushPose();
            pose.translate(Mth.cos(a) * r, 0.05D, Mth.sin(a) * r);
            RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.15F + phase * 0.4F, 0.7F, 0.05F, 0.05F, (1.0F - phase) * 0.8F * fade);
            pose.popPose();
        }
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BloodPoolEntity entity) {
        return RiteQuads.DISC;
    }
}
