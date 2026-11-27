package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.DivinitySigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.FlightSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.network.ModNetwork;
import com.deadlyhunter.bloodarsenalreawakened.network.SigilVisualsPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SigilVisualSync {
    private static final Map<Player, SigilVisualsPacket> LAST = new WeakHashMap<>();

    private SigilVisualSync() {}

    public static SigilVisualsPacket current(Player player) {
        boolean wings = FlightSigilItem.isActiveOn(player) && player.getAbilities().flying;
        ItemStack divinity = DivinitySigilItem.findActive(player);
        float charge = 0.0F;
        if (divinity != null) {
            float max = Config.DIVINITY_BURST_CHARGE.get().floatValue();
            charge = Math.round(divinity.getOrCreateTag().getFloat("DivineCharge") / max * 10.0F) / 10.0F;
        }
        return new SigilVisualsPacket(player.getId(), wings, divinity != null, charge);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 4 != 0) return;
        SigilVisualsPacket now = current(player);
        if (now.equals(LAST.get(player))) return;
        LAST.put(player, now);
        ModNetwork.sendSigilVisuals(player, now);
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            ModNetwork.sendSigilVisualsTo(viewer, current(target));
        }
    }
}
