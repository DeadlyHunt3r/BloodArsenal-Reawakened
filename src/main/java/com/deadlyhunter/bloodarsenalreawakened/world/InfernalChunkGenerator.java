package com.deadlyhunter.bloodarsenalreawakened.world;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.Column;
import com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.Region;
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

import static com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.MIN_Y;
import static com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.SEA_LEVEL;
import static com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.rand01;
import static com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.val2D;
import static com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.val3D;

public class InfernalChunkGenerator extends ChunkGenerator {
    public static final Codec<InfernalChunkGenerator> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)
    ).apply(inst, InfernalChunkGenerator::new));

    private static final int GEN_HEIGHT = 384;

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();
    private static final BlockState BLACKSTONE = Blocks.BLACKSTONE.defaultBlockState();
    private static final BlockState BASALT = Blocks.BASALT.defaultBlockState();
    private static final BlockState SMOOTH_BASALT = Blocks.SMOOTH_BASALT.defaultBlockState();
    private static final BlockState SOUL_SOIL = Blocks.SOUL_SOIL.defaultBlockState();
    private static final BlockState BONE = Blocks.BONE_BLOCK.defaultBlockState();
    private static final BlockState NYLIUM = Blocks.CRIMSON_NYLIUM.defaultBlockState();

    public InfernalChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static boolean isCave(int wx, int wy, int wz, long seed) {
        if (wy <= MIN_Y + 4) return false;
        if (val3D(wx / 42.0D, wy / 24.0D, wz / 42.0D, seed + 999L) < 0.2D) return true;
        double a = val3D(wx / 22.0D, wy / 14.0D, wz / 22.0D, seed + 12345L);
        if (Math.abs(a - 0.5D) >= 0.065D) return false;
        double b = val3D(wx / 22.0D, wy / 14.0D, wz / 22.0D, seed + 54321L);
        return Math.abs(b - 0.5D) < 0.085D;
    }

    private static BlockState columnState(int wx, int wy, int wz, Column column, long seed) {
        int h = column.height();
        if (wy <= MIN_Y + 1) return BEDROCK;
        if (wy <= MIN_Y + 4 && rand01(wx, wy, wz, seed + 1L) < 0.5D) return BEDROCK;

        BlockState blood = ModBlocks.ABYSSAL_BLOOD.get().defaultBlockState();
        if (wy > h) return wy <= SEA_LEVEL ? blood : AIR;

        int depth = h - wy;
        if (depth > 2 && isCave(wx, wy, wz, seed)) return wy <= SEA_LEVEL ? blood : AIR;

        BlockState stone = ModBlocks.BLOODSTONE.get().defaultBlockState();
        boolean shore = column.region() != Region.BLOOD_SEA && h <= SEA_LEVEL + 1;

        if (column.region() == Region.BLOOD_SEA || shore) {
            return depth <= 1 ? ModBlocks.COAGULATED_BLOOD.get().defaultBlockState() : stone;
        }

        return switch (column.region()) {
            case ASHEN_WASTES -> {
                if (depth == 0) {
                    double patch = val2D(wx / 7.0D, wz / 7.0D, seed + 71L);
                    yield patch < 0.33D ? BASALT : patch < 0.72D ? BLACKSTONE : SMOOTH_BASALT;
                }
                yield depth <= 3 ? BLACKSTONE : stone;
            }
            case BONE_FIELDS -> {
                if (depth <= 2) yield SOUL_SOIL;
                if (depth <= 5 && rand01(wx, wy, wz, seed + 81L) < 0.18D) yield BONE;
                yield stone;
            }
            case VEIN_THICKET -> depth == 0 ? NYLIUM : stone;
            default -> stone;
        };
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState randomState,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        long seed = BlackVoidNoise.seed();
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
                    Column column = BlackVoidNoise.column(wx, wz, seed);
                    int top = Math.min(maxY, Math.max(column.height(), SEA_LEVEL) + 1);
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
        int h = BlackVoidNoise.column(x, z, BlackVoidNoise.seed()).height();
        if (type == Heightmap.Types.OCEAN_FLOOR_WG || type == Heightmap.Types.OCEAN_FLOOR) return h + 1;
        return Math.max(h, SEA_LEVEL) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        long seed = BlackVoidNoise.seed();
        Column column = BlackVoidNoise.column(x, z, seed);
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
        return SEA_LEVEL;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Black Void region: " + BlackVoidNoise.column(pos.getX(), pos.getZ(), BlackVoidNoise.seed()).region());
    }
}
