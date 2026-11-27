package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.LumenWispEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class LumenWispRenderer extends MobRenderer<LumenWispEntity, LumenWispModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/lumen_wisp.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/lumen_wisp_glow.png"));

    public LumenWispRenderer(EntityRendererProvider.Context context) {
        super(context, new LumenWispModel(context.bakeLayer(LumenWispModel.LAYER)), 0.35F);
        this.addLayer(new Glow(this));
    }

    @Override
    public void render(LumenWispEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partial, pose, buffer, light);
        int c = entity.charge();
        if (c <= 0) return;
        Vec3 origin = entity.getPosition(partial);
        Vec3 from = entity.beamOrigin(partial).subtract(origin);
        Vec3 to = entity.aim().subtract(origin);
        float progress = entity.chargeProgress(partial);
        var consumer = GlowShapes.buffer(buffer);
        if (c > LumenWispEntity.CHARGE_TICKS) {
            GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.45F * progress, 1.0F, 0.85F, 0.4F, 0.6F * progress, 0.4F * progress);
            GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.18F * progress, 1.0F, 1.0F, 0.95F, progress, 0.8F * progress);
            return;
        }
        boolean locked = c >= LumenWispEntity.LOCK_TICKS;
        float flicker = locked ? 0.75F + 0.25F * Mth.sin((entity.tickCount + partial) * 2.5F) : 1.0F;
        float width = 0.02F + 0.05F * progress;
        float g = locked ? 1.0F : 0.8F;
        float b = locked ? 0.85F : 0.35F;
        GlowShapes.beam(consumer, pose.last().pose(), from, to, width, 1.0F, g, b, (0.25F + 0.6F * progress) * flicker, 0.15F + 0.4F * progress);
    }

    @Override
    protected int getBlockLightLevel(LumenWispEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(LumenWispEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<LumenWispEntity, LumenWispModel> {
        Glow(RenderLayerParent<LumenWispEntity, LumenWispModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
