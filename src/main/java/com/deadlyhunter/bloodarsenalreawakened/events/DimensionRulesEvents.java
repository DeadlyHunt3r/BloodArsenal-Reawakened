package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID)
public class DimensionRulesEvents {
    private static final ResourceLocation BLACK_VOID = new ResourceLocation(BARMain.MOD_ID, "black_void");
    private static final ResourceLocation WHITE_DAY  = new ResourceLocation(BARMain.MOD_ID, "white_day");

    @SubscribeEvent
    public static void onSleep(PlayerSleepInBedEvent event) {
        ResourceLocation dim = event.getEntity().level().dimension().location();
        if (dim.equals(BLACK_VOID) || dim.equals(WHITE_DAY)) {
            event.setResult(Player.BedSleepingProblem.NOT_POSSIBLE_HERE);
        }
    }

    private DimensionRulesEvents() {}
}
