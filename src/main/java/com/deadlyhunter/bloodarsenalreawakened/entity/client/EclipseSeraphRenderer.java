package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseSeraphEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EclipseSeraphRenderer extends MobRenderer<EclipseSeraphEntity, EclipseSeraphModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/eclipse_seraph.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/eclipse_seraph_glow.png"));

    public EclipseSeraphRenderer(EntityRendererProvider.Context context) {
        super(context, new EclipseSeraphModel(context.bakeLayer(EclipseSeraphModel.LAYER)), 0.0F);
        this.addLayer(new Glow(this));
    }

    @Override
    protected void scale(EclipseSeraphEntity entity, PoseStack pose, float partial) {
        pose.scale(1.15F, 1.15F, 1.15F);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(EclipseSeraphEntity entity, boolean visible, boolean translucent, boolean glowing) {
        return RenderType.entityCutoutNoCull(TEXTURE);
    }

    @Override
    public void render(EclipseSeraphEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partial, pose, buffer, light);
        float t = entity.tickCount + partial;
        VertexConsumer glow = GlowShapes.buffer(buffer);
        pose.pushPose();
        pose.translate(0.0D, entity.getBbHeight() * 1.15D + 0.25D + Mth.sin(t * 0.1F) * 0.05D, 0.0D);
        for (int i = 0; i < 12; i++) {
            float a = Mth.TWO_PI * i / 12.0F + t * 0.03F;
            pose.pushPose();
            pose.translate(Mth.cos(a) * 0.42F, 0.0D, Mth.sin(a) * 0.42F);
            pose.mulPose(Axis.YP.rotation(-a));
            GlowShapes.box(glow, pose.last().pose(), 0.03F, 0.03F, 0.12F, 1.0F, 0.88F, 0.55F, 0.9F);
            pose.popPose();
        }
        pose.popPose();
        int pillar = entity.drainPillar();
        EclipseRitualEntity ritual = entity.ritualClient();
        if (pillar >= 0 && ritual != null) {
            Vec3 origin = entity.getPosition(partial);
            Vec3 from = new Vec3(0.0D, 1.4D, 0.0D);
            Vec3 to = ritual.pillarCrystal(pillar).subtract(origin);
            float flicker = 0.6F + 0.4F * Mth.sin(t * 0.9F);
            GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, to, 0.25F, 1.0F, 0.95F, 0.85F, 0.8F * flicker, 0.5F * flicker);
            GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, to, 0.6F, 1.0F, 0.75F, 0.4F, 0.3F * flicker, 0.2F * flicker);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(EclipseSeraphEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<EclipseSeraphEntity, EclipseSeraphModel> {
        Glow(RenderLayerParent<EclipseSeraphEntity, EclipseSeraphModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
