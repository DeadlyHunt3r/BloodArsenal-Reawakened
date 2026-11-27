package com.deadlyhunter.bloodarsenalreawakened.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class BloodMoonData extends SavedData {
    private static final String NAME = "blood_arsenal_reawakened_bloodmoon";

    private boolean active;
    private long lapseStep;
    private int lapseTicks;
    private boolean startsMoon;

    public static BloodMoonData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(BloodMoonData::load, BloodMoonData::new, NAME);
    }

    private static BloodMoonData load(CompoundTag tag) {
        BloodMoonData data = new BloodMoonData();
        data.active = tag.getBoolean("Active");
        data.lapseStep = tag.getLong("LapseStep");
        data.lapseTicks = tag.getInt("LapseTicks");
        data.startsMoon = tag.getBoolean("StartsMoon");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Active", active);
        tag.putLong("LapseStep", lapseStep);
        tag.putInt("LapseTicks", lapseTicks);
        tag.putBoolean("StartsMoon", startsMoon);
        return tag;
    }

    public boolean active() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        setDirty();
    }

    public boolean lapsing() {
        return lapseTicks > 0;
    }

    public void startLapse(long totalTicks, int duration, boolean startsMoon) {
        this.lapseTicks = Math.max(1, duration);
        this.lapseStep = Math.max(1L, totalTicks / this.lapseTicks);
        this.startsMoon = startsMoon;
        setDirty();
    }

    public long lapseStep() {
        return lapseStep;
    }

    public boolean tickLapse() {
        lapseTicks--;
        setDirty();
        return lapseTicks <= 0;
    }

    public boolean startsMoon() {
        return startsMoon;
    }
}
