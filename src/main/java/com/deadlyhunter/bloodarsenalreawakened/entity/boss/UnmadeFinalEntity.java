package com.deadlyhunter.bloodarsenalreawakened.entity.boss;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.ApotheosisRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodOrbEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.LightBoltEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.UUID;

public class UnmadeFinalEntity extends Monster {
    public static final int IDLE = 0;
    public static final int CAST_BLOOD = 1;
    public static final int CAST_LIGHT = 2;
    public static final int KNEEL_TICKS = 40;
    public static final int STATUE_TICKS = 40;
    public static final int SHATTER_AT = KNEEL_TICKS + STATUE_TICKS;

    private static final double BEAM_RANGE = 28.0D;
    private static final DustParticleOptions BLOOD_DUST = new DustParticleOptions(new Vector3f(0.8F, 0.04F, 0.06F), 2.0F);
    private static final DustParticleOptions LIGHT_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.88F, 0.45F), 2.0F);
    private static final DustParticleOptions VOID_DUST = new DustParticleOptions(new Vector3f(0.7F, 0.3F, 0.95F), 2.0F);

    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(UnmadeFinalEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> CAST =
            SynchedEntityData.defineId(UnmadeFinalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEAM =
            SynchedEntityData.defineId(UnmadeFinalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> AIM =
            SynchedEntityData.defineId(UnmadeFinalEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> ENDING =
            SynchedEntityData.defineId(UnmadeFinalEntity.class, EntityDataSerializers.INT);

    private UUID ritual;
    private Vec3 center;
    private int attackCooldown = 60;
    private int castTicks;
    private int volleyStep;
    private int repath;

    public UnmadeFinalEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FLYING_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER, Optional.empty());
        this.entityData.define(CAST, IDLE);
        this.entityData.define(BEAM, 0);
        this.entityData.define(AIM, new Vector3f());
        this.entityData.define(ENDING, 0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanFloat(true);
        return navigation;
    }

    public void setup(ServerPlayer owner, Vec3 center, UUID ritual) {
        this.entityData.set(OWNER, Optional.of(owner.getUUID()));
        this.center = center;
        this.ritual = ritual;
        double health = Config.UNMADE_FINAL_HEALTH.get();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Config.UNMADE_DAMAGE.get());
        this.setHealth((float) health);
        this.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
    }

    public Optional<UUID> owner() { return this.entityData.get(OWNER); }
    public int cast() { return this.entityData.get(CAST); }
    public int beam() { return this.entityData.get(BEAM); }
    public int ending() { return this.entityData.get(ENDING); }

    public Vec3 aim() {
        Vector3f v = this.entityData.get(AIM);
        return new Vec3(v.x, v.y, v.z);
    }

    public Vec3 beamOrigin(float partial) {
        float yaw = Mth.lerp(partial, this.yBodyRotO, this.yBodyRot);
        Vec3 side = Vec3.directionFromRotation(0.0F, yaw + 90.0F).scale(1.2D);
        return this.getPosition(partial).add(side).add(0.0D, 2.0D, 0.0D);
    }

    @Override
    public boolean isNoGravity() {
        return ending() == 0;
    }

    private void setAim(Vec3 pos) {
        this.entityData.set(AIM, new Vector3f((float) pos.x, (float) pos.y, (float) pos.z));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (ending() > 0) {
            tickEnding(level);
            return;
        }
        ServerPlayer owner = owner().map(id -> (ServerPlayer) level.getPlayerByUUID(id)).orElse(null);
        if (owner == null || !owner.isAlive()) return;
        this.setTarget(owner);
        this.getLookControl().setLookAt(owner, 20.0F, 20.0F);
        if (this.tickCount % 3 == 0) {
            level.sendParticles(VOID_DUST, getX(), getY() + 0.6D, getZ(), 2, 0.4, 0.3, 0.4, 0.0);
            level.sendParticles(this.random.nextBoolean() ? BLOOD_DUST : LIGHT_DUST, getX(), getY() + 2.6D, getZ(), 1, 0.8, 0.6, 0.8, 0.0);
        }
        hover(owner);
        if (beam() > 0) {
            tickBeam(level, owner);
            return;
        }
        if (castTicks > 0 && --castTicks == 0) this.entityData.set(CAST, IDLE);
        if (volleyStep > 0) {
            tickVolley(level, owner);
            return;
        }
        if (--attackCooldown > 0) return;
        attackCooldown = 70 + this.random.nextInt(30);
        switch (this.random.nextInt(3)) {
            case 0 -> {
                this.entityData.set(CAST, CAST_BLOOD);
                castTicks = 30;
                UnmadeEntity.geysers(level, this, owner, Config.UNMADE_DAMAGE.get().floatValue() * 1.2F);
                UnmadeEntity.geysers(level, this, owner, Config.UNMADE_DAMAGE.get().floatValue() * 1.2F);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5F, 0.5F);
            }
            case 1 -> {
                this.entityData.set(CAST, CAST_LIGHT);
                this.entityData.set(BEAM, 1);
                setAim(owner.getEyePosition().add(0.0D, -0.4D, 0.0D));
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 1.2F);
            }
            default -> {
                volleyStep = 1;
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 1.5F, 1.4F);
            }
        }
    }

    private void hover(ServerPlayer owner) {
        if (--repath > 0) return;
        repath = 30;
        Vec3 base = center == null ? owner.position() : center;
        Vec3 away = base.subtract(owner.position()).multiply(1.0D, 0.0D, 1.0D);
        away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
        Vec3 goal = owner.position().add(away.scale(5.0D + this.random.nextDouble() * 2.0D)).add(0.0D, 1.5D, 0.0D);
        this.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0D);
    }

    private void tickBeam(ServerLevel level, ServerPlayer owner) {
        int c = beam();
        if (c < UnmadeEntity.BEAM_LOCK) setAim(owner.getEyePosition().add(0.0D, -0.4D, 0.0D));
        if (c == UnmadeEntity.BEAM_LOCK) level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2.0F, 1.8F);
        if (c == UnmadeEntity.BEAM_CHARGE) {
            UnmadeEntity.fireBeam(level, this, beamOrigin(1.0F), aim(), owner, Config.UNMADE_DAMAGE.get().floatValue() * 1.4F, BEAM_RANGE, this::setAim);
        }
        if (c >= UnmadeEntity.BEAM_CHARGE + UnmadeEntity.BEAM_FLASH) {
            this.entityData.set(BEAM, 0);
            this.entityData.set(CAST, IDLE);
            return;
        }
        this.entityData.set(BEAM, c + 1);
    }

    private void tickVolley(ServerLevel level, ServerPlayer owner) {
        if (volleyStep++ % 8 != 0) return;
        int shot = volleyStep / 8;
        boolean blood = shot % 2 == 1;
        this.entityData.set(CAST, blood ? CAST_BLOOD : CAST_LIGHT);
        castTicks = 8;
        Vec3 from = position().add(0.0D, 2.4D, 0.0D);
        Vec3 dir = owner.getEyePosition().subtract(from).normalize();
        for (int i = -1; i <= 1; i++) {
            Vec3 spread = dir.yRot(i * 0.22F);
            if (blood) {
                BloodOrbEntity orb = new BloodOrbEntity(level, this, spread.x, spread.y, spread.z);
                orb.setPos(from.x, from.y, from.z);
                level.addFreshEntity(orb);
            } else {
                LightBoltEntity bolt = new LightBoltEntity(level, this, spread.x, spread.y, spread.z);
                bolt.setPos(from.x, from.y, from.z);
                level.addFreshEntity(bolt);
            }
        }
        level.playSound(null, getX(), getY(), getZ(), blood ? SoundEvents.BLAZE_SHOOT : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.4F, blood ? 0.5F : 1.6F);
        if (shot >= 6) volleyStep = 0;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (ending() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!this.level().isClientSide && amount >= getHealth() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            beginEnding();
            return true;
        }
        return super.hurt(source, amount);
    }

    private void beginEnding() {
        this.entityData.set(ENDING, 1);
        this.entityData.set(BEAM, 0);
        this.entityData.set(CAST, IDLE);
        this.setHealth(1.0F);
        this.setTarget(null);
        this.setNoAi(true);
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_DEATH, SoundSource.HOSTILE, 1.5F, 0.6F);
            level.sendParticles(VOID_DUST, getX(), getY() + 2.0D, getZ(), 80, 0.8, 1.5, 0.8, 0.0);
        }
    }

    private void tickEnding(ServerLevel level) {
        int t = ending() + 1;
        this.entityData.set(ENDING, t);
        this.setDeltaMovement(0.0D, Math.min(0.0D, getDeltaMovement().y), 0.0D);
        if (t < KNEEL_TICKS && t % 10 == 0) level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.6F);
        if (t == KNEEL_TICKS) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 2.0F, 0.5F);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.DEEPSLATE_PLACE, SoundSource.HOSTILE, 2.0F, 0.4F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), getX(), getY() + 1.5D, getZ(), 40, 0.6, 1.0, 0.6, 0.1);
        }
        if (t > KNEEL_TICKS && t < SHATTER_AT && t % 8 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.6D, getZ(), 6, 0.2, 0.3, 0.2, 0.05);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 0.6F + t * 0.01F);
        }
        if (t < SHATTER_AT) return;
        Vec3 at = position().add(0.0D, 1.6D, 0.0D);
        level.sendParticles(ParticleTypes.FLASH, at.x, at.y, at.z, 3, 0, 0, 0, 0);
        level.sendParticles(BLOOD_DUST, at.x, at.y, at.z, 120, 1.0, 1.5, 1.0, 0.0);
        level.sendParticles(LIGHT_DUST, at.x, at.y, at.z, 120, 1.0, 1.5, 1.0, 0.0);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), at.x, at.y, at.z, 80, 0.8, 1.2, 0.8, 0.2);
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 60, 0.5, 1.0, 0.5, 0.3);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.5F, 0.4F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.5F, 0.8F);
        if (ritual != null && level.getEntity(ritual) instanceof ApotheosisRitualEntity rite) rite.onFinalDefeated(this);
        this.discard();
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        owner().ifPresent(id -> tag.putUUID("Owner", id));
        if (ritual != null) tag.putUUID("Ritual", ritual);
        if (center != null) {
            tag.putDouble("CX", center.x);
            tag.putDouble("CY", center.y);
            tag.putDouble("CZ", center.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) this.entityData.set(OWNER, Optional.of(tag.getUUID("Owner")));
        if (tag.hasUUID("Ritual")) ritual = tag.getUUID("Ritual");
        if (tag.contains("CX")) center = new Vec3(tag.getDouble("CX"), tag.getDouble("CY"), tag.getDouble("CZ"));
    }
}
