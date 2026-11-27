package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BloodShieldTotemEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLethalDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        float effective = event.getAmount() - player.getAbsorptionAmount();
        if (effective < player.getHealth()) return;

        Slot slot = findTotem(player);
        if (slot == null) return;

        event.setCanceled(true);

        player.setHealth(1.0F);
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 800, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        player.setRemainingFireTicks(0);

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            ((ServerLevel) serverPlayer.level()).broadcastEntityEvent(serverPlayer, (byte) 35);
        }

        slot.list().set(slot.index(), new ItemStack(ModItems.USED_TOTEM_OF_BLOOD_SHIELDING.get()));
        player.getInventory().setChanged();
    }

    private record Slot(List<ItemStack> list, int index) {}

    private static Slot findTotem(Player player) {
        Inventory inventory = player.getInventory();
        Slot found = findIn(inventory.offhand);
        if (found != null) return found;
        found = findIn(inventory.armor);
        if (found != null) return found;
        return findIn(inventory.items);
    }

    private static Slot findIn(List<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).is(ModItems.TOTEM_OF_BLOOD_SHIELDING.get())) {
                return new Slot(list, i);
            }
        }
        return null;
    }

    private BloodShieldTotemEvents() {}
}
