package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.DivinitySigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.SigilBaseItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DivinitySigilEvents {
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        ItemStack sigil = DivinitySigilItem.findActive(player);
        if (sigil == null) return;

        float amount = event.getAmount();
        if (amount > Config.DIVINITY_MAX_ABSORBED_PER_HIT.get()) {
            return;
        }

        SoulNetwork network = SigilBaseItem.network(sigil, player);
        long cost = (long) Math.ceil(amount * Config.DIVINITY_LP_PER_DAMAGE.get());
        int billed = (int) Math.min(cost, Integer.MAX_VALUE);

        if (network.getCurrentEssence() < billed) {
            DivinitySigilItem.burnOut(sigil, player);
            return;
        }

        if (billed > 0) {
            network.syphon(SoulTicket.item(sigil, billed));
        }
        event.setCanceled(true);
        showAbsorb(player);
        if (player instanceof ServerPlayer serverPlayer) DivinitySigilItem.charge(sigil, serverPlayer, amount);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
        if (!Config.DIVINITY_FEEDS_YOU.get()) return;

        Player player = event.player;
        if (!DivinitySigilItem.isActiveOn(player)) return;

        FoodData food = player.getFoodData();
        if (food.getFoodLevel() < 20) food.setFoodLevel(20);
        if (food.getSaturationLevel() < 20.0F) food.setSaturation(20.0F);
    }

    private static void showAbsorb(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (serverPlayer.tickCount % 4 != 0) return;
        ServerLevel level = serverPlayer.serverLevel();
        level.sendParticles(ParticleTypes.END_ROD, serverPlayer.getX(), serverPlayer.getY() + 1.0,
                serverPlayer.getZ(), 8, 0.4, 0.6, 0.4, 0.02);
        level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.35F, 2.0F);
    }

    private DivinitySigilEvents() {}
}
