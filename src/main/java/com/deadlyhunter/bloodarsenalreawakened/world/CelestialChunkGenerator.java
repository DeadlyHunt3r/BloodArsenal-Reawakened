package com.deadlyhunter.bloodarsenalreawakened.world;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.world.WhiteDayNoise.Column;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.rand01;
import static com.deadlyhunter.bloodarsenalreawakened.world.WhiteDayNoise.CLOUD_LEVEL;
import static com.deadlyhunter.bloodarsenalreawakened.world.WhiteDayNoise.LIGHT_SEA_LEVEL;
import static com.deadlyhunter.bloodarsenalreawakened.world.WhiteDayNoise.MIN_Y;

public class CelestialChunkGenerator extends ChunkGenerator {
    public static final Codec<CelestialChunkGenerator> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)
    ).apply(inst, CelestialChunkGenerator::new));

    private static final int GEN_HEIGHT = 384;
    private static final int SEA_FLOOR = -48;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();

    public CelestialChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static BlockState columnState(int wx, int wy, int wz, Column column, long seed) {
        if (wy <= MIN_Y + 1) return BEDROCK;
        if (wy <= SEA_FLOOR) return ModBlocks.HALLOWED_MARBLE.get().defaultBlockState();
        if (wy <= LIGHT_SEA_LEVEL) return ModBlocks.LIQUID_LIGHT.get().defaultBlockState();

        if (column.island()) {
            if (wy > column.top() || wy < column.bottom()) return AIR;
            int depth = column.top() - wy;
            int fromBottom = wy - column.bottom();
            if (depth == 0) return ModBlocks.HALLOWED_TURF.get().defaultBlockState();
            if (fromBottom <= 1 && rand01(wx, wy, wz, seed + 3L) < 0.7D) return ModBlocks.CLOUD.get().defaultBlockState();
            if (depth <= 2) return ModBlocks.HALLOWED_MARBLE.get().defaultBlockState();
            if (rand01(wx, wy, wz, seed + 5L) < 0.02D) return ModBlocks.GILDED_HALLOWED_MARBLE.get().defaultBlockState();
            return ModBlocks.HALLOWED_MARBLE.get().defaultBlockState();
        }

        if (column.cloudTop() > 0 && wy >= CLOUD_LEVEL - 1 && wy <= column.cloudTop()) {
            return ModBlocks.CLOUD.get().defaultBlockState();
        }
        return AIR;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState randomState,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        long seed = WhiteDayNoise.seed();
        return CompletableFuture.supplyAsync(() -> {
            ChunkPos cp = chunk.getPos();
            int x0 = cp.getMinBlockX();
            int z0 = cp.getMinBlockZ();
            int minY = chunk.getMinBuildHeight();
            int maxY = chunk.getMaxBuildHeight();
            Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
            Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int wx = x0 + dx;
                    int wz = z0 + dz;
                    Column column = WhiteDayNoise.column(wx, wz, seed);
                    int top = Math.min(maxY, Math.max(column.surface(), LIGHT_SEA_LEVEL) + 1);
                    for (int wy = minY; wy < top; wy++) {
                        BlockState state = columnState(wx, wy, wz, column, seed);
                        if (state.isAir()) continue;
                        chunk.setBlockState(pos.set(wx, wy, wz), state, false);
                        oceanFloor.update(dx, wy, dz, state);
                        surface.update(dx, wy, dz, state);
                    }
                }
            }
            return chunk;
        }, executor);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        Column column = WhiteDayNoise.column(x, z, WhiteDayNoise.seed());
        if (type == Heightmap.Types.OCEAN_FLOOR_WG || type == Heightmap.Types.OCEAN_FLOOR) {
            return (column.island() || column.cloudTop() > 0 ? column.surface() : SEA_FLOOR) + 1;
        }
        return column.surface() + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        long seed = WhiteDayNoise.seed();
        Column column = WhiteDayNoise.column(x, z, seed);
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        BlockState[] col = new BlockState[maxY - minY];
        for (int wy = minY; wy < maxY; wy++) {
            col[wy - minY] = columnState(x, wy, z, column, seed);
        }
        return new NoiseColumn(minY, col);
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return GEN_HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return LIGHT_SEA_LEVEL;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("White Day region: " + WhiteDayNoise.column(pos.getX(), pos.getZ(), WhiteDayNoise.seed()).region());
    }
}
