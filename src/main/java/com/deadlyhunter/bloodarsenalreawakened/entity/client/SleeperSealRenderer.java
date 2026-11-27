package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperSealEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SleeperSealRenderer extends EntityRenderer<SleeperSealEntity> {
    private static final float[] GOLD = {1.0F, 0.84F, 0.45F};
    private static final float[] WARD = {0.7F, 0.88F, 1.0F};

    public SleeperSealRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(SleeperSealEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(SleeperSealEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        float t = entity.age() + partial;
        boolean warded = entity.warded();
        float[] c = warded ? WARD : GOLD;
        float health = Mth.clamp(entity.health() / entity.maxHealth(), 0.0F, 1.0F);
        double bob = Mth.sin(t * 0.08F + entity.index()) * 0.12D;
        Vec3 center = new Vec3(0.0D, 0.65D + bob, 0.0D);

        if (entity.broken()) {
            renderSocket(entity, t, center, pose, buffer);
            super.render(entity, yaw, partial, pose, buffer, light);
            return;
        }

        SleeperEntity sleeper = entity.sleeper();
        if (sleeper != null) {
            Vec3 spark = sleeper.sparkPos(partial).subtract(entity.getPosition(partial));
            float strain = 0.04F + 0.3F * (1.0F - health);
            RiteChains.chain(RiteChains.buffer(buffer), pose.last(), center, spark, 0.8F, strain, t, entity.index(),
                    c[0], c[1] * 0.95F, c[2] * 0.9F, 1.0F);
        }

        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        float spin = t * (warded ? 9.0F : 3.0F);
        for (int i = 0; i < 3; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(spin * (i + 1) * 0.7F + i * 60.0F));
            pose.mulPose(Axis.XP.rotationDegrees(55.0F * i + spin * 0.5F));
            float radius = 0.55F + 0.18F * i;
            RiteQuads.flat(pose, buffer, RiteQuads.RING, radius, c[0], c[1], c[2], (0.45F + 0.55F * health) * 0.9F);
            pose.popPose();
        }
        pose.pushPose();
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        float pulse = 0.85F + 0.15F * Mth.sin(t * 0.35F);
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, 0.7F * pulse, c[0], c[1], c[2], 0.85F);
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, (0.25F + 0.3F * health) * pulse, 1.0F, 0.97F, 0.9F, 1.0F);
        pose.popPose();
        if (entity.locked()) {
            pose.pushPose();
            pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            float shield = 1.15F + 0.05F * Mth.sin(t * 0.15F);
            RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, shield, 0.85F, 0.9F, 1.0F, 0.55F);
            RiteQuads.flat(pose, buffer, RiteQuads.RING, shield * 1.05F, 0.95F, 0.97F, 1.0F, 0.8F);
            pose.popPose();
        }
        pose.mulPose(Axis.YP.rotationDegrees(spin * 2.0F));
        GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.12F, 0.12F, 0.12F, c[0], c[1], c[2], 0.9F);
        pose.popPose();
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    private void renderSocket(SleeperSealEntity entity, float t, Vec3 center, PoseStack pose, MultiBufferSource buffer) {
        float mend = entity.mend();
        RiteChains.chain(RiteChains.buffer(buffer), pose.last(), center, center.add(0.15D, -1.1D, 0.1D), 0.0F, 0.0F, t, entity.index(),
                0.35F, 0.32F, 0.3F, 1.0F);
        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 0.8F));
        pose.mulPose(Axis.XP.rotationDegrees(70.0F));
        RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.6F, 0.35F, 0.3F, 0.28F, 0.6F);
        pose.popPose();
        if (mend > 0.0F) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-t * 6.0F));
            for (int i = 0; i < 3; i++) {
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(60.0F * i + t * 2.0F));
                RiteQuads.flat(pose, buffer, RiteQuads.RING, 0.2F + 0.55F * mend, 0.2F, 0.85F, 0.85F, 0.4F + 0.5F * mend);
                pose.popPose();
            }
            pose.popPose();
            GlowShapes.box(GlowShapes.buffer(buffer), pose.last().pose(), 0.06F + 0.1F * mend, 0.06F + 0.1F * mend, 0.06F + 0.1F * mend,
                    0.2F, 0.9F, 0.9F, 0.9F);
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SleeperSealEntity entity) {
        return RiteQuads.RING;
    }
}
