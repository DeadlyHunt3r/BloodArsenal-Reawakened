package com.deadlyhunter.bloodarsenalreawakened.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SoulAnchorData extends SavedData {
    private static final String NAME = "bar_soul_anchors";

    private final Map<UUID, BlockPos> anchors = new HashMap<>();

    public static SoulAnchorData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SoulAnchorData::load, SoulAnchorData::new, NAME);
    }

    public void register(UUID owner, BlockPos pos) {
        if (owner == null) return;
        BlockPos previous = anchors.put(owner, pos.immutable());
        if (!pos.equals(previous)) setDirty();
    }

    public void unregister(UUID owner) {
        if (owner == null) return;
        if (anchors.remove(owner) != null) setDirty();
    }

    @Nullable
    public BlockPos find(UUID owner) {
        return owner == null ? null : anchors.get(owner);
    }

    public static SoulAnchorData load(CompoundTag tag) {
        SoulAnchorData data = new SoulAnchorData();
        ListTag list = tag.getList("Anchors", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("Owner")) continue;
            data.anchors.put(entry.getUUID("Owner"),
                    new BlockPos(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z")));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        anchors.forEach((owner, pos) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Owner", owner);
            entry.putInt("X", pos.getX());
            entry.putInt("Y", pos.getY());
            entry.putInt("Z", pos.getZ());
            list.add(entry);
        });
        tag.put("Anchors", list);
        return tag;
    }
}
