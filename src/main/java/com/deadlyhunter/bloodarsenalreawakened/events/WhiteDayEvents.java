package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.gear.BloodTranscendenceArmorItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.DivinitySigilItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WhiteDayEvents {
    private static final String WARNED = BARMain.MOD_ID + ":light_warned";

    private WhiteDayEvents() {}

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || entity.tickCount % 10 != 0) return;
        if (!entity.isInFluidType(ModFluids.LIQUID_LIGHT_TYPE.get())) return;

        entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 1, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false));
        entity.clearFire();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (!(player.level() instanceof ServerLevel level) || player.tickCount % 40 != 0) return;
        if (level.dimension() != ModDimensions.WHITE_DAY || !Config.WHITE_DAY_BURNS_BLOOD_ARMOR.get()) return;
        if (player.isCreative() || player.isSpectator()) return;

        int pieces = BloodTranscendenceArmorItem.countEquipped(player);
        if (pieces == 0 || DivinitySigilItem.isActiveOn(player)) return;
        if (!level.canSeeSky(player.blockPosition().above())) return;

        float damage = (float) (Config.WHITE_DAY_BURN_PER_PIECE.get() * pieces);
        if (damage <= 0.0F) return;
        player.hurt(player.damageSources().magic(), damage);
        level.sendParticles(ParticleTypes.WHITE_ASH, player.getX(), player.getY() + 1.0D, player.getZ(), 20, 0.3D, 0.6D, 0.3D, 0.02D);
        level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.2D, player.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.01D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.4F);

        if (!player.getPersistentData().getBoolean(WARNED)) {
            player.getPersistentData().putBoolean(WARNED, true);
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".light_burns_blood")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), false);
        }
    }
}
