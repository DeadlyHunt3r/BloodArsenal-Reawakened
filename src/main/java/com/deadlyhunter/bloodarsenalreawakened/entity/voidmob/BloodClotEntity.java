package com.deadlyhunter.bloodarsenalreawakened.entity.voidmob;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.joml.Vector3f;

public class BloodClotEntity extends Slime {
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.6F, 0.03F, 0.05F), 1.2F);

    private static final int MAX_MERGE_SIZE = 4;
    private static final int MERGE_DELAY = 60;
    private static final int PUDDLE_TICKS = 60;
    private static final DustParticleOptions PUDDLE = new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.04F), 1.0F);

    private boolean grounded;

    public BloodClotEntity(EntityType<? extends Slime> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level) || !this.isAlive()) return;
        boolean onGround = this.onGround();
        if (onGround && !grounded && this.getSize() >= 2) puddle(level);
        grounded = onGround;
        if (this.tickCount % 10 == 0 && this.tickCount > MERGE_DELAY && this.getSize() < MAX_MERGE_SIZE) tryMerge(level);
    }

    private void puddle(ServerLevel level) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, getX(), getY(), getZ());
        cloud.setOwner(this);
        cloud.setParticle(PUDDLE);
        cloud.setRadius(0.5F + this.getSize() * 0.4F);
        cloud.setDuration(PUDDLE_TICKS);
        cloud.setWaitTime(0);
        cloud.setRadiusPerTick(-cloud.getRadius() / PUDDLE_TICKS);
        cloud.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
        level.addFreshEntity(cloud);
    }

    private void tryMerge(ServerLevel level) {
        int size = this.getSize();
        for (BloodClotEntity other : level.getEntitiesOfClass(BloodClotEntity.class, this.getBoundingBox().inflate(0.15D),
                c -> c != this && c.isAlive() && c.getSize() == size && c.tickCount > MERGE_DELAY)) {
            Vec3 mid = this.position().add(other.position()).scale(0.5D);
            other.discard();
            this.setSize(size * 2, false);
            this.setHealth(Math.min(this.getMaxHealth(), this.getHealth() + other.getHealth()));
            this.setPos(mid.x, mid.y, mid.z);
            level.sendParticles(PUDDLE, mid.x, mid.y + this.getBbHeight() * 0.5D, mid.z, 30, this.getBbWidth() * 0.4D, this.getBbHeight() * 0.3D,
                    this.getBbWidth() * 0.4D, 0.0D);
            level.playSound(null, mid.x, mid.y, mid.z, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.4F, 0.5F);
            level.playSound(null, mid.x, mid.y, mid.z, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.HOSTILE, 1.2F, 0.6F);
            return;
        }
    }

    public static boolean checkSpawnRules(EntityType<BloodClotEntity> type, ServerLevelAccessor level,
                                          MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected ParticleOptions getParticleType() {
        return BLOOD;
    }

    @Override
    protected int getJumpDelay() {
        return this.random.nextInt(14) + 8;
    }
}
