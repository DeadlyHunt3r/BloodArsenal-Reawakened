package com.deadlyhunter.bloodarsenalreawakened.entity.sleeper;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class SleeperShadeEntity extends Monster {
    public static final int MEND_TICKS = 100;
    private static final int STAGGER_TICKS = 60;

    private static final EntityDataAccessor<Integer> MEND_TARGET = SynchedEntityData.defineId(SleeperShadeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CHANNELING = SynchedEntityData.defineId(SleeperShadeEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID sleeper;
    private boolean mender;
    private int mendTicks;
    private int stagger;
    private float channelAnim;
    private float channelAnimO;

    public SleeperShadeEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(MEND_TARGET, -1);
        this.entityData.define(CHANNELING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, target -> mendingSeal() < 0));
    }

    public void bind(SleeperEntity owner, boolean mender) {
        this.sleeper = owner.getUUID();
        this.mender = mender;
        double health = Config.SLEEPER_SHADE_HEALTH.get();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Config.SLEEPER_SHADE_DAMAGE.get());
        this.setHealth((float) health);
        this.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
    }

    public boolean mender() {
        return mender;
    }

    public void setMender(boolean mender) {
        this.mender = mender;
    }

    public int mendingSeal() {
        return this.entityData.get(MEND_TARGET);
    }

    public boolean channeling() {
        return this.entityData.get(CHANNELING);
    }

    public float channelAmount(float partial) {
        return Mth.lerp(partial, channelAnimO, channelAnim);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            channelAnimO = channelAnim;
            channelAnim = Mth.approach(channelAnim, channeling() ? 1.0F : 0.0F, 0.08F);
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.SCULK_SOUL, getRandomX(0.6D), getRandomY(), getRandomZ(0.6D), 0, 0.03, 0);
            }
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        SleeperEntity owner = sleeper != null && level.getEntity(sleeper) instanceof SleeperEntity s ? s : null;
        if (this.tickCount % 40 == 0 && sleeper != null && (owner == null || !owner.fighting())) {
            level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.0D, getZ(), 15, 0.3, 0.6, 0.3, 0.05);
            discard();
            return;
        }
        if (stagger > 0) stagger--;
        if (!mender || owner == null || stagger > 0) {
            stopMending(level);
            return;
        }
        tickMending(level, owner);
    }

    private void tickMending(ServerLevel level, SleeperEntity owner) {
        SleeperSealEntity seal = level.getEntity(mendingSeal()) instanceof SleeperSealEntity s && s.broken() ? s : null;
        if (seal == null) {
            if (this.tickCount % 10 != 0) return;
            seal = owner.brokenSealFor(this);
            if (seal == null) {
                stopMending(level);
                return;
            }
            this.entityData.set(MEND_TARGET, seal.getId());
            mendTicks = 0;
        }
        this.setTarget(null);
        Vec3 ground = new Vec3(seal.getX(), owner.getY(), seal.getZ());
        double distance = Math.hypot(getX() - ground.x, getZ() - ground.z);
        if (distance > 2.2D) {
            if (channeling()) this.entityData.set(CHANNELING, false);
            mendTicks = 0;
            seal.setMend(0.0F);
            if (this.tickCount % 10 == 0) this.getNavigation().moveTo(ground.x, ground.y, ground.z, 1.25D);
            return;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(seal.getX(), seal.getY() + 0.6D, seal.getZ());
        if (!channeling()) {
            this.entityData.set(CHANNELING, true);
            owner.onMendStarted(this);
        }
        mendTicks++;
        seal.setMend((float) mendTicks / MEND_TICKS);
        if (mendTicks % 4 == 0) {
            Vec3 from = position().add(0.0D, 1.2D, 0.0D);
            Vec3 to = seal.position().add(0.0D, 0.6D, 0.0D);
            Vec3 at = from.lerp(to, this.random.nextDouble());
            level.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0.01);
        }
        if (mendTicks % 20 == 0) level.playSound(null, getX(), getY(), getZ(), SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.HOSTILE, 1.5F, 0.6F);
        if (mendTicks >= MEND_TICKS) {
            seal.repair();
            stopMending(level);
        }
    }

    private void stopMending(ServerLevel level) {
        if (mendingSeal() >= 0 && level.getEntity(mendingSeal()) instanceof SleeperSealEntity seal) seal.release(this);
        if (mendingSeal() >= 0) this.entityData.set(MEND_TARGET, -1);
        if (channeling()) this.entityData.set(CHANNELING, false);
        mendTicks = 0;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && channeling()) {
            stagger = STAGGER_TICKS;
            stopMending((ServerLevel) this.level());
            this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.SCULK_SHRIEKER_BREAK, SoundSource.HOSTILE, 1.5F, 1.4F);
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel level) stopMending(level);
        super.die(source);
        if (sleeper != null && this.level() instanceof ServerLevel level && level.getEntity(sleeper) instanceof SleeperEntity owner) {
            owner.onShadeKilled(this);
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SCULK_CATALYST_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SCULK_SHRIEKER_BREAK;
    }

    @Override
    public float getVoicePitch() {
        return 1.6F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (sleeper != null) tag.putUUID("Sleeper", sleeper);
        tag.putBoolean("Mender", mender);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Sleeper")) this.sleeper = tag.getUUID("Sleeper");
        this.mender = tag.getBoolean("Mender");
    }
}
