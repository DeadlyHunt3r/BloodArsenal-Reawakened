package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.effect.LightWardEffect;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LightChoirEvents {
    private LightChoirEvents() {}

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0.0F || !entity.hasEffect(ModEffects.LIGHT_WARD.get())) return;
        entity.removeEffect(ModEffects.LIGHT_WARD.get());
        event.setAmount(LightWardEffect.shatter(entity, event.getAmount()));
    }
}
