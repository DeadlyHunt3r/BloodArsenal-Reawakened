package com.deadlyhunter.bloodarsenalreawakened.world.structure;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModStructures;
import com.deadlyhunter.bloodarsenalreawakened.world.SeraphArena;
import com.deadlyhunter.bloodarsenalreawakened.world.WhiteDayNoise;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Locale;
import java.util.Optional;

public class WhiteDayStructure extends Structure {
    public enum Variant implements StringRepresentable {
        CHOIR_RUINS(15, 9, 21, 2, 4),
        HALO_GATE(15, 18, 5, 2, 8),
        ANGEL_GRAVEYARD(17, 6, 17, 2, 4),
        SUN_SPIRE(9, 46, 9, 3, 7),
        RELIQUARY(13, 14, 13, 10, 5),
        SERAPH_ARENA(41, 66, 41, 52, 999);

        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);

        public final int width;
        public final int height;
        public final int depth;
        public final int below;
        public final int maxSlope;

        Variant(int width, int height, int depth, int below, int maxSlope) {
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.below = below;
            this.maxSlope = maxSlope;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final Codec<WhiteDayStructure> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            settingsCodec(inst),
            Variant.CODEC.fieldOf("variant").forGetter(s -> s.variant)
    ).apply(inst, WhiteDayStructure::new));

    private final Variant variant;

    public WhiteDayStructure(StructureSettings settings, Variant variant) {
        super(settings);
        this.variant = variant;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        long seed = WhiteDayNoise.seed();

        WhiteDayNoise.Column center = WhiteDayNoise.column(x, z, seed);
        if (!center.island() || center.region() == WhiteDayNoise.Region.LIGHT_SEA) return Optional.empty();

        if (variant == Variant.SERAPH_ARENA) {
            BlockPos arena = new BlockPos(x, SeraphArena.FLOOR_Y + 1, z);
            return Optional.of(new GenerationStub(arena,
                    builder -> builder.addPiece(new WhiteDayPiece(variant, arena, Direction.NORTH))));
        }

        int half = Math.max(variant.width, variant.depth) / 2 + 1;
        int min = center.top();
        int max = center.top();
        for (int dx = -half; dx <= half; dx += half) {
            for (int dz = -half; dz <= half; dz += half) {
                WhiteDayNoise.Column c = WhiteDayNoise.column(x + dx, z + dz, seed);
                if (!c.island() || c.top() - c.bottom() < 4) return Optional.empty();
                min = Math.min(min, c.top());
                max = Math.max(max, c.top());
            }
        }
        if (max - min > variant.maxSlope) return Optional.empty();

        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());
        BlockPos ground = new BlockPos(x, center.top() + 1, z);
        return Optional.of(new GenerationStub(ground,
                builder -> builder.addPiece(new WhiteDayPiece(variant, ground, facing))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.WHITE_DAY_STRUCTURE.get();
    }
}
