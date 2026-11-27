package com.deadlyhunter.bloodarsenalreawakened.world.structure;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModStructures;
import com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class BlackVoidPiece extends StructurePiece {
    private static final ResourceLocation LOOT_SHRINE = BARMain.id("chests/sanguine_shrine");
    private static final ResourceLocation LOOT_CHAPEL = BARMain.id("chests/drowned_chapel");
    private static final ResourceLocation LOOT_CAMP = BARMain.id("chests/thrall_camp");
    private static final ResourceLocation LOOT_SPIRE = BARMain.id("chests/black_spire");
    private static final ResourceLocation LOOT_SPIRE_SUMMIT = BARMain.id("chests/black_spire_summit");
    private static final ResourceLocation LOOT_OSSUARY = BARMain.id("chests/ossuary_pit");
    private static final ResourceLocation LOOT_HEART = BARMain.id("chests/vein_heart");

    private final BlackVoidStructure.Variant variant;
    private final long seed;

    public BlackVoidPiece(BlackVoidStructure.Variant variant, BlockPos ground, Direction facing) {
        super(ModStructures.BLACK_VOID_PIECE.get(), 0, box(variant, ground, facing));
        this.variant = variant;
        this.seed = BlackVoidNoise.hash(ground.getX(), ground.getY(), ground.getZ(), 0x51A1L);
        this.setOrientation(facing);
    }

    public BlackVoidPiece(CompoundTag tag) {
        super(ModStructures.BLACK_VOID_PIECE.get(), tag);
        this.variant = BlackVoidStructure.Variant.valueOf(tag.getString("Variant"));
        this.seed = tag.getLong("Seed");
    }

    private static BoundingBox box(BlackVoidStructure.Variant v, BlockPos ground, Direction facing) {
        boolean sideways = facing.getAxis() == Direction.Axis.X;
        int spanX = sideways ? v.depth : v.width;
        int spanZ = sideways ? v.width : v.depth;
        return makeBoundingBox(ground.getX() - spanX / 2, ground.getY() - v.below, ground.getZ() - spanZ / 2,
                facing, v.width, v.height, v.depth);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("Variant", variant.name());
        tag.putLong("Seed", seed);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int g = variant.below;
        switch (variant) {
            case SANGUINE_SHRINE -> shrine(level, box, random, g);
            case DROWNED_CHAPEL -> chapel(level, box, random, g);
            case THRALL_CAMP -> camp(level, box, random, g);
            case BLACK_SPIRE -> spire(level, box, random, g);
            case OSSUARY_PIT -> ossuary(level, box, random, g);
            case VEIN_HEART -> veinHeart(level, box, random, g);
            case BLOOD_ALTAR_ARENA -> arena(level, box, g);
        }
    }

    private void shrine(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 11; x++) {
            for (int z = 0; z < 11; z++) {
                foundation(level, box, x, g - 2, z, bloodstone());
                set(level, box, x, g - 1, z, worn(x, g - 1, z));
                for (int y = g; y < g + 8; y++) set(level, box, x, y, z, air());
            }
        }
        for (int x = 2; x <= 8; x++) {
            for (int z = 2; z <= 8; z++) {
                if (chance(x, 1, z, 0.85D)) set(level, box, x, g - 1, z, polished());
                if (chance(x, 2, z, 0.08D)) set(level, box, x, g - 1, z, ModBlocks.COAGULATED_BLOOD.get().defaultBlockState());
            }
        }
        int[][] pillars = {{1, 1}, {1, 9}, {9, 1}, {9, 9}};
        for (int[] p : pillars) {
            int top = 2 + (int) (rand(p[0], 0, p[1]) * 5.0D);
            for (int y = 0; y < top; y++) set(level, box, p[0], g + y, p[1], worn(p[0], y, p[1]));
            if (top >= 6) {
                set(level, box, p[0], g + top, p[1], chiseled());
                set(level, box, p[0], g + top + 1, p[1], Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
        set(level, box, 5, g, 5, chiseled());
        set(level, box, 5, g + 1, 5, Blocks.RED_CANDLE.defaultBlockState()
                .setValue(CandleBlock.CANDLES, 4).setValue(CandleBlock.LIT, true));
        set(level, box, 4, g, 5, slab());
        set(level, box, 6, g, 5, slab());
        set(level, box, 5, g, 4, slab());
        set(level, box, 3, g - 1, 3, vein());
        set(level, box, 7, g - 1, 3, vein());
        set(level, box, 3, g - 1, 7, vein());
        set(level, box, 7, g - 1, 7, vein());
        createChest(level, box, random, 5, g, 7, LOOT_SHRINE);
    }

    private void chapel(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        int w = 9;
        int d = 15;
        for (int x = 0; x < w; x++) {
            for (int z = 0; z < d; z++) {
                foundation(level, box, x, g - 2, z, bloodstone());
                set(level, box, x, g - 1, z, worn(x, g - 1, z));
                for (int y = g; y < g + 17; y++) set(level, box, x, y, z, flood(y));
            }
        }
        for (int y = g; y < g + 9; y++) {
            for (int x = 0; x < w; x++) {
                wall(level, box, x, y, 0);
                wall(level, box, x, y, d - 1);
            }
            for (int z = 0; z < d; z++) {
                wall(level, box, 0, y, z);
                wall(level, box, w - 1, y, z);
            }
        }
        for (int z = 3; z < d - 2; z += 3) {
            set(level, box, 0, g + 3, z, flood(g + 3));
            set(level, box, 0, g + 4, z, flood(g + 4));
            set(level, box, w - 1, g + 3, z, flood(g + 3));
            set(level, box, w - 1, g + 4, z, flood(g + 4));
        }
        for (int y = g; y < g + 3; y++) set(level, box, 4, y, 0, flood(y));
        for (int step = 0; step < 5; step++) {
            int y = g + 9 + step;
            BlockState east = stairs(Direction.EAST);
            BlockState west = stairs(Direction.WEST);
            for (int z = 0; z < d; z++) {
                if (chance(step, y, z, 0.78D)) set(level, box, step, y, z, east);
                if (chance(w - 1 - step, y, z, 0.78D)) set(level, box, w - 1 - step, y, z, west);
            }
        }
        for (int z = 4; z <= 10; z += 2) {
            set(level, box, 2, g, z, stairs(Direction.SOUTH));
            set(level, box, 3, g, z, stairs(Direction.SOUTH));
            set(level, box, 5, g, z, stairs(Direction.SOUTH));
            set(level, box, 6, g, z, stairs(Direction.SOUTH));
        }
        set(level, box, 4, g, d - 3, chiseled());
        set(level, box, 3, g, d - 3, polished());
        set(level, box, 5, g, d - 3, polished());
        set(level, box, 4, g + 1, d - 3, vein());
        createChest(level, box, random, 4, g, d - 2, LOOT_CHAPEL);
        for (int y = g + 9; y < g + 17; y++) {
            set(level, box, 3, y, 1, bricks());
            set(level, box, 5, y, 1, bricks());
            set(level, box, 3, y, 3, bricks());
            set(level, box, 5, y, 3, bricks());
        }
        set(level, box, 4, g + 17, 2, vein());
        set(level, box, 4, g + 16, 2, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        set(level, box, 4, g + 18, 2, chiseled());
    }

    private void camp(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 15; x++) {
            for (int z = 0; z < 15; z++) {
                foundation(level, box, x, g - 2, z, Blocks.BLACKSTONE.defaultBlockState());
                BlockState ground = chance(x, 0, z, 0.35D) ? Blocks.SOUL_SOIL.defaultBlockState()
                        : chance(x, 1, z, 0.5D) ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState();
                set(level, box, x, g - 1, z, ground);
                for (int y = g; y < g + 5; y++) set(level, box, x, y, z, air());
            }
        }
        tent(level, box, 1, g, 1, Blocks.RED_WOOL.defaultBlockState());
        tent(level, box, 9, g, 1, Blocks.BLACK_WOOL.defaultBlockState());
        tent(level, box, 5, g, 9, Blocks.RED_WOOL.defaultBlockState());
        createChest(level, box, random, 3, g, 3, LOOT_CAMP);
        set(level, box, 11, g, 3, Blocks.BARREL.defaultBlockState());
        spawner(level, box, random, 7, g, 11, ModEntities.HOLLOW_THRALL.get());

        set(level, box, 7, g, 7, Blocks.SOUL_CAMPFIRE.defaultBlockState());
        int[][] ring = {{6, 6}, {7, 6}, {8, 6}, {6, 7}, {8, 7}, {6, 8}, {7, 8}, {8, 8}};
        for (int[] r : ring) set(level, box, r[0], g - 1, r[1], Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        int[][] posts = {{0, 7}, {14, 7}, {7, 0}, {13, 13}};
        for (int[] p : posts) {
            set(level, box, p[0], g, p[1], Blocks.BONE_BLOCK.defaultBlockState());
            set(level, box, p[0], g + 1, p[1], Blocks.BONE_BLOCK.defaultBlockState());
            set(level, box, p[0], g + 2, p[1], Blocks.SKELETON_SKULL.defaultBlockState());
        }
        set(level, box, 3, g + 1, 3, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    private void tent(WorldGenLevel level, BoundingBox box, int x0, int g, int z0, BlockState wool) {
        for (int z = 0; z < 5; z++) {
            set(level, box, x0, g, z0 + z, wool);
            set(level, box, x0 + 4, g, z0 + z, wool);
            set(level, box, x0 + 1, g + 1, z0 + z, wool);
            set(level, box, x0 + 3, g + 1, z0 + z, wool);
            set(level, box, x0 + 2, g + 2, z0 + z, wool);
        }
    }

    private void spire(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                foundation(level, box, x, g - 2, z, bloodstone());
                set(level, box, x, g - 1, z, polished());
            }
        }
        for (int y = 0; y < 36; y++) {
            int r = y < 22 ? 4 : y < 30 ? 3 : 2;
            for (int x = 0; x < 9; x++) {
                for (int z = 0; z < 9; z++) {
                    int dx = Math.abs(x - 4);
                    int dz = Math.abs(z - 4);
                    if (dx > r || dz > r || (dx == r && dz == r)) continue;
                    boolean shell = dx == r || dz == r || (dx == r - 1 && dz == r - 1);
                    if (shell) {
                        boolean window = y % 6 == 3 && (dx == 0 || dz == 0);
                        set(level, box, x, g + y, z, window ? air() : (y % 9 == 5 && chance(x, y, z, 0.3D) ? vein() : worn(x, y, z)));
                    } else {
                        set(level, box, x, g + y, z, air());
                    }
                }
            }
        }
        for (int y = 0; y < 3; y++) set(level, box, 4, g + y, 0, air());
        for (int floor = 6; floor <= 24; floor += 6) {
            int r = floor < 22 ? 3 : 2;
            for (int x = 4 - r; x <= 4 + r; x++) {
                for (int z = 4 - r; z <= 4 + r; z++) {
                    if (x == 1 && z == 4) continue;
                    set(level, box, x, g + floor, z, polished());
                }
            }
            set(level, box, 6, g + floor + 1, 2, Blocks.SOUL_LANTERN.defaultBlockState());
        }
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
        for (int y = 0; y < 25; y++) set(level, box, 1, g + y, 4, ladder);
        createChest(level, box, random, 6, g + 7, 6, LOOT_SPIRE);
        spawner(level, box, random, 4, g + 19, 4, ModEntities.SANGUINE_WISP.get());
        createChest(level, box, random, 4, g + 25, 5, LOOT_SPIRE_SUMMIT);
        for (int y = 30; y < 38; y++) set(level, box, 4, g + y, 4, y < 36 ? chiseled() : vein());
    }

    private void ossuary(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 13; x++) {
            for (int z = 0; z < 13; z++) {
                boolean rim = x < 2 || z < 2 || x > 10 || z > 10;
                set(level, box, x, g - 1, z, rim ? (chance(x, 0, z, 0.5D) ? Blocks.BONE_BLOCK.defaultBlockState()
                        : Blocks.SOUL_SOIL.defaultBlockState()) : Blocks.BONE_BLOCK.defaultBlockState());
                if (x >= 4 && x <= 8 && z >= 4 && z <= 8) set(level, box, x, g - 1, z, air());
                for (int y = g; y < g + 4; y++) set(level, box, x, y, z, air());
            }
        }
        for (int y = 2; y < g; y++) {
            for (int x = 3; x <= 9; x++) {
                for (int z = 3; z <= 9; z++) {
                    boolean edge = x == 3 || z == 3 || x == 9 || z == 9;
                    set(level, box, x, y, z, edge ? (chance(x, y, z, 0.6D) ? Blocks.BONE_BLOCK.defaultBlockState() : worn(x, y, z)) : air());
                }
            }
        }
        for (int x = 0; x < 13; x++) {
            for (int z = 0; z < 13; z++) {
                set(level, box, x, 0, z, bricks());
                set(level, box, x, 1, z, x == 0 || z == 0 || x == 12 || z == 12 ? bricks()
                        : chance(x, 1, z, 0.25D) ? Blocks.SOUL_SOIL.defaultBlockState() : Blocks.SOUL_SOIL.defaultBlockState());
                for (int y = 2; y <= 5; y++) {
                    boolean edge = x == 0 || z == 0 || x == 12 || z == 12;
                    if (x >= 3 && x <= 9 && z >= 3 && z <= 9 && y > 4) continue;
                    set(level, box, x, y, z, edge ? worn(x, y, z) : air());
                }
                set(level, box, x, 6, z, x >= 4 && x <= 8 && z >= 4 && z <= 8 ? air() : bricks());
            }
        }
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
        for (int y = 2; y < g; y++) set(level, box, 4, y, 6, ladder);
        for (int y = 2; y <= 5; y++) set(level, box, 3, y, 6, bricks());
        for (int y = 3; y < g; y++) set(level, box, 6, y, 6, Blocks.CHAIN.defaultBlockState());
        set(level, box, 6, 2, 6, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        int[][] fires = {{2, 2}, {10, 2}, {2, 10}, {10, 10}};
        for (int[] f : fires) set(level, box, f[0], 2, f[1], Blocks.SOUL_FIRE.defaultBlockState());
        spawner(level, box, random, 6, 2, 9, ModEntities.BONE_WRAITH.get());
        createChest(level, box, random, 2, 2, 6, LOOT_OSSUARY);
        createChest(level, box, random, 10, 2, 6, LOOT_OSSUARY);
        int[][] skulls = {{0, 0}, {12, 0}, {0, 12}, {12, 12}};
        for (int[] s : skulls) {
            set(level, box, s[0], g, s[1], Blocks.BONE_BLOCK.defaultBlockState());
            set(level, box, s[0], g + 1, s[1], Blocks.SKELETON_SKULL.defaultBlockState());
        }
    }

    private void veinHeart(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        int cx = 6;
        int cz = 6;
        int cy = g + 5;
        for (int x = 0; x < 13; x++) {
            for (int z = 0; z < 13; z++) {
                for (int y = g - 1; y < g + 12; y++) {
                    double dx = x - cx;
                    double dy = (y - cy) * 1.15D;
                    double dz = z - cz;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > 6.2D) continue;
                    if (dist > 4.9D) {
                        set(level, box, x, y, z, chance(x, y, z, 0.18D) ? vein()
                                : ModBlocks.VEIN_WART_BLOCK.get().defaultBlockState());
                    } else {
                        set(level, box, x, y, z, y <= g ? ModBlocks.COAGULATED_BLOOD.get().defaultBlockState() : air());
                    }
                }
                foundation(level, box, x, g - 2, z, bloodstone());
            }
        }
        for (int y = g + 1; y <= g + 3; y++) {
            for (int x = 5; x <= 7; x++) set(level, box, x, y, 1, air());
            for (int x = 5; x <= 7; x++) set(level, box, x, y, 0, air());
        }
        int[][] legs = {{1, 1}, {11, 1}, {1, 11}, {11, 11}};
        for (int[] l : legs) {
            for (int y = g - 1; y < g + 4; y++) set(level, box, l[0], y, l[1], ModBlocks.VEIN_STEM.get().defaultBlockState());
            foundation(level, box, l[0], g - 2, l[1], ModBlocks.VEIN_STEM.get().defaultBlockState());
        }
        spawner(level, box, random, cx, g + 1, cz + 2, ModEntities.VEIN_STALKER.get());
        createChest(level, box, random, cx, g + 1, cz - 1, LOOT_HEART);
        set(level, box, cx, g + 9, cz, vein());
    }

    private void arena(WorldGenLevel level, BoundingBox box, int g) {
        int c = 20;
        for (int x = 0; x <= 40; x++) {
            for (int z = 0; z <= 40; z++) {
                double r = Math.hypot(x - c, z - c);
                if (r > 20.5D) continue;
                if (r > 18.5D) {
                    set(level, box, x, g - 2, z, ModBlocks.COAGULATED_BLOOD.get().defaultBlockState());
                    foundation(level, box, x, g - 3, z, bloodstone());
                    continue;
                }
                foundation(level, box, x, g - 2, z, bloodstone());
                BlockState floor;
                if (r > 16.0D) floor = worn(x, 0, z);
                else if (r > 6.4D && r < 7.4D) floor = chiseled();
                else if (r <= 6.4D) floor = polished();
                else floor = bricks();
                boolean spoke = x == c || z == c || Math.abs(x - c) == Math.abs(z - c);
                if (spoke && r >= 8.0D && r <= 15.5D) floor = vein();
                set(level, box, x, g - 1, z, floor);
                for (int y = g; y < g + 24; y++) set(level, box, x, y, z, air());
            }
        }
        for (int x = c - 2; x <= c + 2; x++) {
            for (int z = c - 2; z <= c + 2; z++) {
                boolean corner = Math.abs(x - c) == 2 && Math.abs(z - c) == 2;
                set(level, box, x, g, z, corner ? chiseled() : polished());
            }
        }
        set(level, box, c, g + 1, c, ModBlocks.ABYSSAL_ALTAR.get().defaultBlockState());
        int[][] obelisks = {{12, 0}, {-12, 0}, {0, 12}, {0, -12}};
        for (int[] o : obelisks) {
            int bx = c + o[0];
            int bz = c + o[1];
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    set(level, box, bx + dx, g, bz + dz, dx != 0 && dz != 0 ? chiseled() : bricks());
                }
            }
            for (int y = 1; y <= 3; y++) set(level, box, bx, g + y, bz, polished());
            set(level, box, bx, g + 4, bz, ModBlocks.BLOOD_OBELISK.get().defaultBlockState());
            set(level, box, bx, g + 5, bz, chiseled());
            set(level, box, bx, g + 6, bz, vein());
        }
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30 + 15);
            int px = c + (int) Math.round(Math.cos(a) * 17.0D);
            int pz = c + (int) Math.round(Math.sin(a) * 17.0D);
            int top = 3 + (int) (rand(px, 7, pz) * 8.0D);
            for (int y = 0; y < top; y++) set(level, box, px, g + y, pz, worn(px, y, pz));
            if (top >= 8) {
                set(level, box, px, g + top, pz, chiseled());
                set(level, box, px, g + top + 1, pz, Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
        int[][] braziers = {{6, 6}, {-6, 6}, {6, -6}, {-6, -6}};
        for (int[] b : braziers) {
            set(level, box, c + b[0], g, c + b[1], chiseled());
            set(level, box, c + b[0], g + 1, c + b[1], Blocks.SOUL_CAMPFIRE.defaultBlockState());
        }
    }

    private void wall(WorldGenLevel level, BoundingBox box, int x, int y, int z) {
        if (chance(x, y, z, 0.07D)) {
            set(level, box, x, y, z, flood(y));
        } else {
            set(level, box, x, y, z, worn(x, y, z));
        }
    }

    private void foundation(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState state) {
        fillColumnDown(level, state, x, y, z, box);
    }

    private void spawner(WorldGenLevel level, BoundingBox box, RandomSource random, int x, int y, int z, EntityType<?> type) {
        BlockPos pos = getWorldPos(x, y, z);
        if (!box.isInside(pos)) return;
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
        if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(type, random);
        }
    }

    private void set(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState state) {
        placeBlock(level, state, x, y, z, box);
    }

    private BlockState flood(int localY) {
        return getWorldY(localY) <= BlackVoidNoise.SEA_LEVEL ? ModBlocks.ABYSSAL_BLOOD.get().defaultBlockState() : air();
    }

    private double rand(int x, int y, int z) {
        return BlackVoidNoise.rand01(x, y, z, seed);
    }

    private boolean chance(int x, int y, int z, double p) {
        return rand(x, y, z) < p;
    }

    private BlockState worn(int x, int y, int z) {
        double r = rand(x * 31, y * 17, z * 13);
        if (r < 0.22D) return ModBlocks.CRACKED_BLOODSTONE_BRICKS.get().defaultBlockState();
        if (r < 0.30D) return bloodstone();
        return bricks();
    }

    private static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState bloodstone() {
        return ModBlocks.BLOODSTONE.get().defaultBlockState();
    }

    private static BlockState bricks() {
        return ModBlocks.BLOODSTONE_BRICKS.get().defaultBlockState();
    }

    private static BlockState polished() {
        return ModBlocks.POLISHED_BLOODSTONE.get().defaultBlockState();
    }

    private static BlockState chiseled() {
        return ModBlocks.CHISELED_BLOODSTONE.get().defaultBlockState();
    }

    private static BlockState vein() {
        return ModBlocks.PULSING_VEIN.get().defaultBlockState();
    }

    private static BlockState slab() {
        return ModBlocks.BLOODSTONE_BRICK_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
    }

    private static BlockState stairs(Direction facing) {
        return ModBlocks.BLOODSTONE_BRICK_STAIRS.get().defaultBlockState().setValue(StairBlock.FACING, facing);
    }
}
