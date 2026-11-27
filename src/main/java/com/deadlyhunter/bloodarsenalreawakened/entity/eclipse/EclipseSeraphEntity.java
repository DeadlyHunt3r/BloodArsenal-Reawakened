package com.deadlyhunter.bloodarsenalreawakened.entity.eclipse;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.LightBoltEntity;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class EclipseSeraphEntity extends Monster {
    public static final int HUNTER = 0;
    public static final int DRAINER = 1;

    private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(EclipseSeraphEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DIVING = SynchedEntityData.defineId(EclipseSeraphEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> RITUAL_ID = SynchedEntityData.defineId(EclipseSeraphEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DRAIN = SynchedEntityData.defineId(EclipseSeraphEntity.class, EntityDataSerializers.INT);

    private UUID ritual;
    private int role = HUNTER;
    private int pillar = -1;
    private int boltCooldown = 60;
    private int diveCooldown = 120;
    private int diveTicks;
    private Vec3 home;

    public EclipseSeraphEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 10;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FLYING_SPEED, 0.6D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CASTING, false);
        this.entityData.define(DIVING, false);
        this.entityData.define(RITUAL_ID, -1);
        this.entityData.define(DRAIN, -1);
    }

    public void bind(EclipseRitualEntity owner, int role) {
        this.ritual = owner.getUUID();
        this.role = role;
        this.entityData.set(RITUAL_ID, owner.getId());
        double health = Config.ECLIPSE_SERAPH_HEALTH.get();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Config.ECLIPSE_SERAPH_DAMAGE.get());
        this.setHealth((float) health);
    }

    public boolean casting() { return this.entityData.get(CASTING); }
    public boolean diving() { return this.entityData.get(DIVING); }
    public int drainPillar() { return this.entityData.get(DRAIN); }

    @Nullable
    public EclipseRitualEntity ritualClient() {
        return this.level().getEntity(this.entityData.get(RITUAL_ID)) instanceof EclipseRitualEntity r ? r : null;
    }

    @Nullable
    private EclipseRitualEntity ritual() {
        if (ritual == null || !(this.level() instanceof ServerLevel level)) return null;
        return level.getEntity(ritual) instanceof EclipseRitualEntity r && r.isAlive() ? r : null;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isControlledByLocalInstance()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level();
        if (home == null) home = position();
        EclipseRitualEntity owner = ritual();
        if (owner != null && this.entityData.get(RITUAL_ID) != owner.getId()) this.entityData.set(RITUAL_ID, owner.getId());
        if (ritual != null && owner == null && this.tickCount > 40) {
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0D, getZ(), 30, 0.4, 0.8, 0.4, 0.1);
            discard();
            return;
        }
        Player target = level.getNearestPlayer(this, 40.0D);
        if (target != null && (target.isCreative() || target.isSpectator())) target = null;
        this.setTarget(target);
        if (role == DRAINER && getHealth() < getMaxHealth() * 0.5F) role = HUNTER;

        boolean drained = false;
        if (role == DRAINER && owner != null) {
            if (pillar < 0 || !owner.pillarStanding(pillar)) pillar = owner.pickPillar(this.random);
            if (pillar >= 0) {
                Vec3 top = owner.pillarCrystal(pillar);
                Vec3 out = top.subtract(owner.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
                double a = this.tickCount * 0.03D + getId();
                Vec3 hover = top.add(out.scale(3.0D)).add(Math.cos(a) * 1.5D, 4.0D + Math.sin(a * 1.3D), Math.sin(a) * 1.5D);
                flyTo(hover, 0.06D);
                lookAt(top);
                if (position().distanceTo(top) < 8.0D) {
                    owner.drainPillar(pillar, 0.35F);
                    drained = true;
                    if (this.tickCount % 3 == 0) {
                        Vec3 mid = position().add(0.0D, 1.2D, 0.0D).lerp(top, this.random.nextDouble());
                        level.sendParticles(ParticleTypes.END_ROD, mid.x, mid.y, mid.z, 1, 0.05, 0.05, 0.05, 0.0);
                    }
                }
            }
        } else if (target != null) {
            hunt(level, target);
        } else {
            Vec3 center = owner != null ? owner.starPos() : home;
            double a = this.tickCount * 0.02D + getId();
            flyTo(center.add(Math.cos(a) * 8.0D, owner != null ? -4.0D : 3.0D, Math.sin(a) * 8.0D), 0.04D);
        }
        this.entityData.set(CASTING, drained || (role == HUNTER && boltCooldown < 12));
        this.entityData.set(DRAIN, drained ? pillar : -1);
        if (owner != null && position().distanceTo(owner.position()) > 40.0D) flyTo(owner.position().add(0.0D, 10.0D, 0.0D), 0.1D);
    }

    private void hunt(ServerLevel level, Player target) {
        if (diveTicks > 0) {
            diveTicks--;
            Vec3 to = target.position().add(0.0D, 1.0D, 0.0D).subtract(position()).normalize();
            this.setDeltaMovement(to.scale(0.75D));
            lookAt(target.getEyePosition());
            if (distanceTo(target) < 1.8D) {
                doHurtTarget(target);
                diveTicks = 0;
                this.setDeltaMovement(to.scale(-0.6D).add(0.0D, 0.6D, 0.0D));
            }
            if (diveTicks == 0) this.entityData.set(DIVING, false);
            return;
        }
        double a = this.tickCount * 0.025D + getId() * 0.7D;
        Vec3 orbit = target.position().add(Math.cos(a) * 7.0D, 4.0D + Math.sin(this.tickCount * 0.05D) * 1.5D, Math.sin(a) * 7.0D);
        flyTo(orbit, 0.07D);
        lookAt(target.getEyePosition());
        if (--boltCooldown <= 0 && hasLineOfSight(target)) {
            boltCooldown = 50 + this.random.nextInt(30);
            Vec3 from = position().add(0.0D, 1.4D, 0.0D);
            Vec3 dir = target.getEyePosition().subtract(from).normalize();
            LightBoltEntity bolt = new LightBoltEntity(level, this, dir.x, dir.y, dir.z);
            bolt.setPos(from.x, from.y, from.z);
            level.addFreshEntity(bolt);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.5F, 1.6F);
        }
        if (--diveCooldown <= 0 && hasLineOfSight(target)) {
            diveCooldown = 130 + this.random.nextInt(60);
            diveTicks = 30;
            this.entityData.set(DIVING, true);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.5F, 1.4F);
        }
    }

    private void flyTo(Vec3 at, double accel) {
        Vec3 to = at.subtract(position());
        double distance = to.length();
        if (distance < 0.2D) return;
        Vec3 push = to.scale(Math.min(1.0D, distance / 3.0D) / distance * accel);
        Vec3 motion = this.getDeltaMovement().add(push);
        if (motion.length() > 0.6D) motion = motion.normalize().scale(0.6D);
        this.setDeltaMovement(motion);
    }

    private void lookAt(Vec3 at) {
        Vec3 d = at.subtract(getEyePosition());
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.setXRot(pitch);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.END_ROD, getRandomX(0.8D), getY() + 0.5D + this.random.nextDouble() * 2.0D, getRandomZ(0.8D), 0, -0.02, 0);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0D, getZ(), 40, 0.5, 0.8, 0.5, 0.15);
            EclipseRitualEntity owner = ritual();
            if (owner != null) owner.onSeraphKilled(this);
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_RESONATE;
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ritual != null) tag.putUUID("Ritual", ritual);
        tag.putInt("Role", role);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Ritual")) this.ritual = tag.getUUID("Ritual");
        this.role = tag.getInt("Role");
    }
}
