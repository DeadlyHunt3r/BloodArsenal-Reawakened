package com.deadlyhunter.bloodarsenalreawakened.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.EnderSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.SigilOfDecayedBloodItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientSigilEffects {
    private static final DustParticleOptions DECAY = new DustParticleOptions(new Vector3f(0.5F, 0.02F, 0.06F), 1.2F);
    private static boolean bloodMoon;
    private static float moonBlend;

    private ClientSigilEffects() {}

    public static void setBloodMoon(boolean active) {
        bloodMoon = active;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        bloodMoon = false;
        moonBlend = 0.0F;
        SigilVisualState.clear();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || mc.isPaused()) return;

        moonBlend = Mth.approach(moonBlend, bloodMoon ? 1.0F : 0.0F, 0.02F);

        ItemStack ender = held(player, EnderSigilItem.class);
        if (!ender.isEmpty() && !player.getCooldowns().isOnCooldown(ender.getItem()) && player.tickCount % 2 == 0) {
            Vec3 at = EnderSigilItem.destination(level, player);
            double spin = player.tickCount * 0.2D;
            for (int i = 0; i < 12; i++) {
                double a = spin + i * Math.PI * 2.0D / 12.0D;
                level.addParticle(ParticleTypes.REVERSE_PORTAL, at.x + Math.cos(a) * 0.55D, at.y + 0.05D, at.z + Math.sin(a) * 0.55D, 0, 0.01, 0);
            }
            level.addParticle(ParticleTypes.PORTAL, at.x, at.y + 1.0D, at.z, 0, -0.3, 0);
        }

        ItemStack decay = held(player, SigilOfDecayedBloodItem.class);
        if (!decay.isEmpty() && player.tickCount % 3 == 0) {
            Vec3 saved = SigilOfDecayedBloodItem.savedPosition(decay, level);
            if (saved != null && saved.distanceToSqr(player.position()) < 160.0D * 160.0D) {
                for (int i = 0; i < 6; i++) {
                    double y = saved.y + level.random.nextDouble() * 10.0D;
                    level.addParticle(DECAY, saved.x + (level.random.nextDouble() - 0.5D) * 0.4D, y,
                            saved.z + (level.random.nextDouble() - 0.5D) * 0.4D, 0, 0.05, 0);
                }
                level.addParticle(ParticleTypes.ASH, saved.x, saved.y + 0.5D, saved.z, 0, 0.05, 0);
            }
        }

        if (player.hasEffect(ModEffects.BLOOD_RAGE.get()) && player.tickCount % 20 == 0) {
            level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS,
                    0.7F, 1.1F, false);
        }
    }

    private static ItemStack held(LocalPlayer player, Class<?> type) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (type.isInstance(stack.getItem())) return stack;
        }
        return ItemStack.EMPTY;
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (moonBlend <= 0.0F) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        float night = Mth.clamp((float) Math.cos(level.getTimeOfDay((float) event.getPartialTick()) * Math.PI * 2.0D) * -2.0F + 0.5F, 0.0F, 1.0F);
        float k = moonBlend * night * 0.85F;
        event.setRed(Mth.lerp(k, event.getRed(), 0.45F));
        event.setGreen(Mth.lerp(k, event.getGreen(), 0.02F));
        event.setBlue(Mth.lerp(k, event.getBlue(), 0.04F));
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.hasEffect(ModEffects.BLOOD_RAGE.get())) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        float time = player.tickCount + event.getPartialTick();
        float beat = (float) Math.exp(-((time % 20.0F) / 4.0F));
        int alpha = (int) (70 + 80 * beat);
        int edge = Math.max(24, h / 7);
        int solid = (alpha << 24) | 0x8A0008;
        int clear = 0x008A0008;
        graphics.fillGradient(0, 0, w, edge, solid, clear);
        graphics.fillGradient(0, h - edge, w, h, clear, solid);
        for (int x = 0; x < edge; x++) {
            int a = (int) (alpha * (1.0F - x / (float) edge));
            int color = (a << 24) | 0x8A0008;
            graphics.fill(x, 0, x + 1, h, color);
            graphics.fill(w - x - 1, 0, w - x, h, color);
        }
    }
}
