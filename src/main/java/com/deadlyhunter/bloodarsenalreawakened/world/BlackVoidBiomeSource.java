package com.deadlyhunter.bloodarsenalreawakened.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.stream.Stream;

public class BlackVoidBiomeSource extends BiomeSource {
    public static final Codec<BlackVoidBiomeSource> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Biome.CODEC.fieldOf("blood_sea").forGetter(s -> s.bloodSea),
            Biome.CODEC.fieldOf("ashen_wastes").forGetter(s -> s.ashenWastes),
            Biome.CODEC.fieldOf("bone_fields").forGetter(s -> s.boneFields),
            Biome.CODEC.fieldOf("vein_thicket").forGetter(s -> s.veinThicket)
    ).apply(inst, BlackVoidBiomeSource::new));

    private final Holder<Biome> bloodSea;
    private final Holder<Biome> ashenWastes;
    private final Holder<Biome> boneFields;
    private final Holder<Biome> veinThicket;

    public BlackVoidBiomeSource(Holder<Biome> bloodSea, Holder<Biome> ashenWastes,
                                Holder<Biome> boneFields, Holder<Biome> veinThicket) {
        this.bloodSea = bloodSea;
        this.ashenWastes = ashenWastes;
        this.boneFields = boneFields;
        this.veinThicket = veinThicket;
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(bloodSea, ashenWastes, boneFields, veinThicket);
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        BlackVoidNoise.Region region = BlackVoidNoise.column(
                QuartPos.toBlock(x) + 2, QuartPos.toBlock(z) + 2, BlackVoidNoise.seed()).region();
        return switch (region) {
            case BLOOD_SEA -> bloodSea;
            case ASHEN_WASTES -> ashenWastes;
            case BONE_FIELDS -> boneFields;
            case VEIN_THICKET -> veinThicket;
        };
    }
}
