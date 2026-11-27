package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.AscensionRitualEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class AscensionRitualRenderer extends EntityRenderer<AscensionRitualEntity> {
    public AscensionRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(AscensionRitualEntity entity) {
        return new ResourceLocation("minecraft", "textures/misc/white.png");
    }

    @Override
    public boolean shouldRender(AscensionRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return entity.getState() != AscensionRitualEntity.ALIGNING;
    }

    @Override
    public void render(AscensionRitualEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        int height = entity.getState() == AscensionRitualEntity.TRIAL ? 256 : 24;
        LightBeam.render(entity, partialTick, pose, buffer, height, entity.getState() == AscensionRitualEntity.TRIAL ? 0.3F : 0.15F);
    }
}
