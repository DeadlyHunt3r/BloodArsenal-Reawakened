package com.deadlyhunter.bloodarsenalreawakened.effect;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

public class BleedingEffect extends MobEffect {
    private static final DustParticleOptions DRIP = new DustParticleOptions(new Vector3f(0.6F, 0.0F, 0.03F), 1.0F);

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x8A0303);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        entity.invulnerableTime = 0;
        entity.hurt(level.damageSources().magic(), amplifier + 1.0F);
        level.sendParticles(DRIP, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6D, entity.getZ(),
                4 + amplifier * 3, entity.getBbWidth() * 0.3D, entity.getBbHeight() * 0.25D, entity.getBbWidth() * 0.3D, 0.0D);
    }
}
