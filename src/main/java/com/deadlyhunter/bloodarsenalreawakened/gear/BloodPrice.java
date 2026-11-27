package com.deadlyhunter.bloodarsenalreawakened.gear;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.config.SyncedConfig;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.UUID;

public final class BloodPrice {
    public static final UUID SET_HEALTH_UUID = UUID.fromString("d8279b60-7e2d-4bcb-bc07-6dfdb6e9c0b0");
    public static final String SET_HEALTH_NAME = "bar_set_bonus_health";

    private BloodPrice() {}

    private static <T> T cfg(ForgeConfigSpec.ConfigValue<T> value) {
        return SyncedConfig.get(value);
    }

    public static double healthWithoutSet(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) return player.getMaxHealth();
        AttributeModifier existing = maxHealth.getModifier(SET_HEALTH_UUID);
        return player.getMaxHealth() - (existing == null ? 0.0D : existing.getAmount());
    }

    public static double sacrificedHearts(Player player) {
        if (cfg(Config.ARMOR_HEALTH_MODE) != Config.HealthMode.SET) return 0.0D;
        double lost = healthWithoutSet(player) - cfg(Config.ARMOR_HEALTH_VALUE);
        return Math.max(0.0D, lost / 2.0D);
    }

    public static double damageBonus(double sacrificedHearts) {
        return Math.min(cfg(Config.ARMOR_BLOOD_PRICE_MAX_BONUS),
                sacrificedHearts * cfg(Config.ARMOR_BLOOD_PRICE_PER_HEART));
    }

    public static double damageBonus(Player player) {
        return damageBonus(sacrificedHearts(player));
    }

    public static String formatHearts(double hearts) {
        double rounded = Math.round(hearts * 2.0D) / 2.0D;
        return rounded == Math.rint(rounded) ? String.valueOf((long) rounded) : String.valueOf(rounded);
    }

    public static String formatPercent(double fraction) {
        return String.valueOf(Math.round(fraction * 100.0D));
    }
}
