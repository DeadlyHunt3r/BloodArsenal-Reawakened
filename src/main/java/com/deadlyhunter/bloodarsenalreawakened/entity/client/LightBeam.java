package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.world.entity.Entity;

final class LightBeam {
    private static final float[] GOLD = {1.0F, 0.86F, 0.45F};

    private LightBeam() {}

    static void render(Entity entity, float partialTick, PoseStack pose, MultiBufferSource buffer, int height, float radius) {
        render(entity, partialTick, pose, buffer, height, radius, GOLD);
    }

    static void render(Entity entity, float partialTick, PoseStack pose, MultiBufferSource buffer, int height, float radius,
                       float[] color) {
        pose.pushPose();
        pose.translate(-0.5D, 0.0D, -0.5D);
        BeaconRenderer.renderBeaconBeam(pose, buffer, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F,
                entity.level().getGameTime(), 0, height, color, radius, radius * 1.25F);
        pose.popPose();
    }
}
