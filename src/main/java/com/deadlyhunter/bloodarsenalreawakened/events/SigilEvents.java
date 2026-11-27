package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.SigilOfDecayedBloodItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SigilEvents {
    private SigilEvents() {}

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0.0F) return;
        if (!SigilOfDecayedBloodItem.channeling(player)) return;
        var item = player.getUseItem().getItem();
        player.stopUsingItem();
        player.getCooldowns().addCooldown(item, 20);
        player.playNotifySound(SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8F, 0.6F);
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".decay_broken")
                .withStyle(ChatFormatting.RED), true);
    }
}
