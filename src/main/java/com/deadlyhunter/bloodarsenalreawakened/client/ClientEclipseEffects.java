package com.deadlyhunter.bloodarsenalreawakened.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEclipseEffects {
    private static final int TIMEOUT = 100;
    private static int signal;
    private static int clock;
    private static float blend;
    private static float prevBlend;

    private ClientEclipseEffects() {}

    public static void setEclipse(boolean active) {
        signal = active ? clock + TIMEOUT : 0;
    }

    public static float blend(float partial) {
        return Mth.lerp(partial, prevBlend, blend);
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        signal = 0;
        blend = 0.0F;
        prevBlend = 0.0F;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        clock++;
        prevBlend = blend;
        blend = Mth.approach(blend, clock < signal ? 1.0F : 0.0F, 0.008F);
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        float k = blend(event.getPartialTick());
        ClientLevel level = Minecraft.getInstance().level;
        if (k <= 0.001F || level == null) return;
        PoseStack pose = event.getPoseStack();
        float eased = k * k * (3.0F - 2.0F * k);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        dome(builder, pose.last().pose(), 0.82F * eased);
        BufferUploader.drawWithShader(builder.end());

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
        pose.mulPose(Axis.XP.rotationDegrees(level.getTimeOfDay(event.getPartialTick()) * 360.0F));
        Matrix4f m = pose.last().pose();
        float time = (clock + event.getPartialTick()) * 0.01F;

        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        corona(builder, m, eased, time);
        BufferUploader.drawWithShader(builder.end());

        RenderSystem.defaultBlendFunc();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        disc(builder, m, 15.5F, 0.01F, 0.008F, 0.02F, Mth.clamp(k * 1.6F, 0.0F, 1.0F));
        BufferUploader.drawWithShader(builder.end());

        if (k > 0.55F && k < 0.98F) {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            float flare = Mth.sin((k - 0.55F) / 0.43F * Mth.PI);
            pose.pushPose();
            pose.translate(11.0F, 0.0F, -11.0F);
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            glowSpot(builder, pose.last().pose(), 9.0F * flare, flare);
            BufferUploader.drawWithShader(builder.end());
            pose.popPose();
        }
        pose.popPose();

        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void dome(BufferBuilder b, Matrix4f m, float a) {
        float s = 120.0F;
        float r = 0.02F, g = 0.015F, bl = 0.045F;
        float[][] faces = {
                {-s, -s, -s, s, -s, -s, s, s, -s, -s, s, -s},
                {-s, -s, s, -s, s, s, s, s, s, s, -s, s},
                {-s, -s, -s, -s, s, -s, -s, s, s, -s, -s, s},
                {s, -s, -s, s, -s, s, s, s, s, s, s, -s},
                {-s, s, -s, s, s, -s, s, s, s, -s, s, s},
                {-s, -s, -s, -s, -s, s, s, -s, s, s, -s, -s}
        };
        for (float[] f : faces) {
            for (int i = 0; i < 4; i++) b.vertex(m, f[i * 3], f[i * 3 + 1], f[i * 3 + 2]).color(r, g, bl, a).endVertex();
        }
    }

    private static void corona(BufferBuilder b, Matrix4f m, float k, float time) {
        int segments = 64;
        float inner = 15.0F, outer = 44.0F;
        for (int i = 0; i < segments; i++) {
            float a0 = Mth.TWO_PI * i / segments, a1 = Mth.TWO_PI * (i + 1) / segments;
            float w0 = 1.0F + 0.35F * Mth.sin(a0 * 6.0F + time * 3.0F) * Mth.sin(a0 * 3.0F - time);
            float w1 = 1.0F + 0.35F * Mth.sin(a1 * 6.0F + time * 3.0F) * Mth.sin(a1 * 3.0F - time);
            b.vertex(m, Mth.cos(a0) * inner, 100.0F, Mth.sin(a0) * inner).color(1.0F, 0.92F, 0.75F, 0.95F * k).endVertex();
            b.vertex(m, Mth.cos(a1) * inner, 100.0F, Mth.sin(a1) * inner).color(1.0F, 0.92F, 0.75F, 0.95F * k).endVertex();
            b.vertex(m, Mth.cos(a1) * outer * w1, 100.0F, Mth.sin(a1) * outer * w1).color(1.0F, 0.7F, 0.35F, 0.0F).endVertex();
            b.vertex(m, Mth.cos(a0) * outer * w0, 100.0F, Mth.sin(a0) * outer * w0).color(1.0F, 0.7F, 0.35F, 0.0F).endVertex();
        }
        for (int i = 0; i < 10; i++) {
            float a = Mth.TWO_PI * i / 10.0F + time * 0.2F + (i % 2) * 0.17F;
            float len = 60.0F + 25.0F * Mth.sin(time * 2.0F + i * 1.3F);
            float w = 0.09F;
            b.vertex(m, Mth.cos(a - w) * inner, 100.0F, Mth.sin(a - w) * inner).color(1.0F, 0.9F, 0.7F, 0.6F * k).endVertex();
            b.vertex(m, Mth.cos(a + w) * inner, 100.0F, Mth.sin(a + w) * inner).color(1.0F, 0.9F, 0.7F, 0.6F * k).endVertex();
            b.vertex(m, Mth.cos(a + w * 0.2F) * len, 100.0F, Mth.sin(a + w * 0.2F) * len).color(1.0F, 0.8F, 0.5F, 0.0F).endVertex();
            b.vertex(m, Mth.cos(a - w * 0.2F) * len, 100.0F, Mth.sin(a - w * 0.2F) * len).color(1.0F, 0.8F, 0.5F, 0.0F).endVertex();
        }
    }

    private static void disc(BufferBuilder b, Matrix4f m, float radius, float r, float g, float bl, float a) {
        int segments = 48;
        for (int i = 0; i < segments; i++) {
            float a0 = Mth.TWO_PI * i / segments, a1 = Mth.TWO_PI * (i + 1) / segments;
            b.vertex(m, 0.0F, 100.0F, 0.0F).color(r, g, bl, a).endVertex();
            b.vertex(m, Mth.cos(a0) * radius, 100.0F, Mth.sin(a0) * radius).color(r, g, bl, a).endVertex();
            b.vertex(m, Mth.cos(a1) * radius, 100.0F, Mth.sin(a1) * radius).color(r, g, bl, a).endVertex();
            b.vertex(m, 0.0F, 100.0F, 0.0F).color(r, g, bl, a).endVertex();
        }
    }

    private static void glowSpot(BufferBuilder b, Matrix4f m, float radius, float a) {
        int segments = 24;
        for (int i = 0; i < segments; i++) {
            float a0 = Mth.TWO_PI * i / segments, a1 = Mth.TWO_PI * (i + 1) / segments;
            b.vertex(m, 0.0F, 99.0F, 0.0F).color(1.0F, 1.0F, 0.95F, a).endVertex();
            b.vertex(m, Mth.cos(a0) * radius, 99.0F, Mth.sin(a0) * radius).color(1.0F, 0.9F, 0.7F, 0.0F).endVertex();
            b.vertex(m, Mth.cos(a1) * radius, 99.0F, Mth.sin(a1) * radius).color(1.0F, 0.9F, 0.7F, 0.0F).endVertex();
            b.vertex(m, 0.0F, 99.0F, 0.0F).color(1.0F, 1.0F, 0.95F, a).endVertex();
        }
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float k = blend((float) event.getPartialTick());
        if (k <= 0.0F) return;
        k *= 0.85F;
        event.setRed(Mth.lerp(k, event.getRed(), 0.05F));
        event.setGreen(Mth.lerp(k, event.getGreen(), 0.04F));
        event.setBlue(Mth.lerp(k, event.getBlue(), 0.09F));
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        float k = blend(event.getPartialTick());
        if (k <= 0.0F) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int alpha = (int) (k * 95.0F);
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (alpha << 24) | 0x05040C);
    }
}
