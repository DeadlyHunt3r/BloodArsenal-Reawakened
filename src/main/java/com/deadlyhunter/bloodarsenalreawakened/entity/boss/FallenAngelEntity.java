package com.deadlyhunter.bloodarsenalreawakened.entity.boss;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.HaloEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.LightSpearEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.AngelArenaData;
import com.deadlyhunter.bloodarsenalreawakened.world.SeraphArena;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class FallenAngelEntity extends AbstractBoss {
    public static final int NONE = 0;
    public static final int SMITE = 1;
    public static final int THROW = 2;
    public static final int SWEEP = 3;
    public static final int LUNGE = 4;
    public static final int BURST = 5;
    public static final int FLASH = 6;
    public static final int FALL = 7;
    public static final int STUN = 8;
    public static final int DESCEND = 9;
    public static final int DEATH = 10;

    public static final int SWEEP_WINDUP = 16;
    public static final int LUNGE_WINDUP = 12;
    public static final int LUNGE_DASH = 8;
    public static final int BURST_WINDUP = 20;
    public static final int FLASH_WINDUP = 30;
    public static final int FALL_TICKS = 70;
    public static final int FALL_PLUNGE = 22;
    public static final double SWEEP_RANGE = 5.5D;
    public static final float SWEEP_ARC = 65.0F;

    private static final EntityDataAccessor<Boolean> DATA_FLYING =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ACTION =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_ID =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BURN =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> CRACKS =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<BlockPos>> HOME =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Integer> BELL =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BELL_ID =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHIELDED =
            SynchedEntityData.defineId(FallenAngelEntity.class, EntityDataSerializers.BOOLEAN);

    private static final UUID ENRAGE_SPEED_ID = UUID.fromString("c1d2e3f4-aa55-4b66-8c77-d9e0f1a2b333");
    private static final UUID STATUE_SLOW_ID = UUID.fromString("5e7a7b1e-0d2c-4f1a-9a21-3c4d5e6f7a80");

    private static final double HOVER_HEIGHT = 8.0D;
    private static final int DESCENT_TICKS = 80;
    private static final int ABANDON_TICKS = 600;
    private static final int DEATH_TICKS = 100;
    private static final int SHOW_INTERVAL = 25;

    private enum Shield {
        NONE,
        SHOWING,
        AWAITING,
        STUNNED
    }

    private int phase = 1;
    private boolean enraged;
    private int descentTicks;
    private int idleTicks;
    private int smiteCd = 50;
    private int haloCd = 120;
    private int summonCd = 200;
    private int burstCd = 40;
    private int flashCd = 220;
    private int sweepCd = 30;
    private int lungeCd = 80;
    private int actionTicks;
    private Vec3 lungeDir = Vec3.ZERO;
    private final Set<UUID> lungeHit = new HashSet<>();
    private boolean landed;
    private Shield shield = Shield.NONE;
    private final int[] order = {0, 1, 2, 3};
    private int showStep;
    private int showTimer;
    private int inputIndex;
    private int stunTicks;
    private boolean statuesAwoken;
    private int lastShieldMessage = -100;
    private final Set<UUID> warnedPlayers = new HashSet<>();
    private boolean lootPending;
    private boolean finishing;
    private boolean killedByPlayer;
    private int clientActionStart;
    private int clientBellStart = -1000;

    private long arenaKey = Long.MIN_VALUE;

    public FallenAngelEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.bossEvent().setCreateWorldFog(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, Config.FALLEN_ANGEL_HEALTH.getDefault())
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, Config.FALLEN_ANGEL_DAMAGE.getDefault())
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    public void setArenaKey(long key) {
        this.arenaKey = key;
    }

    public void beginDescent() {
        this.descentTicks = DESCENT_TICKS;
        this.setNoGravity(true);
        this.setFlying(true);
        setAction(DESCEND);
    }

    @Override
    public void setHome(BlockPos home, int leashRadius) {
        super.setHome(home, leashRadius);
        this.entityData.set(HOME, Optional.of(home.immutable()));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FLYING, false);
        this.entityData.define(ACTION, NONE);
        this.entityData.define(ACTION_ID, 0);
        this.entityData.define(PHASE, 1);
        this.entityData.define(BURN, 0.0F);
        this.entityData.define(CRACKS, 0);
        this.entityData.define(HOME, Optional.empty());
        this.entityData.define(BELL, -1);
        this.entityData.define(BELL_ID, 0);
        this.entityData.define(SHIELDED, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACTION_ID.equals(key)) clientActionStart = this.tickCount;
        if (BELL_ID.equals(key)) clientBellStart = this.tickCount;
    }

    public boolean isFlying() { return this.entityData.get(DATA_FLYING); }
    public int action() { return this.entityData.get(ACTION); }
    public int phase() { return this.entityData.get(PHASE); }
    public float burn() { return this.entityData.get(BURN); }
    public int cracks() { return this.entityData.get(CRACKS); }
    public int bell() { return this.entityData.get(BELL); }
    public boolean shielded() { return this.entityData.get(SHIELDED); }
    public Optional<BlockPos> altar() { return this.entityData.get(HOME); }

    public float actionTime(float partial) {
        return this.tickCount - clientActionStart + partial;
    }

    public float bellTime(float partial) {
        return this.tickCount - clientBellStart + partial;
    }

    public boolean swordDrawn() {
        return phase() >= 2 && action() != DEATH;
    }

    private void setFlying(boolean flying) {
        if (isFlying() != flying) this.entityData.set(DATA_FLYING, flying);
    }

    private void setAction(int action) {
        this.entityData.set(ACTION, action);
        this.entityData.set(ACTION_ID, this.entityData.get(ACTION_ID) + 1);
        actionTicks = 0;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected Component bossBarName() {
        return Component.translatable("entity." + BARMain.MOD_ID + ".fallen_angel");
    }

    @Override
    protected BossEvent.BossBarColor bossBarColor() {
        return BossEvent.BossBarColor.YELLOW;
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;

        BlockPos altar = home();
        if (altar != null) lockArena(sl, altar);

        if (descentTicks > 0) {
            tickDescent(sl);
            return;
        }
        if (checkAbandoned(sl, altar)) return;

        tickCooldowns();
        if (action() == FALL) {
            tickFall(sl, altar);
            return;
        }
        updatePhase(sl, altar);

        LivingEntity target = this.getTarget();
        if (tickAction(sl, target)) return;

        switch (phase) {
            case 1 -> phaseOne(sl, target, altar);
            case 2 -> phaseTwo(sl, target, altar);
            default -> phaseThree(sl, target, altar);
        }
    }

    private void tickDescent(ServerLevel sl) {
        if (descentTicks == DESCENT_TICKS) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
            announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".angel.phase1.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                    Component.translatable("boss." + BARMain.MOD_ID + ".angel.phase1.subtitle").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC));
        }
        if (action() != DESCEND) setAction(DESCEND);
        descentTicks--;
        this.setDeltaMovement(0.0D, -0.25D, 0.0D);
        this.getNavigation().stop();
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.4D, getZ(), 8, 0.6D, 1.2D, 0.6D, 0.02D);
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                getX(), getY() + 2.0D, getZ(), 3, 1.2D, 0.6D, 1.2D, 0.02D);
        if (descentTicks == 0) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_HURT, SoundSource.HOSTILE, 3.0F, 0.4F);
            sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.4D, getZ(), 2, 0.0D, 0.0D, 0.0D, 0.0D);
            setAction(NONE);
        }
    }

    private boolean checkAbandoned(ServerLevel sl, BlockPos altar) {
        if (sl.getNearestPlayer(this, 56.0D) != null) {
            idleTicks = 0;
            return false;
        }
        if (++idleTicks < ABANDON_TICKS) return false;
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0D, getZ(), 120, 0.8D, 2.0D, 0.8D, 0.1D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 0.6F);
        killMinions(sl);
        this.discard();
        return true;
    }

    private void tickCooldowns() {
        if (smiteCd > 0) smiteCd--;
        if (haloCd > 0) haloCd--;
        if (summonCd > 0) summonCd--;
        if (burstCd > 0) burstCd--;
        if (flashCd > 0) flashCd--;
        if (sweepCd > 0) sweepCd--;
        if (lungeCd > 0) lungeCd--;
    }

    private void updatePhase(ServerLevel sl, BlockPos altar) {
        float frac = this.getHealth() / this.getMaxHealth();
        int computed = frac > 0.66F ? 1 : frac > 0.33F ? 2 : 3;
        if (computed <= phase) return;
        phase = computed;
        this.entityData.set(PHASE, phase);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.6F);
        if (phase == 2) {
            landed = false;
            setAction(FALL);
            this.getNavigation().stop();
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_DEATH, SoundSource.HOSTILE, 3.0F, 0.4F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 3.0F, 0.5F);
            announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".angel.phase2.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                    Component.translatable("boss." + BARMain.MOD_ID + ".angel.phase2.subtitle").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC));
        } else {
            applyEnrage();
            setAction(NONE);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5D, getZ(), 160, 1.4D, 2.0D, 1.4D, 0.15D);
            announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".angel.phase3.title").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD),
                    Component.translatable("boss." + BARMain.MOD_ID + ".angel.phase3.subtitle").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
            if (altar != null) beginSequence(sl);
        }
    }

    private void tickFall(ServerLevel sl, BlockPos altar) {
        int e = ++actionTicks;
        this.getNavigation().stop();
        float burn = Mth.clamp(e / 24.0F, 0.0F, 1.0F);
        if (burn > burn()) this.entityData.set(BURN, burn);
        if (e < FALL_PLUNGE) {
            setFlying(true);
            this.setNoGravity(true);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6D).add(0.0D, 0.015D, 0.0D));
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 2.6D, getZ(), 10, 1.6D, 0.8D, 1.6D, 0.04D);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 2.6D, getZ(), 6, 1.4D, 0.8D, 1.4D, 0.02D);
            sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                    getX(), getY() + 2.4D, getZ(), 4, 1.6D, 0.8D, 1.6D, 0.06D);
            if (e % 5 == 0) sl.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.6F);
            return;
        }
        if (!landed) {
            setFlying(false);
            this.setNoGravity(false);
            Vec3 center = altar != null ? Vec3.atBottomCenterOf(altar) : position();
            Vec3 pull = center.subtract(position()).multiply(1.0D, 0.0D, 1.0D).scale(0.05D);
            this.setDeltaMovement(pull.x, -1.6D, pull.z);
            this.fallDistance = 0.0F;
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 2.0D, getZ(), 4, 0.6D, 1.0D, 0.6D, 0.02D);
            if (this.onGround() || e > FALL_PLUNGE + 30) crater(sl, altar);
            return;
        }
        if (e >= FALL_TICKS) {
            setAction(NONE);
            groundMode();
        }
    }

    private void crater(ServerLevel sl, BlockPos altar) {
        landed = true;
        actionTicks = Math.max(actionTicks, FALL_PLUNGE + 12);
        float dmg = Config.ANGEL_BURST_DAMAGE.get().floatValue();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0D, 3.0D, 7.0D))) {
            if (!isEnemy(e)) continue;
            e.hurt(this.damageSources().mobAttack(this), dmg);
            Vec3 dir = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            dir = dir.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : dir.normalize();
            e.setDeltaMovement(dir.x * 1.6D, 0.8D, dir.z * 1.6D);
            e.hurtMarked = true;
        }
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.5D, getZ(), 1, 0, 0, 0, 0);
        sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 2, 0, 0, 0, 0);
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                getX(), getY() + 1.0D, getZ(), 80, 2.5D, 1.0D, 2.5D, 0.2D);
        for (int i = 1; i <= 4; i++) ring(sl, getX(), getY() + 0.2D, getZ(), i * 1.8D, 20 + i * 10, ParticleTypes.END_ROD);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.6F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.4F);
        awakenStatues(sl, altar);
    }

    private boolean tickAction(ServerLevel sl, LivingEntity target) {
        int action = action();
        if (action == NONE || action == STUN || action == DESCEND || action == DEATH) return false;
        int e = ++actionTicks;
        switch (action) {
            case SMITE -> {
                if (e >= 18) setAction(NONE);
                return false;
            }
            case THROW -> {
                if (e >= 14) setAction(NONE);
                return false;
            }
            case SWEEP -> {
                hold();
                if (target != null && e < SWEEP_WINDUP - 4) faceTarget(target);
                if (e == SWEEP_WINDUP) doSweep(sl);
                if (e >= SWEEP_WINDUP + 8) {
                    setAction(NONE);
                    sweepCd = enraged ? 28 : 40;
                }
                return true;
            }
            case LUNGE -> {
                if (e < LUNGE_WINDUP) {
                    hold();
                    if (target != null) {
                        faceTarget(target);
                        lungeDir = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize();
                    }
                    return true;
                }
                if (e == LUNGE_WINDUP) {
                    lungeHit.clear();
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.HOSTILE, 2.0F, 1.2F);
                }
                if (e < LUNGE_WINDUP + LUNGE_DASH) {
                    this.setDeltaMovement(lungeDir.x * 1.3D, this.getDeltaMovement().y, lungeDir.z * 1.3D);
                    sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.6D, getZ(), 4, 0.3D, 0.6D, 0.3D, 0.01D);
                    float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7F;
                    for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.2D))) {
                        if (!isEnemy(hit) || !lungeHit.add(hit.getUUID())) continue;
                        hit.hurt(this.damageSources().mobAttack(this), dmg);
                        hit.setDeltaMovement(lungeDir.x * 1.2D, 0.5D, lungeDir.z * 1.2D);
                        hit.hurtMarked = true;
                    }
                    return true;
                }
                hold();
                if (e >= LUNGE_WINDUP + LUNGE_DASH + 10) {
                    setAction(NONE);
                    lungeCd = enraged ? 70 : 100;
                }
                return true;
            }
            case BURST -> {
                hold();
                if (e % 2 == 0) ring(sl, getX(), getY() + 0.1D, getZ(), 5.0D, 30, ParticleTypes.END_ROD);
                if (e >= BURST_WINDUP) {
                    doBurst(sl);
                    burstCd = 80;
                    setAction(NONE);
                }
                return true;
            }
            case FLASH -> {
                hold();
                sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.4D, getZ(), 6, 0.4D, 0.6D, 0.4D, 0.08D);
                if (e % 6 == 0) {
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2.0F,
                            0.6F + e / (float) FLASH_WINDUP);
                }
                if (e >= FLASH_WINDUP) {
                    doFlash(sl);
                    flashCd = phase >= 3 ? 200 : 260;
                    setAction(NONE);
                }
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void hold() {
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x * 0.5D, isFlying() ? motion.y * 0.5D : motion.y, motion.z * 0.5D);
    }

    private void phaseOne(ServerLevel sl, LivingEntity target, BlockPos altar) {
        flyToward(target, altar, 0.42D);
        if (target == null) return;
        if (smiteCd <= 0) {
            callSpears(sl, altar, 1, 0);
            smiteCd = 55;
        }
        if (haloCd <= 0) {
            throwHalo(sl, target);
            haloCd = 110;
        }
        if (summonCd <= 0) {
            summonMinions(sl, target, 2, 1);
            summonCd = 360;
        }
    }

    private void phaseTwo(ServerLevel sl, LivingEntity target, BlockPos altar) {
        groundMode();
        if (target == null) return;
        double dist = this.distanceToSqr(target);
        if (burstCd <= 0 && dist < 9.0D && this.random.nextInt(3) == 0) {
            setAction(BURST);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 2.0F, 0.8F);
            return;
        }
        if (sweepCd <= 0 && dist < SWEEP_RANGE * SWEEP_RANGE) {
            setAction(SWEEP);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_EQUIP_GOLD, SoundSource.HOSTILE, 2.0F, 0.6F);
            return;
        }
        if (lungeCd <= 0 && dist > 36.0D && dist < 196.0D) {
            setAction(LUNGE);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 2.0F, 0.6F);
            return;
        }
        if (flashCd <= 0) {
            setAction(FLASH);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 2.0F, 1.4F);
            return;
        }
        if (smiteCd <= 0) {
            callSpears(sl, altar, 1, 0);
            smiteCd = 100;
        }
        if (summonCd <= 0) {
            summonMinions(sl, target, 1, 0);
            summonCd = 420;
        }
    }

    private void phaseThree(ServerLevel sl, LivingEntity target, BlockPos altar) {
        if (altar != null && this.tickCount % 40 == 0) {
            for (Player p : arenaPlayers(sl, altar)) {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false), this);
            }
        }
        if (shield == Shield.STUNNED) {
            tickStun(sl);
            return;
        }
        if (altar != null) {
            Vec3 above = Vec3.atCenterOf(altar).add(0.0D, HOVER_HEIGHT, 0.0D);
            setFlying(true);
            this.setNoGravity(true);
            this.getNavigation().stop();
            Vec3 diff = above.subtract(this.position());
            Vec3 want = diff.length() > 0.6D ? diff.normalize().scale(0.4D) : Vec3.ZERO;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85D).add(want.scale(0.15D)));
            if (target != null) faceTarget(target);
        } else {
            flyToward(target, null, 0.6D);
        }
        if (shield == Shield.SHOWING) tickSequence(sl, altar);
        if (target == null) return;
        if (flashCd <= 0) {
            setAction(FLASH);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 2.0F, 1.4F);
            return;
        }
        if (smiteCd <= 0) {
            callSpears(sl, altar, 2, 3);
            smiteCd = 75;
        }
        if (haloCd <= 0) {
            throwHalo(sl, target);
            haloCd = 90;
        }
        if (summonCd <= 0) {
            summonMinions(sl, target, 0, 2);
            summonCd = 400;
        }
    }

    private void beginSequence(ServerLevel sl) {
        for (int i = 3; i > 0; i--) {
            int j = this.random.nextInt(i + 1);
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }
        shield = Shield.SHOWING;
        this.entityData.set(SHIELDED, true);
        showStep = 0;
        showTimer = 30;
        inputIndex = 0;
    }

    private void tickSequence(ServerLevel sl, BlockPos altar) {
        if (altar == null || --showTimer > 0) return;
        if (showStep >= 4) {
            shield = Shield.AWAITING;
            this.entityData.set(BELL, -1);
            for (Player p : arenaPlayers(sl, altar)) {
                p.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".seraph_ring_bells")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
            }
            return;
        }
        BlockPos bell = SeraphArena.bells(altar).get(order[showStep]);
        this.entityData.set(BELL, order[showStep]);
        this.entityData.set(BELL_ID, this.entityData.get(BELL_ID) + 1);
        sl.sendParticles(ParticleTypes.FLASH, bell.getX() + 0.5D, bell.getY() + 1.0D, bell.getZ() + 0.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.playSound(null, bell, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2.0F, 0.6F + showStep * 0.25F);
        showStep++;
        showTimer = SHOW_INTERVAL;
    }

    public void onBellRung(ServerLevel sl, BlockPos bell, Player player) {
        BlockPos altar = home();
        if (altar == null || phase < 3 || shield != Shield.AWAITING || !this.isAlive()) return;
        int index = SeraphArena.bells(altar).indexOf(bell);
        if (index < 0) return;
        if (index != order[inputIndex]) {
            smiteNow(sl, player.position(), Config.ANGEL_JUDGMENT_DAMAGE.get().floatValue());
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".seraph_wrong_bell")
                    .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC), true);
            beginSequence(sl);
            return;
        }
        inputIndex++;
        sl.sendParticles(ParticleTypes.END_ROD, bell.getX() + 0.5D, bell.getY() + 1.0D, bell.getZ() + 0.5D, 20, 0.3D, 0.5D, 0.3D, 0.05D);
        if (inputIndex < 4) return;

        shield = Shield.STUNNED;
        this.entityData.set(SHIELDED, false);
        this.entityData.set(CRACKS, Math.min(4, cracks() + 1));
        stunTicks = Config.ANGEL_STUN_TICKS.get();
        groundMode();
        setAction(STUN);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 3.0F, 0.5F);
        sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.4D, getZ(), 3, 0.0D, 0.0D, 0.0D, 0.0D);
        announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".angel.stunned.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                Component.translatable("boss." + BARMain.MOD_ID + ".angel.stunned.subtitle").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC));
    }

    private void tickStun(ServerLevel sl) {
        groundMode();
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        if (this.tickCount % 4 == 0) {
            sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                    getX(), getY() + 2.0D, getZ(), 2, 0.6D, 0.4D, 0.6D, 0.02D);
        }
        if (--stunTicks > 0) return;
        setAction(NONE);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 1.2F);
        beginSequence(sl);
    }

    private void groundMode() {
        setFlying(false);
        this.setNoGravity(false);
    }

    private void flyToward(LivingEntity target, BlockPos altar, double speed) {
        setFlying(true);
        this.setNoGravity(true);
        this.getNavigation().stop();
        this.fallDistance = 0.0F;
        Vec3 desired;
        if (target != null) desired = target.position().add(0.0D, HOVER_HEIGHT, 0.0D);
        else if (altar != null) desired = Vec3.atCenterOf(altar).add(0.0D, HOVER_HEIGHT, 0.0D);
        else desired = this.position();
        if (altar != null) {
            Vec3 center = Vec3.atCenterOf(altar);
            Vec3 flat = new Vec3(desired.x - center.x, 0.0D, desired.z - center.z);
            if (flat.length() > SeraphArena.RADIUS - 4) {
                flat = flat.normalize().scale(SeraphArena.RADIUS - 4);
                desired = new Vec3(center.x + flat.x, desired.y, center.z + flat.z);
            }
        }
        Vec3 diff = desired.subtract(this.position());
        Vec3 want = diff.length() > 0.6D ? diff.normalize().scale(speed) : Vec3.ZERO;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.85D).add(want.scale(0.15D)));
        if (target != null) faceTarget(target);
    }

    private void doSweep(ServerLevel sl) {
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.85F;
        Vec3 facing = Vec3.directionFromRotation(0.0F, this.getYRot());
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SWEEP_RANGE, 2.0D, SWEEP_RANGE))) {
            if (!isEnemy(e)) continue;
            Vec3 to = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            if (to.length() > SWEEP_RANGE + e.getBbWidth() * 0.5D) continue;
            if (to.lengthSqr() > 1.0D && facing.dot(to.normalize()) < Mth.cos(SWEEP_ARC * Mth.DEG_TO_RAD)) continue;
            e.hurt(this.damageSources().mobAttack(this), dmg);
            Vec3 push = to.lengthSqr() < 1.0E-4D ? facing : to.normalize();
            e.setDeltaMovement(push.x * 1.1D, 0.45D, push.z * 1.1D);
            e.hurtMarked = true;
        }
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.5F, 0.6F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 1.5F, 1.4F);
        for (int i = 0; i < 18; i++) {
            float a = (this.getYRot() + 90.0F - SWEEP_ARC + i * (SWEEP_ARC * 2.0F / 17.0F)) * Mth.DEG_TO_RAD;
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + Math.cos(a) * 3.5D, getY() + 1.4D, getZ() + Math.sin(a) * 3.5D, 1, 0, 0, 0, 0);
        }
    }

    private void doBurst(ServerLevel sl) {
        double radius = 5.0D;
        float dmg = Config.ANGEL_BURST_DAMAGE.get().floatValue() * (enraged ? 1.3F : 1.0F);
        DamageSource src = this.damageSources().mobAttack(this);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius, 2.0D, radius))) {
            if (!isEnemy(e)) continue;
            e.hurt(src, dmg);
            Vec3 dir = e.position().subtract(this.position()).normalize();
            e.push(dir.x * 1.4D, 0.7D, dir.z * 1.4D);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0), this);
        }
        for (int i = 1; i <= 3; i++) ring(sl, getX(), getY() + 0.3D, getZ(), i * 1.8D, 24 + i * 10, ParticleTypes.END_ROD);
        sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.8F);
    }

    private void doFlash(ServerLevel sl) {
        Vec3 eye = this.getEyePosition();
        float dmg = Config.ANGEL_FLASH_DAMAGE.get().floatValue();
        for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0D), this::isEnemy)) {
            if (!lookingAt(p)) continue;
            p.hurt(this.damageSources().indirectMagic(this, this), dmg);
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0), this);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
        }
        sl.sendParticles(ParticleTypes.FLASH, eye.x, eye.y, eye.z, 4, 0.5D, 0.5D, 0.5D, 0.0D);
        sl.sendParticles(ParticleTypes.END_ROD, eye.x, eye.y, eye.z, 200, 2.0D, 2.0D, 2.0D, 0.3D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.HOSTILE, 3.0F, 0.6F);
    }

    public boolean lookingAt(Player p) {
        Vec3 toBoss = this.getEyePosition().subtract(p.getEyePosition()).normalize();
        Vec3 look = p.getViewVector(1.0F).normalize();
        return look.dot(toBoss) >= 0.6D && p.hasLineOfSight(this);
    }

    private void callSpears(ServerLevel sl, BlockPos altar, int perPlayer, int extra) {
        setAction(SMITE);
        List<Player> players = altar != null ? arenaPlayers(sl, altar)
                : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0D), this::isEnemy);
        float dmg = Config.ANGEL_SMITE_DAMAGE.get().floatValue();
        for (Player p : players) {
            for (int i = 0; i < perPlayer; i++) {
                Vec3 at = p.position().add((this.random.nextDouble() - 0.5D) * (i == 0 ? 1.0D : 5.0D), 0.0D,
                        (this.random.nextDouble() - 0.5D) * (i == 0 ? 1.0D : 5.0D));
                spear(sl, at, dmg);
            }
        }
        if (altar != null) {
            for (int i = 0; i < extra; i++) {
                double a = this.random.nextDouble() * Math.PI * 2.0D;
                double r = this.random.nextDouble() * (SeraphArena.RADIUS - 3);
                spear(sl, Vec3.atBottomCenterOf(altar).add(Math.cos(a) * r, 0.0D, Math.sin(a) * r), dmg);
            }
        }
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 2.0F, 1.4F);
    }

    private void spear(ServerLevel sl, Vec3 at, float damage) {
        BlockPos pos = BlockPos.containing(at);
        for (int i = 0; i < 6 && sl.getBlockState(pos.below()).isAir(); i++) pos = pos.below();
        LightSpearEntity spear = ModEntities.LIGHT_SPEAR.get().create(sl);
        if (spear == null) return;
        spear.moveTo(at.x, pos.getY(), at.z, this.random.nextFloat() * 360.0F, 0.0F);
        spear.setup(this, damage);
        sl.addFreshEntity(spear);
    }

    private void smiteNow(ServerLevel sl, Vec3 at, float damage) {
        spear(sl, at, damage);
    }

    private void throwHalo(ServerLevel sl, LivingEntity target) {
        setAction(THROW);
        Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        Vec3 from = this.getEyePosition();
        Vec3 dir = aim.subtract(from);
        Vec3 end = from.add(dir.normalize().scale(Math.min(24.0D, dir.length() + 4.0D)));
        sl.addFreshEntity(new HaloEntity(sl, this, end));
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 2.0F, 1.2F);
    }

    private void summonMinions(ServerLevel sl, LivingEntity target, int cherubs, int wisps) {
        if (countLiveMinions(sl) >= Config.ANGEL_MAX_MINIONS.get()) return;
        for (int i = 0; i < cherubs + wisps; i++) {
            Mob minion = i < cherubs ? ModEntities.CHERUB.get().create(sl) : ModEntities.LUMEN_WISP.get().create(sl);
            if (minion == null) continue;
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            minion.moveTo(getX() + Math.cos(a) * 2.5D, getY() + 1.0D, getZ() + Math.sin(a) * 2.5D, this.getYRot(), 0.0F);
            minion.setTarget(target);
            minion.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
            sl.addFreshEntity(minion);
            trackMinion(minion);
            sl.sendParticles(ParticleTypes.END_ROD, minion.getX(), minion.getY() + 0.5D, minion.getZ(), 20, 0.3D, 0.4D, 0.3D, 0.05D);
        }
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.6F, 1.3F);
    }

    private void awakenStatues(ServerLevel sl, BlockPos altar) {
        if (statuesAwoken || altar == null) return;
        statuesAwoken = true;
        for (BlockPos pos : SeraphArena.alcoves(altar)) {
            Mob statue = ModEntities.GILDED_STATUE.get().create(sl);
            if (statue == null) continue;
            statue.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, this.random.nextFloat() * 360.0F, 0.0F);
            statue.finalizeSpawn(sl, sl.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
            statue.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
            AttributeInstance speed = statue.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.addPermanentModifier(new AttributeModifier(STATUE_SLOW_ID, "seraph_statue", -0.3D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
            sl.addFreshEntity(statue);
            trackMinion(statue);
            sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 30, 0.3D, 0.8D, 0.3D, 0.05D);
        }
        sl.playSound(null, altar, SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    private void killMinions(ServerLevel sl) {
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(48.0D),
                le -> le.isAlive() && le.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion"))) {
            e.kill();
        }
    }

    private void lockArena(ServerLevel sl, BlockPos altar) {
        double cx = altar.getX() + 0.5D;
        double cz = altar.getZ() + 0.5D;
        for (Player p : sl.getEntitiesOfClass(Player.class, new AABB(altar).inflate(SeraphArena.LOCK_RADIUS + 8.0D, 30.0D, SeraphArena.LOCK_RADIUS + 8.0D))) {
            if (p.isCreative() || p.isSpectator()) continue;
            double dx = p.getX() - cx;
            double dz = p.getZ() - cz;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < SeraphArena.LOCK_RADIUS - 0.8D) continue;
            p.setDeltaMovement(-dx / dist * 0.8D, 0.45D, -dz / dist * 0.8D);
            p.hurtMarked = true;
            p.fallDistance = 0.0F;
            if (warnedPlayers.add(p.getUUID())) {
                p.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".seraph_sealed")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
            }
        }
        if (this.tickCount % 4 != 0) return;
        for (int i = 0; i < 48; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            sl.sendParticles(ParticleTypes.END_ROD, cx + Math.cos(a) * SeraphArena.LOCK_RADIUS, altar.getY() - 1.0D + this.random.nextDouble() * 9.0D,
                    cz + Math.sin(a) * SeraphArena.LOCK_RADIUS, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private List<Player> arenaPlayers(ServerLevel sl, BlockPos altar) {
        return sl.getEntitiesOfClass(Player.class, new AABB(altar).inflate(SeraphArena.LOCK_RADIUS, 24.0D, SeraphArena.LOCK_RADIUS), this::isEnemy);
    }

    private boolean isEnemy(LivingEntity e) {
        if (e == this || !e.isAlive()) return false;
        if (e.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion")) return false;
        return !(e instanceof Player p) || (!p.isCreative() && !p.isSpectator());
    }

    private void ring(ServerLevel sl, double x, double y, double z, double radius, int points, net.minecraft.core.particles.ParticleOptions particle) {
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2.0D / points;
            sl.sendParticles(particle, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        if (descentTicks > 0 || action() == FALL) return false;
        if (phase >= 3 && shield != Shield.STUNNED && shield != Shield.NONE) {
            if (source.getEntity() instanceof Player player && this.tickCount - lastShieldMessage > 30) {
                lastShieldMessage = this.tickCount;
                player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".seraph_shielded")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
                this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 1.4F);
            }
            return false;
        }
        if (shield == Shield.STUNNED) amount *= 1.5F;
        return super.hurt(source, amount);
    }

    private void applyEnrage() {
        if (enraged) return;
        enraged = true;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(ENRAGE_SPEED_ID) == null) {
            speed.addPermanentModifier(new AttributeModifier(ENRAGE_SPEED_ID, "enrage", 0.14D, AttributeModifier.Operation.ADDITION));
        }
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
    }

    private void faceTarget(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
    }

    private void announce(ServerLevel sl, Component title, Component subtitle) {
        for (ServerPlayer p : sl.players()) {
            if (p.distanceToSqr(this) <= 64 * 64) {
                p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 50, 12));
                p.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
                p.connection.send(new ClientboundSetTitleTextPacket(title));
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        boolean byPlayer = this.lastHurtByPlayerTime > 0;
        super.die(source);
        if (!this.dead || !(this.level() instanceof ServerLevel sl)) return;
        killedByPlayer = byPlayer;
        shield = Shield.NONE;
        this.entityData.set(SHIELDED, false);
        this.entityData.set(BELL, -1);
        killMinions(sl);
        this.setNoGravity(true);
        this.setFlying(false);
        setAction(DEATH);
        quench(sl);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 3.0F, 0.6F);
        sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 4.4D, getZ(), 2, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GOLD_NUGGET)),
                getX(), getY() + 4.4D, getZ(), 40, 0.5D, 0.3D, 0.5D, 0.15D);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (!(this.level() instanceof ServerLevel sl)) return;

        this.setDeltaMovement(0.0D, deathTime < 30 ? -0.05D : 0.0D, 0.0D);
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                getX(), getY() + 2.6D, getZ(), 2 + deathTime / 10, 1.8D, 0.8D, 1.8D, 0.02D);
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.4D, getZ(), 3 + deathTime / 8, 0.6D, 1.0D, 0.6D, 0.04D);
        if (deathTime % 10 == 0) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2.0F, 0.4F + deathTime / 120.0F);
        }
        if (deathTime == 50) {
            for (int i = 1; i <= 5; i++) ring(sl, getX(), getY() + 1.0D, getZ(), i * 2.5D, 30 + i * 12, ParticleTypes.END_ROD);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_DEATH, SoundSource.HOSTILE, 3.0F, 0.5F);
        }
        if (deathTime >= 60 && deathTime % 3 == 0) {
            for (int y = 0; y < 20; y++) {
                sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.0D + y, getZ(), 1, 0.05D, 0.2D, 0.05D, 0.0D);
            }
        }

        if (deathTime < DEATH_TICKS || this.isRemoved()) return;

        sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 6, 1.0D, 1.0D, 1.0D, 0.0D);
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0D, getZ(), 400, 2.5D, 2.5D, 2.5D, 0.3D);
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                getX(), getY() + 1.0D, getZ(), 150, 2.5D, 2.0D, 2.5D, 0.1D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.HOSTILE, 3.0F, 0.8F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
        announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".angel.death.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                Component.translatable("boss." + BARMain.MOD_ID + ".angel.death.subtitle").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC));

        quench(sl);
        if (lootPending) {
            lootPending = false;
            spawnDeathLoot();
        }
        finishing = true;
        if (killedByPlayer) this.lastHurtByPlayerTime = 1;
        this.dropExperience();
        sl.broadcastEntityEvent(this, (byte) 60);
        this.remove(RemovalReason.KILLED);
    }

    @Override
    protected void dropExperience() {
        if (finishing) super.dropExperience();
    }

    private void quench(ServerLevel sl) {
        BlockPos center = home() != null ? home() : this.blockPosition();
        int r = SeraphArena.RADIUS + 3;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -8, -r), center.offset(r, 16, r))) {
            if (sl.getBlockState(pos).is(BlockTags.FIRE)) sl.removeBlock(pos, false);
        }
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(r, 16.0D, r))) {
            e.clearFire();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("ArenaKey", this.arenaKey);
        tag.putInt("Phase", this.phase);
        tag.putBoolean("Enraged", this.enraged);
        tag.putInt("DescentTicks", this.descentTicks);
        tag.putBoolean("StatuesAwoken", this.statuesAwoken);
        tag.putFloat("Burn", burn());
        tag.putInt("Cracks", cracks());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ArenaKey")) this.arenaKey = tag.getLong("ArenaKey");
        if (tag.contains("Phase")) this.phase = tag.getInt("Phase");
        this.entityData.set(PHASE, this.phase);
        this.enraged = tag.getBoolean("Enraged");
        this.descentTicks = tag.getInt("DescentTicks");
        this.statuesAwoken = tag.getBoolean("StatuesAwoken");
        this.entityData.set(BURN, this.phase >= 2 ? 1.0F : tag.getFloat("Burn"));
        this.entityData.set(CRACKS, tag.getInt("Cracks"));
        if (home() != null) this.entityData.set(HOME, Optional.of(home()));
        if (this.phase >= 3 && this.level() instanceof ServerLevel sl) beginSequence(sl);
    }

    @Override
    protected void applyConfiguredStats() {
        setBase(Attributes.MAX_HEALTH, Config.FALLEN_ANGEL_HEALTH.get());
        setBase(Attributes.ATTACK_DAMAGE, Config.FALLEN_ANGEL_DAMAGE.get());
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int lootingLevel, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, lootingLevel, recentlyHit);
        lootPending = true;
        if (this.level() instanceof ServerLevel sl && this.arenaKey != Long.MIN_VALUE) {
            AngelArenaData.get(sl).markCleared(this.arenaKey);
        }
    }

    private void spawnDeathLoot() {
        spawn(new ItemStack(ModItems.ESSENCE_OF_PURITY.get(), Config.BOSS_ESSENCE_COUNT.get()));
        spawn(new ItemStack(ModItems.SHATTERED_HALO.get()));
        if (Config.DROP_RESURRECTION_FRUIT.get()) spawn(new ItemStack(ModItems.RESURRECTION_FRUIT.get()));
    }

    private void spawn(ItemStack stack) {
        BlockPos altar = home();
        Vec3 at = altar != null ? Vec3.atCenterOf(altar).add(0.0D, 0.8D, 0.0D) : this.position().add(0.0D, 1.0D, 0.0D);
        ItemEntity it = new ItemEntity(this.level(), at.x, at.y, at.z, stack);
        it.setDefaultPickUpDelay();
        it.setInvulnerable(true);
        this.level().addFreshEntity(it);
    }
}
