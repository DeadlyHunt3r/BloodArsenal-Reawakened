package com.deadlyhunter.bloodarsenalreawakened.entity.daymob;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class SkyrayEntity extends FlyingMob {
    private Vec3 center;
    private double angle;
    private double radius;
    private double direction;
    private int panic;

    public SkyrayEntity(EntityType<? extends FlyingMob> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    public static boolean checkSpawnRules(EntityType<SkyrayEntity> type, LevelAccessor level, MobSpawnType reason,
                                          BlockPos pos, RandomSource random) {
        return pos.getY() > 40 && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        if (center == null) {
            center = this.position();
            radius = 10.0D + this.random.nextDouble() * 14.0D;
            direction = this.random.nextBoolean() ? 1.0D : -1.0D;
            angle = this.random.nextDouble() * Math.PI * 2.0D;
        }
        if (this.random.nextInt(900) == 0) {
            center = center.add(this.random.nextGaussian() * 16.0D, this.random.nextGaussian() * 4.0D, this.random.nextGaussian() * 16.0D);
        }
        double speed = panic > 0 ? 0.045D : 0.018D;
        if (panic > 0) panic--;
        angle += speed * direction;
        double bob = Math.sin(this.tickCount * 0.03D) * 3.0D;
        Vec3 target = center.add(Math.cos(angle) * radius, bob, Math.sin(angle) * radius);
        Vec3 diff = target.subtract(this.position());
        double pace = panic > 0 ? 0.6D : 0.28D;
        Vec3 want = diff.lengthSqr() > 0.01D ? diff.normalize().scale(pace) : Vec3.ZERO;
        Vec3 motion = this.getDeltaMovement().scale(0.9D).add(want.scale(0.1D));
        this.setDeltaMovement(motion);
        if (motion.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(motion.z, motion.x) * (180D / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            panic = 120;
            direction = -direction;
            if (center != null) center = center.add(0.0D, 6.0D, 0.0D);
        }
        return hurt;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return distance > 9216.0D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITH_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (center != null) {
            tag.putDouble("CenterX", center.x);
            tag.putDouble("CenterY", center.y);
            tag.putDouble("CenterZ", center.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CenterX")) center = new Vec3(tag.getDouble("CenterX"), tag.getDouble("CenterY"), tag.getDouble("CenterZ"));
    }
}
