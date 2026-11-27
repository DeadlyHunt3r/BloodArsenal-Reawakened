package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

public class LightSpearEntity extends Entity {
    public static final int WARN = 26;
    public static final int FALL = 4;
    public static final int STUCK = 45;
    public static final double HEIGHT = 13.0D;
    public static final double RADIUS = 2.0D;

    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(LightSpearEntity.class, EntityDataSerializers.INT);

    private UUID owner;
    private float damage = 8.0F;

    public LightSpearEntity(EntityType<?> type, Level level) {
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

    public float height(float partial) {
        float t = age() + partial;
        if (t < WARN) return (float) (HEIGHT - t * 0.03F);
        float k = Mth.clamp((t - WARN) / FALL, 0.0F, 1.0F);
        return (float) Mth.lerp(k * k, HEIGHT - WARN * 0.03F, 0.6D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        ServerLevel level = (ServerLevel) this.level();
        int age = age() + 1;
        this.entityData.set(AGE, age);
        if (age == 1) level.playSound(null, getX(), getY() + HEIGHT, getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.2F, 1.8F);
        if (age == WARN) level.playSound(null, getX(), getY() + 6.0D, getZ(), SoundEvents.TRIDENT_RIPTIDE_1, SoundSource.HOSTILE, 2.0F, 1.4F);
        if (age == WARN + FALL) impact(level);
        if (age >= WARN + FALL + STUCK) discard();
    }

    private void impact(ServerLevel level) {
        Entity source = owner == null ? null : level.getEntity(owner);
        DamageSource damageSource = source != null ? this.damageSources().indirectMagic(this, source) : this.damageSources().magic();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(RADIUS, 2.5D, RADIUS))) {
            if (e == source || !e.isAlive() || e.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion")) continue;
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (Math.hypot(e.getX() - getX(), e.getZ() - getZ()) > RADIUS + e.getBbWidth() * 0.5D) continue;
            e.hurt(damageSource, damage);
            e.setDeltaMovement(e.getDeltaMovement().add(0.0D, 0.35D, 0.0D));
            e.hurtMarked = true;
        }
        level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 0.3D, getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.2D, getZ(), 40, 0.6, 0.1, 0.6, 0.15);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.7F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 2.0F, 0.6F);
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
        this.entityData.set(AGE, WARN + FALL + STUCK);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
