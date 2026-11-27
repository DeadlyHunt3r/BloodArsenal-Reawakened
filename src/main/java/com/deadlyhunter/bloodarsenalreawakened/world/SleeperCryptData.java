package com.deadlyhunter.bloodarsenalreawakened.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public class SleeperCryptData extends SavedData {
    private static final String NAME = "bar_sleeper_crypts";

    private final Set<Long> emptied = new HashSet<>();

    public boolean isEmptied(ChunkPos chunk) {
        return emptied.contains(chunk.toLong());
    }

    public void markEmptied(ChunkPos chunk) {
        if (emptied.add(chunk.toLong())) {
            setDirty();
        }
    }

    public static SleeperCryptData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SleeperCryptData::load, SleeperCryptData::new, NAME);
    }

    public static SleeperCryptData load(CompoundTag tag) {
        SleeperCryptData data = new SleeperCryptData();
        for (long v : tag.getLongArray("Emptied")) {
            data.emptied.add(v);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLongArray("Emptied", emptied.stream().mapToLong(Long::longValue).toArray());
        return tag;
    }
}
