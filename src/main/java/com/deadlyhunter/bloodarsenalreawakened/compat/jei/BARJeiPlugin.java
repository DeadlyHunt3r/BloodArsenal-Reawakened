package com.deadlyhunter.bloodarsenalreawakened.compat.jei;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class BARJeiPlugin implements IModPlugin {
    public static final RecipeType<GroundRitualRecipe> GROUND_RITUAL =
            RecipeType.create(BARMain.MOD_ID, "ground_ritual", GroundRitualRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return BARMain.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new GroundRitualCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) return;
        registration.addRecipes(GROUND_RITUAL, RitualRecipes.all(Minecraft.getInstance().level));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.SOUL_ANCHOR.get()), GROUND_RITUAL);
        registration.addRecipeCatalyst(new ItemStack(ModItems.BLOOD_GUIDE_BOOK.get()), GROUND_RITUAL);
    }
}
