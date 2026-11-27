package com.deadlyhunter.bloodarsenalreawakened.client.book;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

public final class BookEntry {
    private final String name;
    private final ItemStack icon;
    private final List<BookPage> pages;
    @Nullable
    private String unlock;

    public BookEntry(String name, ItemStack icon, BookPage... pages) {
        this.name = name;
        this.icon = icon;
        this.pages = List.of(pages);
    }

    public BookEntry(String name, ItemStack icon, List<BookPage> pages) {
        this.name = name;
        this.icon = icon;
        this.pages = List.copyOf(pages);
    }

    public String name() {
        return name;
    }

    public ItemStack icon() {
        return icon;
    }

    public List<BookPage> pages() {
        return pages;
    }

    public BookEntry locked(String key) {
        this.unlock = key;
        return this;
    }

    @Nullable
    public String unlock() {
        return unlock;
    }
}
