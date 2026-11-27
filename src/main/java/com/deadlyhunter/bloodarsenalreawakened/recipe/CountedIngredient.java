package com.deadlyhunter.bloodarsenalreawakened.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public record CountedIngredient(Ingredient ingredient, int count) {
    public static CountedIngredient fromJson(JsonObject json) {
        int count = GsonHelper.getAsInt(json, "count", 1);
        if (count < 1) throw new JsonSyntaxException("Offering count must be at least 1");
        return new CountedIngredient(Ingredient.fromJson(json, false), count);
    }

    public static CountedIngredient fromNetwork(FriendlyByteBuf buf) {
        Ingredient ingredient = Ingredient.fromNetwork(buf);
        return new CountedIngredient(ingredient, buf.readVarInt());
    }

    public void toNetwork(FriendlyByteBuf buf) {
        ingredient.toNetwork(buf);
        buf.writeVarInt(count);
    }

    public ItemStack display() {
        ItemStack[] options = ingredient.getItems();
        if (options.length == 0) return ItemStack.EMPTY;
        ItemStack shown = options[0].copy();
        shown.setCount(count);
        return shown;
    }
}
