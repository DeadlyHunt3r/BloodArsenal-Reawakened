package com.deadlyhunter.bloodarsenalreawakened.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.stream.Stream;

public class WhiteDayBiomeSource extends BiomeSource {
    public static final Codec<WhiteDayBiomeSource> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Biome.CODEC.fieldOf("light_sea").forGetter(s -> s.lightSea),
            Biome.CODEC.fieldOf("hallowed_highlands").forGetter(s -> s.highlands),
            Biome.CODEC.fieldOf("feather_fields").forGetter(s -> s.featherFields),
            Biome.CODEC.fieldOf("crystal_groves").forGetter(s -> s.crystalGroves)
    ).apply(inst, WhiteDayBiomeSource::new));

    private final Holder<Biome> lightSea;
    private final Holder<Biome> highlands;
    private final Holder<Biome> featherFields;
    private final Holder<Biome> crystalGroves;

    public WhiteDayBiomeSource(Holder<Biome> lightSea, Holder<Biome> highlands,
                               Holder<Biome> featherFields, Holder<Biome> crystalGroves) {
        this.lightSea = lightSea;
        this.highlands = highlands;
        this.featherFields = featherFields;
        this.crystalGroves = crystalGroves;
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(lightSea, highlands, featherFields, crystalGroves);
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        WhiteDayNoise.Region region = WhiteDayNoise.column(
                QuartPos.toBlock(x) + 2, QuartPos.toBlock(z) + 2, WhiteDayNoise.seed()).region();
        return switch (region) {
            case LIGHT_SEA -> lightSea;
            case HALLOWED_HIGHLANDS -> highlands;
            case FEATHER_FIELDS -> featherFields;
            case CRYSTAL_GROVES -> crystalGroves;
        };
    }
}
