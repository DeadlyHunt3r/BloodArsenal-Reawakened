package com.deadlyhunter.bloodarsenalreawakened.client.book;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class GuideLocks {
    private GuideLocks() {}

    private static String entity(String... ids) {
        StringBuilder out = new StringBuilder();
        for (String id : ids) {
            if (out.length() > 0) out.append('|');
            out.append("entity:").append(BARMain.MOD_ID).append(':').append(id);
        }
        return out.toString();
    }

    private static String item(String... ids) {
        StringBuilder out = new StringBuilder();
        for (String id : ids) {
            if (out.length() > 0) out.append('|');
            out.append("item:").append(BARMain.MOD_ID).append(':').append(id);
        }
        return out.toString();
    }

    private static String dim(String id) {
        return "dim:" + BARMain.MOD_ID + ":" + id;
    }

    private static BookModel mob(String id, float scale) {
        return BookModel.entity(BARMain.id(id), scale);
    }

    public static void apply(List<BookCategory> categories) {
        model(categories, "Blood Transcendence", 0, BookModel.armourSet());
        model(categories, "Blood-Bound Executioner", 0, BookModel.item(new ItemStack(ModItems.BLOOD_BOUND_EXECUTIONER.get())));
        model(categories, "Sanguine Scythe", 0, BookModel.item(new ItemStack(ModItems.SANGUINE_SCYTHE.get())));

        lock(categories, "The Black Void", dim("black_void"), "Down there", "The four reaches", "What was left behind");
        page(categories, "Denizens of the Void", "Hollow Thralls", entity("hollow_thrall"), mob("hollow_thrall", 1.0F));
        page(categories, "Denizens of the Void", "Bone Wraiths", entity("bone_wraith"), mob("bone_wraith", 1.0F));
        page(categories, "Denizens of the Void", "Vein Stalkers", entity("vein_stalker"), mob("vein_stalker", 1.0F));
        page(categories, "Denizens of the Void", "Blood Clots and Wisps", entity("blood_clot", "sanguine_wisp"), mob("sanguine_wisp", 1.0F));
        entry(categories, "Gifts of the Void", item("hemorite_shard", "ichor_crystal"));
        model(categories, "The Risen Devil", 0, mob("risen_devil", 1.0F));
        lock(categories, "The Risen Devil", entity("risen_devil"), "Phase one - the rising", "Phase two - bound in blood",
                "Phase three - exsanguination", "The spoils");

        lock(categories, "The White Day", dim("white_day"), "Up there", "The four reaches", "Light against blood", "What was left behind");
        page(categories, "Denizens of the Light", "Gilded Statues", entity("gilded_statue"), mob("gilded_statue", 0.9F));
        page(categories, "Denizens of the Light", "Seraph Sentinels", entity("seraph_sentinel"), mob("seraph_sentinel", 0.85F));
        page(categories, "Denizens of the Light", "Lumen Wisps and Cherubs", entity("lumen_wisp", "cherub"), mob("lumen_wisp", 1.0F));
        page(categories, "Denizens of the Light", "Skyrays", entity("skyray"), mob("skyray", 1.0F));
        entry(categories, "Gifts of the Light", item("seraphite_shard", "aurelite_crystal"));
        model(categories, "The Fallen Seraph", 0, mob("fallen_angel", 1.0F));
        lock(categories, "The Fallen Seraph", entity("fallen_angel"), "Phase one - judgment from above", "Phase two - fallen",
                "Phase three - eclipse", "Do not look", "The spoils");

        page(categories, "The Eclipse", "The sun goes dark", entity("eclipse_seraph"), mob("eclipse_seraph", 0.7F));
        lock(categories, "The Eclipse", entity("eclipse_seraph"), "Hold the pillars", "Catch it");
        model(categories, "The Sleeper", 0, mob("sleeper", 1.0F));
        lock(categories, "The Sleeper", entity("sleeper"), "Its dreams", "Tear it out");
        lock(categories, "The Apotheosis", entity("unmade"), "The Unmade", "Blood, then light", "Two halves");
        page(categories, "The Apotheosis", "Whole", entity("unmade_final"), mob("unmade_final", 1.0F));

        entry(categories, "Dragon Claw", item("dragon_claw"));
        entry(categories, "Bleeding Dragon's Eye", item("bleeding_dragon"));
        entry(categories, "Essence of Decay", item("essence_of_decay"));
        entry(categories, "Boss Essences", item("essence_of_purity", "essence_of_torment"));
        entry(categories, "Resurrection Fruit", item("resurrection_fruit"));
    }

    private static BookEntry find(List<BookCategory> categories, String name) {
        for (BookCategory category : categories) {
            for (BookEntry entry : category.entries()) if (entry.name().equals(name)) return entry;
        }
        return null;
    }

    private static void entry(List<BookCategory> categories, String name, String key) {
        BookEntry entry = find(categories, name);
        if (entry != null) entry.locked(key);
    }

    private static void model(List<BookCategory> categories, String name, int index, BookModel model) {
        BookEntry entry = find(categories, name);
        if (entry != null && index < entry.pages().size()) entry.pages().get(index).model(model);
    }

    private static void lock(List<BookCategory> categories, String name, String key, String... titles) {
        BookEntry entry = find(categories, name);
        if (entry == null) return;
        for (BookPage page : entry.pages()) {
            for (String title : titles) if (title.equals(page.title())) page.locked(key);
        }
    }

    private static void page(List<BookCategory> categories, String name, String title, String key, BookModel model) {
        BookEntry entry = find(categories, name);
        if (entry == null) return;
        for (BookPage page : entry.pages()) {
            if (title.equals(page.title())) page.locked(key).model(model);
        }
    }
}
