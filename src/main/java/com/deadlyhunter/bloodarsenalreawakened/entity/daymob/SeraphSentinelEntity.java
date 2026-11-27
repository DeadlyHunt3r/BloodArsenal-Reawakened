package com.deadlyhunter.bloodarsenalreawakened.entity.daymob;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class SeraphSentinelEntity extends Monster {
    public static final int WINDUP_TICKS = 16;
    public static final int STRIKE_TICKS = 4;
    public static final int RECOVER_TICKS = 8;
    private static final int LOCK_TICK = 10;
    private static final double REACH = 3.6D;
    private static final double SHIELD_CONE = 0.35D;
    private static final double THRUST_CONE = 0.7D;
    private static final float BLOCKED_DAMAGE = 0.15F;

    private static final EntityDataAccessor<Integer> THRUST = SynchedEntityData.defineId(SeraphSentinelEntity.class, EntityDataSerializers.INT);

    private float lockedYaw;

    public SeraphSentinelEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(THRUST, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ThrustGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int thrust() {
        return this.entityData.get(THRUST);
    }

    private void setThrust(int value) {
        this.entityData.set(THRUST, value);
    }

    private boolean striking() {
        int c = thrust();
        return c > WINDUP_TICKS && c <= WINDUP_TICKS + STRIKE_TICKS;
    }

    private boolean inFront(Vec3 pos, double cone) {
        Vec3 to = pos.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (to.lengthSqr() < 1.0E-4D) return true;
        Vec3 facing = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        return facing.dot(to.normalize()) > cone;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Vec3 from = source.getSourcePosition();
        if (from != null && !striking() && !source.is(DamageTypeTags.BYPASSES_SHIELD) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && inFront(from, SHIELD_CONE)) {
            if (this.level() instanceof ServerLevel level) {
                Vec3 face = this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(0.7D)).add(0.0D, 1.3D, 0.0D);
                level.sendParticles(ParticleTypes.CRIT, face.x, face.y, face.z, 10, 0.3D, 0.4D, 0.3D, 0.2D);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.8F);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.3F, 1.8F);
            }
            if (source.getDirectEntity() instanceof Projectile) return false;
            return super.hurt(source, amount * BLOCKED_DAMAGE);
        }
        return super.hurt(source, amount);
    }

    private void strike(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) return;
        Vec3 facing = Vec3.directionFromRotation(0.0F, lockedYaw);
        this.setDeltaMovement(this.getDeltaMovement().add(facing.scale(0.45D)));
        Vec3 tip = this.position().add(facing.scale(REACH)).add(0.0D, 1.5D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, 8, 0.2D, 0.2D, 0.2D, 0.05D);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, tip.x, tip.y, tip.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.2F, 0.7F);
        Vec3 to = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        double dy = target.getY() - this.getY();
        if (to.length() > REACH + target.getBbWidth() * 0.5D || Math.abs(dy) > 2.5D) return;
        if (to.lengthSqr() > 1.0E-4D && facing.dot(to.normalize()) < THRUST_CONE) return;
        if (!this.doHurtTarget(target)) return;
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0), this);
        target.setDeltaMovement(target.getDeltaMovement().add(facing.x * 0.6D, 0.45D, facing.z * 0.6D));
        target.hurtMarked = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && thrust() >= LOCK_TICK) {
            this.setYRot(lockedYaw);
            this.yBodyRot = lockedYaw;
            this.yHeadRot = lockedYaw;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ARMOR_EQUIP_GOLD, 0.4F, 0.7F);
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    private static final class ThrustGoal extends Goal {
        private final SeraphSentinelEntity sentinel;
        private int cooldown;
        private int repath;

        ThrustGoal(SeraphSentinelEntity sentinel) {
            this.sentinel = sentinel;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = sentinel.getTarget();
            return target != null && target.isAlive() && sentinel.canAttack(target);
        }

        @Override
        public void stop() {
            sentinel.setThrust(0);
            sentinel.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = sentinel.getTarget();
            if (target == null) return;
            if (cooldown > 0) cooldown--;
            int c = sentinel.thrust();
            double dist = Math.sqrt(sentinel.distanceToSqr(target.getX(), sentinel.getY(), target.getZ()));

            if (c == 0) {
                sentinel.getLookControl().setLookAt(target, 30.0F, 30.0F);
                if (--repath <= 0) {
                    repath = 5 + sentinel.random.nextInt(5);
                    sentinel.getNavigation().moveTo(target, 1.0D);
                }
                if (cooldown <= 0 && dist < REACH - 0.3D && Math.abs(target.getY() - sentinel.getY()) < 2.0D
                        && sentinel.getSensing().hasLineOfSight(target)) {
                    sentinel.setThrust(1);
                    sentinel.getNavigation().stop();
                    sentinel.level().playSound(null, sentinel.getX(), sentinel.getY(), sentinel.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                            SoundSource.HOSTILE, 1.2F, 1.8F);
                }
                return;
            }

            sentinel.getNavigation().stop();
            if (c < LOCK_TICK) {
                sentinel.getLookControl().setLookAt(target, 30.0F, 30.0F);
                double dx = target.getX() - sentinel.getX(), dz = target.getZ() - sentinel.getZ();
                sentinel.lockedYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            } else if (c == LOCK_TICK) {
                sentinel.level().playSound(null, sentinel.getX(), sentinel.getY(), sentinel.getZ(), SoundEvents.ARMOR_EQUIP_IRON,
                        SoundSource.HOSTILE, 1.2F, 0.6F);
            }
            if (c == WINDUP_TICKS + 1) sentinel.strike(target);
            if (c >= WINDUP_TICKS + STRIKE_TICKS + RECOVER_TICKS) {
                sentinel.setThrust(0);
                cooldown = 20 + sentinel.random.nextInt(15);
                return;
            }
            sentinel.setThrust(c + 1);
        }
    }
}
