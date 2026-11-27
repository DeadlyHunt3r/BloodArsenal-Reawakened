package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.SoulAnchorEntity;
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

public class SoulAnchorRenderer extends EntityRenderer<SoulAnchorEntity> {
    private static final ResourceLocation HEART = BARMain.id("textures/entity/heart_rite.png");
    private static final float[] SOUL = {0.45F, 0.85F, 0.90F};
    private static final float[] BLOOD = {0.75F, 0.06F, 0.08F};

    private final HeartRiteModel model;

    public SoulAnchorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new HeartRiteModel(context.bakeLayer(HeartRiteModel.LAYER));
    }

    @Override
    public boolean shouldRender(SoulAnchorEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        double grow = entity.isRitualActive() ? SoulAnchorEntity.BARRIER_RADIUS + 0.5D : 2.5D;
        return frustum.isVisible(entity.getBoundingBox().inflate(grow, grow, grow));
    }

    @Override
    public void render(SoulAnchorEntity entity, float yaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        float time = entity.tickCount + partialTicks;
        double renderY = Mth.lerp(partialTicks, entity.yo, entity.getY());
        float groundRel = (float) (entity.groundY() - renderY);
        boolean active = entity.isRitualActive();
        float progress = entity.ritualProgress();
        float mix = active ? (Mth.sin(time * 0.15F) + 1.0F) * 0.5F * (0.3F + 0.7F * progress) : 0.0F;
        float cr = Mth.lerp(mix, SOUL[0], BLOOD[0]);
        float cg = Mth.lerp(mix, SOUL[1], BLOOD[1]);
        float cb = Mth.lerp(mix, SOUL[2], BLOOD[2]);

        pose.pushPose();
        pose.translate(0.0D, groundRel + 0.02F, 0.0D);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * (active ? 2.0F : 0.5F)));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, 1.95F, cr, cg, cb, active ? 0.95F : 0.7F);
        pose.popPose();
        for (int i = 0; i < 4; i++) {
            Vec3 anchor = entity.chainAnchor(i);
            pose.pushPose();
            pose.translate(anchor.x - entity.getX(), 0.01D, anchor.z - entity.getZ());
            RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.28F, cr, cg, cb, 0.9F);
            pose.popPose();
        }
        if (active) {
            int needed = Math.max(1, Config.SOUL_FORGE_SOULS.get());
            int souls = entity.souls();
            boolean drained = entity.recentlyDrained();
            for (int i = 0; i < needed; i++) {
                double a = Math.PI * 2.0D * i / needed - Math.PI / 2.0D;
                pose.pushPose();
                pose.translate(Math.cos(a) * 2.5D, 0.02D, Math.sin(a) * 2.5D);
                boolean lit = i < souls;
                if (drained && i == souls) {
                    RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.32F, 1.0F, 0.15F, 0.15F, 1.0F);
                } else {
                    RiteQuads.flat(pose, buffer, RiteQuads.RING, lit ? 0.3F : 0.22F, lit ? SOUL[0] : 0.25F,
                            lit ? SOUL[1] : 0.3F, lit ? SOUL[2] : 0.35F, lit ? 1.0F : 0.5F);
                }
                pose.popPose();
            }
        }
        pose.popPose();

        renderChains(entity, time, groundRel, active, progress, pose, buffer);
        renderHeart(entity, time, active, progress, pose, buffer);
        if (active) renderDome(time, progress, cr, cg, cb, pose, buffer);

        super.render(entity, yaw, partialTicks, pose, buffer, light);
    }

    private void renderChains(SoulAnchorEntity entity, float time, float groundRel, boolean active, float progress,
                              PoseStack pose, MultiBufferSource buffer) {
        VertexConsumer consumer = RiteChains.buffer(buffer);
        PoseStack.Pose last = pose.last();
        float sag = entity.isTaut() ? 0.0F : active ? 0.08F : 0.22F;
        float shake = entity.hurtTime > 0 ? entity.hurtTime / 10.0F * 0.18F : 0.0F;
        float glow = active ? 0.7F + 0.3F * Mth.sin(time * (0.3F + progress * 0.6F)) : 0.85F;
        float r = Mth.lerp(0.55F, 1.0F, SOUL[0]) * glow;
        float g = Mth.lerp(0.55F, 1.0F, SOUL[1]) * glow;
        float b = Mth.lerp(0.55F, 1.0F, SOUL[2]) * glow;

        Vec3 heart = new Vec3(0.0D, SoulAnchorEntity.HEART_OFFSET, 0.0D);
        for (int i = 0; i < 4; i++) {
            Vec3 world = entity.chainAnchor(i);
            Vec3 end = new Vec3(world.x - entity.getX(), groundRel, world.z - entity.getZ());
            Vec3 start = heart.add(end.multiply(0.12D, 0.0D, 0.12D));
            RiteChains.chain(consumer, last, start, end, sag, shake, time, i, r, g, b, 0.9F);
        }
    }

    private void renderHeart(SoulAnchorEntity entity, float time, boolean active, float progress,
                             PoseStack pose, MultiBufferSource buffer) {
        float period = active ? Mth.lerp(progress, 30.0F, 8.0F) : 30.0F;
        float since = time % period;
        float pulse = 1.0F + 0.16F * (float) Math.exp(-since / 2.5F);
        float dub = since - 5.0F;
        pulse += 0.08F * (float) Math.exp(-dub * dub / 3.0F);
        if (entity.isTaut()) pulse *= 1.15F;

        float r = 0.55F, g = 0.04F, b = 0.07F;
        if (entity.hurtTime > 0) {
            float k = entity.hurtTime / 10.0F;
            r = Mth.lerp(k, r, 1.0F);
            g = Mth.lerp(k, g, 0.25F);
            b = Mth.lerp(k, b, 0.25F);
        }
        float scale = 0.7F * pulse;

        pose.pushPose();
        pose.translate(0.0D, SoulAnchorEntity.HEART_OFFSET, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(time * (active ? 3.0F : 1.2F)));
        pose.pushPose();
        pose.scale(-scale, -scale, scale);
        model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(HEART)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        pose.popPose();
        float shell = scale * 1.16F;
        pose.scale(-shell, -shell, shell);
        model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(HEART)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, SOUL[0], SOUL[1], SOUL[2], active ? 0.4F : 0.25F);
        pose.popPose();
    }

    private static void renderDome(float time, float progress, float r, float g, float b,
                                   PoseStack pose, MultiBufferSource buffer) {
        float radius = (float) SoulAnchorEntity.BARRIER_RADIUS;
        float alpha = 0.25F + 0.4F * progress;
        pose.pushPose();
        pose.translate(0.0D, 0.25D, 0.0D);
        for (int i = 0; i < 3; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(time * 1.5F + i * 60.0F));
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            RiteQuads.flat(pose, buffer, RiteQuads.RING, radius, r, g, b, alpha);
            pose.popPose();
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-time * 2.0F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, radius, r, g, b, alpha * 0.8F);
        pose.popPose();
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SoulAnchorEntity entity) {
        return HEART;
    }
}
