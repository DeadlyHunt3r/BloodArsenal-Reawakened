package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.AscendantForgeRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.FlightSigilItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class FlightSigilEvents {
    private static final String NBT_ROOT = BARMain.MOD_ID;
    private static final String NBT_GRANTED = "flight_granted_by_sigil";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
        Player player = event.player;

        if (player.isCreative() || player.isSpectator()) return;

        boolean shouldFly = FlightSigilItem.isActiveOn(player);
        boolean granted = isGranted(player);

        if (shouldFly && !granted) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            setGranted(player, true);
        } else if (!shouldFly && granted) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            setGranted(player, false);
        } else if (shouldFly && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        if (isGranted(event.getOriginal())) {
            setGranted(event.getEntity(), true);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!event.getEntity().level().isClientSide()) AscendantForgeRitualEntity.revokeFlight(event.getEntity());
    }

    private static boolean isGranted(Player player) {
        return player.getPersistentData().getCompound(NBT_ROOT).getBoolean(NBT_GRANTED);
    }

    private static void setGranted(Player player, boolean value) {
        CompoundTag root = player.getPersistentData().getCompound(NBT_ROOT);
        root.putBoolean(NBT_GRANTED, value);
        player.getPersistentData().put(NBT_ROOT, root);
    }

    private FlightSigilEvents() {}
}
