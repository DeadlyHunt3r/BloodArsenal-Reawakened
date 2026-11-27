package com.deadlyhunter.bloodarsenalreawakened.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public class AngelArenaData extends SavedData {
    private static final String NAME = "bar_angel_arenas";

    private final Set<Long> cleared = new HashSet<>();

    public boolean isCleared(long key) {
        return cleared.contains(key);
    }

    public void markCleared(long key) {
        if (cleared.add(key)) {
            setDirty();
        }
    }

    public static AngelArenaData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(AngelArenaData::load, AngelArenaData::new, NAME);
    }

    public static AngelArenaData load(CompoundTag tag) {
        AngelArenaData data = new AngelArenaData();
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
