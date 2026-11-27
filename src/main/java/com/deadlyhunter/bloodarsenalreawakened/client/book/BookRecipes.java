package com.deadlyhunter.bloodarsenalreawakened.client.book;

import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import wayoftime.bloodmagic.recipe.RecipeAlchemyArray;
import wayoftime.bloodmagic.recipe.RecipeBloodAltar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class BookRecipes {
    public enum Kind {
        ALTAR,
        ARRAY,
        CRAFTING
    }

    public record View(Kind kind, List<Ingredient> inputs, int gridWidth, ItemStack output, int tier, int lp) {}

    private BookRecipes() {}

    public static List<View> producing(Item item) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return List.of();
        RegistryAccess access = mc.level.registryAccess();

        List<View> views = new ArrayList<>();
        for (Recipe<?> recipe : mc.level.getRecipeManager().getRecipes()) {
            View view = toView(recipe, access);
            if (view != null && view.output().is(item)) views.add(view);
        }
        views.sort(Comparator.comparing(View::kind));
        return views;
    }

    private static View toView(Recipe<?> recipe, RegistryAccess access) {
        if (recipe instanceof RecipeBloodAltar altar) {
            return new View(Kind.ALTAR, List.of(altar.getInput()), 1, altar.getOutput(),
                    altar.getMinimumTier() + 1, altar.getSyphon());
        }
        if (recipe instanceof RecipeAlchemyArray array) {
            return new View(Kind.ARRAY, List.of(array.getBaseInput(), array.getAddedInput()), 2,
                    array.getOutput(), 0, 0);
        }
        if (recipe instanceof CraftingRecipe crafting) {
            int width = crafting instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            return new View(Kind.CRAFTING, List.copyOf(crafting.getIngredients()), width,
                    crafting.getResultItem(access), 0, 0);
        }
        return null;
    }

    public static List<View> using(Item item) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return List.of();
        ItemStack probe = new ItemStack(item);
        RegistryAccess access = mc.level.registryAccess();
        List<View> views = new ArrayList<>();
        for (Recipe<?> recipe : mc.level.getRecipeManager().getRecipes()) {
            View view = toView(recipe, access);
            if (view != null && view.inputs().stream().anyMatch(i -> i.test(probe))) views.add(view);
        }
        views.sort(Comparator.comparing(View::kind));
        return views;
    }

    public static List<GroundRitualRecipe> rituals(String ritual) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return List.of();
        return RitualRecipes.forRitual(mc.level, ritual);
    }

    public static List<GroundRitualRecipe> ritualsProducing(Item item) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return List.of();
        List<GroundRitualRecipe> out = new ArrayList<>();
        for (GroundRitualRecipe recipe : RitualRecipes.all(mc.level)) {
            if (recipe.result().is(item)) out.add(recipe);
        }
        return out;
    }

    public static ItemStack cycle(Ingredient ingredient, long tick) {
        ItemStack[] options = ingredient.getItems();
        if (options.length == 0) return ItemStack.EMPTY;
        return options[(int) ((tick / 20L) % options.length)];
    }
}
