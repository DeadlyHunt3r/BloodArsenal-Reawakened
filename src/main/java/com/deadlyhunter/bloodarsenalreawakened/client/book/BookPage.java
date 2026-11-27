package com.deadlyhunter.bloodarsenalreawakened.client.book;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public final class BookPage {
    @Nullable
    private final String title;
    private final String body;
    private final List<ItemStack> items;
    @Nullable
    private final BookRecipes.View recipe;
    @Nullable
    private String unlock;
    @Nullable
    private BookModel model;

    private BookPage(@Nullable String title, String body, List<ItemStack> items, @Nullable BookRecipes.View recipe) {
        this.title = title;
        this.body = body;
        this.items = items;
        this.recipe = recipe;
    }

    public static BookPage text(String body) {
        return new BookPage(null, body, Collections.emptyList(), null);
    }

    public static BookPage titled(String title, String body) {
        return new BookPage(title, body, Collections.emptyList(), null);
    }

    public static BookPage offering(String title, String body, ItemStack... items) {
        return new BookPage(title, body, List.of(items), null);
    }

    public static BookPage recipe(String title, String body, BookRecipes.View recipe) {
        return new BookPage(title, body, Collections.emptyList(), recipe);
    }

    @Nullable
    public String title() {
        return title;
    }

    public String body() {
        return body;
    }

    public List<ItemStack> items() {
        return items;
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }

    @Nullable
    public BookRecipes.View recipe() {
        return recipe;
    }

    public BookPage locked(String key) {
        this.unlock = key;
        return this;
    }

    public BookPage model(BookModel model) {
        this.model = model;
        return this;
    }

    @Nullable
    public String unlock() {
        return unlock;
    }

    @Nullable
    public BookModel model() {
        return model;
    }
}
