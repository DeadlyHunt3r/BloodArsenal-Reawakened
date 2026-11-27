package com.deadlyhunter.bloodarsenalreawakened.entity.boss;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.ApotheosisRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodGeyserEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodOrbEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.HaloEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.LightBoltEntity;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.FlightSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public class UnmadeEntity extends Monster {
    public static final int WHOLE = 0;
    public static final int BLOOD = 1;
    public static final int LIGHT = 2;

    public static final int MIRROR = 0;
    public static final int RED = 1;
    public static final int GOLD = 2;

    public static final int BEAM_CHARGE = 30;
    public static final int BEAM_LOCK = 20;
    public static final int BEAM_FLASH = 6;

    private static final float MIRROR_END = 0.75F;
    private static final float BLOOD_END = 0.5F;
    private static final float LIGHT_END = 0.25F;
    private static final int FALLEN_TICKS = 100;
    private static final int TRAIL_TICKS = 60;
    private static final double BEAM_RANGE = 26.0D;
    private static final DustParticleOptions BLOOD_DUST = new DustParticleOptions(new Vector3f(0.8F, 0.04F, 0.06F), 1.5F);
    private static final DustParticleOptions LIGHT_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.88F, 0.45F), 1.5F);
    private static final DustParticleOptions VOID_DUST = new DustParticleOptions(new Vector3f(0.7F, 0.3F, 0.95F), 1.5F);

    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(UnmadeEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> HALF =
            SynchedEntityData.defineId(UnmadeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(UnmadeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FALLEN =
            SynchedEntityData.defineId(UnmadeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WINGS =
            SynchedEntityData.defineId(UnmadeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BEAM =
            SynchedEntityData.defineId(UnmadeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> AIM =
            SynchedEntityData.defineId(UnmadeEntity.class, EntityDataSerializers.VECTOR3);

    private final ArrayDeque<Vec3> trail = new ArrayDeque<>();
    private UUID ritual;
    private UUID partner;
    private Vec3 center;
    private double radius = 12.0D;
    private int fallenTicks;
    private int orbCooldown = 60;
    private int haloCooldown = 60;
    private int blinkCooldown = 80;
    private int boltCooldown = 40;
    private int echoCooldown = 100;
    private int dashCooldown = 40;
    private int geyserCooldown = 100;
    private int beamCooldown = 80;

    public UnmadeEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER, Optional.empty());
        this.entityData.define(HALF, WHOLE);
        this.entityData.define(PHASE, MIRROR);
        this.entityData.define(FALLEN, false);
        this.entityData.define(WINGS, false);
        this.entityData.define(BEAM, 0);
        this.entityData.define(AIM, new Vector3f());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
    }

    public void setup(ServerPlayer owner, Vec3 center, double radius, UUID ritual, int half, double health) {
        this.entityData.set(OWNER, Optional.of(owner.getUUID()));
        this.entityData.set(HALF, half);
        this.center = center;
        this.radius = radius;
        this.ritual = ritual;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setItemSlot(slot, owner.getItemBySlot(slot).copy());
            this.setDropChance(slot, 0.0F);
        }
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Config.UNMADE_DAMAGE.get());
        this.setHealth((float) health);
        this.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
        this.setCustomName(owner.getDisplayName().copy().append(Component.literal(" ")).append(Component.translatable("entity." + BARMain.MOD_ID + ".unmade.suffix")));
        this.setCustomNameVisible(false);
    }

    public Optional<UUID> owner() { return this.entityData.get(OWNER); }
    public int half() { return this.entityData.get(HALF); }
    public int phase() { return this.entityData.get(PHASE); }
    public boolean fallen() { return this.entityData.get(FALLEN); }
    public boolean mimicWings() { return this.entityData.get(WINGS); }
    public int beam() { return this.entityData.get(BEAM); }

    public Vec3 aim() {
        Vector3f v = this.entityData.get(AIM);
        return new Vec3(v.x, v.y, v.z);
    }

    public boolean bloodSide() {
        return half() == BLOOD || (half() == WHOLE && phase() == RED);
    }

    public boolean lightSide() {
        return half() == LIGHT || (half() == WHOLE && phase() == GOLD);
    }

    public float cracks() {
        if (half() != WHOLE || phase() != MIRROR) return 1.0F;
        float fraction = getHealth() / Math.max(1.0F, getMaxHealth());
        return Mth.clamp((1.0F - fraction) / (1.0F - MIRROR_END), 0.0F, 1.0F);
    }

    public Vec3 beamOrigin(float partial) {
        return this.getPosition(partial).add(0.0D, 1.5D, 0.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;

        ServerPlayer owner = owner().map(id -> (ServerPlayer) level.getPlayerByUUID(id)).orElse(null);
        if (owner != null && owner.isAlive() && !fallen()) this.setTarget(owner);
        if (center != null && this.position().distanceToSqr(center) > (radius + 1.5D) * (radius + 1.5D)) {
            blink(level, center.add((this.random.nextDouble() - 0.5D) * 6.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 6.0D));
        }
        if (owner != null) {
            trail.addLast(owner.position());
            while (trail.size() > TRAIL_TICKS) trail.removeFirst();
        }

        DustParticleOptions aura = bloodSide() ? BLOOD_DUST : lightSide() ? LIGHT_DUST : VOID_DUST;
        if (this.tickCount % 3 == 0) {
            level.sendParticles(aura, getX(), getY() + 1.0D, getZ(), 2, 0.3, 0.6, 0.3, 0.0);
        }

        if (fallen()) {
            tickFallen(level, owner);
            return;
        }

        if (half() == WHOLE) {
            float fraction = getHealth() / getMaxHealth();
            if (phase() == MIRROR && fraction <= MIRROR_END) enterPhase(level, owner, RED, "phase_blood", ChatFormatting.DARK_RED);
            if (phase() == RED && fraction <= BLOOD_END) enterPhase(level, owner, GOLD, "phase_light", ChatFormatting.GOLD);
            if (fraction <= LIGHT_END) {
                split(level, owner);
                return;
            }
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;

        if (half() == WHOLE && phase() == MIRROR) tickMirror(level, owner);
        if (bloodSide()) tickBlood(level, target);
        if (lightSide()) tickLight(level, target);
    }

    private void tickMirror(ServerLevel level, ServerPlayer owner) {
        if (owner == null) return;
        this.entityData.set(WINGS, FlightSigilItem.isActiveOn(owner) && owner.getAbilities().flying);
        if (--echoCooldown <= 0 && trail.size() >= TRAIL_TICKS) {
            echoCooldown = 140;
            UnmadeTrailEntity echo = ModEntities.UNMADE_TRAIL.get().create(level);
            if (echo != null) {
                Vec3 start = trail.peekFirst();
                echo.moveTo(start.x, start.y, start.z, owner.getYRot(), 0.0F);
                echo.setup(owner, new ArrayList<>(trail), Config.UNMADE_DAMAGE.get().floatValue() * 0.6F);
                level.addFreshEntity(echo);
                level.playSound(null, start.x, start.y, start.z, SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 1.5F, 0.6F);
            }
        }
        if (--dashCooldown <= 0 && trail.size() >= 3) {
            Vec3[] path = trail.toArray(new Vec3[0]);
            double speed = path[path.length - 1].subtract(path[path.length - 3]).multiply(1.0D, 0.0D, 1.0D).length() * 0.5D;
            if (speed > 0.6D) {
                dashCooldown = 60;
                Vec3 dir = owner.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                if (dir.lengthSqr() > 1.0E-4D) dir = dir.normalize();
                this.setDeltaMovement(dir.x * 1.4D, 0.25D, dir.z * 1.4D);
                this.hurtMarked = true;
                level.sendParticles(VOID_DUST, getX(), getY() + 1.0D, getZ(), 20, 0.3, 0.6, 0.3, 0.0);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 1.2F, 0.6F);
            }
        }
    }

    private void tickBlood(ServerLevel level, LivingEntity target) {
        if (--orbCooldown <= 0) {
            orbCooldown = half() == BLOOD ? 80 : 60;
            Vec3 dir = target.getEyePosition().subtract(getEyePosition()).normalize();
            for (int i = -1; i <= 1; i++) {
                Vec3 spread = dir.yRot(i * 0.25F);
                BloodOrbEntity orb = new BloodOrbEntity(level, this, spread.x, spread.y, spread.z);
                orb.setPos(getX(), getEyeY() - 0.2D, getZ());
                level.addFreshEntity(orb);
            }
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 0.5F);
        }
        if (--geyserCooldown <= 0) {
            geyserCooldown = half() == BLOOD ? 160 : 180;
            geysers(level, this, target, Config.UNMADE_DAMAGE.get().floatValue());
        }
    }

    public static void geysers(ServerLevel level, Entity source, LivingEntity target, float damage) {
        for (int i = 0; i < 3; i++) {
            double a = i == 0 ? 0.0D : source.level().random.nextDouble() * Math.PI * 2.0D;
            double r = i == 0 ? 0.0D : 2.5D + source.level().random.nextDouble() * 2.0D;
            BloodGeyserEntity geyser = ModEntities.BLOOD_GEYSER.get().create(level);
            if (geyser == null) continue;
            geyser.moveTo(target.getX() + Math.cos(a) * r, target.getY(), target.getZ() + Math.sin(a) * r, 0.0F, 0.0F);
            geyser.setup(source, damage);
            level.addFreshEntity(geyser);
        }
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    private void tickLight(ServerLevel level, LivingEntity target) {
        if (beam() > 0) {
            tickBeam(level, target);
            return;
        }
        if (--blinkCooldown <= 0) {
            blinkCooldown = half() == LIGHT ? 110 : 80;
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 4.0D + this.random.nextDouble() * Math.max(1.0D, radius - 6.0D);
            Vec3 base = center == null ? position() : center;
            blink(level, base.add(Math.cos(a) * r, 0.0D, Math.sin(a) * r));
        }
        if (--haloCooldown <= 0) {
            haloCooldown = half() == LIGHT ? 120 : 90;
            HaloEntity halo = new HaloEntity(level, this, target.position().add(0.0D, 1.0D, 0.0D));
            level.addFreshEntity(halo);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.2F, 1.4F);
        }
        if (--boltCooldown <= 0) {
            boltCooldown = 60;
            for (int i = 0; i < 3; i++) {
                Vec3 dir = target.getEyePosition().subtract(getEyePosition()).normalize().yRot((i - 1) * 0.18F);
                LightBoltEntity bolt = new LightBoltEntity(level, this, dir.x, dir.y, dir.z);
                bolt.setPos(getX(), getEyeY(), getZ());
                level.addFreshEntity(bolt);
            }
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.5F, 1.6F);
        }
        if (--beamCooldown <= 0 && this.getSensing().hasLineOfSight(target)) {
            beamCooldown = 140;
            this.entityData.set(BEAM, 1);
            setAim(target.getEyePosition().add(0.0D, -0.4D, 0.0D));
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5F, 1.6F);
        }
    }

    private void setAim(Vec3 pos) {
        this.entityData.set(AIM, new Vector3f((float) pos.x, (float) pos.y, (float) pos.z));
    }

    private void tickBeam(ServerLevel level, LivingEntity target) {
        int c = beam();
        this.getNavigation().stop();
        if (c < BEAM_LOCK) setAim(target.getEyePosition().add(0.0D, -0.4D, 0.0D));
        if (c == BEAM_LOCK) level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 2.0F);
        if (c == BEAM_CHARGE) fireBeam(level, this, beamOrigin(1.0F), aim(), target, Config.UNMADE_DAMAGE.get().floatValue(), BEAM_RANGE, this::setAim);
        this.entityData.set(BEAM, c >= BEAM_CHARGE + BEAM_FLASH ? 0 : c + 1);
    }

    public static void fireBeam(ServerLevel level, LivingEntity source, Vec3 from, Vec3 aim, LivingEntity target, float damage, double range,
                                Consumer<Vec3> end) {
        Vec3 dir = aim.subtract(from);
        if (dir.lengthSqr() < 1.0E-4D) dir = target.getEyePosition().subtract(from);
        Vec3 to = from.add(dir.normalize().scale(range));
        HitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source));
        if (block.getType() != HitResult.Type.MISS) to = block.getLocation();
        if (target.getBoundingBox().inflate(0.35D).clip(from, to).isPresent()) {
            target.hurt(source.damageSources().indirectMagic(source, source), damage);
            to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        }
        end.accept(to);
        Vec3 step = to.subtract(from);
        int points = (int) Math.max(4, step.length() * 2.0D);
        for (int i = 0; i <= points; i++) {
            Vec3 p = from.add(step.scale(i / (double) points));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
        level.sendParticles(ParticleTypes.FLASH, to.x, to.y, to.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, source.getX(), source.getY(), source.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 1.8F);
    }

    private void blink(ServerLevel level, Vec3 to) {
        level.sendParticles(VOID_DUST, getX(), getY() + 1.0D, getZ(), 30, 0.3, 0.8, 0.3, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0D, getZ(), 12, 0.3, 0.8, 0.3, 0.05);
        double y = center == null ? to.y : center.y;
        this.teleportTo(to.x, y, to.z);
        this.fallDistance = 0.0F;
        level.sendParticles(VOID_DUST, getX(), getY() + 1.0D, getZ(), 30, 0.3, 0.8, 0.3, 0.0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    private void enterPhase(ServerLevel level, ServerPlayer owner, int phase, String key, ChatFormatting color) {
        this.entityData.set(PHASE, phase);
        this.entityData.set(WINGS, false);
        DustParticleOptions dust = phase == RED ? BLOOD_DUST : LIGHT_DUST;
        level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 2, 0, 0, 0, 0);
        level.sendParticles(dust, getX(), getY() + 1.0D, getZ(), 80, 0.6, 1.0, 0.6, 0.0);
        if (phase == RED) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5F, 0.6F);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
        } else {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 1.4F);
            level.sendParticles(BLOOD_DUST, getX(), getY() + 1.0D, getZ(), 40, 0.5, 1.0, 0.5, 0.0);
        }
        if (owner != null) owner.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + "." + key)
                .withStyle(color, ChatFormatting.BOLD), true);
    }

    private void split(ServerLevel level, ServerPlayer owner) {
        if (owner == null) return;
        double halfHealth = Config.UNMADE_HEALTH.get() * 0.2D;
        this.entityData.set(HALF, BLOOD);
        this.entityData.set(BEAM, 0);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(halfHealth);
        this.setHealth((float) halfHealth);

        UnmadeEntity other = ModEntities.UNMADE.get().create(level);
        if (other == null) return;
        Vec3 side = owner.position().subtract(position()).cross(new Vec3(0.0D, 1.0D, 0.0D));
        side = side.lengthSqr() < 1.0E-4D ? new Vec3(2.0D, 0.0D, 0.0D) : side.normalize().scale(2.5D);
        other.moveTo(getX() + side.x, getY(), getZ() + side.z, getYRot(), 0.0F);
        other.setup(owner, center == null ? position() : center, radius, ritual, LIGHT, halfHealth);
        this.partner = other.getUUID();
        other.partner = this.getUUID();
        level.addFreshEntity(other);
        if (level.getEntity(ritual) instanceof ApotheosisRitualEntity rite) rite.registerUnmade(other);

        Vec3 at = position().add(0.0D, 1.0D, 0.0D);
        level.sendParticles(ParticleTypes.FLASH, at.x, at.y, at.z, 3, 0, 0, 0, 0);
        level.sendParticles(BLOOD_DUST, at.x, at.y, at.z, 60, 0.8, 1.0, 0.8, 0.0);
        level.sendParticles(LIGHT_DUST, at.x, at.y, at.z, 60, 0.8, 1.0, 0.8, 0.0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.0F, 1.2F);
        owner.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + ".phase_split")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
    }

    private void tickFallen(ServerLevel level, ServerPlayer owner) {
        this.setDeltaMovement(0.0D, Math.min(0.0D, getDeltaMovement().y), 0.0D);
        if (this.tickCount % 2 == 0) {
            level.sendParticles(VOID_DUST, getX(), getY() + 0.4D, getZ(), 3, 0.4, 0.2, 0.4, 0.0);
        }
        if (fallenTicks % 20 == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.5F, 1.3F);
        }
        if (--fallenTicks > 0) return;
        this.entityData.set(FALLEN, false);
        this.setNoAi(false);
        this.setHealth(getMaxHealth() * 0.5F);
        level.sendParticles(half() == BLOOD ? BLOOD_DUST : LIGHT_DUST, getX(), getY() + 1.0D, getZ(), 50, 0.5, 1.0, 0.5, 0.0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.0F, 0.6F);
        if (owner != null) owner.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + ".half_rises")
                .withStyle(ChatFormatting.RED), true);
    }

    private UnmadeEntity partner() {
        if (partner == null || !(this.level() instanceof ServerLevel level)) return null;
        Entity entity = level.getEntity(partner);
        return entity instanceof UnmadeEntity unmade && unmade.isAlive() ? unmade : null;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (fallen() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!this.level().isClientSide && half() != WHOLE && amount >= getHealth()
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            UnmadeEntity other = partner();
            if (other != null && !other.fallen()) {
                fall();
                return true;
            }
        }
        return super.hurt(source, amount);
    }

    private void fall() {
        this.entityData.set(FALLEN, true);
        this.entityData.set(BEAM, 0);
        this.fallenTicks = FALLEN_TICKS;
        this.setHealth(1.0F);
        this.setNoAi(true);
        this.setTarget(null);
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.5F, 0.8F);
            owner().map(id -> level.getPlayerByUUID(id)).ifPresent(p -> p.displayClientMessage(
                    Component.translatable("apotheosis." + BARMain.MOD_ID + ".half_falls").withStyle(ChatFormatting.YELLOW), true));
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && bloodSide()) {
            this.heal((float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.3D));
            if (this.level() instanceof ServerLevel level) {
                Vec3 from = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
                Vec3 to = this.position().add(0.0D, 1.2D, 0.0D);
                for (int i = 0; i <= 8; i++) {
                    Vec3 p = from.lerp(to, i / 8.0D);
                    level.sendParticles(BLOOD_DUST, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
                }
            }
        }
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(this.level() instanceof ServerLevel level)) return;
        UnmadeEntity other = partner();
        if (other != null && other.fallen()) {
            other.entityData.set(FALLEN, false);
            other.kill();
        }
        level.sendParticles(VOID_DUST, getX(), getY() + 1.0D, getZ(), 80, 0.5, 1.0, 0.5, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0D, getZ(), 40, 0.5, 1.0, 0.5, 0.1);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
        if (ritual != null && level.getEntity(ritual) instanceof ApotheosisRitualEntity rite) rite.onUnmadeDeath(this);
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
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        owner().ifPresent(id -> tag.putUUID("Owner", id));
        if (ritual != null) tag.putUUID("Ritual", ritual);
        if (partner != null) tag.putUUID("Partner", partner);
        if (center != null) {
            tag.putDouble("CX", center.x);
            tag.putDouble("CY", center.y);
            tag.putDouble("CZ", center.z);
        }
        tag.putDouble("Radius", radius);
        tag.putInt("Half", half());
        tag.putInt("Phase", phase());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) this.entityData.set(OWNER, Optional.of(tag.getUUID("Owner")));
        if (tag.hasUUID("Ritual")) ritual = tag.getUUID("Ritual");
        if (tag.hasUUID("Partner")) partner = tag.getUUID("Partner");
        if (tag.contains("CX")) center = new Vec3(tag.getDouble("CX"), tag.getDouble("CY"), tag.getDouble("CZ"));
        radius = tag.contains("Radius") ? tag.getDouble("Radius") : 12.0D;
        this.entityData.set(HALF, tag.getInt("Half"));
        this.entityData.set(PHASE, tag.getInt("Phase"));
    }
}
