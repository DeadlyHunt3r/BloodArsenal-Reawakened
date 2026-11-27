package com.deadlyhunter.bloodarsenalreawakened.ritual;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import org.joml.Vector3f;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public enum HeartRite {
    CRIMSON(
            "crimson",
            RitualRecipes.CRIMSON_HEART,
            () -> ModItems.CRIMSON_HEART.get(),
            Config.CRIMSON_RITUAL_LP,
            6.0D,
            new Vector3f(0.78F, 0.04F, 0.06F)),

    SANGUINE(
            "sanguine",
            RitualRecipes.SANGUINE_HEART,
            () -> ModItems.SANGUINE_HEART.get(),
            Config.SANGUINE_RITUAL_LP,
            8.0D,
            new Vector3f(0.92F, 0.12F, 0.30F)),

    ASCENSION(
            "ascension",
            RitualRecipes.ASCENSION_HEART,
            () -> ModItems.HEART_OF_ASCENSION.get(),
            Config.ASCENSION_RITUAL_LP,
            7.0D,
            new Vector3f(1.00F, 0.88F, 0.45F));

    public static final double OFFERING_RADIUS = 3.0D;

    public static final int CRIMSON_BEATS_PER_PHASE = 6;

    public static final int[] CRIMSON_BEAT_INTERVALS = {32, 24, 17};

    public static final int CRIMSON_BEAT_WINDOW = 5;

    private final String id;
    private final String ritual;
    private final Supplier<Item> reward;
    private final ForgeConfigSpec.IntValue lpCost;
    private final double leash;
    private final Vector3f color;

    HeartRite(String id, String ritual, Supplier<Item> reward, ForgeConfigSpec.IntValue lpCost,
              double leash, Vector3f color) {
        this.id = id;
        this.ritual = ritual;
        this.reward = reward;
        this.lpCost = lpCost;
        this.leash = leash;
        this.color = color;
    }

    public String id() {
        return id;
    }

    public String ritual() {
        return ritual;
    }

    public Item reward() {
        return reward.get();
    }

    public int lpCost() {
        return lpCost.get();
    }

    public double leash() {
        return leash;
    }

    public Vector3f color() {
        return color;
    }

    public Component title() {
        return Component.translatable("rite." + BARMain.MOD_ID + "." + id);
    }

    public static int crimsonBeats() {
        return CRIMSON_BEATS_PER_PHASE * CRIMSON_BEAT_INTERVALS.length;
    }

    public static List<String> ritualIds() {
        return Arrays.stream(values()).map(HeartRite::ritual).toList();
    }

    public static HeartRite byRitual(String ritual) {
        for (HeartRite rite : values()) {
            if (rite.ritual.equals(ritual)) return rite;
        }
        return null;
    }

    public static HeartRite byOrdinal(int ordinal) {
        HeartRite[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : CRIMSON;
    }

    public Component checkConditions(ServerLevel level, BlockPos pos) {
        if (this != ASCENSION) return null;
        if (!level.canSeeSky(pos)) return reason("open_sky");
        if (!level.isThundering()) return reason("storm");
        return null;
    }

    private Component reason(String key, Object... args) {
        return Component.translatable("rite." + BARMain.MOD_ID + ".reason." + key, args);
    }

    public ItemStack rewardStack() {
        return new ItemStack(reward());
    }
}
