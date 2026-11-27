package com.deadlyhunter.bloodarsenalreawakened.world.structure;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModStructures;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class SleeperCryptStructure extends Structure {
    public static final int FLOOR_Y = -46;
    public static final Codec<SleeperCryptStructure> CODEC = simpleCodec(SleeperCryptStructure::new);

    public SleeperCryptStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        BlockPos center = new BlockPos(chunk.getMiddleBlockX(), FLOOR_Y, chunk.getMiddleBlockZ());
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new SleeperCryptPiece(center, context.random().nextLong()))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SLEEPER_CRYPT.get();
    }
}
