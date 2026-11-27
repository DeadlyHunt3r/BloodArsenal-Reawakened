package com.deadlyhunter.bloodarsenalreawakened.recipe;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class GroundRitualRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final String ritual;
    private final Ingredient catalyst;
    private final List<CountedIngredient> offerings;
    private final ItemStack result;

    public GroundRitualRecipe(ResourceLocation id, String ritual, Ingredient catalyst,
                              List<CountedIngredient> offerings, ItemStack result) {
        this.id = id;
        this.ritual = ritual;
        this.catalyst = catalyst;
        this.offerings = List.copyOf(offerings);
        this.result = result;
    }

    public String ritual() {
        return ritual;
    }

    public Ingredient catalyst() {
        return catalyst;
    }

    public boolean hasCatalyst() {
        return !catalyst.isEmpty();
    }

    public List<CountedIngredient> offerings() {
        return offerings;
    }

    public ItemStack result() {
        return result.copy();
    }

    public int totalOfferings() {
        return offerings.stream().mapToInt(CountedIngredient::count).sum();
    }

    @Override
    public boolean matches(Container container, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        if (hasCatalyst()) list.add(catalyst);
        offerings.forEach(o -> list.add(o.ingredient()));
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.GROUND_RITUAL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.GROUND_RITUAL.get();
    }

    public static class Serializer implements RecipeSerializer<GroundRitualRecipe> {
        @Override
        public GroundRitualRecipe fromJson(ResourceLocation id, JsonObject json) {
            String ritual = GsonHelper.getAsString(json, "ritual");
            Ingredient catalyst = json.has("catalyst")
                    ? Ingredient.fromJson(json.get("catalyst"), false)
                    : Ingredient.EMPTY;
            List<CountedIngredient> offerings = new ArrayList<>();
            JsonArray array = GsonHelper.getAsJsonArray(json, "offerings");
            for (int i = 0; i < array.size(); i++) {
                offerings.add(CountedIngredient.fromJson(GsonHelper.convertToJsonObject(array.get(i), "offering")));
            }
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            return new GroundRitualRecipe(id, ritual, catalyst, offerings, result);
        }

        @Override
        public GroundRitualRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            String ritual = buf.readUtf();
            Ingredient catalyst = Ingredient.fromNetwork(buf);
            int size = buf.readVarInt();
            List<CountedIngredient> offerings = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                offerings.add(CountedIngredient.fromNetwork(buf));
            }
            ItemStack result = buf.readItem();
            return new GroundRitualRecipe(id, ritual, catalyst, offerings, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, GroundRitualRecipe recipe) {
            buf.writeUtf(recipe.ritual);
            recipe.catalyst.toNetwork(buf);
            buf.writeVarInt(recipe.offerings.size());
            recipe.offerings.forEach(o -> o.toNetwork(buf));
            buf.writeItem(recipe.result);
        }
    }
}
