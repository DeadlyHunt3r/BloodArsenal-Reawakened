package com.deadlyhunter.bloodarsenalreawakened.effect;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

public class LightWardEffect extends MobEffect {
    public static final float ABSORBED = 0.6F;
    private static final DustParticleOptions SHELL = new DustParticleOptions(new Vector3f(1.0F, 0.88F, 0.45F), 0.9F);

    public LightWardEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFE08A);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 4 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        double r = entity.getBbWidth() * 0.5D + 0.4D;
        double a = entity.tickCount * 0.35D;
        for (int i = 0; i < 3; i++) {
            double t = a + i * Math.PI * 2.0D / 3.0D;
            double y = entity.getY() + entity.getBbHeight() * (0.2D + 0.6D * ((entity.tickCount / 4 + i) % 5) / 4.0D);
            level.sendParticles(SHELL, entity.getX() + Math.cos(t) * r, y, entity.getZ() + Math.sin(t) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    public static float shatter(LivingEntity entity, float amount) {
        if (entity.level() instanceof ServerLevel level) {
            double y = entity.getY() + entity.getBbHeight() * 0.5D;
            level.sendParticles(ParticleTypes.END_ROD, entity.getX(), y, entity.getZ(), 20, entity.getBbWidth() * 0.5D, entity.getBbHeight() * 0.4D,
                    entity.getBbWidth() * 0.5D, 0.15D);
            level.sendParticles(SHELL, entity.getX(), y, entity.getZ(), 24, entity.getBbWidth() * 0.6D, entity.getBbHeight() * 0.5D, entity.getBbWidth() * 0.6D, 0.0D);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 1.5F);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 1.0F, 0.8F);
        }
        return amount * (1.0F - ABSORBED);
    }
}
