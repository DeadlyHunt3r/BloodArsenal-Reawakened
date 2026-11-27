package com.deadlyhunter.bloodarsenalreawakened.entity.voidmob;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BoneWraithEntity extends AbstractSkeleton {
    private static final int FAN_EVERY = 3;
    private static final int FAN_CHARGE_TICKS = 24;
    private static final float FAN_SPREAD = 14.0F;
    private static final double BLINK_RANGE = 4.0D;
    private static final int BLINK_COOLDOWN = 100;
    private static final DustParticleOptions SMOKE = new DustParticleOptions(new Vector3f(0.45F, 0.05F, 0.08F), 1.4F);
    private static final EntityDataAccessor<Boolean> FAN = SynchedEntityData.defineId(BoneWraithEntity.class, EntityDataSerializers.BOOLEAN);

    private int shots;
    private int fanCharge;
    private int blinkCooldown;

    public BoneWraithEntity(EntityType<? extends AbstractSkeleton> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FAN, false);
    }

    public boolean fanCharging() {
        return this.entityData.get(FAN);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float pull) {
        if (fanCharge > 0) return;
        if (++shots % FAN_EVERY == 0) {
            fanCharge = FAN_CHARGE_TICKS;
            this.entityData.set(FAN, true);
            this.playSound(SoundEvents.SOUL_ESCAPE, 2.0F, 0.6F);
            this.playSound(SoundEvents.BLAZE_SHOOT, 0.6F, 0.5F);
            return;
        }
        shoot(target, pull, 0.0F);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    private void shoot(LivingEntity target, float pull, float yawOffset) {
        ItemStack arrowStack = this.getProjectile(this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof BowItem)));
        AbstractArrow arrow = this.getArrow(arrowStack, pull);
        if (this.getMainHandItem().getItem() instanceof BowItem bow) arrow = bow.customArrow(arrow);
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dy = target.getY(0.3333333333333333D) - arrow.getY();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (yawOffset != 0.0F) {
            double a = yawOffset * Mth.DEG_TO_RAD, c = Math.cos(a), sn = Math.sin(a);
            double rx = dx * c - dz * sn, rz = dx * sn + dz * c;
            dx = rx;
            dz = rz;
        }
        arrow.shoot(dx, dy + flat * 0.2D, dz, 1.6F, (float) (14 - this.level().getDifficulty().getId() * 4));
        this.level().addFreshEntity(arrow);
    }

    private void releaseFan() {
        this.entityData.set(FAN, false);
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !this.hasLineOfSight(target)) return;
        for (float off : new float[]{-FAN_SPREAD, 0.0F, FAN_SPREAD}) shoot(target, 1.0F, off);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.2F, 0.6F);
        this.playSound(SoundEvents.BONE_BLOCK_BREAK, 1.0F, 0.7F);
    }

    private void blink(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) return;
        Vec3 start = this.position();
        Vec3 away = start.subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
        away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
        for (int i = 0; i < 12; i++) {
            double angle = (this.random.nextDouble() - 0.5D) * Math.PI * 1.2D;
            double c = Math.cos(angle), sn = Math.sin(angle);
            Vec3 dir = new Vec3(away.x * c - away.z * sn, 0.0D, away.x * sn + away.z * c);
            double dist = 6.0D + this.random.nextDouble() * 4.0D;
            Vec3 to = start.add(dir.scale(dist));
            if (!this.randomTeleport(to.x, to.y + 2.0D, to.z, false)) continue;
            Vec3 end = this.position();
            for (int k = 0; k <= 16; k++) {
                Vec3 p = start.lerp(end, k / 16.0D).add(0.0D, 1.0D, 0.0D);
                level.sendParticles(SMOKE, p.x, p.y, p.z, 3, 0.15D, 0.3D, 0.15D, 0.0D);
            }
            level.sendParticles(ParticleTypes.LARGE_SMOKE, start.x, start.y + 1.0D, start.z, 20, 0.3D, 0.6D, 0.3D, 0.02D);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, end.x, end.y + 1.0D, end.z, 20, 0.3D, 0.6D, 0.3D, 0.02D);
            level.playSound(null, start.x, start.y, start.z, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.5F);
            level.playSound(null, end.x, end.y, end.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.6F, 0.5F);
            blinkCooldown = BLINK_COOLDOWN;
            return;
        }
        blinkCooldown = 20;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            if (fanCharging()) {
                Vec3 chest = this.position().add(0.0D, 1.3D, 0.0D);
                this.level().addParticle(ParticleTypes.FLAME, chest.x + (this.random.nextDouble() - 0.5D) * 0.4D, chest.y,
                        chest.z + (this.random.nextDouble() - 0.5D) * 0.4D, 0.0D, 0.03D, 0.0D);
            }
            return;
        }
        if (blinkCooldown > 0) blinkCooldown--;
        if (fanCharge > 0 && --fanCharge == 0) releaseFan();
        LivingEntity target = this.getTarget();
        if (target != null && blinkCooldown <= 0 && fanCharge == 0 && this.distanceToSqr(target) < BLINK_RANGE * BLINK_RANGE) blink(target);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected AbstractArrow getArrow(ItemStack arrow, float velocity) {
        AbstractArrow shot = super.getArrow(arrow, velocity);
        if (shot instanceof Arrow tipped) {
            tipped.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
        }
        return shot;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    protected SoundEvent getStepSound() {
        return SoundEvents.SKELETON_STEP;
    }
}
