package com.deadlyhunter.bloodarsenalreawakened.client.book;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public record BookModel(@Nullable ResourceLocation entity, ItemStack item, boolean armour, float scale) {
    public static BookModel entity(ResourceLocation id, float scale) {
        return new BookModel(id, ItemStack.EMPTY, false, scale);
    }

    public static BookModel item(ItemStack stack) {
        return new BookModel(null, stack, false, 1.0F);
    }

    public static BookModel armourSet() {
        return new BookModel(null, ItemStack.EMPTY, true, 1.0F);
    }
}
