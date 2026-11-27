package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.ApotheosisRitualEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ApotheosisRitualRenderer extends EntityRenderer<ApotheosisRitualEntity> {
    private static final float[] VIOLET = {0.72F, 0.32F, 1.0F};

    public ApotheosisRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(ApotheosisRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(ApotheosisRitualEntity entity, float yaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        float time = entity.ticksElapsed() + partialTicks;
        int stage = entity.stage();
        float open = Mth.clamp(time / ApotheosisRitualEntity.OPENING_TICKS, 0.0F, 1.0F);
        float radius = entity.arenaRadius();
        float fade = 1.0F;
        if (stage == ApotheosisRitualEntity.STAGE_ASCEND) {
            fade = 1.0F - Mth.clamp((time - entity.stageAt()) / ApotheosisRitualEntity.ASCEND_TICKS, 0.0F, 1.0F);
        }

        pose.pushPose();
        pose.translate(0.0D, 0.02D, 0.0D);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * 0.3F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, radius * open, VIOLET[0], VIOLET[1], VIOLET[2], 0.8F * fade);
        pose.popPose();
        pose.pushPose();
        pose.translate(0.0D, 0.01D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(-time * 0.8F));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, radius * 0.45F * open, 1.0F, 0.85F, 0.5F, 0.6F * fade);
        pose.popPose();
        pose.translate(0.0D, 0.02D, 0.0D);
        RiteQuads.flat(pose, buffer, RiteQuads.RING, radius * open, VIOLET[0], VIOLET[1], VIOLET[2], 0.9F * fade);
        pose.popPose();

        if (stage != ApotheosisRitualEntity.STAGE_ASCEND || fade > 0.0F) {
            float alpha = (stage == ApotheosisRitualEntity.STAGE_FIGHT || stage == ApotheosisRitualEntity.STAGE_FINAL ? 0.35F : 0.2F) * open * fade;
            for (int i = 0; i < 4; i++) {
                pose.pushPose();
                pose.translate(0.0D, radius * 0.25F, 0.0D);
                pose.mulPose(Axis.YP.rotationDegrees(time * 0.5F + i * 45.0F));
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
                RiteQuads.flat(pose, buffer, RiteQuads.RING, radius, VIOLET[0], VIOLET[1], VIOLET[2], alpha);
                pose.popPose();
            }
        }

        if (stage == ApotheosisRitualEntity.STAGE_OPENING) {
            LightBeam.render(entity, partialTicks, pose, buffer, (int) (10 + 70 * open), 0.15F + 0.35F * open, VIOLET);
        }
        if (stage == ApotheosisRitualEntity.STAGE_ASCEND) {
            LightBeam.render(entity, partialTicks, pose, buffer, 96, 0.5F * fade + 0.1F, VIOLET);
        }
        super.render(entity, yaw, partialTicks, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ApotheosisRitualEntity entity) {
        return RiteQuads.CIRCLE;
    }
}
