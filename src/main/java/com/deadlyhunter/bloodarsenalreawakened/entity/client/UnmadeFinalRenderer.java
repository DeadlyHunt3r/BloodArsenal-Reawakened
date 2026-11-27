package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeFinalEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class UnmadeFinalRenderer extends MobRenderer<UnmadeFinalEntity, UnmadeFinalModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/unmade_final.png");
    private static final ResourceLocation GLOW = BARMain.id("textures/entity/unmade_final_glow.png");
    private static final float SCALE = 2.0F;

    public UnmadeFinalRenderer(EntityRendererProvider.Context context) {
        super(context, new UnmadeFinalModel(context.bakeLayer(UnmadeFinalModel.LAYER)), 1.2F);
        this.addLayer(new Glow(this));
    }

    @Override
    protected void scale(UnmadeFinalEntity entity, PoseStack pose, float partial) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public void render(UnmadeFinalEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partial, pose, buffer, light);
        int c = entity.beam();
        if (c <= 0) return;
        Vec3 origin = entity.getPosition(partial);
        Vec3 from = entity.beamOrigin(partial).subtract(origin);
        Vec3 to = entity.aim().subtract(origin);
        var consumer = GlowShapes.buffer(buffer);
        if (c > UnmadeEntity.BEAM_CHARGE) {
            float k = 1.0F - (c - UnmadeEntity.BEAM_CHARGE + partial) / UnmadeEntity.BEAM_FLASH;
            GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.7F * k, 0.8F, 0.4F, 1.0F, 0.6F * k, 0.4F * k);
            GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.28F * k, 1.0F, 0.95F, 1.0F, k, 0.8F * k);
            return;
        }
        float progress = Math.min(1.0F, (c + partial) / UnmadeEntity.BEAM_CHARGE);
        boolean locked = c >= UnmadeEntity.BEAM_LOCK;
        float flicker = locked ? 0.75F + 0.25F * Mth.sin((entity.tickCount + partial) * 2.5F) : 1.0F;
        GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.03F + 0.07F * progress, locked ? 1.0F : 0.85F, locked ? 0.9F : 0.5F, 1.0F,
                (0.25F + 0.6F * progress) * flicker, 0.15F + 0.4F * progress);
    }

    @Override
    protected float getFlipDegrees(UnmadeFinalEntity entity) {
        return 0.0F;
    }

    @Override
    protected int getBlockLightLevel(UnmadeFinalEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(UnmadeFinalEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends RenderLayer<UnmadeFinalEntity, UnmadeFinalModel> {
        Glow(RenderLayerParent<UnmadeFinalEntity, UnmadeFinalModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, UnmadeFinalEntity entity, float limbSwing, float limbAmount,
                           float partial, float age, float headYaw, float headPitch) {
            float stone = entity.ending() <= 0 ? 0.0F : Mth.clamp((entity.ending() + partial - UnmadeFinalEntity.KNEEL_TICKS) / 20.0F, 0.0F, 1.0F);
            float glow = (0.85F + 0.15F * Mth.sin(age * 0.2F)) * (1.0F - stone);
            if (glow > 0.01F) {
                getParentModel().renderToBuffer(pose, buffer.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        glow, glow, glow, 1.0F);
            }
            if (stone > 0.0F) {
                getParentModel().renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(STONE)), light, OverlayTexture.NO_OVERLAY,
                        0.8F, 0.78F, 0.74F, stone);
            }
        }

        private static final ResourceLocation STONE = BARMain.id("textures/entity/unmade_stone.png");
    }
}
