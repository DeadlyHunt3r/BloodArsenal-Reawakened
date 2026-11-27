package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import com.deadlyhunter.bloodarsenalreawakened.ritual.DroppedRituals;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GroundRitualScanner {
    private GroundRitualScanner() {}

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (handle(event.getEntity(), event.getItemStack())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (handle(event.getEntity(), event.getItemStack())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean handle(Player player, ItemStack held) {
        if (!player.isShiftKeyDown() || player.isSpectator()) return false;
        GroundRitualRecipe recipe = RitualRecipes.withCatalyst(player.level(), RitualRecipes.DROPPED_CATALYST_RITUALS, held);
        if (recipe == null) return false;
        if (player instanceof ServerPlayer serverPlayer) DroppedRituals.tryStart(serverPlayer, held, recipe);
        return true;
    }
}
