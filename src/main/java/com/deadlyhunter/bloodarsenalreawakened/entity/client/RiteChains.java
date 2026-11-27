package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

final class RiteChains {
    private static final ResourceLocation CHAIN = new ResourceLocation("minecraft", "textures/block/chain.png");
    private static final float WIDTH = 3.0F / 16.0F;
    private static final int SEGMENTS = 12;
    private static final Vec3 UP = new Vec3(0.0D, 1.0D, 0.0D);

    private RiteChains() {}

    static VertexConsumer buffer(MultiBufferSource buffer) {
        return buffer.getBuffer(RenderType.entityTranslucent(CHAIN));
    }

    static void chain(VertexConsumer consumer, PoseStack.Pose last, Vec3 start, Vec3 end, float sag, float shake,
                      float time, int seed, float r, float g, float b, float a) {
        Vec3 lateral = end.subtract(start).cross(UP);
        lateral = lateral.lengthSqr() < 1.0E-6D ? new Vec3(1.0D, 0.0D, 0.0D) : lateral.normalize();
        Vec3 prev = start;
        float v = 0.0F;
        for (int s = 1; s <= SEGMENTS; s++) {
            double t = s / (double) SEGMENTS;
            double bow = 4.0D * t * (1.0D - t);
            Vec3 point = start.add(end.subtract(start).scale(t))
                    .add(0.0D, -sag * bow, 0.0D)
                    .add(lateral.scale(Mth.sin(time * 2.6F + seed * 1.7F + s) * shake * bow));
            float length = (float) point.distanceTo(prev);
            segment(consumer, last, prev, point, v, v + length, r, g, b, a);
            v += length;
            prev = point;
        }
    }

    private static void segment(VertexConsumer consumer, PoseStack.Pose last, Vec3 from, Vec3 to,
                                float v0, float v1, float r, float g, float b, float a) {
        Vec3 dir = to.subtract(from);
        if (dir.lengthSqr() < 1.0E-6D) return;
        dir = dir.normalize();
        Vec3 side = dir.cross(UP);
        if (side.lengthSqr() < 1.0E-4D) side = new Vec3(1.0D, 0.0D, 0.0D);
        side = side.normalize();
        Vec3 other = dir.cross(side).normalize();
        quad(consumer, last, from, to, side, 0.0F, 3.0F / 16.0F, v0, v1, r, g, b, a);
        quad(consumer, last, from, to, other, 3.0F / 16.0F, 6.0F / 16.0F, v0, v1, r, g, b, a);
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose last, Vec3 from, Vec3 to, Vec3 side,
                             float u0, float u1, float v0, float v1, float r, float g, float b, float a) {
        Vec3 half = side.scale(WIDTH / 2.0F);
        Vec3 normal = side.cross(to.subtract(from)).normalize();
        Matrix4f matrix = last.pose();
        Matrix3f normalMatrix = last.normal();
        vertex(consumer, matrix, normalMatrix, from.subtract(half), u0, v0, normal, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, from.add(half), u1, v0, normal, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, to.add(half), u1, v1, normal, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, to.subtract(half), u0, v1, normal, r, g, b, a);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normalMatrix, Vec3 p,
                               float u, float v, Vec3 n, float r, float g, float b, float a) {
        consumer.vertex(matrix, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(normalMatrix, (float) n.x, (float) n.y, (float) n.z).endVertex();
    }
}
