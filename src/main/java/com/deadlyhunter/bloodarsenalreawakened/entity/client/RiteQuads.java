package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

final class RiteQuads {
    static final ResourceLocation CIRCLE = BARMain.id("textures/entity/rite_circle.png");
    static final ResourceLocation RING = BARMain.id("textures/entity/rite_ring.png");
    static final ResourceLocation DISC = BARMain.id("textures/entity/rite_disc.png");

    private RiteQuads() {}

    static void flat(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture, float radius,
                     float r, float g, float b, float a) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(texture));
        PoseStack.Pose last = pose.last();
        Matrix4f matrix = last.pose();
        Matrix3f normal = last.normal();
        vertex(consumer, matrix, normal, -radius, -radius, 0.0F, 0.0F, r, g, b, a);
        vertex(consumer, matrix, normal, -radius, radius, 0.0F, 1.0F, r, g, b, a);
        vertex(consumer, matrix, normal, radius, radius, 1.0F, 1.0F, r, g, b, a);
        vertex(consumer, matrix, normal, radius, -radius, 1.0F, 0.0F, r, g, b, a);
        vertex(consumer, matrix, normal, radius, -radius, 1.0F, 0.0F, r, g, b, a);
        vertex(consumer, matrix, normal, radius, radius, 1.0F, 1.0F, r, g, b, a);
        vertex(consumer, matrix, normal, -radius, radius, 0.0F, 1.0F, r, g, b, a);
        vertex(consumer, matrix, normal, -radius, -radius, 0.0F, 0.0F, r, g, b, a);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, float x, float z,
                               float u, float v, float r, float g, float b, float a) {
        consumer.vertex(matrix, x, 0.0F, z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
    }
}
