package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.HeartRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.ritual.HeartRite;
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
import org.joml.Vector3f;

public class HeartRitualRenderer extends EntityRenderer<HeartRitualEntity> {
    private static final ResourceLocation HEART = BARMain.id("textures/entity/heart_rite.png");
    private static final Vector3f CLOTTED = new Vector3f(0.28F, 0.02F, 0.03F);
    private static final Vector3f RADIANT = new Vector3f(1.0F, 0.98F, 0.85F);

    private final HeartRiteModel model;

    public HeartRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new HeartRiteModel(context.bakeLayer(HeartRiteModel.LAYER));
    }

    @Override
    public ResourceLocation getTextureLocation(HeartRitualEntity entity) {
        return HEART;
    }

    @Override
    public boolean shouldRender(HeartRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(HeartRitualEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        HeartRite rite = entity.rite();
        float time = entity.ticksElapsed() + partialTick;
        int stage = entity.stage();
        float fadeIn = Mth.clamp(time / HeartRitualEntity.FORM_TICKS, 0.0F, 1.0F);
        Vector3f color = rite.color();

        float circleRadius = rite == HeartRite.ASCENSION ? 5.0F : 3.5F;
        float circleAlpha = 0.75F * fadeIn;
        if (stage == HeartRitualEntity.STAGE_RIPPING) {
            circleAlpha *= 0.6F + 0.4F * Mth.sin(time * 1.3F);
        }
        float sincePulse = time - entity.pulseAt();
        float pulseGlow = sincePulse >= 0.0F ? (float) Math.exp(-sincePulse / 3.0F) : 0.0F;
        pose.pushPose();
        pose.translate(0.0D, 0.02D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(time * 0.6F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, circleRadius, color.x(), color.y(), color.z(), Math.min(1.0F, circleAlpha + pulseGlow * 0.25F));
        pose.popPose();

        if (rite == HeartRite.CRIMSON && stage == HeartRitualEntity.STAGE_ACTIVE) renderBeatRings(entity, time, pose, buffer);
        if (rite == HeartRite.ASCENSION && stage == HeartRitualEntity.STAGE_ACTIVE) renderStrikeMarker(entity, time, partialTick, pose, buffer);

        renderHeart(entity, rite, time, stage, pose, buffer);
        super.render(entity, yaw, partialTick, pose, buffer, light);
    }

    private void renderBeatRings(HeartRitualEntity entity, float time, PoseStack pose, MultiBufferSource buffer) {
        Vector3f color = entity.rite().color();
        pose.pushPose();
        pose.translate(0.0D, 0.04D, 0.0D);
        RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.9F, 1.0F, 0.85F, 0.85F, 0.55F);
        int cue = entity.cueAt();
        if (cue > 0) {
            float remaining = cue - time;
            int window = HeartRite.CRIMSON_BEAT_WINDOW;
            if (remaining <= entity.cueLength() && remaining >= -window) {
                float f = Mth.clamp(remaining / entity.cueLength(), 0.0F, 1.0F);
                float radius = 0.9F + 2.6F * f;
                boolean now = Math.abs(remaining) <= window;
                float alpha = 0.35F + 0.65F * (1.0F - f);
                pose.translate(0.0D, 0.01D, 0.0D);
                if (now) {
                    RiteQuads.flat(pose, buffer, RiteQuads.RING, radius, 1.0F, 0.95F, 0.95F, 1.0F);
                } else {
                    RiteQuads.flat(pose, buffer, RiteQuads.RING, radius, color.x(), color.y(), color.z(), alpha);
                }
            }
        }
        float sinceMiss = time - entity.missAt();
        if (sinceMiss >= 0.0F && sinceMiss < 8.0F) {
            pose.translate(0.0D, 0.01D, 0.0D);
            RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.9F + sinceMiss * 0.35F, 0.15F, 0.0F, 0.0F, 1.0F - sinceMiss / 8.0F);
        }
        pose.popPose();
    }

    private void renderStrikeMarker(HeartRitualEntity entity, float time, float partialTick, PoseStack pose, MultiBufferSource buffer) {
        int cue = entity.cueAt();
        if (cue <= 0) return;
        float remaining = cue - time;
        if (remaining < 0.0F) return;
        float f = Mth.clamp(remaining / entity.cueLength(), 0.0F, 1.0F);
        Vec3 spot = entity.cuePosition();
        pose.pushPose();
        pose.translate(spot.x - entity.getX(), spot.y - entity.getY() + 0.05D, spot.z - entity.getZ());
        float flicker = 0.7F + 0.3F * Mth.sin(time * (1.5F + (1.0F - f) * 3.0F));
        RiteQuads.flat(pose, buffer, RiteQuads.RING, 1.7F, 1.0F, 0.9F, 0.5F, 0.9F * flicker);
        pose.translate(0.0D, 0.01D, 0.0D);
        RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.15F + 1.55F * f, 1.0F, 1.0F, 0.85F, 1.0F);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * 4.0F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, 1.7F, 1.0F, 0.9F, 0.5F, 0.35F + 0.5F * (1.0F - f));
        pose.popPose();
        LightBeam.render(entity, partialTick, pose, buffer, 24, 0.08F + 0.12F * (1.0F - f));
        pose.popPose();
    }

    private void renderHeart(HeartRitualEntity entity, HeartRite rite, float time, int stage, PoseStack pose, MultiBufferSource buffer) {
        float progress = entity.progress();
        float sincePulse = time - entity.pulseAt();
        float pulse = 1.0F;
        if (sincePulse >= 0.0F) {
            pulse += 0.22F * (float) Math.exp(-sincePulse / 2.5F);
            float dub = sincePulse - 5.0F;
            pulse += 0.12F * (float) Math.exp(-dub * dub / 3.0F);
        }
        float scale = (0.45F + 1.1F * progress) * pulse * Mth.clamp(time / 20.0F, 0.05F, 1.0F);
        float r = rite.color().x(), g = rite.color().y(), b = rite.color().z();
        double lift = Mth.sin(time * 0.08F) * 0.08F;
        double jitterX = 0.0D, jitterZ = 0.0D;

        float sinceMiss = time - entity.missAt();
        if (sinceMiss >= 0.0F && sinceMiss < 10.0F) {
            float k = 1.0F - sinceMiss / 10.0F;
            r = Mth.lerp(k, r, 0.25F);
            g = Mth.lerp(k, g, 0.25F);
            b = Mth.lerp(k, b, 0.25F);
        }

        if (stage == HeartRitualEntity.STAGE_FINALE) {
            float elapsed = time - entity.stageAt();
            if (rite == HeartRite.CRIMSON) {
                float k = Mth.clamp(elapsed / HeartRitualEntity.CRIMSON_FINALE_TICKS, 0.0F, 1.0F);
                r = Mth.lerp(k, r, CLOTTED.x());
                g = Mth.lerp(k, g, CLOTTED.y());
                b = Mth.lerp(k, b, CLOTTED.z());
                scale *= 1.0F - 0.65F * k;
                lift -= 1.2D * k * k;
            } else {
                float k = Mth.clamp(elapsed / HeartRitualEntity.ASCENSION_FINALE_TICKS, 0.0F, 1.0F);
                r = Mth.lerp(k, r, RADIANT.x());
                g = Mth.lerp(k, g, RADIANT.y());
                b = Mth.lerp(k, b, RADIANT.z());
                lift += 2.5D * k;
                scale *= 1.0F + 0.3F * k;
            }
        }
        if (stage == HeartRitualEntity.STAGE_RIPPING) {
            float elapsed = time - entity.stageAt();
            float k = Mth.clamp(elapsed / HeartRitualEntity.RIP_TICKS, 0.0F, 1.0F);
            jitterX = (Mth.sin(time * 9.1F) * 0.12F) * k;
            jitterZ = (Mth.cos(time * 7.3F) * 0.12F) * k;
            scale *= 1.0F + 0.25F * k;
        }

        pose.pushPose();
        pose.translate(jitterX, HeartRitualEntity.HEART_Y + lift, jitterZ);
        pose.mulPose(Axis.YP.rotationDegrees(time * 2.0F));
        pose.scale(-scale, -scale, scale);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(HEART));
        model.renderToBuffer(pose, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        pose.popPose();
    }
}
