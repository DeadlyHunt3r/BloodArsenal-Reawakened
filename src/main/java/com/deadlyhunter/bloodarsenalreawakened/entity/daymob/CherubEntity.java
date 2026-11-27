package com.deadlyhunter.bloodarsenalreawakened.entity.daymob;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;

public class CherubEntity extends Monster {
    private static final double SEEK_RANGE = 12.0D;
    private static final double TETHER_RANGE = 14.0D;
    private static final double FLEE_RANGE = 6.0D;
    private static final int STUN_TICKS = 60;
    private static final int WARD_TICKS = 600;
    private static final float HEAL_PER_PULSE = 1.5F;
    private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.55F), 0.6F);

    private static final EntityDataAccessor<Integer> TETHER = SynchedEntityData.defineId(CherubEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STUN = SynchedEntityData.defineId(CherubEntity.class, EntityDataSerializers.INT);

    private int tetherCooldown;

    public CherubEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FLYING_SPEED, 0.55D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TETHER, -1);
        this.entityData.define(STUN, 0);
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
        this.goalSelector.addGoal(1, new FleeGoal(this));
        this.goalSelector.addGoal(2, new TetherGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isNoGravity() {
        return !stunned();
    }

    public boolean stunned() {
        return this.entityData.get(STUN) > 0;
    }

    public boolean tethered() {
        return this.entityData.get(TETHER) >= 0;
    }

    @Nullable
    public Monster tetherTarget() {
        int id = this.entityData.get(TETHER);
        return id >= 0 && this.level().getEntity(id) instanceof Monster ally ? ally : null;
    }

    public Vec3 tetherOrigin(float partial) {
        return this.getPosition(partial).add(0.0D, 0.6D, 0.0D);
    }

    public static Vec3 tetherEnd(Entity ally, float partial) {
        return ally.getPosition(partial).add(0.0D, ally.getBbHeight() * 0.6D, 0.0D);
    }

    private void setTether(@Nullable Monster ally) {
        this.entityData.set(TETHER, ally == null ? -1 : ally.getId());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(MOTE, this.getRandomX(0.6D), this.getY() + this.random.nextDouble() * 0.8D, this.getRandomZ(0.6D), 0.0D, -0.01D, 0.0D);
            }
            return;
        }
        if (tetherCooldown > 0) tetherCooldown--;
        int stun = this.entityData.get(STUN);
        if (stun > 0) {
            this.entityData.set(STUN, stun - 1);
            this.getNavigation().stop();
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x * 0.5D, Math.max(v.y, -0.12D), v.z * 0.5D);
        }
    }

    private void stun() {
        if (!(this.level() instanceof ServerLevel level)) return;
        Monster ally = tetherTarget();
        if (ally != null) {
            Vec3 from = tetherOrigin(1.0F), to = tetherEnd(ally, 1.0F);
            for (int i = 0; i <= 12; i++) {
                Vec3 p = from.lerp(to, i / 12.0D);
                level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.04D);
            }
        }
        setTether(null);
        tetherCooldown = STUN_TICKS + 40;
        this.entityData.set(STUN, STUN_TICKS);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.2F, 1.4F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.8F, 1.6F);
    }

    private boolean tetherCut(Vec3 from, Vec3 to) {
        AABB span = new AABB(from, to).inflate(0.5D);
        for (Player player : this.level().getEntitiesOfClass(Player.class, span, p -> p.isAlive() && !p.isSpectator())) {
            if (player.getBoundingBox().inflate(0.15D).clip(from, to).isPresent()) return true;
        }
        return false;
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
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ALLAY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ALLAY_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.8F;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    private static final class FleeGoal extends Goal {
        private final CherubEntity cherub;
        private Player threat;

        FleeGoal(CherubEntity cherub) {
            this.cherub = cherub;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (cherub.stunned()) return false;
            threat = cherub.level().getNearestPlayer(cherub, FLEE_RANGE);
            return threat != null && !threat.isSpectator() && !threat.isCreative();
        }

        @Override
        public boolean canContinueToUse() {
            return !cherub.stunned() && threat != null && threat.isAlive() && cherub.distanceToSqr(threat) < (FLEE_RANGE + 3.0D) * (FLEE_RANGE + 3.0D);
        }

        @Override
        public void tick() {
            Vec3 away = cherub.position().subtract(threat.position()).multiply(1.0D, 0.0D, 1.0D);
            away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
            Vec3 goal = cherub.position().add(away.scale(5.0D)).add(0.0D, 1.5D, 0.0D);
            cherub.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.3D);
        }
    }

    private static final class TetherGoal extends Goal {
        private final CherubEntity cherub;
        private Monster ally;
        private int pulse;

        TetherGoal(CherubEntity cherub) {
            this.cherub = cherub;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (cherub.stunned() || cherub.tetherCooldown > 0) return false;
            ally = cherub.level().getEntitiesOfClass(Monster.class, cherub.getBoundingBox().inflate(SEEK_RANGE),
                            m -> m != cherub && m.isAlive() && !(m instanceof CherubEntity) && m.getHealth() < m.getMaxHealth()
                                    && cherub.hasLineOfSight(m))
                    .stream().min(Comparator.comparingDouble(m -> m.getHealth() / m.getMaxHealth())).orElse(null);
            return ally != null;
        }

        @Override
        public boolean canContinueToUse() {
            return ally != null && ally.isAlive() && !cherub.stunned() && cherub.tethered()
                    && cherub.distanceToSqr(ally) < TETHER_RANGE * TETHER_RANGE && cherub.hasLineOfSight(ally);
        }

        @Override
        public void start() {
            cherub.setTether(ally);
            pulse = 0;
            cherub.level().playSound(null, cherub.getX(), cherub.getY(), cherub.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.2F, 1.6F);
        }

        @Override
        public void stop() {
            if (cherub.tethered()) cherub.setTether(null);
            if (cherub.tetherCooldown <= 0) cherub.tetherCooldown = 30;
            ally = null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (!(cherub.level() instanceof ServerLevel level)) return;
            cherub.getLookControl().setLookAt(ally, 30.0F, 30.0F);
            Vec3 from = cherub.tetherOrigin(1.0F), to = tetherEnd(ally, 1.0F);
            if (cherub.tetherCut(from, to)) {
                cherub.stun();
                return;
            }
            if (cherub.distanceToSqr(ally) > 36.0D) {
                Vec3 goal = ally.position().add(0.0D, ally.getBbHeight() + 2.0D, 0.0D);
                cherub.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0D);
            }
            if (++pulse % 10 != 0) return;
            ally.heal(HEAL_PER_PULSE);
            level.sendParticles(MOTE, to.x, to.y, to.z, 6, ally.getBbWidth() * 0.4D, ally.getBbHeight() * 0.3D, ally.getBbWidth() * 0.4D, 0.0D);
            if (ally.getHealth() >= ally.getMaxHealth()) {
                ally.addEffect(new MobEffectInstance(ModEffects.LIGHT_WARD.get(), WARD_TICKS, 0), cherub);
                level.sendParticles(ParticleTypes.END_ROD, to.x, to.y, to.z, 16, ally.getBbWidth() * 0.5D, ally.getBbHeight() * 0.4D, ally.getBbWidth() * 0.5D, 0.05D);
                level.playSound(null, ally.getX(), ally.getY(), ally.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.0F, 1.6F);
                cherub.tetherCooldown = 80;
                cherub.setTether(null);
            }
        }
    }
}
