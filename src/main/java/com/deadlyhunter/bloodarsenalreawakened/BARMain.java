package com.deadlyhunter.bloodarsenalreawakened;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.loot.ModLootModifiers;
import com.deadlyhunter.bloodarsenalreawakened.network.ModNetwork;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModChunkGenerators;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModCreativeTabs;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModFluids;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModRecipes;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModStructures;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BARMain.MOD_ID)
public class BARMain {
    public static final String MOD_ID = "blood_arsenal_reawakened";

    public static final Logger LOGGER = LoggerFactory.getLogger("BloodArsenalReawakened");

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public BARMain() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModNetwork.register();

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.REGISTER.register(modBus);
        ModBlocks.REGISTER.register(modBus);
        ModFluids.TYPES.register(modBus);
        ModFluids.FLUIDS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModCreativeTabs.REGISTER.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModLootModifiers.REGISTER.register(modBus);
        ModChunkGenerators.REGISTER.register(modBus);
        ModChunkGenerators.BIOME_SOURCES.register(modBus);
        ModRecipes.TYPES.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModStructures.TYPES.register(modBus);
        ModStructures.PIECES.register(modBus);
    }
}
