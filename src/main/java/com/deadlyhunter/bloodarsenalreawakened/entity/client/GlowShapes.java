package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

final class GlowShapes {
    private static final Vec3 UP = new Vec3(0.0D, 1.0D, 0.0D);

    private GlowShapes() {}

    static VertexConsumer buffer(MultiBufferSource buffer) {
        return buffer.getBuffer(RenderType.lightning());
    }

    private static void quad(VertexConsumer c, Matrix4f m, float[] p, float[] col) {
        for (int i = 0; i < 4; i++) emit(c, m, p, col, i);
        for (int i = 3; i >= 0; i--) emit(c, m, p, col, i);
    }

    private static void emit(VertexConsumer c, Matrix4f m, float[] p, float[] col, int i) {
        c.vertex(m, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]).color(col[i * 4], col[i * 4 + 1], col[i * 4 + 2], col[i * 4 + 3]).endVertex();
    }

    private static float[] flat(float r, float g, float b, float a) {
        return new float[]{r, g, b, a, r, g, b, a, r, g, b, a, r, g, b, a};
    }

    static void box(VertexConsumer c, Matrix4f m, float hx, float hy, float hz, float r, float g, float b, float a) {
        float[] col = flat(r, g, b, a);
        quad(c, m, new float[]{-hx, -hy, -hz, hx, -hy, -hz, hx, hy, -hz, -hx, hy, -hz}, col);
        quad(c, m, new float[]{-hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz}, col);
        quad(c, m, new float[]{-hx, -hy, -hz, -hx, hy, -hz, -hx, hy, hz, -hx, -hy, hz}, col);
        quad(c, m, new float[]{hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, hx, -hy, hz}, col);
        quad(c, m, new float[]{-hx, hy, -hz, hx, hy, -hz, hx, hy, hz, -hx, hy, hz}, col);
        quad(c, m, new float[]{-hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz}, col);
    }

    static void beam(VertexConsumer c, Matrix4f m, Vec3 from, Vec3 to, float width, float r, float g, float b, float a, float endAlpha) {
        Vec3 dir = to.subtract(from);
        if (dir.lengthSqr() < 1.0E-6D) return;
        dir = dir.normalize();
        Vec3 side = dir.cross(UP);
        if (side.lengthSqr() < 1.0E-4D) side = new Vec3(1.0D, 0.0D, 0.0D);
        side = side.normalize().scale(width * 0.5D);
        Vec3 other = dir.cross(side).normalize().scale(width * 0.5D);
        float[] col = {r, g, b, a, r, g, b, a, r, g, b, endAlpha, r, g, b, endAlpha};
        for (Vec3 half : new Vec3[]{side, other}) {
            Vec3 a0 = from.subtract(half), a1 = from.add(half), b1 = to.add(half), b0 = to.subtract(half);
            quad(c, m, new float[]{(float) a0.x, (float) a0.y, (float) a0.z, (float) a1.x, (float) a1.y, (float) a1.z,
                    (float) b1.x, (float) b1.y, (float) b1.z, (float) b0.x, (float) b0.y, (float) b0.z}, col);
        }
    }

    static void ring(VertexConsumer c, Matrix4f m, float radius, float thickness, float height, int segments,
                     float r, float g, float b, float a) {
        float inner = Math.max(0.0F, radius - thickness * 0.5F), outer = radius + thickness * 0.5F;
        float[] in = {r, g, b, a * 0.3F, r, g, b, a * 0.3F, r, g, b, a, r, g, b, a};
        float[] out = {r, g, b, a, r, g, b, a, r, g, b, 0.0F, r, g, b, 0.0F};
        for (int i = 0; i < segments; i++) {
            float a0 = Mth.TWO_PI * i / segments, a1 = Mth.TWO_PI * (i + 1) / segments;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            quad(c, m, new float[]{c0 * inner, 0.0F, s0 * inner, c1 * inner, 0.0F, s1 * inner,
                    c1 * radius, 0.0F, s1 * radius, c0 * radius, 0.0F, s0 * radius}, in);
            quad(c, m, new float[]{c0 * radius, 0.0F, s0 * radius, c1 * radius, 0.0F, s1 * radius,
                    c1 * outer, 0.0F, s1 * outer, c0 * outer, 0.0F, s0 * outer}, out);
            if (height > 0.0F) {
                quad(c, m, new float[]{c0 * radius, 0.0F, s0 * radius, c1 * radius, 0.0F, s1 * radius,
                        c1 * radius, height, s1 * radius, c0 * radius, height, s0 * radius}, out);
            }
        }
    }

    static void sector(VertexConsumer c, Matrix4f m, float radius, float centerDeg, float halfDeg, int segments,
                       float r, float g, float b, float a) {
        float[] col = {r, g, b, a * 0.15F, r, g, b, a * 0.15F, r, g, b, a, r, g, b, a};
        float from = (centerDeg - halfDeg) * Mth.DEG_TO_RAD, span = halfDeg * 2.0F * Mth.DEG_TO_RAD;
        for (int i = 0; i < segments; i++) {
            float a0 = from + span * i / segments, a1 = from + span * (i + 1) / segments;
            quad(c, m, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                    Mth.cos(a1) * radius, 0.0F, Mth.sin(a1) * radius, Mth.cos(a0) * radius, 0.0F, Mth.sin(a0) * radius}, col);
        }
    }

    static void arcWall(VertexConsumer c, Matrix4f m, float radius, float height, float fromDeg, float toDeg, int segments,
                        float r, float g, float b, float a) {
        float[] col = {r, g, b, a, r, g, b, a, r, g, b, 0.0F, r, g, b, 0.0F};
        float from = fromDeg * Mth.DEG_TO_RAD, span = (toDeg - fromDeg) * Mth.DEG_TO_RAD;
        for (int i = 0; i < segments; i++) {
            float a0 = from + span * i / segments, a1 = from + span * (i + 1) / segments;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            quad(c, m, new float[]{c0 * radius, 0.0F, s0 * radius, c1 * radius, 0.0F, s1 * radius,
                    c1 * radius, height, s1 * radius, c0 * radius, height, s0 * radius}, col);
        }
    }

    static void rays(PoseStack pose, VertexConsumer c, long seed, int count, float length, float width, float time,
                     float r, float g, float b, float a) {
        RandomSource random = RandomSource.create(seed);
        float[] col = {r, g, b, a, r, g, b * 0.5F, 0.0F, r, g, b * 0.5F, 0.0F, r, g, b, a};
        pose.pushPose();
        for (int i = 0; i < count; i++) {
            pose.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            pose.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + time * 0.8F));
            float len = length * (0.55F + random.nextFloat() * 0.45F);
            float w = width * (0.6F + random.nextFloat() * 0.4F);
            float h = 0.8660254F * w;
            Matrix4f m = pose.last().pose();
            quad(c, m, new float[]{0, 0, 0, -h, len, -0.5F * w, h, len, -0.5F * w, 0, 0, 0}, col);
            quad(c, m, new float[]{0, 0, 0, h, len, -0.5F * w, 0, len, w, 0, 0, 0}, col);
            quad(c, m, new float[]{0, 0, 0, 0, len, w, -h, len, -0.5F * w, 0, 0, 0}, col);
        }
        pose.popPose();
    }
}
