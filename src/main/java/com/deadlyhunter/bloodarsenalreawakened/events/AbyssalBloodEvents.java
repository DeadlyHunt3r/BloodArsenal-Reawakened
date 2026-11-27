package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BloodClotEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModFluids;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AbyssalBloodEvents {
    private AbyssalBloodEvents() {}

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || entity.tickCount % 20 != 0) return;
        if (entity instanceof BloodClotEntity) return;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        if (!entity.isInFluidType(ModFluids.ABYSSAL_BLOOD_TYPE.get())) return;

        entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 1, false, true));
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true));
    }
}
