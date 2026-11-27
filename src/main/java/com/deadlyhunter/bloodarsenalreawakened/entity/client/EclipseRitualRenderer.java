package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class EclipseRitualRenderer extends EntityRenderer<EclipseRitualEntity> {
    private static final float[] GOLD = {1.0F, 0.84F, 0.45F};
    private final ItemStack crystal = new ItemStack(ModItems.AURELITE_CRYSTAL.get());

    public EclipseRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(EclipseRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(EclipseRitualEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        float t = entity.ticks() + partial;
        int stage = entity.stage();
        float rise = Mth.clamp((t - (stage == EclipseRitualEntity.DARKEN ? entity.stageAt() : -1000.0F)) / EclipseRitualEntity.DARKEN_TICKS, 0.0F, 1.0F);
        Vec3 star = entity.starOffset(partial);

        pose.pushPose();
        pose.translate(0.0D, 0.03D, 0.0D);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-t * 0.6F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, 9.5F * rise, GOLD[0] * 0.7F, GOLD[1] * 0.6F, GOLD[2] * 0.5F, 0.8F);
        pose.popPose();
        RiteQuads.flat(pose, buffer, RiteQuads.RING, 2.5F + 0.2F * Mth.sin(t * 0.1F), GOLD[0], GOLD[1], GOLD[2], 0.6F * rise);
        pose.popPose();

        int snapped = entity.snapped(partial);
        for (int i = 0; i < EclipseRitualEntity.PILLARS; i++) {
            Vec3 base = entity.pillarBase(i).subtract(entity.position());
            float value = entity.pillar(i);
            boolean standing = value > 0.0F && stage != EclipseRitualEntity.CAUGHT;
            float flicker = value < 0.35F ? 0.6F + 0.4F * Mth.sin(t * 1.3F + i) : 1.0F;
            float bob = Mth.sin(t * 0.07F + i * 1.6F) * 0.2F;
            Vec3 top = base.add(0.0D, 3.2D + bob, 0.0D);
            pose.pushPose();
            pose.translate(base.x, base.y + 0.04D, base.z);
            RiteQuads.flat(pose, buffer, RiteQuads.RING, 1.3F, GOLD[0], GOLD[1], GOLD[2], standing ? 0.8F : 0.25F);
            pose.popPose();
            if (standing) {
                pose.pushPose();
                pose.translate(base.x + 0.5D, base.y, base.z + 0.5D);
                float k = (0.4F + 0.6F * value) * flicker * rise;
                LightBeam.render(entity, partial, pose, buffer, 90, 0.15F + 0.15F * value, new float[]{GOLD[0] * k, GOLD[1] * k, GOLD[2] * k});
                pose.popPose();
                renderCrystal(entity, t, top, 1.0F, false, pose, buffer);
                if (i >= snapped) {
                    RiteChains.chain(RiteChains.buffer(buffer), pose.last(), top, star, 2.0F * rise, 0.05F + 0.3F * (1.0F - value), t, i, 1.0F, 0.85F, 0.5F, rise);
                } else {
                    float swing = Mth.sin(t * 0.1F + i) * 0.8F;
                    RiteChains.chain(RiteChains.buffer(buffer), pose.last(), top, top.add(swing, -2.5D, swing * 0.4F), 0.0F, 0.0F, t, i, 0.8F, 0.65F, 0.4F, 1.0F);
                }
            } else {
                Vec3 fallen = base.add(0.0D, 0.25D, 0.0D);
                renderCrystal(entity, t, fallen, 0.35F, true, pose, buffer);
                float regen = -value;
                if (regen > 0.0F && stage == EclipseRitualEntity.BIND) {
                    pose.pushPose();
                    pose.translate(base.x + 0.5D, base.y, base.z + 0.5D);
                    LightBeam.render(entity, partial, pose, buffer, Math.max(1, (int) (regen * 8.0F)), 0.08F, new float[]{0.6F, 0.5F, 0.3F});
                    pose.popPose();
                }
            }
        }
        renderStar(entity, t, star, pose, buffer);
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    private void renderCrystal(EclipseRitualEntity entity, float t, Vec3 at, float bright, boolean lying, PoseStack pose, MultiBufferSource buffer) {
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        if (lying) {
            pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        } else {
            pose.pushPose();
            pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            RiteQuads.flat(pose, buffer, RiteQuads.DISC, 0.9F, GOLD[0], GOLD[1], GOLD[2], 0.7F * bright);
            pose.popPose();
            pose.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
        }
        pose.scale(1.5F, 1.5F, 1.5F);
        int light = lying ? LightTexture.pack(4, 4) : LightTexture.FULL_BRIGHT;
        Minecraft.getInstance().getItemRenderer().renderStatic(crystal, ItemDisplayContext.GROUND, light,
                OverlayTexture.NO_OVERLAY, pose, buffer, entity.level(), entity.getId());
        pose.popPose();
    }

    private void renderStar(EclipseRitualEntity entity, float t, Vec3 star, PoseStack pose, MultiBufferSource buffer) {
        float scale = 1.0F;
        if (entity.stage() == EclipseRitualEntity.CAUGHT) {
            scale = 1.0F - Mth.clamp((t - entity.stageAt()) / EclipseRitualEntity.CAUGHT_TICKS, 0.0F, 1.0F);
            if (scale <= 0.02F) return;
        }
        Vec3 camera = this.entityRenderDispatcher.camera.getPosition();
        double far = camera.distanceTo(entity.position().add(star));
        scale *= (float) Math.max(1.0D, far / 28.0D);
        pose.pushPose();
        pose.translate(star.x, star.y, star.z);
        GlowShapes.rays(pose, GlowShapes.buffer(buffer), 7121L, 16, 4.2F * scale, 0.7F * scale, t, 1.0F, 0.95F, 0.8F, 0.65F);
        pose.pushPose();
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        float pulse = 0.9F + 0.1F * Mth.sin(t * 0.5F);
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, 2.6F * scale * pulse, 1.0F, 0.9F, 0.7F, 0.9F);
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, 1.2F * scale, 1.0F, 1.0F, 0.95F, 1.0F);
        pose.popPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 5.0F));
        pose.mulPose(Axis.XP.rotationDegrees(t * 3.0F));
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.35F * scale, 0.35F * scale, 0.35F * scale, 1.0F, 1.0F, 0.9F, 1.0F);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EclipseRitualEntity entity) {
        return RiteQuads.CIRCLE;
    }
}
