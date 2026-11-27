package com.deadlyhunter.bloodarsenalreawakened.entity.daymob;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.effect.PurificationEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;

public class LumenWispEntity extends Monster {
    public static final int CHARGE_TICKS = 30;
    public static final int LOCK_TICKS = 20;
    public static final int FLASH_TICKS = 6;
    private static final double RANGE = 24.0D;
    private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.55F), 0.7F);

    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(LumenWispEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> AIM = SynchedEntityData.defineId(LumenWispEntity.class, EntityDataSerializers.VECTOR3);

    public LumenWispEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FLYING_SPEED, 0.45D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CHARGE, 0);
        this.entityData.define(AIM, new Vector3f());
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
        this.goalSelector.addGoal(4, new BeamGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int charge() {
        return this.entityData.get(CHARGE);
    }

    public Vec3 aim() {
        Vector3f v = this.entityData.get(AIM);
        return new Vec3(v.x, v.y, v.z);
    }

    public float chargeProgress(float partial) {
        int c = charge();
        if (c <= 0) return 0.0F;
        if (c > CHARGE_TICKS) return 1.0F - (c - CHARGE_TICKS + partial) / FLASH_TICKS;
        return Math.min(1.0F, (c + partial) / CHARGE_TICKS);
    }

    public Vec3 beamOrigin(float partial) {
        return this.getPosition(partial).add(0.0D, 0.75D, 0.0D);
    }

    private void setCharge(int value) {
        this.entityData.set(CHARGE, value);
    }

    private void setAim(Vec3 pos) {
        this.entityData.set(AIM, new Vector3f((float) pos.x, (float) pos.y, (float) pos.z));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(3) == 0) {
            this.level().addParticle(MOTE, this.getRandomX(0.8D), this.getY() + 0.2D + this.random.nextDouble() * 0.6D,
                    this.getRandomZ(0.8D), 0.0D, -0.02D, 0.0D);
        }
    }

    private void fire(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) return;
        Vec3 from = beamOrigin(1.0F);
        Vec3 dir = aim().subtract(from);
        if (dir.lengthSqr() < 1.0E-4D) dir = target.getEyePosition().subtract(from);
        Vec3 to = from.add(dir.normalize().scale(RANGE));
        HitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (block.getType() != HitResult.Type.MISS) to = block.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, this, from, to, new AABB(from, to).inflate(1.0D),
                e -> e instanceof LivingEntity living && living.isAlive() && !(e instanceof LumenWispEntity) && !e.isSpectator(), 0.3F);
        if (hit != null && hit.getEntity() instanceof LivingEntity living) {
            to = hit.getLocation();
            if (living.hurt(this.damageSources().indirectMagic(this, this), Config.WISP_BEAM_DAMAGE.get().floatValue())) {
                PurificationEffect.mark(living, this);
            }
        }
        setAim(to);
        Vec3 step = to.subtract(from);
        int points = (int) Math.max(4, step.length() * 2.0D);
        for (int i = 0; i <= points; i++) {
            Vec3 p = from.add(step.scale(i / (double) points));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
        level.sendParticles(ParticleTypes.FLASH, to.x, to.y, to.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.2F, 1.8F);
        level.playSound(null, to.x, to.y, to.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 1.0F, 1.4F);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AMETHYST_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_CLUSTER_BREAK;
    }

    @Override
    public float getVoicePitch() {
        return 1.5F;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    private static final class BeamGoal extends Goal {
        private final LumenWispEntity wisp;
        private int cooldown = 20;
        private int repath;
        private Vec3 offset = Vec3.ZERO;

        BeamGoal(LumenWispEntity wisp) {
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
            int c = wisp.charge();
            boolean sees = wisp.getSensing().hasLineOfSight(target);
            double dist = wisp.distanceToSqr(target);
            Vec3 look = c >= LOCK_TICKS ? wisp.aim() : target.getEyePosition();
            wisp.getLookControl().setLookAt(look.x, look.y, look.z, 30.0F, 30.0F);

            if (c > 0) {
                wisp.getNavigation().stop();
                wisp.setDeltaMovement(wisp.getDeltaMovement().scale(0.6D));
            } else {
                move(target, sees);
            }

            if (c == 0) {
                if (cooldown <= 0 && sees && dist < RANGE * RANGE) {
                    wisp.setCharge(1);
                    wisp.setAim(target.getEyePosition().add(0.0D, -0.4D, 0.0D));
                    wisp.level().playSound(null, wisp.getX(), wisp.getY(), wisp.getZ(), SoundEvents.BEACON_ACTIVATE,
                            SoundSource.HOSTILE, 1.0F, 1.8F);
                }
                return;
            }
            if (c < LOCK_TICKS) {
                wisp.setAim(target.getEyePosition().add(0.0D, -0.4D, 0.0D));
            } else if (c == LOCK_TICKS) {
                wisp.level().playSound(null, wisp.getX(), wisp.getY(), wisp.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                        SoundSource.HOSTILE, 1.5F, 2.0F);
            }
            if (c == CHARGE_TICKS) wisp.fire(target);
            if (c >= CHARGE_TICKS + FLASH_TICKS) {
                wisp.setCharge(0);
                cooldown = 40 + wisp.random.nextInt(30);
                return;
            }
            wisp.setCharge(c + 1);
        }

        private void move(LivingEntity target, boolean sees) {
            if (--repath > 0) return;
            repath = sees ? 30 + wisp.random.nextInt(20) : 10;
            double a = wisp.random.nextDouble() * Math.PI * 2.0D;
            double r = 7.0D + wisp.random.nextDouble() * 4.0D;
            offset = new Vec3(Math.cos(a) * r, 2.5D + wisp.random.nextDouble() * 2.0D, Math.sin(a) * r);
            Vec3 goal = target.position().add(offset);
            wisp.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0D);
        }
    }
}
