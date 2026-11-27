package com.deadlyhunter.bloodarsenalreawakened.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

public final class SigilVisualState {
    private static final Map<Integer, State> STATES = new HashMap<>();
    private static final float FADE_TICKS = 10.0F;

    public record State(boolean wings, long wingsAt, boolean halo, long haloAt, float charge) {}

    private SigilVisualState() {}

    public static void set(int entityId, boolean wings, boolean halo, float charge) {
        long now = now();
        State old = STATES.get(entityId);
        long wingsAt = old != null && old.wings() == wings ? old.wingsAt() : now;
        long haloAt = old != null && old.halo() == halo ? old.haloAt() : now;
        STATES.put(entityId, new State(wings, wingsAt, halo, haloAt, charge));
    }

    public static float wings(int entityId, float partialTick) {
        State state = STATES.get(entityId);
        if (state == null) return 0.0F;
        return blend(state.wings(), state.wingsAt(), partialTick);
    }

    public static boolean wingsOn(int entityId) {
        State state = STATES.get(entityId);
        return state != null && state.wings();
    }

    public static float halo(int entityId, float partialTick) {
        State state = STATES.get(entityId);
        if (state == null) return 0.0F;
        return blend(state.halo(), state.haloAt(), partialTick);
    }

    public static float charge(int entityId) {
        State state = STATES.get(entityId);
        return state == null ? 0.0F : state.charge();
    }

    private static float blend(boolean on, long since, float partialTick) {
        float k = Mth.clamp((now() - since + partialTick) / FADE_TICKS, 0.0F, 1.0F);
        return on ? k : 1.0F - k;
    }

    private static long now() {
        var level = Minecraft.getInstance().level;
        return level == null ? 0L : level.getGameTime();
    }

    public static void clear() {
        STATES.clear();
    }
}
