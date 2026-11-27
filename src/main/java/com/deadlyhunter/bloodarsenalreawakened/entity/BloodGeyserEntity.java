package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

import java.util.UUID;

public class BloodGeyserEntity extends Entity {
    public static final int WARN = 30;
    public static final int BURST = 16;
    public static final double RADIUS = 1.4D;
    public static final double HEIGHT = 7.0D;

    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.62F, 0.02F, 0.04F), 2.0F);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(BloodGeyserEntity.class, EntityDataSerializers.INT);

    private UUID owner;
    private float damage = 8.0F;

    public BloodGeyserEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    public void setup(Entity owner, float damage) {
        this.owner = owner.getUUID();
        this.damage = damage;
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
        if (age % 6 == 0 && age < WARN) level.playSound(null, getX(), getY(), getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.5F);
        if (age == WARN) erupt(level);
        if (age > WARN && age < WARN + BURST && age % 2 == 0) {
            level.sendParticles(BLOOD, getX(), getY() + this.random.nextDouble() * HEIGHT, getZ(), 8, 0.4, 0.3, 0.4, 0.0);
        }
        if (age >= WARN + BURST) discard();
    }

    private void erupt(ServerLevel level) {
        Entity source = owner == null ? null : level.getEntity(owner);
        DamageSource damageSource = source != null ? this.damageSources().indirectMagic(this, source) : this.damageSources().magic();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(RADIUS, 3.0D, RADIUS))) {
            if (e == source || !e.isAlive() || e.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion")) continue;
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            e.hurt(damageSource, damage);
            e.setDeltaMovement(e.getDeltaMovement().x, 1.0D, e.getDeltaMovement().z);
            e.hurtMarked = true;
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 2.0F, 0.5F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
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
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96.0D * 96.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(AGE, WARN + BURST);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
