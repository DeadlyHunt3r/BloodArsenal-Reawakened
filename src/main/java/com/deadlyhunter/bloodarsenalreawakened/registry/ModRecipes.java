package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, BARMain.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, BARMain.MOD_ID);

    public static final RegistryObject<RecipeType<GroundRitualRecipe>> GROUND_RITUAL =
            TYPES.register("ground_ritual", () -> RecipeType.simple(BARMain.id("ground_ritual")));

    public static final RegistryObject<RecipeSerializer<GroundRitualRecipe>> GROUND_RITUAL_SERIALIZER =
            SERIALIZERS.register("ground_ritual", GroundRitualRecipe.Serializer::new);

    private ModRecipes() {}
}
