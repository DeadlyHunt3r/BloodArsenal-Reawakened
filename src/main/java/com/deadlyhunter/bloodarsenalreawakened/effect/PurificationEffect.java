package com.deadlyhunter.bloodarsenalreawakened.effect;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

public class PurificationEffect extends MobEffect {
    public static final int MAX_STACKS = 3;
    private static final int DURATION = 200;
    private static final DustParticleOptions SPARK = new DustParticleOptions(new Vector3f(1.0F, 0.85F, 0.35F), 0.8F);

    public PurificationEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFD966);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 5 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        level.sendParticles(SPARK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6D, entity.getZ(),
                1 + amplifier * 2, entity.getBbWidth() * 0.4D, entity.getBbHeight() * 0.3D, entity.getBbWidth() * 0.4D, 0.0D);
    }

    public static void mark(LivingEntity target, Entity source) {
        if (!(target.level() instanceof ServerLevel level)) return;
        MobEffectInstance current = target.getEffect(ModEffects.PURIFICATION.get());
        int stacks = current == null ? 1 : current.getAmplifier() + 2;
        if (stacks < MAX_STACKS) {
            target.addEffect(new MobEffectInstance(ModEffects.PURIFICATION.get(), DURATION, stacks - 1), source);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.2F, 0.6F + stacks * 0.3F);
            return;
        }
        target.removeEffect(ModEffects.PURIFICATION.get());
        if (target instanceof ServerPlayer player && Config.PURIFICATION_LP.get() > 0) {
            SoulNetwork network = NetworkHelper.getSoulNetwork(player);
            network.syphon(SoulTicket.item(player.getMainHandItem(), Config.PURIFICATION_LP.get()), true);
        }
        float damage = Config.PURIFICATION_DAMAGE.get().floatValue();
        if (damage > 0.0F) {
            target.invulnerableTime = 0;
            target.hurt(level.damageSources().indirectMagic(source, source), damage);
        }
        double y = target.getY() + target.getBbHeight() * 0.5D;
        level.sendParticles(ParticleTypes.FLASH, target.getX(), y, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, target.getX(), y, target.getZ(), 40, 0.2D, 0.4D, 0.2D, 0.25D);
        level.sendParticles(SPARK, target.getX(), y, target.getZ(), 30, 0.6D, 0.8D, 0.6D, 0.0D);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 1.5F, 1.4F);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
    }
}
