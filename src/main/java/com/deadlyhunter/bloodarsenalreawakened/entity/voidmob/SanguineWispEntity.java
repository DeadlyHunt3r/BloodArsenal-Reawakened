package com.deadlyhunter.bloodarsenalreawakened.entity.voidmob;

import com.deadlyhunter.bloodarsenalreawakened.entity.BloodGlobEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;

public class SanguineWispEntity extends Monster {
    public static final int CHARGE_TICKS = 24;
    private static final double RANGE = 18.0D;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.8F, 0.05F, 0.08F), 1.0F);
    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(SanguineWispEntity.class, EntityDataSerializers.INT);

    private float beat;
    private float beatO;

    public SanguineWispEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FLYING_SPEED, 0.45D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CHARGE, 0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(4, new SpitGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    public float chargeProgress(float partial) {
        int c = this.entityData.get(CHARGE);
        return c <= 0 ? 0.0F : Math.min(1.0F, (c + partial) / CHARGE_TICKS);
    }

    public float beat(float partial) {
        return beatO + (beat - beatO) * partial;
    }

    private void setCharge(int value) {
        this.entityData.set(CHARGE, value);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) return;
        float charge = chargeProgress(0.0F);
        beatO = beat;
        beat += 0.05F * (1.0F + 3.5F * charge * charge);
        if (beatO > 100.0F) {
            beat -= 100.0F;
            beatO -= 100.0F;
        }
        if (this.random.nextInt(3) == 0) {
            this.level().addParticle(BLOOD, this.getRandomX(0.6D), this.getY() + 0.2D + this.random.nextDouble() * 0.8D,
                    this.getRandomZ(0.6D), 0.0D, -0.03D, 0.0D);
        }
    }

    private void spit(LivingEntity target) {
        BloodGlobEntity glob = new BloodGlobEntity(this.level(), this);
        glob.setPos(getX(), getY() + 0.7D, getZ());
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dy = target.getY(0.4D) - glob.getY();
        double flat = Math.sqrt(dx * dx + dz * dz);
        glob.shoot(dx, dy + flat * 0.2D, dz, 1.1F, 3.0F);
        this.level().addFreshEntity(glob);
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.SLIME_ATTACK, SoundSource.HOSTILE, 1.2F, 0.5F);
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_HEARTBEAT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH;
    }

    private static final class SpitGoal extends Goal {
        private final SanguineWispEntity wisp;
        private int cooldown = 20;
        private int repath;

        SpitGoal(SanguineWispEntity wisp) {
            this.wisp = wisp;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = wisp.getTarget();
            return target != null && target.isAlive() && wisp.canAttack(target);
        }

        @Override
        public void stop() {
            wisp.setCharge(0);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = wisp.getTarget();
            if (target == null) return;
            if (cooldown > 0) cooldown--;
            int c = wisp.entityData.get(CHARGE);
            boolean sees = wisp.getSensing().hasLineOfSight(target);
            wisp.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (c > 0) {
                wisp.getNavigation().stop();
                wisp.setDeltaMovement(wisp.getDeltaMovement().scale(0.6D));
                int interval = Math.max(3, 10 - c / 3);
                if (c % interval == 0) {
                    wisp.level().playSound(null, wisp.getX(), wisp.getY(), wisp.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE,
                            1.0F + c * 0.05F, 0.8F + c * 0.02F);
                }
                if (c >= CHARGE_TICKS) {
                    if (sees) wisp.spit(target);
                    wisp.setCharge(0);
                    cooldown = 50 + wisp.random.nextInt(30);
                } else {
                    wisp.setCharge(c + 1);
                }
                return;
            }
            if (--repath <= 0) {
                repath = sees ? 30 + wisp.random.nextInt(20) : 10;
                double a = wisp.random.nextDouble() * Math.PI * 2.0D;
                double r = 6.0D + wisp.random.nextDouble() * 4.0D;
                Vec3 goal = target.position().add(Math.cos(a) * r, 3.0D + wisp.random.nextDouble() * 2.0D, Math.sin(a) * r);
                wisp.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0D);
            }
            if (cooldown <= 0 && sees && wisp.distanceToSqr(target) < RANGE * RANGE) wisp.setCharge(1);
        }
    }
}
