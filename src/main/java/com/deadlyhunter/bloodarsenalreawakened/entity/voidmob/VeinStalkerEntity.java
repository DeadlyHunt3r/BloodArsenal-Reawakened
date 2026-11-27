package com.deadlyhunter.bloodarsenalreawakened.entity.voidmob;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.EnumSet;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;

public class VeinStalkerEntity extends Spider {
    public static final int IDLE = 0;
    public static final int SWELL = 1;
    public static final int FLIGHT = 2;
    public static final int TETHER = 3;
    public static final int RETRACT = 4;
    public static final int SWELL_TICKS = 16;
    public static final int FLIGHT_TICKS = 6;
    public static final int TETHER_TICKS = 20;
    public static final int RETRACT_TICKS = 6;
    private static final double SPIT_RANGE = 12.0D;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.6F, 0.04F, 0.06F), 1.0F);

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(VeinStalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIMER = SynchedEntityData.defineId(VeinStalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOUND = SynchedEntityData.defineId(VeinStalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> AIM = SynchedEntityData.defineId(VeinStalkerEntity.class, EntityDataSerializers.VECTOR3);

    public VeinStalkerEntity(EntityType<? extends Spider> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STATE, IDLE);
        this.entityData.define(TIMER, 0);
        this.entityData.define(BOUND, -1);
        this.entityData.define(AIM, new Vector3f());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new StrandGoal(this));
    }

    public int state() {
        return this.entityData.get(STATE);
    }

    public int timer() {
        return this.entityData.get(TIMER);
    }

    public boolean tethering() {
        return state() == TETHER;
    }

    public Vec3 aim() {
        Vector3f v = this.entityData.get(AIM);
        return new Vec3(v.x, v.y, v.z);
    }

    @Nullable
    public Entity bound() {
        int id = this.entityData.get(BOUND);
        return id < 0 ? null : this.level().getEntity(id);
    }

    public float swell(float partial) {
        int st = state();
        if (st == SWELL) return Math.min(1.0F, (timer() + partial) / SWELL_TICKS);
        if (st == FLIGHT) return 1.0F - Math.min(1.0F, (timer() + partial) / FLIGHT_TICKS);
        return 0.0F;
    }

    public Vec3 mouth(float partial) {
        float yaw = Mth.lerp(partial, this.yBodyRotO, this.yBodyRot);
        return this.getPosition(partial).add(Vec3.directionFromRotation(0.0F, yaw).scale(0.7D)).add(0.0D, 0.55D, 0.0D);
    }

    private void set(int state) {
        this.entityData.set(STATE, state);
        this.entityData.set(TIMER, 0);
    }

    private void setAim(Vec3 pos) {
        this.entityData.set(AIM, new Vector3f((float) pos.x, (float) pos.y, (float) pos.z));
    }

    private void strandTick(LivingEntity target) {
        int st = state();
        int t = timer() + 1;
        this.entityData.set(TIMER, t);
        if (st == SWELL) {
            setAim(target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D));
            if (t >= SWELL_TICKS) {
                set(FLIGHT);
                this.playSound(SoundEvents.LLAMA_SPIT, 1.2F, 0.5F);
            }
        } else if (st == FLIGHT && t >= FLIGHT_TICKS) {
            Vec3 from = mouth(1.0F), to = aim();
            boolean hit = target.isAlive() && target.getBoundingBox().inflate(0.3D).clip(from, to).isPresent()
                    && this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
            if (hit) {
                set(TETHER);
                this.entityData.set(BOUND, target.getId());
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TETHER_TICKS, 6, false, false), this);
                target.addEffect(new MobEffectInstance(MobEffects.JUMP, TETHER_TICKS, 128, false, false), this);
                this.playSound(SoundEvents.SLIME_ATTACK, 1.2F, 0.6F);
                this.playSound(SoundEvents.HONEY_BLOCK_STEP, 1.2F, 0.5F);
            } else {
                set(RETRACT);
            }
        } else if (st == TETHER) {
            Entity bound = bound();
            if (bound instanceof LivingEntity living && living.isAlive() && this.level() instanceof ServerLevel level && t % 3 == 0) {
                Vec3 p = living.position().add(0.0D, living.getBbHeight() * 0.5D, 0.0D);
                level.sendParticles(BLOOD, p.x, p.y, p.z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
            }
            if (t >= TETHER_TICKS) {
                set(IDLE);
                this.entityData.set(BOUND, -1);
                if (bound != null && bound.isAlive()) pounce(bound);
            }
        } else if (st == RETRACT && t >= RETRACT_TICKS) {
            set(IDLE);
        }
    }

    private void pounce(Entity target) {
        Vec3 to = target.position().subtract(this.position());
        Vec3 flat = new Vec3(to.x, 0.0D, to.z);
        if (flat.lengthSqr() > 1.0E-4D) flat = flat.normalize().scale(Math.min(1.4D, 0.35D + flat.length() * 0.18D));
        this.setDeltaMovement(flat.x, 0.45D, flat.z);
        this.playSound(SoundEvents.SPIDER_AMBIENT, 1.4F, 0.6F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && this.level() instanceof ServerLevel level) {
            level.sendParticles(BLOOD, target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(), 6, 0.2D, 0.3D, 0.2D, 0.0D);
        }
        return hit;
    }

    private static final class StrandGoal extends Goal {
        private final VeinStalkerEntity stalker;
        private int cooldown;

        StrandGoal(VeinStalkerEntity stalker) {
            this.stalker = stalker;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            LivingEntity target = stalker.getTarget();
            if (target == null || !target.isAlive() || !stalker.onGround()) return false;
            double d = stalker.distanceToSqr(target);
            return d > 9.0D && d < SPIT_RANGE * SPIT_RANGE && stalker.getSensing().hasLineOfSight(target);
        }

        @Override
        public boolean canContinueToUse() {
            return stalker.state() != IDLE && stalker.getTarget() != null;
        }

        @Override
        public void start() {
            stalker.set(SWELL);
            stalker.getNavigation().stop();
            stalker.playSound(SoundEvents.SPIDER_HURT, 1.0F, 0.5F);
            stalker.playSound(SoundEvents.SLIME_SQUISH, 1.2F, 0.6F);
        }

        @Override
        public void stop() {
            if (stalker.state() != IDLE) stalker.set(IDLE);
            stalker.entityData.set(BOUND, -1);
            cooldown = 80 + stalker.random.nextInt(40);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = stalker.getTarget();
            if (target == null) return;
            stalker.getNavigation().stop();
            if (stalker.state() != TETHER) stalker.getLookControl().setLookAt(target, 30.0F, 30.0F);
            stalker.strandTick(target);
        }
    }
}
