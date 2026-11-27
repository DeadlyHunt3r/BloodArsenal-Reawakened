package com.deadlyhunter.bloodarsenalreawakened.util;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class RitualScan {
    private RitualScan() {}

    public static boolean shouldScan(ItemEntity entity) {
        int interval = Config.RITUAL_SCAN_INTERVAL.get();
        if (interval <= 1) return true;
        return (entity.tickCount + Math.floorMod(entity.getId(), interval)) % interval == 0;
    }

    public static void consume(ItemEntity entity, int amount) {
        ItemStack stack = entity.getItem();
        stack.shrink(amount);
        if (stack.isEmpty()) entity.discard();
        else entity.setItem(stack);
    }

    public static boolean hint(Player player, ItemEntity source, Component text) {
        int interval = Math.max(1, Config.RITUAL_SCAN_INTERVAL.get());
        if (player != null && source.level().getGameTime() % 40 < interval) {
            player.displayClientMessage(text, true);
        }
        return false;
    }
}
