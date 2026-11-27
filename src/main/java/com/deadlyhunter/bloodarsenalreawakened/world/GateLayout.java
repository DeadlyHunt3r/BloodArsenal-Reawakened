package com.deadlyhunter.bloodarsenalreawakened.world;

import com.deadlyhunter.bloodarsenalreawakened.block.LightPrismBlock;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class GateLayout {
    public static final int PRISM_DISTANCE = 4;

    private GateLayout() {}

    public static List<BlockPos> pitCells(BlockPos center) {
        List<BlockPos> cells = new ArrayList<>();
        int[][] order = {{-1, -1}, {1, 1}, {1, -1}, {-1, 1}, {0, -1}, {0, 1}, {-1, 0}, {1, 0}, {0, 0}};
        for (int[] o : order) cells.add(center.offset(o[0], 0, o[1]));
        return cells;
    }

    public static List<BlockPos> pillars(BlockPos center) {
        return List.of(center.offset(-2, 1, -2), center.offset(2, 1, -2), center.offset(2, 1, 2), center.offset(-2, 1, 2));
    }

    public static List<BlockPos> prisms(BlockPos center) {
        return List.of(center.north(PRISM_DISTANCE), center.east(PRISM_DISTANCE), center.south(PRISM_DISTANCE), center.west(PRISM_DISTANCE));
    }

    public static Direction prismFacing(int index) {
        return switch (index) {
            case 0 -> Direction.SOUTH;
            case 1 -> Direction.WEST;
            case 2 -> Direction.NORTH;
            default -> Direction.EAST;
        };
    }

    public static String wellProblem(Level level, BlockPos center) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                boolean inner = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                if (inner) {
                    if (!hollow(level, pos)) return "well_pit";
                    if (!solid(level, pos.below())) return "well_floor";
                } else if (!solid(level, pos)) {
                    return "well_rim";
                }
            }
        }
        return pillarsStand(level, center) ? null : "well_pillars";
    }

    public static boolean pillarsStand(Level level, BlockPos center) {
        for (BlockPos pos : pillars(center)) {
            if (!level.getBlockState(pos).is(ModBlocks.SACRIFICIAL_PILLAR.get())) return false;
        }
        return true;
    }

    public static boolean prismsPlaced(Level level, BlockPos center) {
        for (BlockPos pos : prisms(center)) {
            if (!level.getBlockState(pos).is(ModBlocks.LIGHT_PRISM.get())) return false;
        }
        return true;
    }

    public static boolean prismAligned(Level level, BlockPos center, int index) {
        BlockState state = level.getBlockState(prisms(center).get(index));
        return state.is(ModBlocks.LIGHT_PRISM.get()) && state.getValue(LightPrismBlock.FACING) == prismFacing(index);
    }

    public static boolean prismsAligned(Level level, BlockPos center) {
        for (int i = 0; i < 4; i++) {
            if (!prismAligned(level, center, i)) return false;
        }
        return true;
    }

    public static boolean prismLit(Level level, BlockPos center, int index) {
        BlockPos pos = prisms(center).get(index);
        return level.isDay() && !level.isRaining() && level.canSeeSky(pos.above());
    }

    public static String ladderProblem(Level level, BlockPos center) {
        if (!solid(level, center.below())) return "ladder_ground";
        return prismsPlaced(level, center) ? null : "ladder_prisms";
    }

    public static BlockPos findWellCenter(Level level, BlockPos near) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos c = near.offset(dx, 0, dz);
                if (wellProblem(level, c) == null) return c;
            }
        }
        return null;
    }

    public static BlockPos findLadderCenter(Level level, BlockPos near) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos c = near.offset(dx, 0, dz);
                if (ladderProblem(level, c) == null) return c;
            }
        }
        return null;
    }

    public static void buildWell(Level level, BlockPos center) {
        BlockState rim = ModBlocks.POLISHED_BLOODSTONE.get().defaultBlockState();
        BlockState bricks = ModBlocks.BLOODSTONE_BRICKS.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int y = 1; y <= 4; y++) level.setBlock(center.offset(dx, y, dz), Blocks.AIR.defaultBlockState(), 2);
                boolean inner = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                level.setBlock(center.offset(dx, 0, dz), inner ? ModBlocks.ABYSSAL_BLOOD.get().defaultBlockState() : edge ? bricks : rim, 3);
                support(level, center.offset(dx, -1, dz), bricks);
            }
        }
        for (BlockPos p : pillars(center)) level.setBlock(p, ModBlocks.SACRIFICIAL_PILLAR.get().defaultBlockState(), 3);
    }

    public static void buildLadder(Level level, BlockPos center) {
        BlockState floor = ModBlocks.POLISHED_HALLOWED_MARBLE.get().defaultBlockState();
        BlockState trim = ModBlocks.GILDED_HALLOWED_MARBLE.get().defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > 5.3D) continue;
                for (int y = 0; y <= 4; y++) level.setBlock(center.offset(dx, y, dz), Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(center.offset(dx, -1, dz), d > 4.4D || d < 1.0D ? trim : floor, 3);
                support(level, center.offset(dx, -2, dz), ModBlocks.HALLOWED_MARBLE.get().defaultBlockState());
            }
        }
        List<BlockPos> prisms = prisms(center);
        for (int i = 0; i < 4; i++) {
            level.setBlock(prisms.get(i), ModBlocks.LIGHT_PRISM.get().defaultBlockState().setValue(LightPrismBlock.FACING, prismFacing(i)), 3);
        }
    }

    private static void support(Level level, BlockPos top, BlockState state) {
        for (int i = 0; i < 6; i++) {
            BlockPos p = top.below(i);
            if (i > 0 && solid(level, p)) return;
            level.setBlock(p, state, 2);
        }
    }

    public static BlockPos standNear(Level level, BlockPos target) {
        for (int dy = 3; dy >= -4; dy--) {
            BlockPos feet = target.above(dy);
            if (solid(level, feet.below()) && level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                    && level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()) {
                return feet;
            }
        }
        return target;
    }

    private static boolean hollow(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(ModBlocks.ABYSSAL_BLOOD.get()) || state.canBeReplaced();
    }

    private static boolean solid(Level level, BlockPos pos) {
        return level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP);
    }
}
