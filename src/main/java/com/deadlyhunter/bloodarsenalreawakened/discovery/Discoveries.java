package com.deadlyhunter.bloodarsenalreawakened.discovery;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.network.DiscoveryPacket;
import com.deadlyhunter.bloodarsenalreawakened.network.ModNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Discoveries {
    private static final String KEY = BARMain.MOD_ID + ":discoveries";
    private static final double SIGHT = 24.0D;

    private Discoveries() {}

    public static String entity(ResourceLocation id) {
        return "entity:" + id;
    }

    public static String item(ResourceLocation id) {
        return "item:" + id;
    }

    public static String dimension(ResourceLocation id) {
        return "dim:" + id;
    }

    private static ListTag list(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return persisted.getList(KEY, Tag.TAG_STRING);
    }

    public static Set<String> known(Player player) {
        Set<String> out = new LinkedHashSet<>();
        for (Tag tag : list(player)) out.add(tag.getAsString());
        return out;
    }

    private static void add(Set<String> known, List<String> fresh, String key) {
        if (known.add(key)) fresh.add(key);
    }

    private static boolean ours(ResourceLocation id) {
        return id != null && BARMain.MOD_ID.equals(id.getNamespace());
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        Set<String> known = known(player);
        List<String> fresh = new ArrayList<>();
        ResourceLocation dim = player.level().dimension().location();
        if (ours(dim)) add(known, fresh, dimension(dim));
        for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(SIGHT))) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
            if (ours(id) && e.isAlive()) add(known, fresh, entity(id));
        }
        if (player.tickCount % 40 == 0) {
            for (ItemStack stack : player.getInventory().items) {
                if (stack.isEmpty()) continue;
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (ours(id)) add(known, fresh, item(id));
            }
        }
        if (fresh.isEmpty()) return;
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        ListTag tags = persisted.getList(KEY, Tag.TAG_STRING);
        for (String key : fresh) tags.add(StringTag.valueOf(key));
        persisted.put(KEY, tags);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        ModNetwork.sendDiscoveries(player, new DiscoveryPacket(fresh, true));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.sendDiscoveries(player, new DiscoveryPacket(new ArrayList<>(known(player)), false));
        }
    }
}
