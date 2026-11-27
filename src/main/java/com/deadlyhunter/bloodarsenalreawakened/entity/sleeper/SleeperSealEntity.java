package com.deadlyhunter.bloodarsenalreawakened.entity.sleeper;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.UUID;

public class SleeperSealEntity extends Entity {
    public static final int WARD_CYCLE = 170;
    public static final int WARD_TICKS = 40;
    private static final int HEAL_DELAY = 100;
    private static final float HEAL_RATE = 0.004F;

    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.85F, 0.45F), 1.2F);
    private static final DustParticleOptions SCULK = new DustParticleOptions(new Vector3f(0.2F, 0.85F, 0.85F), 1.2F);

    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> MAX = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> INDEX = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BROKEN = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LOCKED = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> MEND = SynchedEntityData.defineId(SleeperSealEntity.class, EntityDataSerializers.FLOAT);

    private UUID owner;
    private UUID mender;
    private int missing;
    private int flash;
    private int lastHurt;

    public SleeperSealEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(HEALTH, 1.0F);
        this.entityData.define(MAX, 1.0F);
        this.entityData.define(OWNER_ID, -1);
        this.entityData.define(INDEX, 0);
        this.entityData.define(AGE, 0);
        this.entityData.define(BROKEN, false);
        this.entityData.define(LOCKED, false);
        this.entityData.define(MEND, 0.0F);
    }

    public void setup(SleeperEntity sleeper, int index, float health) {
        this.owner = sleeper.getUUID();
        this.entityData.set(OWNER_ID, sleeper.getId());
        this.entityData.set(INDEX, index);
        this.entityData.set(HEALTH, health);
        this.entityData.set(MAX, health);
    }

    public float health() { return this.entityData.get(HEALTH); }
    public float maxHealth() { return this.entityData.get(MAX); }
    public int index() { return this.entityData.get(INDEX); }
    public int age() { return this.entityData.get(AGE); }
    public boolean broken() { return this.entityData.get(BROKEN); }
    public boolean locked() { return this.entityData.get(LOCKED); }
    public float mend() { return this.entityData.get(MEND); }

    public boolean warded() {
        if (broken() || locked()) return false;
        int cycle = (age() + index() * 29) % WARD_CYCLE;
        return cycle >= WARD_CYCLE - WARD_TICKS;
    }

    public void setLocked(boolean locked) {
        if (locked() != locked) this.entityData.set(LOCKED, locked);
    }

    public void setMend(float progress) {
        this.entityData.set(MEND, progress);
    }

    public boolean claimableBy(Entity shade) {
        if (mender == null || mender.equals(shade.getUUID())) return true;
        if (!(this.level() instanceof ServerLevel level)) return true;
        Entity other = level.getEntity(mender);
        return other == null || !other.isAlive();
    }

    public void claim(Entity shade) {
        this.mender = shade.getUUID();
    }

    public void release(Entity shade) {
        if (shade.getUUID().equals(mender)) {
            mender = null;
            setMend(0.0F);
        }
    }

    public void repair() {
        if (!broken() || !(this.level() instanceof ServerLevel level)) return;
        this.entityData.set(BROKEN, false);
        this.entityData.set(HEALTH, maxHealth() * 0.5F);
        setMend(0.0F);
        mender = null;
        lastHurt = age();
        level.sendParticles(SCULK, getX(), getY() + 0.6D, getZ(), 40, 0.4, 0.4, 0.4, 0.0);
        level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 0.6D, getZ(), 15, 0.3, 0.3, 0.3, 0.05);
        SleeperEntity sleeper = owner == null ? null : level.getEntity(owner) instanceof SleeperEntity s ? s : null;
        if (sleeper != null) sleeper.onSealMended(this);
    }

    @Nullable
    public SleeperEntity sleeper() {
        return this.level().getEntity(this.entityData.get(OWNER_ID)) instanceof SleeperEntity sleeper ? sleeper : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (broken()) {
                if (mend() > 0.0F && this.random.nextInt(2) == 0) {
                    this.level().addParticle(ParticleTypes.SCULK_SOUL, getX() + (this.random.nextDouble() - 0.5D) * 0.8D,
                            getY() + 0.3D + this.random.nextDouble() * 0.8D, getZ() + (this.random.nextDouble() - 0.5D) * 0.8D, 0, 0.02, 0);
                }
                return;
            }
            if (this.random.nextInt(4) == 0) {
                this.level().addParticle(warded() ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.END_ROD,
                        getX() + (this.random.nextDouble() - 0.5D) * 1.2D, getY() + this.random.nextDouble() * 1.2D,
                        getZ() + (this.random.nextDouble() - 0.5D) * 1.2D, 0, 0.02, 0);
            }
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        this.entityData.set(AGE, age() + 1);
        if (flash > 0) flash--;
        SleeperEntity sleeper = owner == null ? null : level.getEntity(owner) instanceof SleeperEntity s ? s : null;
        if (sleeper == null || !sleeper.ownsSeal(getUUID())) {
            if (++missing > 40) discard();
            return;
        }
        missing = 0;
        if (this.entityData.get(OWNER_ID) != sleeper.getId()) this.entityData.set(OWNER_ID, sleeper.getId());
        if (broken()) {
            if (mender != null && !(level.getEntity(mender) instanceof SleeperShadeEntity shade && shade.isAlive() && shade.mendingSeal() == getId())) {
                mender = null;
                setMend(0.0F);
            }
            return;
        }
        if (age() - lastHurt > HEAL_DELAY && health() < maxHealth()) {
            this.entityData.set(HEALTH, Math.min(maxHealth(), health() + maxHealth() * HEAL_RATE));
            if (age() % 10 == 0) level.sendParticles(GOLD, getX(), getY() + 0.6D, getZ(), 2, 0.3, 0.3, 0.3, 0.0);
        }
        int cycle = (age() + index() * 29) % WARD_CYCLE;
        if (cycle == WARD_CYCLE - WARD_TICKS && !locked()) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.0F, 1.8F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || isRemoved() || broken()) return false;
        if (!(source.getEntity() instanceof Player player)) return false;
        ServerLevel level = (ServerLevel) this.level();
        SleeperEntity sleeper = owner == null ? null : level.getEntity(owner) instanceof SleeperEntity s ? s : null;
        if (sleeper == null) return false;
        if (locked()) {
            if (flash == 0) {
                flash = 10;
                player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".seal_locked")
                        .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
                level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.6D, getZ(), 12, 0.5, 0.5, 0.5, 0.02);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.8F, 1.6F);
            }
            return false;
        }
        if (warded()) {
            if (flash == 0) {
                flash = 10;
                Vec3 push = player.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(1.2D);
                player.setDeltaMovement(push.x, 0.4D, push.z);
                player.hurtMarked = true;
                player.hurt(this.damageSources().indirectMagic(this, sleeper), 3.0F);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.5D, getZ(), 30, 0.5, 0.5, 0.5, 0.3);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 1.5F, 1.8F);
            }
            return false;
        }
        float health = health() - amount;
        lastHurt = age();
        this.entityData.set(HEALTH, Math.max(0.0F, health));
        sleeper.onSealHurt(this);
        level.sendParticles(GOLD, getX(), getY() + 0.5D, getZ(), 8, 0.3, 0.3, 0.3, 0.0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1.5F, 0.6F + this.random.nextFloat() * 0.3F);
        if (health <= 0.0F) {
            level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 0.5D, getZ(), 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.5D, getZ(), 40, 0.4, 0.4, 0.4, 0.2);
            this.entityData.set(BROKEN, true);
            this.entityData.set(HEALTH, 0.0F);
            mender = null;
            sleeper.onSealBroken(this);
        }
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved() && !broken();
    }

    @Override
    public boolean isAttackable() {
        return !broken();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96.0D * 96.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) this.owner = tag.getUUID("Owner");
        this.entityData.set(HEALTH, tag.getFloat("Health"));
        this.entityData.set(MAX, Math.max(1.0F, tag.getFloat("Max")));
        this.entityData.set(INDEX, tag.getInt("Index"));
        this.entityData.set(BROKEN, tag.getBoolean("Broken"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putFloat("Health", health());
        tag.putFloat("Max", maxHealth());
        tag.putInt("Index", index());
        tag.putBoolean("Broken", broken());
    }
}
