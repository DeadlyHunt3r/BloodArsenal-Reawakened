package com.deadlyhunter.bloodarsenalreawakened.world;

import com.deadlyhunter.bloodarsenalreawakened.entity.boss.FallenAngelEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class SeraphArena {
    public static final int RADIUS = 19;
    public static final double LOCK_RADIUS = 20.5D;
    public static final int BELL_OFFSET = 12;
    public static final int FLOOR_Y = 150;

    private SeraphArena() {}

    public static List<BlockPos> bells(BlockPos altar) {
        return List.of(
                altar.offset(0, 1, -BELL_OFFSET),
                altar.offset(BELL_OFFSET, 1, 0),
                altar.offset(0, 1, BELL_OFFSET),
                altar.offset(-BELL_OFFSET, 1, 0));
    }

    public static List<BlockPos> alcoves(BlockPos altar) {
        return List.of(
                altar.offset(12, -1, 12),
                altar.offset(-12, -1, 12),
                altar.offset(12, -1, -12),
                altar.offset(-12, -1, -12));
    }

    public static boolean seraphPresent(ServerLevel level, BlockPos altar) {
        return !level.getEntitiesOfClass(FallenAngelEntity.class, new AABB(altar).inflate(64.0D), FallenAngelEntity::isAlive).isEmpty();
    }

    public static FallenAngelEntity summon(ServerLevel level, BlockPos altar, long arenaKey) {
        FallenAngelEntity seraph = ModEntities.FALLEN_ANGEL.get().create(level);
        if (seraph == null) return null;
        seraph.moveTo(altar.getX() + 0.5D, altar.getY() + 26.0D, altar.getZ() + 0.5D, 0.0F, 0.0F);
        seraph.setArenaKey(arenaKey);
        seraph.setHome(altar, RADIUS + 2);
        seraph.finalizeSpawn(level, level.getCurrentDifficultyAt(altar), MobSpawnType.EVENT, null, null);
        seraph.beginDescent();
        level.addFreshEntity(seraph);
        return seraph;
    }
}
