package com.deadlyhunter.bloodarsenalreawakened.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public class DevilArenaData extends SavedData {
    private static final String NAME = "bar_devil_arenas";

    private final Set<Long> cleared = new HashSet<>();

    public boolean isCleared(long key) {
        return cleared.contains(key);
    }

    public void markCleared(long key) {
        if (cleared.add(key)) {
            setDirty();
        }
    }

    public static DevilArenaData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(DevilArenaData::load, DevilArenaData::new, NAME);
    }

    public static DevilArenaData load(CompoundTag tag) {
        DevilArenaData data = new DevilArenaData();
        for (long v : tag.getLongArray("Cleared")) {
            data.cleared.add(v);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLongArray("Cleared", cleared.stream().mapToLong(Long::longValue).toArray());
        return tag;
    }
}
