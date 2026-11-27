package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public class BloodPoolEntity extends Entity {
    public static final int LIFE = 180;
    public static final float RADIUS = 3.0F;

    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.5F, 0.02F, 0.04F), 1.4F);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(BloodPoolEntity.class, EntityDataSerializers.INT);

    public BloodPoolEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(AGE, 0);
    }

    public int age() {
        return this.entityData.get(AGE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        ServerLevel level = (ServerLevel) this.level();
        int age = age() + 1;
        this.entityData.set(AGE, age);
        if (age % 4 == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = this.random.nextDouble() * RADIUS;
            level.sendParticles(BLOOD, getX() + Math.cos(a) * r, getY() + 0.1D, getZ() + Math.sin(a) * r, 1, 0.05, 0.1, 0.05, 0.0);
        }
        if (age % 10 == 0) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(RADIUS, 1.0D, RADIUS))) {
                if (!e.isAlive() || e.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion")) continue;
                if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                if (Math.hypot(e.getX() - getX(), e.getZ() - getZ()) > RADIUS || e.getY() > getY() + 0.8D) continue;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, true));
                if (age % 20 == 0) e.hurt(this.damageSources().magic(), 1.5F);
            }
        }
        if (age >= LIFE) discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(AGE, LIFE);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
