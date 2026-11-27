package com.deadlyhunter.bloodarsenalreawakened.world.structure;

import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModStructures;
import com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class SleeperCryptPiece extends StructurePiece {
    public static final int SIZE = 57;
    public static final int HEIGHT = 32;
    public static final int C = SIZE / 2;
    public static final int FLOOR = 3;
    public static final double RADIUS = 18.0D;
    public static final double DOME = 20.0D;
    private static final int WALL = 3;

    private final long seed;

    public SleeperCryptPiece(BlockPos center, long seed) {
        super(ModStructures.SLEEPER_CRYPT_PIECE.get(), 0, new BoundingBox(center.getX() - C, center.getY() - FLOOR, center.getZ() - C,
                center.getX() + C, center.getY() - FLOOR + HEIGHT, center.getZ() + C));
        this.seed = seed;
        this.setOrientation(Direction.NORTH);
    }

    public SleeperCryptPiece(CompoundTag tag) {
        super(ModStructures.SLEEPER_CRYPT_PIECE.get(), tag);
        this.seed = tag.getLong("Seed");
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putLong("Seed", seed);
    }

    public static int ceiling(double r) {
        if (r > RADIUS) return FLOOR + 3;
        return FLOOR + 3 + (int) Math.round((DOME - 3.0D) * Math.sqrt(1.0D - (r / RADIUS) * (r / RADIUS)));
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        hall(level, box);
        tunnels(level, box);
        pillars(level, box);
        dais(level, box);
        chains(level, box);
        sculk(level, box);
        sleeper(level, box);
    }

    private void hall(WorldGenLevel level, BoundingBox box) {
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                double r = Math.hypot(x - C, z - C);
                if (r > RADIUS + WALL) continue;
                for (int y = 0; y < FLOOR - 1; y++) set(level, box, x, y, z, Blocks.DEEPSLATE.defaultBlockState());
                if (r <= RADIUS) {
                    set(level, box, x, FLOOR - 1, z, floor(x, z, r));
                    int top = ceiling(r);
                    for (int y = FLOOR; y <= top; y++) set(level, box, x, y, z, Blocks.AIR.defaultBlockState());
                    int shell = top + 2;
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            shell = Math.max(shell, ceiling(Math.hypot(x + dx - C, z + dz - C)) + 1);
                        }
                    }
                    for (int y = top + 1; y <= Math.min(HEIGHT - 1, shell); y++) set(level, box, x, y, z, shellBlock(x, y, z));
                } else {
                    int top = Math.min(HEIGHT - 1, FLOOR + 6);
                    for (int y = FLOOR - 1; y <= top; y++) set(level, box, x, y, z, wallBlock(x, y, z));
                }
            }
        }
    }

    private void tunnels(WorldGenLevel level, BoundingBox box) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            for (int d = (int) RADIUS - 1; d < C + 1; d++) {
                for (int w = -2; w <= 2; w++) {
                    int x = C + dir.getStepX() * d + (dir.getStepX() == 0 ? w : 0);
                    int z = C + dir.getStepZ() * d + (dir.getStepZ() == 0 ? w : 0);
                    boolean edge = Math.abs(w) == 2;
                    for (int y = FLOOR - 1; y <= FLOOR + 5; y++) {
                        boolean roof = y == FLOOR + 5;
                        boolean floor = y == FLOOR - 1;
                        BlockState state;
                        if (floor) state = Blocks.DEEPSLATE_TILES.defaultBlockState();
                        else if (edge || roof) state = d % 5 == 0 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : wallBlock(x, y, z);
                        else state = Blocks.AIR.defaultBlockState();
                        if (d >= RADIUS - 1 && d <= RADIUS + 1 && (edge || roof)) state = Blocks.REINFORCED_DEEPSLATE.defaultBlockState();
                        set(level, box, x, y, z, state);
                    }
                    if (!edge && d % 6 == 3 && w == 0) {
                        set(level, box, x, FLOOR + 4, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                    }
                }
            }
        }
    }

    private void pillars(WorldGenLevel level, BoundingBox box) {
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2.0D * i / 8.0D + Math.PI / 8.0D;
            int px = C + (int) Math.round(Math.cos(a) * 13.0D);
            int pz = C + (int) Math.round(Math.sin(a) * 13.0D);
            int roof = ceiling(13.0D);
            boolean broken = rand(i, 1, 7) < 0.5D;
            int height = broken ? 4 + (int) (rand(i, 2, 7) * 7.0D) : roof - FLOOR + 1;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int y = FLOOR; y < FLOOR + height; y++) {
                        int h = y - FLOOR;
                        boolean jag = broken && h >= height - 2 && rand(px + dx, y, pz + dz) < 0.5D;
                        if (jag) continue;
                        BlockState state;
                        if (h == 0 || (!broken && y == FLOOR + height - 1)) state = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
                        else if (h % 5 == 2 && (dx == 0 || dz == 0)) state = ModBlocks.GILDED_HALLOWED_MARBLE.get().defaultBlockState();
                        else if (dx == 0 && dz == 0) state = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
                        else state = rand(px + dx, y, pz + dz) < 0.25D ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                        set(level, box, px + dx, y, pz + dz, state);
                    }
                }
            }
            if (broken) {
                for (int k = 0; k < 6; k++) {
                    int rx = px + (int) Math.round((rand(i, k, 3) - 0.5D) * 7.0D);
                    int rz = pz + (int) Math.round((rand(i, k, 4) - 0.5D) * 7.0D);
                    if (Math.hypot(rx - C, rz - C) < 8.0D) continue;
                    set(level, box, rx, FLOOR, rz, rand(i, k, 5) < 0.5D ? Blocks.COBBLED_DEEPSLATE.defaultBlockState()
                            : Blocks.DEEPSLATE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
                }
            }
        }
    }

    private void dais(WorldGenLevel level, BoundingBox box) {
        for (int x = C - 8; x <= C + 8; x++) {
            for (int z = C - 8; z <= C + 8; z++) {
                double r = Math.hypot(x - C, z - C);
                if (r > 7.5D) continue;
                BlockState state;
                if (r > 6.6D) state = ModBlocks.GILDED_HALLOWED_MARBLE.get().defaultBlockState();
                else if (Math.abs(r - 4.0D) < 0.5D) state = ModBlocks.CHISELED_HALLOWED_MARBLE.get().defaultBlockState();
                else state = rand(x, 1, z) < 0.3D ? Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState() : ModBlocks.POLISHED_HALLOWED_MARBLE.get().defaultBlockState();
                set(level, box, x, FLOOR - 1, z, state);
            }
        }
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2.0D * i / 12.0D;
            int x = C + (int) Math.round(Math.cos(a) * 8.6D);
            int z = C + (int) Math.round(Math.sin(a) * 8.6D);
            set(level, box, x, FLOOR, z, Blocks.CANDLE.defaultBlockState()
                    .setValue(CandleBlock.CANDLES, 1 + (int) (rand(x, 4, z) * 4.0D))
                    .setValue(CandleBlock.LIT, i % 3 != 1));
        }
    }

    private void chains(WorldGenLevel level, BoundingBox box) {
        for (int i = 0; i < 18; i++) {
            double a = rand(i, 5, 11) * Math.PI * 2.0D;
            double r = 7.5D + rand(i, 6, 11) * 9.0D;
            int x = C + (int) Math.round(Math.cos(a) * r);
            int z = C + (int) Math.round(Math.sin(a) * r);
            int top = ceiling(Math.hypot(x - C, z - C));
            int length = 3 + (int) (rand(i, 7, 11) * Math.max(1, top - FLOOR - 6));
            int y = top;
            for (int k = 0; k < length && y > FLOOR + 2; k++, y--) set(level, box, x, y, z, Blocks.CHAIN.defaultBlockState());
            if (rand(i, 8, 11) < 0.6D) {
                set(level, box, x, y, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            }
        }
    }

    private void sculk(WorldGenLevel level, BoundingBox box) {
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                double r = Math.hypot(x - C, z - C);
                if (r > RADIUS || r < 8.0D) continue;
                double n = BlackVoidNoise.fbm2D(x * 0.18D, z * 0.18D, seed, 3);
                if (n > 0.58D) {
                    set(level, box, x, FLOOR - 1, z, Blocks.SCULK.defaultBlockState());
                    if (n > 0.64D && rand(x, 9, z) < 0.35D) {
                        set(level, box, x, FLOOR, z, Blocks.SCULK_VEIN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(Direction.DOWN), true));
                    }
                    if (n > 0.7D && rand(x, 10, z) < 0.04D) set(level, box, x, FLOOR, z, Blocks.SCULK_CATALYST.defaultBlockState());
                }
            }
        }
    }

    private void sleeper(WorldGenLevel level, BoundingBox box) {
        BlockPos pos = getWorldPos(C, FLOOR, C);
        if (!box.isInside(pos)) return;
        SleeperEntity sleeper = ModEntities.SLEEPER.get().create(level.getLevel());
        if (sleeper == null) return;
        float yaw = 90.0F * (int) (rand(1, 2, 3) * 4.0D);
        sleeper.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        sleeper.setYHeadRot(yaw);
        level.addFreshEntity(sleeper);
    }

    private BlockState floor(int x, int z, double r) {
        double n = rand(x, 0, z);
        if (Math.abs(r - 11.0D) < 0.5D) return ModBlocks.GILDED_HALLOWED_MARBLE.get().defaultBlockState();
        if (n < 0.15D) return Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
        if (n < 0.55D) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    }

    private BlockState shellBlock(int x, int y, int z) {
        double n = rand(x, y, z);
        if (n < 0.08D) return Blocks.SCULK.defaultBlockState();
        if (n < 0.3D) return Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
        if (n < 0.65D) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        return Blocks.DEEPSLATE_BRICKS.defaultBlockState();
    }

    private BlockState wallBlock(int x, int y, int z) {
        double n = rand(x, y, z);
        if (y == FLOOR + 4) return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        if (n < 0.2D) return Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
        if (n < 0.28D) return Blocks.SCULK.defaultBlockState();
        return Blocks.DEEPSLATE_BRICKS.defaultBlockState();
    }

    private void set(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState state) {
        placeBlock(level, state, x, y, z, box);
    }

    private double rand(int x, int y, int z) {
        return BlackVoidNoise.rand01(x, y, z, seed);
    }
}
