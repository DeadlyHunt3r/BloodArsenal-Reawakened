package com.deadlyhunter.bloodarsenalreawakened.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

import java.util.function.Function;

public final class DimensionTeleporter {
    private static final int SPAWN_RADIUS = 1500;
    private static final int MAX_TRIES = 64;
    private static final int MAX_CHUNK_LOADS = 3;

    public static void sendTo(ServerPlayer player, ServerLevel target) {
        if (player.level() == target) return;
        BlockPos spawn = findSafeSpawn(target, player.getRandom());
        teleport(player, target, spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D,
                player.getYRot(), player.getXRot());
    }

    public static void sendToExact(ServerPlayer player, ServerLevel target,
                                   double x, double y, double z, float yaw, float pitch) {
        teleport(player, target, x, y, z, yaw, pitch);
    }

    public static BlockPos findSafeSpawn(ServerLevel level, RandomSource rand) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();
        int minSurface = generator.getSeaLevel() + 2;
        int loads = 0;
        for (int i = 0; i < MAX_TRIES && loads < MAX_CHUNK_LOADS; i++) {
            int x = rand.nextInt(SPAWN_RADIUS * 2 + 1) - SPAWN_RADIUS;
            int z = rand.nextInt(SPAWN_RADIUS * 2 + 1) - SPAWN_RADIUS;
            int surface = generator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, randomState);
            if (surface < minSurface) continue;
            loads++;
            BlockPos found = scanColumn(level, x, z);
            if (found != null) return found;
        }
        level.getChunk(0, 0);
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0);
        return new BlockPos(0, Math.max(y + 1, level.getMinBuildHeight() + 1), 0);
    }

    private static BlockPos scanColumn(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int top = level.getMaxBuildHeight() - 3;
        int bottom = level.getMinBuildHeight() + 1;
        for (int y = top; y > bottom; y--) {
            BlockState floor = level.getBlockState(m.set(x, y, z));
            if (!isStandable(level, m, floor)) continue;
            BlockState feet = level.getBlockState(m.set(x, y + 1, z));
            BlockState head = level.getBlockState(m.set(x, y + 2, z));
            if (feet.isAir() && head.isAir()) {
                return new BlockPos(x, y + 1, z);
            }
        }
        return null;
    }

    private static boolean isStandable(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.isAir()) return false;
        if (!state.getFluidState().isEmpty()) return false;
        if (state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.FIRE)) return false;
        return !state.getCollisionShape(level, pos).isEmpty();
    }

    private static void teleport(ServerPlayer player, ServerLevel target,
                                 double x, double y, double z, float yaw, float pitch) {
        player.changeDimension(target, new ITeleporter() {
            @Override
            public Entity placeEntity(Entity entity, ServerLevel currentWorld,
                                      ServerLevel destWorld, float oldYaw,
                                      Function<Boolean, Entity> repositionEntity) {
                Entity repositioned = repositionEntity.apply(false);
                repositioned.teleportTo(x, y, z);
                return repositioned;
            }

            @Override
            public PortalInfo getPortalInfo(Entity entity, ServerLevel destWorld,
                                            Function<ServerLevel, PortalInfo> defaultPortalInfo) {
                return new PortalInfo(new Vec3(x, y, z), entity.getDeltaMovement(), yaw, pitch);
            }

            @Override
            public boolean isVanilla() { return false; }
        });
    }

    private DimensionTeleporter() {}
}
