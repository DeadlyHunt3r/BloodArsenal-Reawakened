package com.deadlyhunter.bloodarsenalreawakened.client.book;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class BookCategory {
    private final String name;
    private final String blurb;
    private final ItemStack icon;
    private final List<BookEntry> entries;

    public BookCategory(String name, String blurb, ItemStack icon, BookEntry... entries) {
        this.name = name;
        this.blurb = blurb;
        this.icon = icon;
        this.entries = List.of(entries);
    }

    public String name() {
        return name;
    }

    public String blurb() {
        return blurb;
    }

    public ItemStack icon() {
        return icon;
    }

    public List<BookEntry> entries() {
        return entries;
    }
}
