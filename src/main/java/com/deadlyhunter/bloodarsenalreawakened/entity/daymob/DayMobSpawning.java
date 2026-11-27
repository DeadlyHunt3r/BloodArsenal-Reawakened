package com.deadlyhunter.bloodarsenalreawakened.entity.daymob;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;

public final class DayMobSpawning {
    private static final double RADIUS = 32.0D;

    private DayMobSpawning() {}

    public static boolean check(EntityType<? extends Monster> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random)) return false;
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextDouble() >= Config.WHITE_DAY_SPAWN_CHANCE.get()) return false;
        return level.getEntitiesOfClass(Monster.class, new AABB(pos).inflate(RADIUS)).size() < Config.WHITE_DAY_LOCAL_CAP.get();
    }
}
