package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.DimensionGateEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class DimensionGateRenderer extends EntityRenderer<DimensionGateEntity> {
    public DimensionGateRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(DimensionGateEntity entity) {
        return new ResourceLocation("minecraft", "textures/misc/white.png");
    }

    @Override
    public boolean shouldRender(DimensionGateEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return entity.isLight() && !entity.isDormant();
    }

    @Override
    public void render(DimensionGateEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        LightBeam.render(entity, partialTick, pose, buffer, 320, 0.25F);
    }
}
