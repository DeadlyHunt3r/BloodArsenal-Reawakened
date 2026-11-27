package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidBiomeSource;
import com.deadlyhunter.bloodarsenalreawakened.world.CelestialChunkGenerator;
import com.deadlyhunter.bloodarsenalreawakened.world.InfernalChunkGenerator;
import com.deadlyhunter.bloodarsenalreawakened.world.WhiteDayBiomeSource;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModChunkGenerators {
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> REGISTER =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, BARMain.MOD_ID);

    public static final RegistryObject<Codec<? extends ChunkGenerator>> INFERNAL =
            REGISTER.register("infernal", () -> InfernalChunkGenerator.CODEC);

    public static final RegistryObject<Codec<? extends ChunkGenerator>> CELESTIAL =
            REGISTER.register("celestial", () -> CelestialChunkGenerator.CODEC);

    public static final DeferredRegister<Codec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, BARMain.MOD_ID);

    public static final RegistryObject<Codec<? extends BiomeSource>> BLACK_VOID_BIOMES =
            BIOME_SOURCES.register("black_void", () -> BlackVoidBiomeSource.CODEC);

    public static final RegistryObject<Codec<? extends BiomeSource>> WHITE_DAY_BIOMES =
            BIOME_SOURCES.register("white_day", () -> WhiteDayBiomeSource.CODEC);

    private ModChunkGenerators() {}
}
