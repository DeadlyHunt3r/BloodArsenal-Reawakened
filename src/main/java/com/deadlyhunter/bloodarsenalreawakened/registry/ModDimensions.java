package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class ModDimensions {
    public static final ResourceKey<Level> BLACK_VOID =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(BARMain.MOD_ID, "black_void"));
    public static final ResourceKey<Level> WHITE_DAY =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(BARMain.MOD_ID, "white_day"));

    private ModDimensions() {}
}
