package com.deadlyhunter.bloodarsenalreawakened.client.book;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class GuideDiscoveries {
    private static final Set<String> KNOWN = new HashSet<>();

    private GuideDiscoveries() {}

    public static void add(Collection<String> keys, boolean fresh) {
        boolean changed = KNOWN.addAll(keys);
        if (!fresh || !changed) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !matters(keys)) return;
        mc.player.displayClientMessage(Component.literal("The tome remembers...").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
        mc.player.playSound(SoundEvents.WARDEN_HEARTBEAT, 0.6F, 0.8F);
    }

    private static boolean matters(Collection<String> keys) {
        for (BookCategory category : BloodGuide.categories()) {
            for (BookEntry entry : category.entries()) {
                if (entry.unlock() != null && keys.contains(entry.unlock())) return true;
                for (BookPage page : entry.pages()) if (page.unlock() != null && keys.contains(page.unlock())) return true;
            }
        }
        return false;
    }

    public static void clear() {
        KNOWN.clear();
    }

    public static boolean known(@Nullable String key) {
        if (key == null) return true;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.isCreative()) return true;
        for (String part : key.split("\\|")) if (KNOWN.contains(part)) return true;
        return false;
    }
}
