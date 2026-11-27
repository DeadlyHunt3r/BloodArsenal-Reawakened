package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.AscendantForgeRitualEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class AscendantForgeRitualRenderer extends EntityRenderer<AscendantForgeRitualEntity> {
    private static final ResourceLocation CORE = BARMain.id("textures/entity/heart_rite.png");

    private final ForgeCoreModel model;

    public AscendantForgeRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ForgeCoreModel(context.bakeLayer(ForgeCoreModel.LAYER));
    }

    @Override
    public boolean shouldRender(AscendantForgeRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(AscendantForgeRitualEntity entity, float yaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        float time = entity.ticksElapsed() + partialTicks;
        int stage = entity.stage();
        int rings = Config.ASCENDANT_FORGE_RINGS.get();
        float rise = Mth.clamp(time / AscendantForgeRitualEntity.FORM_TICKS, 0.0F, 1.0F);

        pose.pushPose();
        pose.translate(0.0D, 0.02D, 0.0D);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * 0.8F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, 3.5F * rise, 1.0F, 0.88F, 0.5F, 0.85F);
        pose.popPose();
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, 1.2F * rise, 1.0F, 0.95F, 0.75F, 0.5F);
        int charges = entity.charges();
        for (int i = 0; i < rings; i++) {
            double a = Math.PI * 2.0D * i / rings - Math.PI / 2.0D;
            pose.pushPose();
            pose.translate(Math.cos(a) * 4.1D, 0.02D, Math.sin(a) * 4.1D);
            boolean lit = i < charges;
            RiteQuads.flat(pose, buffer, RiteQuads.RING, lit ? 0.38F : 0.3F, 1.0F, lit ? 0.9F : 0.6F, lit ? 0.55F : 0.4F,
                    lit ? 1.0F : 0.4F * rise);
            pose.popPose();
        }
        pose.popPose();

        int beam = (int) (8 + 72 * rise);
        LightBeam.render(entity, partialTicks, pose, buffer, beam, 0.2F + 0.1F * rise);

        double coreY;
        if (stage == AscendantForgeRitualEntity.STAGE_FINALE) {
            coreY = AscendantForgeRitualEntity.coreHeight(time - entity.stageAt(), rings);
        } else {
            coreY = 1.5D + rise * 1.0D + charges * AscendantForgeRitualEntity.RING_STEP;
        }
        float glow = (float) charges / rings;
        if (stage == AscendantForgeRitualEntity.STAGE_FINALE) glow = 1.0F;
        float scale = (0.6F + 0.7F * glow) * (1.0F + 0.06F * Mth.sin(time * 0.4F));
        pose.pushPose();
        pose.translate(0.0D, coreY, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(time * 3.0F));
        pose.scale(-scale, -scale, scale);
        model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(CORE)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 1.0F, Mth.lerp(glow, 0.75F, 0.97F), Mth.lerp(glow, 0.4F, 0.85F), 1.0F);
        pose.scale(1.25F, 1.25F, 1.25F);
        model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(CORE)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 1.0F, 0.9F, 0.55F, 0.25F + 0.45F * glow);
        pose.popPose();

        if (stage == AscendantForgeRitualEntity.STAGE_FLIGHT && entity.ringAt() >= 0) renderRing(entity, time, pose, buffer);
        super.render(entity, yaw, partialTicks, pose, buffer, light);
    }

    private static void renderRing(AscendantForgeRitualEntity entity, float time, PoseStack pose, MultiBufferSource buffer) {
        float age = time - entity.ringAt();
        float life = entity.ringLife();
        float left = 1.0F - Mth.clamp(age / life, 0.0F, 1.0F);
        float appear = Mth.clamp(age / 8.0F, 0.0F, 1.0F);
        float flicker = left < 0.3F ? 0.5F + 0.5F * Mth.sin(time * 1.6F) : 1.0F;
        Vec3 ring = entity.ringPosition();
        pose.pushPose();
        pose.translate(ring.x - entity.getX(), ring.y - entity.getY(), ring.z - entity.getZ());
        pose.mulPose(Axis.YP.rotationDegrees(-entity.ringYaw()));
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        float radius = AscendantForgeRitualEntity.RING_RADIUS * appear;
        RiteQuads.flat(pose, buffer, RiteQuads.RING, radius, 1.0F, 0.9F, 0.5F, flicker);
        RiteQuads.flat(pose, buffer, RiteQuads.RING, radius * (0.55F + 0.45F * left), 1.0F, 1.0F, 0.85F, 0.6F * flicker);
        pose.mulPose(Axis.YP.rotationDegrees(time * 5.0F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, radius * 0.95F, 1.0F, 0.85F, 0.45F, 0.45F * flicker);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(AscendantForgeRitualEntity entity) {
        return CORE;
    }
}
