package com.deadlyhunter.bloodarsenalreawakened.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperEntity;
import com.deadlyhunter.bloodarsenalreawakened.item.StarEyeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientSleeperEffects {
    private static float shake;
    private static float prevShake;
    private static int nextBeat;
    private static int clock;

    private ClientSleeperEffects() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || mc.isPaused()) return;
        clock++;
        prevShake = shake;
        float next = 0.0F;
        for (SleeperEntity sleeper : level.getEntitiesOfClass(SleeperEntity.class, player.getBoundingBox().inflate(48.0D))) {
            float near = 1.0F - Mth.clamp((float) sleeper.distanceTo(player) / 48.0F, 0.0F, 1.0F);
            int t = sleeper.ticks();
            float wave = t - sleeper.waveAt();
            if (wave >= 0.0F && wave < 12.0F) next = Math.max(next, (1.0F - wave / 12.0F) * 2.2F * near);
            int state = sleeper.state();
            float since = t - sleeper.stateAt();
            if (state == SleeperEntity.ERUPTION && since < 40.0F) next = Math.max(next, (1.0F - since / 40.0F) * 3.5F * near);
            if (state == SleeperEntity.OPENING && since > 34.0F && since < 50.0F) next = Math.max(next, 1.6F * near);
            if (sleeper.fighting() && sleeper.meter() > 0.66F) next = Math.max(next, (sleeper.meter() - 0.66F) * 0.9F * near);
            if (state == SleeperEntity.EXPOSED) next = Math.max(next, sleeper.rip() * 0.8F * near);
        }
        shake = next;

        ItemStack eye = held(player);
        if (eye.isEmpty() || clock < nextBeat) return;
        GlobalPos target = StarEyeItem.target(eye);
        if (target == null || target.dimension() != level.dimension()) return;
        double distance = Math.sqrt(player.blockPosition().distSqr(target.pos()));
        int interval = (int) Mth.clamp(distance / 8.0D, 7.0D, 70.0D);
        nextBeat = clock + interval;
        float volume = 0.25F + 0.5F * (1.0F - (float) Mth.clamp(distance / 600.0D, 0.0D, 1.0D));
        level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, volume, 0.6F, false);
    }

    private static ItemStack held(LocalPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof StarEyeItem) return stack;
        }
        return ItemStack.EMPTY;
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        float k = Mth.lerp((float) event.getPartialTick(), prevShake, shake);
        if (k <= 0.01F) return;
        float time = clock + (float) event.getPartialTick();
        event.setPitch(event.getPitch() + Mth.sin(time * 2.9F) * k);
        event.setYaw(event.getYaw() + Mth.cos(time * 2.3F) * k * 0.6F);
        event.setRoll(event.getRoll() + Mth.sin(time * 3.7F) * k * 0.5F);
    }
}
