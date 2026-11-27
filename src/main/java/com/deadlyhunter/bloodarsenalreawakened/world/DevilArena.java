package com.deadlyhunter.bloodarsenalreawakened.world;

import com.deadlyhunter.bloodarsenalreawakened.block.BloodObeliskBlock;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.RisenDevilEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DevilArena {
    public static final int RADIUS = 18;
    public static final double LOCK_RADIUS = 19.5D;
    public static final int OBELISK_OFFSET = 12;
    public static final int CORE_HEIGHT = 3;

    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.7F, 0.03F, 0.05F), 1.8F);
    private static final Map<Long, Long> LAST_STRIKE = new HashMap<>();
    private static final int STRIKE_COOLDOWN = 8;

    private DevilArena() {}

    public static boolean strike(ServerLevel level, BlockPos pos, Entity attacker) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.BLOOD_OBELISK.get()) || !state.getValue(BloodObeliskBlock.AWAKENED)) return false;
        long now = level.getGameTime();
        Long last = LAST_STRIKE.get(pos.asLong());
        if (last != null && now - last < STRIKE_COOLDOWN) return true;
        LAST_STRIKE.put(pos.asLong(), now);
        int hits = state.getValue(BloodObeliskBlock.HITS) + 1;
        double x = pos.getX() + 0.5D, y = pos.getY() + 0.5D, z = pos.getZ() + 0.5D;
        if (hits >= BloodObeliskBlock.STRIKES) {
            level.removeBlock(pos, false);
            LAST_STRIKE.remove(pos.asLong());
            level.sendParticles(BLOOD, x, y, z, 160, 1.0D, 1.0D, 1.0D, 0.0D);
            level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 2, 0.3D, 0.3D, 0.3D, 0.0D);
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 3.0F, 0.4F);
            level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.7F);
            for (RisenDevilEntity devil : level.getEntitiesOfClass(RisenDevilEntity.class, new AABB(pos).inflate(48.0D), RisenDevilEntity::isAlive)) {
                devil.onObeliskShattered(pos);
            }
            return true;
        }
        level.setBlock(pos, state.setValue(BloodObeliskBlock.HITS, hits), 3);
        level.sendParticles(BLOOD, x, y, z, 30, 0.5D, 0.5D, 0.5D, 0.0D);
        level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.5F, 0.6F + hits * 0.2F);
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_HIT, SoundSource.HOSTILE, 2.0F, 0.5F);
        if (attacker instanceof Player player) {
            player.displayClientMessage(Component.translatable("boss.blood_arsenal_reawakened.devil.heart_cracks", hits, BloodObeliskBlock.STRIKES)
                    .withStyle(ChatFormatting.RED), true);
        }
        return true;
    }

    public static List<BlockPos> obeliskCores(BlockPos altar) {
        return List.of(
                altar.offset(OBELISK_OFFSET, CORE_HEIGHT, 0),
                altar.offset(-OBELISK_OFFSET, CORE_HEIGHT, 0),
                altar.offset(0, CORE_HEIGHT, OBELISK_OFFSET),
                altar.offset(0, CORE_HEIGHT, -OBELISK_OFFSET));
    }

    public static void resetObelisks(Level level, BlockPos altar) {
        BlockState dormant = ModBlocks.BLOOD_OBELISK.get().defaultBlockState();
        for (BlockPos pos : obeliskCores(altar)) {
            level.setBlock(pos, dormant, 3);
        }
    }

    public static void awakenObelisks(Level level, BlockPos altar) {
        for (BlockPos pos : obeliskCores(altar)) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.BLOOD_OBELISK.get())) {
                level.setBlock(pos, state.setValue(BloodObeliskBlock.AWAKENED, true), 3);
            }
        }
    }

    public static List<BlockPos> standingObelisks(Level level, BlockPos altar) {
        return obeliskCores(altar).stream()
                .filter(pos -> level.isLoaded(pos) && level.getBlockState(pos).is(ModBlocks.BLOOD_OBELISK.get()))
                .toList();
    }

    public static boolean devilPresent(ServerLevel level, BlockPos altar) {
        return !level.getEntitiesOfClass(RisenDevilEntity.class, new AABB(altar).inflate(48.0D), RisenDevilEntity::isAlive).isEmpty();
    }

    public static RisenDevilEntity summon(ServerLevel level, BlockPos altar, long arenaKey) {
        resetObelisks(level, altar);
        RisenDevilEntity devil = ModEntities.RISEN_DEVIL.get().create(level);
        if (devil == null) return null;
        devil.moveTo(altar.getX() + 0.5D, altar.getY() + 1.0D, altar.getZ() + 0.5D, 0.0F, 0.0F);
        devil.setArenaKey(arenaKey);
        devil.setHome(altar, RADIUS + 2);
        devil.finalizeSpawn(level, level.getCurrentDifficultyAt(altar), MobSpawnType.EVENT, null, null);
        devil.beginRise();
        level.addFreshEntity(devil);
        return devil;
    }
}
