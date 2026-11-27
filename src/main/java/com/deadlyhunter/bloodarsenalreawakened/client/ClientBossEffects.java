package com.deadlyhunter.bloodarsenalreawakened.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.FallenAngelEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientBossEffects {
    private ClientBossEffects() {}

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;
        float strongest = 0.0F;
        for (FallenAngelEntity angel : mc.level.getEntitiesOfClass(FallenAngelEntity.class, player.getBoundingBox().inflate(48.0D))) {
            if (angel.action() != FallenAngelEntity.FLASH || !angel.lookingAt(player)) continue;
            float k = Mth.clamp(angel.actionTime(event.getPartialTick()) / FallenAngelEntity.FLASH_WINDUP, 0.0F, 1.0F);
            strongest = Math.max(strongest, k);
        }
        if (strongest <= 0.0F) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        int edge = Math.max(30, (int) (h * (0.15F + 0.35F * strongest)));
        int alpha = (int) (60 + 160 * strongest);
        int solid = (alpha << 24) | 0xFFF4D8;
        int clear = 0x00FFF4D8;
        graphics.fillGradient(0, 0, w, edge, solid, clear);
        graphics.fillGradient(0, h - edge, w, h, clear, solid);
        for (int x = 0; x < edge; x += 2) {
            int a = (int) (alpha * (1.0F - x / (float) edge));
            int color = (a << 24) | 0xFFF4D8;
            graphics.fill(x, 0, x + 2, h, color);
            graphics.fill(w - x - 2, 0, w - x, h, color);
        }
        Component text = Component.translatable("boss." + BARMain.MOD_ID + ".angel.look_away").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        int tw = mc.font.width(text);
        graphics.drawString(mc.font, text, (w - tw) / 2, h / 2 - 30, 0xFFFFFF, true);
    }
}
