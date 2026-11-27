package com.deadlyhunter.bloodarsenalreawakened.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.client.book.BloodGuide;
import com.deadlyhunter.bloodarsenalreawakened.client.book.GuideDiscoveries;
import com.deadlyhunter.bloodarsenalreawakened.config.SyncedConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientGuideEvents {
    private ClientGuideEvents() {}

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        SyncedConfig.clear();
        GuideDiscoveries.clear();
        BloodGuide.invalidate();
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        BloodGuide.invalidate();
    }
}
