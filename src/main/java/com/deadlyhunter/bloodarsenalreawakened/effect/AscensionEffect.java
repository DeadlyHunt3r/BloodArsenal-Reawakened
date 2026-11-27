package com.deadlyhunter.bloodarsenalreawakened.effect;

import com.deadlyhunter.bloodarsenalreawakened.util.DimensionTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class AscensionEffect extends MobEffect {
    public AscensionEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFE9A8);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player)) return;

        Level level = entity.level();

        Vec3 v = entity.getDeltaMovement();
        entity.setDeltaMovement(v.x * 0.6, 0.35, v.z * 0.6);
        entity.fallDistance = 0f;
        entity.resetFallDistance();
        entity.hurtMarked = true;

        if (level.isClientSide) {
            for (int i = 0; i < 3; i++) {
                double ox = (level.random.nextDouble() - 0.5) * 0.8;
                double oy = level.random.nextDouble() * 1.8;
                double oz = (level.random.nextDouble() - 0.5) * 0.8;
                level.addParticle(ParticleTypes.END_ROD,
                        entity.getX() + ox, entity.getY() + oy, entity.getZ() + oz,
                        0, 0.02, 0);
            }
            if (level.random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.GLOW,
                        entity.getX() + (level.random.nextDouble() - 0.5) * 1.0,
                        entity.getY() + level.random.nextDouble() * 1.8,
                        entity.getZ() + (level.random.nextDouble() - 0.5) * 1.0,
                        0, 0, 0);
            }
            return;
        }

        ServerLevel server = (ServerLevel) level;

        server.sendParticles(ParticleTypes.END_ROD,
                entity.getX(), entity.getY() + 0.5, entity.getZ(),
                3, 0.3, 0.3, 0.3, 0.02);

        if (player.tickCount % 20 == 0) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7f, 1.2f);
        }

        var inst = entity.getEffect(this);
        if (inst != null && inst.getDuration() <= 1) {
            teleportToSpawn(player);
        }
    }

    private void teleportToSpawn(Player p) {
        if (!(p instanceof ServerPlayer sp)) return;
        var server = sp.server;

        BlockPos bedPos = sp.getRespawnPosition();
        ServerLevel bedLevel = bedPos == null ? null : server.getLevel(sp.getRespawnDimension());

        Vec3 target = null;
        ServerLevel targetLevel = null;
        float yaw = sp.getRespawnAngle();

        if (bedLevel != null && bedPos != null) {
            Optional<Vec3> respawn = Player.findRespawnPositionAndUseSpawnBlock(
                    bedLevel, bedPos, yaw, sp.isRespawnForced(), true);
            if (respawn.isPresent()) {
                target = respawn.get();
                targetLevel = bedLevel;
            }
        }

        if (target == null) {
            ServerLevel overworld = server.overworld();
            BlockPos spawn = overworld.getSharedSpawnPos();
            target = new Vec3(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
            targetLevel = overworld;
            yaw = 0f;
        }

        if (sp.level() instanceof ServerLevel from) {
            from.sendParticles(ParticleTypes.FLASH, sp.getX(), sp.getY() + 0.5, sp.getZ(),
                    1, 0, 0, 0, 0);
            from.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 0.5, sp.getZ(),
                    60, 0.5, 0.8, 0.5, 0.2);
            from.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.2f, 0.8f);
        }

        if (targetLevel == sp.level()) {
            sp.teleportTo(target.x, target.y, target.z);
        } else {
            DimensionTeleporter.sendToExact(sp, targetLevel, target.x, target.y, target.z, yaw, 0f);
        }

        if (sp.level() instanceof ServerLevel arrive) {
            arrive.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 0.5, sp.getZ(),
                    60, 0.5, 0.8, 0.5, 0.15);
            arrive.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
        }

        sp.fallDistance = 0f;
        sp.resetFallDistance();
    }
}
