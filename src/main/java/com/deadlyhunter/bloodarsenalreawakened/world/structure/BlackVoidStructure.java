package com.deadlyhunter.bloodarsenalreawakened.world.structure;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModStructures;
import com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise;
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

public class BlackVoidStructure extends Structure {
    public enum Variant implements StringRepresentable {
        SANGUINE_SHRINE(11, 10, 11, 3, false, 5),
        DROWNED_CHAPEL(9, 22, 15, 2, true, 99),
        THRALL_CAMP(15, 6, 15, 2, false, 5),
        BLACK_SPIRE(9, 42, 9, 3, false, 7),
        OSSUARY_PIT(13, 20, 13, 16, false, 6),
        VEIN_HEART(13, 14, 13, 2, false, 8),
        BLOOD_ALTAR_ARENA(41, 30, 41, 12, true, 999);

        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);

        public final int width;
        public final int height;
        public final int depth;
        public final int below;
        public final boolean underBlood;
        public final int maxSlope;

        Variant(int width, int height, int depth, int below, boolean underBlood, int maxSlope) {
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.below = below;
            this.underBlood = underBlood;
            this.maxSlope = maxSlope;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final Codec<BlackVoidStructure> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            settingsCodec(inst),
            Variant.CODEC.fieldOf("variant").forGetter(s -> s.variant)
    ).apply(inst, BlackVoidStructure::new));

    private final Variant variant;

    public BlackVoidStructure(StructureSettings settings, Variant variant) {
        super(settings);
        this.variant = variant;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        long seed = BlackVoidNoise.seed();

        BlackVoidNoise.Column center = BlackVoidNoise.column(x, z, seed);
        boolean inSea = center.region() == BlackVoidNoise.Region.BLOOD_SEA;
        if (variant.underBlood != inSea) return Optional.empty();
        boolean arena = variant == Variant.BLOOD_ALTAR_ARENA;
        if (variant.underBlood && center.height() > BlackVoidNoise.SEA_LEVEL - (arena ? 3 : 7)) return Optional.empty();
        if (!variant.underBlood && center.height() <= BlackVoidNoise.SEA_LEVEL + 1) return Optional.empty();

        int half = Math.max(variant.width, variant.depth) / 2;
        int min = center.height();
        int max = center.height();
        for (int dx = -half; dx <= half; dx += half) {
            for (int dz = -half; dz <= half; dz += half) {
                int h = BlackVoidNoise.column(x + dx, z + dz, seed).height();
                if (!variant.underBlood && h <= BlackVoidNoise.SEA_LEVEL) return Optional.empty();
                min = Math.min(min, h);
                max = Math.max(max, h);
            }
        }
        if (max - min > variant.maxSlope) return Optional.empty();

        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());
        BlockPos ground = new BlockPos(x, arena ? BlackVoidNoise.SEA_LEVEL + 2 : center.height() + 1, z);
        return Optional.of(new GenerationStub(ground,
                builder -> builder.addPiece(new BlackVoidPiece(variant, ground, facing))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.BLACK_VOID_STRUCTURE.get();
    }
}
