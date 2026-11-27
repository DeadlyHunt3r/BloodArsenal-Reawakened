package com.deadlyhunter.bloodarsenalreawakened.world.structure;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.GildedStatueEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModStructures;
import com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise;
import com.deadlyhunter.bloodarsenalreawakened.world.SeraphArena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class WhiteDayPiece extends StructurePiece {
    private static final ResourceLocation LOOT_CHOIR = BARMain.id("chests/choir_ruins");
    private static final ResourceLocation LOOT_HALO = BARMain.id("chests/halo_gate");
    private static final ResourceLocation LOOT_GRAVEYARD = BARMain.id("chests/angel_graveyard");
    private static final ResourceLocation LOOT_SPIRE = BARMain.id("chests/sun_spire");
    private static final ResourceLocation LOOT_SPIRE_SUMMIT = BARMain.id("chests/sun_spire_summit");
    private static final ResourceLocation LOOT_RELIQUARY = BARMain.id("chests/reliquary");

    private final WhiteDayStructure.Variant variant;
    private final long seed;

    public WhiteDayPiece(WhiteDayStructure.Variant variant, BlockPos ground, Direction facing) {
        super(ModStructures.WHITE_DAY_PIECE.get(), 0, box(variant, ground, facing));
        this.variant = variant;
        this.seed = BlackVoidNoise.hash(ground.getX(), ground.getY(), ground.getZ(), 0xD4A1L);
        this.setOrientation(facing);
    }

    public WhiteDayPiece(CompoundTag tag) {
        super(ModStructures.WHITE_DAY_PIECE.get(), tag);
        this.variant = WhiteDayStructure.Variant.valueOf(tag.getString("Variant"));
        this.seed = tag.getLong("Seed");
    }

    private static BoundingBox box(WhiteDayStructure.Variant v, BlockPos ground, Direction facing) {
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
            case CHOIR_RUINS -> choir(level, box, random, g);
            case HALO_GATE -> halo(level, box, random, g);
            case ANGEL_GRAVEYARD -> graveyard(level, box, random, g);
            case SUN_SPIRE -> spire(level, box, random, g);
            case RELIQUARY -> reliquary(level, box, random, g);
            case SERAPH_ARENA -> seraphArena(level, box, g);
        }
    }

    private void choir(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 15; x++) {
            for (int z = 0; z < 21; z++) {
                foundation(level, box, x, g - 2, z);
                if (chance(x, 0, z, 0.82D)) set(level, box, x, g - 1, z, chance(x, 1, z, 0.3D) ? polished() : marble());
                for (int y = g; y < g + 8; y++) set(level, box, x, y, z, air());
                if (chance(x, 2, z, 0.12D)) set(level, box, x, g, z, ModBlocks.FEATHERGRASS.get().defaultBlockState());
            }
        }
        for (int z = 1; z < 21; z += 3) {
            for (int side : new int[]{1, 13}) {
                int top = 2 + (int) (rand(side, 9, z) * 6.0D);
                for (int y = 0; y < top; y++) set(level, box, side, g + y, z, polished());
                if (top >= 6) set(level, box, side, g + top, z, chiseled());
                else if (chance(side, 3, z, 0.6D)) set(level, box, side + (side == 1 ? 1 : -1), g, z, slab());
            }
        }
        for (int z = 4; z <= 14; z += 2) {
            for (int x = 3; x <= 5; x++) set(level, box, x, g, z, stairs(Direction.SOUTH));
            for (int x = 9; x <= 11; x++) set(level, box, x, g, z, stairs(Direction.SOUTH));
        }
        set(level, box, 7, g, 17, Blocks.LECTERN.defaultBlockState());
        createChest(level, box, random, 7, g, 19, LOOT_CHOIR);
        set(level, box, 6, g, 19, chiseled());
        set(level, box, 8, g, 19, chiseled());
        set(level, box, 6, g + 1, 19, radiant());
        set(level, box, 8, g + 1, 19, radiant());
    }

    private void halo(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 3; x <= 11; x++) {
            for (int z = 0; z < 5; z++) {
                foundation(level, box, x, g - 2, z);
                set(level, box, x, g - 1, z, x == 3 || x == 11 || z == 0 || z == 4 ? chiseled() : polished());
            }
        }
        for (int x = 0; x < 15; x++) {
            for (int y = g; y < g + 16; y++) {
                double r = Math.hypot(x - 7, y - (g + 7.5D));
                if (r >= 5.6D && r <= 7.1D) {
                    set(level, box, x, y, 2, gilded());
                    if (r >= 6.3D) {
                        set(level, box, x, y, 1, chiseled());
                        set(level, box, x, y, 3, chiseled());
                    }
                } else if (r >= 5.0D && r < 5.6D) {
                    set(level, box, x, y, 2, radiant());
                } else if (r < 5.0D) {
                    set(level, box, x, y, 2, air());
                }
            }
        }
        createChest(level, box, random, 7, g, 4, LOOT_HALO);
    }

    private void graveyard(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 17; x++) {
            for (int z = 0; z < 17; z++) {
                for (int y = g; y < g + 5; y++) set(level, box, x, y, z, air());
                boolean edge = x == 0 || z == 0 || x == 16 || z == 16;
                if (edge && !(x == 8 || z == 8)) {
                    foundation(level, box, x, g - 1, z);
                    set(level, box, x, g, z, ModBlocks.HALLOWED_MARBLE_BRICK_WALL.get().defaultBlockState());
                }
            }
        }
        int statues = 0;
        for (int x = 2; x <= 14; x += 4) {
            for (int z = 3; z <= 13; z += 5) {
                if (x == 10 && z == 8) continue;
                set(level, box, x, g - 1, z, polished());
                set(level, box, x, g - 1, z + 1, polished());
                set(level, box, x, g, z - 1, chiseled());
                if (chance(x, 4, z, 0.5D)) {
                    set(level, box, x - 1, g, z - 1, Blocks.WHITE_WOOL.defaultBlockState());
                    set(level, box, x + 1, g, z - 1, Blocks.WHITE_WOOL.defaultBlockState());
                }
                if (statues < 3 && chance(x, 5, z, 0.35D)) {
                    statue(level, box, x, g, z + 1);
                    statues++;
                } else if (chance(x, 6, z, 0.4D)) {
                    set(level, box, x, g + 1, z - 1, Blocks.SKELETON_SKULL.defaultBlockState());
                }
            }
        }
        for (int y = 0; y < 4; y++) set(level, box, 8, g + y, 8, chiseled());
        set(level, box, 8, g + 4, 8, radiant());
        set(level, box, 8, g - 2, 8, air());
        createChest(level, box, random, 8, g - 2, 8, LOOT_GRAVEYARD);
    }

    private void spire(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                foundation(level, box, x, g - 2, z);
                set(level, box, x, g - 1, z, gilded());
            }
        }
        for (int y = 0; y < 38; y++) {
            int r = y < 24 ? 4 : y < 32 ? 3 : 2;
            for (int x = 0; x < 9; x++) {
                for (int z = 0; z < 9; z++) {
                    int dx = Math.abs(x - 4);
                    int dz = Math.abs(z - 4);
                    if (dx > r || dz > r || (dx == r && dz == r)) continue;
                    boolean shell = dx == r || dz == r || (dx == r - 1 && dz == r - 1);
                    if (shell) {
                        boolean window = y % 6 == 3 && (dx == 0 || dz == 0);
                        set(level, box, x, g + y, z, window ? glass() : y % 12 == 0 ? gilded() : bricks());
                    } else {
                        set(level, box, x, g + y, z, air());
                    }
                }
            }
        }
        for (int y = 0; y < 3; y++) set(level, box, 4, g + y, 0, air());
        for (int floor = 6; floor <= 30; floor += 6) {
            int r = floor < 24 ? 3 : 2;
            for (int x = 4 - r; x <= 4 + r; x++) {
                for (int z = 4 - r; z <= 4 + r; z++) {
                    if (x == 4 - r && z == 4) continue;
                    set(level, box, x, g + floor, z, polished());
                }
            }
            set(level, box, 4 + r, g + floor + 1, 4 + r - 1, radiant());
        }
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
        for (int y = 0; y < 31; y++) {
            int r = y < 24 ? 3 : 2;
            set(level, box, 4 - r, g + y, 4, ladder);
        }
        createChest(level, box, random, 6, g + 7, 6, LOOT_SPIRE);
        createChest(level, box, random, 2, g + 13, 6, LOOT_SPIRE);
        spawner(level, box, random, 4, g + 19, 4, ModEntities.LUMEN_WISP.get());
        createChest(level, box, random, 4, g + 31, 5, LOOT_SPIRE_SUMMIT);
        for (int y = 38; y < 44; y++) set(level, box, 4, g + y, 4, y < 42 ? gilded() : radiant());
    }

    private void reliquary(WorldGenLevel level, BoundingBox box, RandomSource random, int g) {
        for (int x = 0; x < 13; x++) {
            for (int z = 0; z < 13; z++) {
                for (int y = 0; y <= 7; y++) {
                    boolean shell = x == 0 || z == 0 || x == 12 || z == 12 || y == 0 || y == 7;
                    set(level, box, x, y, z, shell ? bricks() : air());
                }
                for (int y = 8; y < g - 1; y++) set(level, box, x, y, z, marble());
            }
        }
        for (int x = 1; x <= 11; x++) {
            for (int z = 1; z <= 11; z++) set(level, box, x, 0, z, z >= 8 ? gilded() : polished());
        }
        for (int x = 1; x <= 11; x++) {
            for (int y = 1; y <= 6; y++) {
                boolean door = x >= 5 && x <= 7 && y <= 3;
                set(level, box, x, y, 7, door ? ModBlocks.RELIQUARY_SEAL.get().defaultBlockState() : bricks());
            }
        }
        int[] order = permutation();
        int[] bellX = {2, 4, 8, 10};
        for (int i = 0; i < 4; i++) {
            set(level, box, bellX[i], 1, 3, chiseled());
            set(level, box, bellX[i], 2, 3, Blocks.BELL.defaultBlockState()
                    .setValue(BellBlock.FACING, Direction.SOUTH).setValue(BellBlock.ATTACHMENT, BellAttachType.FLOOR));
            set(level, box, bellX[i], 1, 4, Blocks.WHITE_CANDLE.defaultBlockState()
                    .setValue(CandleBlock.CANDLES, order[i]).setValue(CandleBlock.LIT, true));
        }
        set(level, box, 1, 6, 1, radiant());
        set(level, box, 11, 6, 1, radiant());
        set(level, box, 6, 6, 9, radiant());
        createChest(level, box, random, 3, 1, 10, LOOT_RELIQUARY);
        createChest(level, box, random, 9, 1, 10, LOOT_RELIQUARY);
        set(level, box, 6, 1, 10, chiseled());
        set(level, box, 6, 2, 10, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));

        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        for (int y = 1; y < g; y++) {
            set(level, box, 6, y, 1, ladder);
            if (y >= 7) {
                set(level, box, 5, y, 1, bricks());
                set(level, box, 7, y, 1, bricks());
                set(level, box, 6, y, 2, bricks());
            }
        }
        for (int x = 4; x <= 8; x++) {
            for (int z = 0; z <= 3; z++) {
                boolean opening = x == 6 && z == 1;
                set(level, box, x, g - 1, z, opening ? ladder : chiseled());
            }
        }
        int[][] posts = {{4, 0}, {8, 0}, {4, 3}, {8, 3}};
        for (int[] p : posts) {
            set(level, box, p[0], g, p[1], polished());
            set(level, box, p[0], g + 1, p[1], polished());
            set(level, box, p[0], g + 2, p[1], radiant());
        }
    }

    private void seraphArena(WorldGenLevel level, BoundingBox box, int g) {
        int c = 20;
        for (int x = 0; x <= 40; x++) {
            for (int z = 0; z <= 40; z++) {
                double d = Math.sqrt((x - c) * (x - c) + (z - c) * (z - c));
                if (d > SeraphArena.RADIUS + 0.5D) continue;
                for (int y = g; y <= g + 12; y++) set(level, box, x, y, z, air());
                BlockState floor;
                if (d > SeraphArena.RADIUS - 0.5D) floor = gilded();
                else if (d < 3.0D) floor = chiseled();
                else if (((int) d) % 4 == 0) floor = gilded();
                else floor = ((int) d) % 2 == 0 ? polished() : bricks();
                set(level, box, x, g - 1, z, floor);
                int depth = 2 + (int) ((SeraphArena.RADIUS + 0.5D - d) * 0.7D) + (int) (rand(x, 3, z) * 2.0D);
                for (int y = g - 2; y >= g - 1 - depth; y--) {
                    boolean bottom = y == g - 1 - depth;
                    set(level, box, x, y, z, bottom && d > 10.0D ? ModBlocks.CLOUD.get().defaultBlockState() : marble());
                }
                if (d >= 15.0D) {
                    boolean trim = d > SeraphArena.RADIUS - 0.5D || d < 15.8D;
                    set(level, box, x, g + 7, z, trim ? gilded() : (x + z) % 7 == 0 ? radiant() : bricks());
                }
            }
        }
        for (int i = 0; i < 24; i++) {
            int deg = i * 15;
            if (deg % 90 == 45) continue;
            double a = Math.toRadians(deg);
            column(level, box, c + (int) Math.round(Math.cos(a) * 15.6D), g, c + (int) Math.round(Math.sin(a) * 15.6D));
            column(level, box, c + (int) Math.round(Math.cos(a) * 18.7D), g, c + (int) Math.round(Math.sin(a) * 18.7D));
        }
        int[][] alcoves = {{12, 12}, {-12, 12}, {12, -12}, {-12, -12}};
        for (int[] o : alcoves) {
            int ax = c + o[0];
            int az = c + o[1];
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) set(level, box, ax + dx, g - 1, az + dz, gilded());
            }
            int sx = Integer.signum(o[0]);
            int sz = Integer.signum(o[1]);
            for (int y = g; y <= g + 6; y++) {
                set(level, box, ax + sx * 2, y, az, y >= g + 5 ? chiseled() : polished());
                set(level, box, ax, y, az + sz * 2, y >= g + 5 ? chiseled() : polished());
            }
            set(level, box, ax + sx * 2, g + 6, az + sz, gilded());
            set(level, box, ax + sx, g + 6, az + sz * 2, gilded());
            set(level, box, ax + sx * 2, g + 6, az + sz * 2, radiant());
        }
        int[][] bells = {{0, -12}, {12, 0}, {0, 12}, {-12, 0}};
        for (int[] o : bells) {
            int bx = c + o[0];
            int bz = c + o[1];
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                set(level, box, bx + dir.getStepX(), g, bz + dir.getStepZ(), slab());
            }
            set(level, box, bx, g, bz, chiseled());
            set(level, box, bx, g + 1, bz, chiseled());
            set(level, box, bx, g + 2, bz, Blocks.BELL.defaultBlockState()
                    .setValue(BellBlock.FACING, o[0] == 0 ? Direction.EAST : Direction.SOUTH)
                    .setValue(BellBlock.ATTACHMENT, BellAttachType.FLOOR));
        }
        for (int x = c - 2; x <= c + 2; x++) {
            for (int z = c - 2; z <= c + 2; z++) {
                boolean edge = Math.abs(x - c) == 2 || Math.abs(z - c) == 2;
                set(level, box, x, g, z, edge ? slab() : polished());
            }
        }
        for (int x = c - 1; x <= c + 1; x++) {
            for (int z = c - 1; z <= c + 1; z++) set(level, box, x, g - 1, z, Blocks.GOLD_BLOCK.defaultBlockState());
        }
        set(level, box, c, g, c, Blocks.BEACON.defaultBlockState());
        set(level, box, c, g + 1, c, ModBlocks.CELESTIAL_ALTAR.get().defaultBlockState());
        cloudStair(level, box, g);
    }

    private void column(WorldGenLevel level, BoundingBox box, int x, int g, int z) {
        for (int y = g; y <= g + 6; y++) set(level, box, x, y, z, y == g + 6 ? chiseled() : polished());
    }

    private void cloudStair(WorldGenLevel level, BoundingBox box, int g) {
        int[][] ring = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
        int sx = 37;
        int sz = 37;
        BlockState cloud = ModBlocks.CLOUD.get().defaultBlockState();
        for (int i = 33; i <= 36; i++) {
            set(level, box, i, g - 1, i, cloud);
            set(level, box, i + 1, g - 1, i, cloud);
        }
        set(level, box, sx, g - 1, sz, gilded());
        for (int y = g - 2; y >= 0; y--) {
            BlockPos core = getWorldPos(sx, y, sz);
            if (y < g - 8 && box.isInside(core) && !level.getBlockState(core).isAir()) break;
            set(level, box, sx, y, sz, y % 6 == 0 ? radiant() : marble());
            int[] o = ring[(5 + g - 1 - y) % 8];
            set(level, box, sx + o[0], y, sz + o[1], cloud);
        }
    }

    private int[] permutation() {
        int[] order = {1, 2, 3, 4};
        for (int i = 3; i > 0; i--) {
            int j = (int) (rand(i, 77, i * 3) * (i + 1));
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }
        return order;
    }

    private void statue(WorldGenLevel level, BoundingBox box, int x, int y, int z) {
        BlockPos pos = getWorldPos(x, y, z);
        if (!box.isInside(pos)) return;
        GildedStatueEntity statue = ModEntities.GILDED_STATUE.get().create(level.getLevel());
        if (statue == null) return;
        statue.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, (float) (rand(x, y, z) * 360.0D), 0.0F);
        statue.setPersistenceRequired();
        statue.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null, null);
        level.addFreshEntityWithPassengers(statue);
    }

    private void spawner(WorldGenLevel level, BoundingBox box, RandomSource random, int x, int y, int z, EntityType<?> type) {
        BlockPos pos = getWorldPos(x, y, z);
        if (!box.isInside(pos)) return;
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
        if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(type, random);
        }
    }

    private void foundation(WorldGenLevel level, BoundingBox box, int x, int y, int z) {
        fillColumnDown(level, marble(), x, y, z, box);
    }

    private void set(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState state) {
        placeBlock(level, state, x, y, z, box);
    }

    private double rand(int x, int y, int z) {
        return BlackVoidNoise.rand01(x, y, z, seed);
    }

    private boolean chance(int x, int y, int z, double p) {
        return rand(x, y, z) < p;
    }

    private static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState marble() {
        return ModBlocks.HALLOWED_MARBLE.get().defaultBlockState();
    }

    private static BlockState polished() {
        return ModBlocks.POLISHED_HALLOWED_MARBLE.get().defaultBlockState();
    }

    private static BlockState bricks() {
        return ModBlocks.HALLOWED_MARBLE_BRICKS.get().defaultBlockState();
    }

    private static BlockState chiseled() {
        return ModBlocks.CHISELED_HALLOWED_MARBLE.get().defaultBlockState();
    }

    private static BlockState gilded() {
        return ModBlocks.GILDED_HALLOWED_MARBLE.get().defaultBlockState();
    }

    private static BlockState radiant() {
        return ModBlocks.RADIANT_CRYSTAL.get().defaultBlockState();
    }

    private static BlockState glass() {
        return Blocks.YELLOW_STAINED_GLASS.defaultBlockState();
    }

    private static BlockState slab() {
        return ModBlocks.HALLOWED_MARBLE_BRICK_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
    }

    private static BlockState stairs(Direction facing) {
        return ModBlocks.HALLOWED_MARBLE_BRICK_STAIRS.get().defaultBlockState().setValue(StairBlock.FACING, facing);
    }
}
