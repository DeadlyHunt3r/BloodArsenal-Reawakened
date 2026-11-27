package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.AbyssalForgeRitualEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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

public class AbyssalForgeRitualRenderer extends EntityRenderer<AbyssalForgeRitualEntity> {
    private static final ResourceLocation CORE = BARMain.id("textures/entity/heart_rite.png");

    private final ForgeCoreModel model;

    public AbyssalForgeRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ForgeCoreModel(context.bakeLayer(ForgeCoreModel.LAYER));
    }

    @Override
    public boolean shouldRender(AbyssalForgeRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(AbyssalForgeRitualEntity entity, float yaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        float time = entity.ticksElapsed() + partialTicks;
        int stage = entity.stage();
        float groundRel = (float) (entity.groundY() - Mth.lerp(partialTicks, entity.yo, entity.getY()));
        float open = Mth.clamp(time / AbyssalForgeRitualEntity.FORM_TICKS, 0.0F, 1.0F);
        float sinceActive = stage == AbyssalForgeRitualEntity.STAGE_ACTIVE ? time - entity.stageAt() : -1.0F;
        float heat = AbyssalForgeRitualEntity.heat(sinceActive);
        float sinceDrain = time - entity.drainedAt();
        float drain = sinceDrain >= 0.0F && sinceDrain < 12.0F ? 1.0F - sinceDrain / 12.0F : 0.0F;

        pose.pushPose();
        pose.translate(0.0D, groundRel + 0.02D, 0.0D);
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, (float) AbyssalForgeRitualEntity.PIT_RADIUS * open,
                0.22F + 0.3F * drain, 0.0F, 0.02F, 0.95F);
        pose.translate(0.0D, 0.01D, 0.0D);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-time * 1.5F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, (float) AbyssalForgeRitualEntity.PIT_RADIUS * 0.95F * open,
                0.55F, 0.02F, 0.05F, 0.6F);
        pose.popPose();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * 0.7F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, 3.6F * open, 0.8F, 0.06F, 0.08F, 0.8F * open);
        pose.popPose();
        if (heat >= 1.0F) {
            pose.translate(0.0D, 0.01D, 0.0D);
            RiteQuads.flat(pose, buffer, RiteQuads.RING, 1.2F + 0.1F * Mth.sin(time * 1.2F), 1.0F, 0.55F, 0.15F, 0.9F);
        }
        int needed = Config.ABYSSAL_FORGE_STRIKES.get();
        int strikes = entity.strikes();
        for (int i = 0; i < needed; i++) {
            double a = Math.PI * 2.0D * i / needed - Math.PI / 2.0D;
            pose.pushPose();
            pose.translate(Math.cos(a) * 4.1D, 0.02D, Math.sin(a) * 4.1D);
            boolean lit = i < strikes;
            RiteQuads.flat(pose, buffer, RiteQuads.RING, lit ? 0.38F : 0.3F, lit ? 1.0F : 0.35F, lit ? 0.2F : 0.1F,
                    lit ? 0.15F : 0.12F, lit ? 1.0F : 0.5F * open);
            pose.popPose();
        }
        pose.popPose();

        double coreY = 0.5D;
        float r = Mth.lerp(Math.min(1.0F, heat / 0.6F), 0.22F, 1.0F);
        float g = heat < 0.6F ? Mth.lerp(heat / 0.6F, 0.05F, 0.3F) : Mth.lerp((heat - 0.6F) / 0.4F, 0.3F, 0.88F);
        float b = heat < 0.6F ? Mth.lerp(heat / 0.6F, 0.06F, 0.08F) : Mth.lerp((heat - 0.6F) / 0.4F, 0.08F, 0.65F);
        float scale = 1.25F;
        if (stage == AbyssalForgeRitualEntity.STAGE_FORMING) {
            coreY = Mth.lerp(open, groundRel, 0.5D);
            scale *= open;
        }
        if (stage == AbyssalForgeRitualEntity.STAGE_QUENCH) {
            float k = Mth.clamp((time - entity.stageAt()) / 22.0F, 0.0F, 1.0F);
            coreY = Mth.lerp(k * k, 0.5D, groundRel + 0.1D);
            float cool = Mth.clamp((time - entity.stageAt() - 22.0F) / 20.0F, 0.0F, 1.0F);
            r = Mth.lerp(cool, 1.0F, 0.2F);
            g = Mth.lerp(cool, 0.88F, 0.04F);
            b = Mth.lerp(cool, 0.65F, 0.08F);
        }
        float sinceStrike = time - entity.struckAt();
        if (sinceStrike >= 0.0F && sinceStrike < 6.0F) scale *= 1.0F + 0.25F * (1.0F - sinceStrike / 6.0F);

        renderChains(entity, time, groundRel, coreY, drain, heat, pose, buffer);

        pose.pushPose();
        pose.translate(0.0D, coreY, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(time * (1.0F + heat * 4.0F)));
        pose.scale(-scale, -scale, scale);
        model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(CORE)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        if (heat > 0.4F) {
            pose.scale(1.2F, 1.2F, 1.2F);
            model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(CORE)), LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, 1.0F, 0.45F, 0.1F, (heat - 0.4F) * 0.7F);
        }
        pose.popPose();
        super.render(entity, yaw, partialTicks, pose, buffer, light);
    }

    private static void renderChains(AbyssalForgeRitualEntity entity, float time, float groundRel, double coreY,
                                     float drain, float heat, PoseStack pose, MultiBufferSource buffer) {
        if (entity.stage() == AbyssalForgeRitualEntity.STAGE_QUENCH && time - entity.stageAt() > 8.0F) return;
        VertexConsumer consumer = RiteChains.buffer(buffer);
        float r = 0.55F + 0.45F * heat, g = 0.12F + 0.25F * heat, b = 0.12F;
        Vec3 core = new Vec3(0.0D, coreY, 0.0D);
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4.0D + i * Math.PI / 2.0D;
            Vec3 end = new Vec3(Math.cos(a) * AbyssalForgeRitualEntity.CHAIN_RADIUS, groundRel, Math.sin(a) * AbyssalForgeRitualEntity.CHAIN_RADIUS);
            Vec3 start = core.add(end.multiply(0.12D, 0.0D, 0.12D));
            RiteChains.chain(consumer, pose.last(), start, end, 0.12F, drain * 0.25F, time, i, r, g, b, 1.0F);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AbyssalForgeRitualEntity entity) {
        return CORE;
    }
}
