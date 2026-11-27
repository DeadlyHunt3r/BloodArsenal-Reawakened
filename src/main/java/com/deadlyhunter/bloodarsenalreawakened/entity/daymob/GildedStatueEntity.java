package com.deadlyhunter.bloodarsenalreawakened.entity.daymob;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GildedStatueEntity extends Zombie {
    private static final double WATCH_RANGE = 48.0D;
    private static final double WATCH_CONE = 0.45D;

    public static final int POSE_WEEP = 0;
    public static final int POSE_REACH = 1;
    public static final int POSE_POINT = 2;
    public static final int POSE_LUNGE = 3;
    private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(GildedStatueEntity.class, EntityDataSerializers.INT);

    private boolean observed;
    private boolean wasObserved;

    public GildedStatueEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.42D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(POSE, POSE_WEEP);
    }

    public int statuePose() {
        return this.entityData.get(POSE);
    }

    private void choosePose() {
        Player near = this.level().getNearestPlayer(this, WATCH_RANGE);
        double dist = near == null ? WATCH_RANGE : near.distanceTo(this);
        int pose;
        if (dist < 4.0D) pose = this.random.nextBoolean() ? POSE_LUNGE : POSE_REACH;
        else if (dist < 10.0D) pose = this.random.nextInt(3) == 0 ? POSE_POINT : (this.random.nextBoolean() ? POSE_REACH : POSE_LUNGE);
        else pose = this.random.nextInt(3) == 0 ? POSE_POINT : POSE_WEEP;
        if (pose == statuePose()) pose = (pose + 1 + this.random.nextInt(3)) % 4;
        this.entityData.set(POSE, pose);
    }

    @Override
    protected void tickDeath() {
        if (!this.level().isClientSide && !this.isRemoved()) {
            shatter();
            this.dropExperience();
            this.remove(RemovalReason.KILLED);
        }
    }

    private void shatter() {
        if (!(this.level() instanceof ServerLevel level)) return;
        double y = this.getY() + this.getBbHeight() * 0.5D;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), getX(), y, getZ(), 70,
                0.4D, 0.8D, 0.4D, 0.15D);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), getX(), y, getZ(), 40,
                0.4D, 0.8D, 0.4D, 0.15D);
        level.sendParticles(ParticleTypes.END_ROD, getX(), y, getZ(), 30, 0.3D, 0.6D, 0.3D, 0.2D);
        level.sendParticles(ParticleTypes.FLASH, getX(), y, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.4F, 0.7F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.4F, 0.6F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.2F, 0.8F);
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide) {
            observed = isWatched();
            if (observed && !wasObserved) {
                choosePose();
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            }
            if (!observed && wasObserved && this.getTarget() != null) {
                this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 0.6F, 0.5F);
            }
            wasObserved = observed;
        }
        super.aiStep();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || (!this.level().isClientSide && observed);
    }

    private boolean isWatched() {
        Vec3 eye = this.getEyePosition();
        for (Player player : this.level().players()) {
            if (player.isSpectator() || !player.isAlive()) continue;
            if (player.distanceToSqr(this) > WATCH_RANGE * WATCH_RANGE) continue;
            Vec3 toStatue = eye.subtract(player.getEyePosition()).normalize();
            Vec3 look = player.getViewVector(1.0F).normalize();
            if (look.dot(toStatue) < WATCH_CONE) continue;
            if (player.hasLineOfSight(this)) return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (observed && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.STONE_HIT, SoundSource.HOSTILE, 1.0F, 0.8F);
            return super.hurt(source, amount * 0.25F);
        }
        return super.hurt(source, amount);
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
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STONE_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DEEPSLATE_BREAK;
    }

    @Override
    protected SoundEvent getStepSound() {
        return SoundEvents.STONE_STEP;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }
}
