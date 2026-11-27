package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.FallenAngelEntity;
import com.deadlyhunter.bloodarsenalreawakened.world.SeraphArena;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jetbrains.annotations.Nullable;

public class FallenAngelRenderer extends MobRenderer<FallenAngelEntity, FallenAngelModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/fallen_angel.png");
    private static final ResourceLocation GLOW = BARMain.id("textures/entity/fallen_angel_glow.png");
    private static final int HALO_SEGMENTS = 18;

    public FallenAngelRenderer(EntityRendererProvider.Context context) {
        super(context, new FallenAngelModel(context.bakeLayer(FallenAngelModel.LAYER)), 0.9F);
        this.addLayer(new Glow(this));
        this.addLayer(new LightWings(this));
        this.addLayer(new Halo(this));
        this.addLayer(new Sword(this));
    }

    @Override
    public boolean shouldRender(FallenAngelEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    protected void scale(FallenAngelEntity entity, PoseStack pose, float partial) {
        pose.scale(FallenAngelModel.SCALE, FallenAngelModel.SCALE, FallenAngelModel.SCALE);
    }

    @Override
    protected void setupRotations(FallenAngelEntity entity, PoseStack pose, float bob, float yaw, float partial) {
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
    }

    @Nullable
    @Override
    protected RenderType getRenderType(FallenAngelEntity entity, boolean visible, boolean translucent, boolean glowing) {
        return RenderType.entityCutoutNoCull(TEXTURE);
    }

    @Override
    public ResourceLocation getTextureLocation(FallenAngelEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(FallenAngelEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partial, pose, buffer, light);
        float t = entity.actionTime(partial);
        float bodyYaw = Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot);
        int action = entity.action();
        pose.pushPose();
        pose.translate(0.0D, 0.04D, 0.0D);
        if (action == FallenAngelEntity.SWEEP && t < FallenAngelEntity.SWEEP_WINDUP) {
            float k = t / FallenAngelEntity.SWEEP_WINDUP;
            GlowShapes.sector(GlowShapes.buffer(buffer), pose.last().pose(), (float) FallenAngelEntity.SWEEP_RANGE * (0.4F + 0.6F * k),
                    bodyYaw + 90.0F, FallenAngelEntity.SWEEP_ARC, 24, 1.0F, 0.85F, 0.45F, 0.35F + 0.4F * k);
        }
        if (action == FallenAngelEntity.LUNGE && t < FallenAngelEntity.LUNGE_WINDUP) {
            float k = t / FallenAngelEntity.LUNGE_WINDUP;
            float a = (bodyYaw + 90.0F) * Mth.DEG_TO_RAD;
            Vec3 dir = new Vec3(Mth.cos(a), 0.0D, Mth.sin(a));
            GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), dir.scale(0.5D), dir.scale(11.0D * k + 1.0D), 1.6F,
                    1.0F, 0.85F, 0.45F, 0.5F * k, 0.05F);
        }
        if (action == FallenAngelEntity.BURST) {
            float k = Mth.clamp(t / FallenAngelEntity.BURST_WINDUP, 0.0F, 1.0F);
            GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), 5.0F * k, 0.5F, 0.4F, 48, 1.0F, 0.9F, 0.6F, 0.4F + 0.5F * k);
        }
        pose.popPose();
        if (action == FallenAngelEntity.FLASH) {
            float k = Mth.clamp(t / FallenAngelEntity.FLASH_WINDUP, 0.0F, 1.0F);
            pose.pushPose();
            pose.translate(0.0D, 3.6D, 0.0D);
            pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            RiteQuads.flat(pose, buffer, RiteQuads.DISC, 0.5F + 3.5F * k, 1.0F, 0.96F, 0.8F, 0.4F + 0.6F * k);
            pose.popPose();
            pose.pushPose();
            pose.translate(0.0D, 3.6D, 0.0D);
            GlowShapes.rays(pose, GlowShapes.buffer(buffer), 3311L, 12, 3.0F + 4.0F * k, 0.5F, entity.tickCount + partial,
                    1.0F, 0.95F, 0.8F, 0.3F + 0.4F * k);
            pose.popPose();
        }
        if (entity.shielded()) {
            float time = entity.tickCount + partial;
            pose.pushPose();
            pose.translate(0.0D, 2.4D, 0.0D);
            for (int i = 0; i < 3; i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(time * (2.0F + i) + i * 60.0F));
                pose.mulPose(Axis.XP.rotationDegrees(60.0F * i + time));
                RiteQuads.flat(pose, buffer, RiteQuads.RING, 3.0F, 1.0F, 0.92F, 0.65F, 0.55F);
                pose.popPose();
            }
            pose.popPose();
        }
        renderBell(entity, partial, pose, buffer);
    }

    private void renderBell(FallenAngelEntity entity, float partial, PoseStack pose, MultiBufferSource buffer) {
        int bell = entity.bell();
        if (bell < 0 || entity.altar().isEmpty()) return;
        float age = entity.bellTime(partial);
        if (age > 22.0F) return;
        BlockPos at = SeraphArena.bells(entity.altar().get()).get(bell);
        Vec3 origin = entity.getPosition(partial);
        Vec3 from = new Vec3(0.0D, 2.6D, 0.0D);
        Vec3 to = Vec3.atBottomCenterOf(at).add(0.0D, 1.0D, 0.0D).subtract(origin);
        float fade = 1.0F - age / 22.0F;
        GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, to, 0.7F, 1.0F, 0.85F, 0.4F, 0.6F * fade, 0.6F * fade);
        GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, to, 0.22F, 1.0F, 1.0F, 0.9F, fade, fade);
        pose.pushPose();
        pose.translate(to.x, to.y - 0.9D, to.z);
        GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), 1.2F + age * 0.08F, 0.4F, 1.2F, 32, 1.0F, 0.9F, 0.5F, fade);
        pose.popPose();
    }

    private static class Glow extends EyesLayer<FallenAngelEntity, FallenAngelModel> {
        private static final RenderType TYPE = RenderType.eyes(GLOW);

        Glow(RenderLayerParent<FallenAngelEntity, FallenAngelModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return TYPE;
        }
    }

    private static class LightWings extends RenderLayer<FallenAngelEntity, FallenAngelModel> {
        private static final RenderType TYPE = RenderType.eyes(TEXTURE);

        LightWings(RenderLayerParent<FallenAngelEntity, FallenAngelModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, FallenAngelEntity entity, float limbSwing, float limbAmount,
                           float partial, float age, float headYaw, float headPitch) {
            boolean phaseThree = entity.phase() >= 3 && entity.action() != FallenAngelEntity.DEATH;
            boolean falling = entity.action() == FallenAngelEntity.FALL && entity.actionTime(partial) < FallenAngelEntity.FALL_PLUNGE;
            if (!phaseThree && !falling) return;
            float pulse = 0.65F + 0.35F * Mth.sin(age * 0.12F);
            float r = falling ? 1.0F : 1.0F * pulse;
            float g = falling ? 0.45F : 0.85F * pulse;
            float b = falling ? 0.1F : 0.55F * pulse;
            getParentModel().renderWings(pose, buffer.getBuffer(TYPE), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        }
    }

    private static class Halo extends RenderLayer<FallenAngelEntity, FallenAngelModel> {
        Halo(RenderLayerParent<FallenAngelEntity, FallenAngelModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, FallenAngelEntity entity, float limbSwing, float limbAmount,
                           float partial, float age, float headYaw, float headPitch) {
            int action = entity.action();
            float death = action == FallenAngelEntity.DEATH ? Mth.clamp(entity.actionTime(partial) / 60.0F, 0.0F, 1.0F) : 0.0F;
            int broken = entity.cracks() * 3;
            float spin = age * (entity.phase() >= 3 ? 4.0F : 1.5F);
            pose.pushPose();
            getParentModel().toHead(pose);
            pose.translate(0.0D, -0.82D, 0.05D);
            pose.mulPose(Axis.XP.rotationDegrees(-12.0F));
            VertexConsumer glow = GlowShapes.buffer(buffer);
            for (int i = 0; i < HALO_SEGMENTS; i++) {
                boolean cracked = (i * 7) % HALO_SEGMENTS < broken;
                float a = Mth.TWO_PI * i / HALO_SEGMENTS + spin * Mth.DEG_TO_RAD;
                float radius = 0.36F + death * 1.6F;
                pose.pushPose();
                pose.translate(Mth.cos(a) * radius, death * (i % 3) * -0.3F, Mth.sin(a) * radius);
                if (cracked) pose.translate(0.0D, 0.12D + 0.05D * Mth.sin(age * 0.1F + i), 0.0D);
                pose.mulPose(Axis.YP.rotation(-a));
                if (cracked) pose.mulPose(Axis.ZP.rotationDegrees(25.0F + i * 11.0F));
                float bright = cracked ? 0.4F : 1.0F;
                float alpha = 1.0F - death;
                GlowShapes.box(glow, pose.last().pose(), 0.03F, 0.03F, 0.075F, bright, 0.86F * bright, 0.5F * bright, alpha);
                pose.popPose();
            }
            pose.popPose();
        }
    }

    private static class Sword extends RenderLayer<FallenAngelEntity, FallenAngelModel> {
        Sword(RenderLayerParent<FallenAngelEntity, FallenAngelModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, FallenAngelEntity entity, float limbSwing, float limbAmount,
                           float partial, float age, float headYaw, float headPitch) {
            if (!entity.swordDrawn()) return;
            float flicker = 0.85F + 0.15F * Mth.sin(age * 0.5F);
            pose.pushPose();
            getParentModel().toRightHand(pose);
            pose.translate(0.0D, 0.18D, -0.02D);
            Matrix4f m = pose.last().pose();
            VertexConsumer glow = GlowShapes.buffer(buffer);
            GlowShapes.box(glow, m, 0.03F, 0.05F, 0.03F, 0.9F, 0.7F, 0.35F, 1.0F);
            pose.translate(0.0D, 0.08D, 0.0D);
            GlowShapes.box(glow, pose.last().pose(), 0.2F, 0.025F, 0.04F, 1.0F, 0.8F, 0.4F, 1.0F);
            pose.translate(0.0D, 0.85D, 0.0D);
            GlowShapes.box(glow, pose.last().pose(), 0.09F * flicker, 0.82F, 0.035F, 1.0F, 0.75F, 0.35F, 0.45F);
            GlowShapes.box(glow, pose.last().pose(), 0.04F, 0.8F, 0.02F, 1.0F, 0.98F, 0.9F, 1.0F);
            pose.translate(0.0D, 0.86D, 0.0D);
            GlowShapes.box(glow, pose.last().pose(), 0.025F, 0.06F, 0.015F, 1.0F, 0.98F, 0.9F, 1.0F);
            pose.popPose();
        }
    }
}
