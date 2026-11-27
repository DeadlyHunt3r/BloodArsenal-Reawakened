package com.deadlyhunter.bloodarsenalreawakened.util;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class EffectRefresh {
    private static final int REFRESH_MARGIN = 20;

    private EffectRefresh() {}

    public static void apply(LivingEntity entity, MobEffect effect, int duration, int amplifier,
                             boolean ambient, boolean visible, boolean showIcon) {
        MobEffectInstance current = entity.getEffect(effect);
        if (current != null) {
            if (current.getAmplifier() > amplifier) return;
            if (current.getAmplifier() == amplifier && current.getDuration() >= duration - REFRESH_MARGIN) return;
        }
        entity.addEffect(new MobEffectInstance(effect, duration, amplifier, ambient, visible, showIcon));
    }
}
