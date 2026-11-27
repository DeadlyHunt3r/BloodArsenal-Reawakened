package com.deadlyhunter.bloodarsenalreawakened.entity.voidmob;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class HollowThrallEntity extends Zombie {
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.55F, 0.02F, 0.02F), 1.0F);

    public static final int MAX_FILL = 3;
    private static final int GORGED_TICKS = 300;
    private static final float DRINK_HEAL = 2.0F;
    private static final EntityDataAccessor<Integer> FILL = SynchedEntityData.defineId(HollowThrallEntity.class, EntityDataSerializers.INT);

    private int gorged;

    public HollowThrallEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FILL, 0);
    }

    public int fill() {
        return this.entityData.get(FILL);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) drink(living);
        return hit;
    }

    private void drink(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) return;
        target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), 60, 0), this);
        this.heal(DRINK_HEAL);
        Vec3 from = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
        Vec3 to = this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(0.4D)).add(0.0D, 1.2D, 0.0D);
        for (int i = 0; i <= 10; i++) {
            Vec3 p = from.lerp(to, i / 10.0D);
            level.sendParticles(BLOOD, p.x, p.y, p.z, 2, 0.04D, 0.04D, 0.04D, 0.0D);
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_DRINK, SoundSource.HOSTILE, 0.8F, 0.5F);
        if (gorged > 0) return;
        int fill = Math.min(MAX_FILL, fill() + 1);
        this.entityData.set(FILL, fill);
        if (fill < MAX_FILL) return;
        gorged = GORGED_TICKS;
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, GORGED_TICKS, 1, false, false));
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, GORGED_TICKS, 0, false, false));
        level.sendParticles(BLOOD, to.x, to.y, to.z, 30, 0.3D, 0.4D, 0.3D, 0.0D);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.7F, 1.6F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || gorged <= 0) return;
        if (--gorged == 0) this.entityData.set(FILL, 0);
        else if (gorged % 6 == 0 && this.level() instanceof ServerLevel level) {
            level.sendParticles(BLOOD, getX(), getY() + 1.1D, getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fill", fill());
        tag.putInt("Gorged", gorged);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(FILL, Mth.clamp(tag.getInt("Fill"), 0, MAX_FILL));
        gorged = tag.getInt("Gorged");
    }

    @Override
    public void setBaby(boolean baby) {
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean canBreakDoors() {
        return false;
    }

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7F;
    }
}
