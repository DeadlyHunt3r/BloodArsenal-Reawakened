package com.deadlyhunter.bloodarsenalreawakened.entity.boss;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodGeyserEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodOrbEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodPoolEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.DevilArena;
import com.deadlyhunter.bloodarsenalreawakened.world.DevilArenaData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class RisenDevilEntity extends AbstractBoss {
    public static final int NONE = 0;
    public static final int RISE = 1;
    public static final int SLAM = 2;
    public static final int NOVA = 3;
    public static final int TIDE = 4;
    public static final int CHAIN = 5;
    public static final int CAST = 6;
    public static final int TEAR = 7;
    public static final int ROAR = 8;
    public static final int DEATH = 9;

    public static final int SLAM_WINDUP = 18;
    public static final int NOVA_WINDUP = 30;
    public static final int TIDE_WINDUP = 30;
    public static final int TIDE_TRAVEL = 40;
    public static final float TIDE_GAP = 28.0F;
    public static final int CHAIN_TICKS = 50;
    public static final int TEAR_TICKS = 90;
    public static final int TEAR_RIP = 55;
    public static final int ROAR_TICKS = 60;
    public static final double NOVA_RADIUS = 8.0D;

    private static final EntityDataAccessor<Boolean> DATA_FLYING = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_ID = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> WINGS = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> GROWTH = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> SHIELDED = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> HOME = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Float> GAP = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> TETHER_A = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TETHER_B = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> STRAIN_A = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> STRAIN_B = SynchedEntityData.defineId(RisenDevilEntity.class, EntityDataSerializers.FLOAT);

    private static final UUID ENRAGE_SPEED_ID = UUID.fromString("a3c0f5e2-7b41-4c9a-9d12-b6e3f0a1c777");
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.62F, 0.02F, 0.04F), 1.6F);
    private static final DustParticleOptions DARK_BLOOD = new DustParticleOptions(new Vector3f(0.28F, 0.0F, 0.02F), 2.0F);

    private static final double HOVER_HEIGHT = 6.0D;
    private static final int RISE_TICKS = 80;
    private static final int LANDING_TICKS = 100;
    private static final int ABANDON_TICKS = 600;
    private static final int DEATH_TICKS = 100;
    private static final float STRAIN_BREAK = 20.0F;

    private int phase = 1;
    private boolean enraged;
    private int riseTicks;
    private int idleTicks;
    private int orbCd = 60;
    private int summonCd = 160;
    private int geyserCd = 100;
    private int landCd = 240;
    private int landingTicks;
    private int slamCd = 40;
    private int chainCd = 120;
    private int novaCd = 160;
    private int tideCd = 200;
    private int actionTicks;
    private boolean shielded;
    private int lastShieldMessage = -100;
    private final Set<UUID> warnedPlayers = new HashSet<>();
    private final Set<UUID> tideHit = new HashSet<>();
    private final int[] chainAge = new int[2];
    private boolean lootPending;
    private boolean finishing;
    private boolean killedByPlayer;
    private int clientActionStart;

    private long arenaKey = Long.MIN_VALUE;

    public RisenDevilEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.bossEvent().setDarkenScreen(true).setCreateWorldFog(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, Config.RISEN_DEVIL_HEALTH.getDefault())
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, Config.RISEN_DEVIL_DAMAGE.getDefault())
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    public void setArenaKey(long key) {
        this.arenaKey = key;
    }

    public void beginRise() {
        this.riseTicks = RISE_TICKS;
        this.setNoGravity(true);
        this.setFlying(true);
        setAction(RISE);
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
        this.entityData.define(WINGS, true);
        this.entityData.define(GROWTH, 0.0F);
        this.entityData.define(SHIELDED, false);
        this.entityData.define(HOME, Optional.empty());
        this.entityData.define(GAP, 0.0F);
        this.entityData.define(TETHER_A, -1);
        this.entityData.define(TETHER_B, -1);
        this.entityData.define(STRAIN_A, 0.0F);
        this.entityData.define(STRAIN_B, 0.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACTION_ID.equals(key)) clientActionStart = this.tickCount;
    }

    public boolean isFlying() { return this.entityData.get(DATA_FLYING); }
    public int action() { return this.entityData.get(ACTION); }
    public int phase() { return this.entityData.get(PHASE); }
    public boolean wings() { return this.entityData.get(WINGS); }
    public float growth() { return this.entityData.get(GROWTH); }
    public boolean shielded() { return this.entityData.get(SHIELDED); }
    public Optional<BlockPos> altar() { return this.entityData.get(HOME); }
    public float tideGap() { return this.entityData.get(GAP); }
    public int tether(int i) { return this.entityData.get(i == 0 ? TETHER_A : TETHER_B); }
    public float strain(int i) { return this.entityData.get(i == 0 ? STRAIN_A : STRAIN_B); }

    public float actionTime(float partial) {
        return this.tickCount - clientActionStart + partial;
    }

    public Vec3 tideCenter() {
        return altar().map(Vec3::atBottomCenterOf).orElse(position());
    }

    public double tideRadius(float time) {
        float k = Mth.clamp((time - TIDE_WINDUP) / TIDE_TRAVEL, 0.0F, 1.0F);
        return 2.0D + (DevilArena.RADIUS - 2.0D) * k;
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
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected Component bossBarName() {
        return Component.translatable("entity." + BARMain.MOD_ID + ".risen_devil");
    }

    @Override
    protected BossEvent.BossBarColor bossBarColor() {
        return BossEvent.BossBarColor.RED;
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;

        BlockPos altar = home();
        if (altar != null) lockArena(sl, altar);

        if (riseTicks > 0) {
            tickRise(sl);
            return;
        }
        if (checkAbandoned(sl, altar)) return;

        tickCooldowns();
        tickTethers(sl);
        int action = action();
        if (action == TEAR) {
            tickTear(sl);
            return;
        }
        if (action == ROAR) {
            tickRoar(sl, altar);
            return;
        }
        updatePhase(sl, altar);
        if (phase == 3) updateShield(sl, altar);

        LivingEntity target = this.getTarget();
        if (tickAction(sl, target, altar)) return;

        switch (phase) {
            case 1 -> phaseOne(sl, target, altar);
            case 2 -> phaseTwo(sl, target, altar);
            default -> phaseThree(sl, target, altar);
        }
    }

    private void tickRise(ServerLevel sl) {
        if (riseTicks == RISE_TICKS) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2.0F, 0.5F);
            announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".devil.phase1.title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                    Component.translatable("boss." + BARMain.MOD_ID + ".devil.phase1.subtitle").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        if (action() != RISE) setAction(RISE);
        riseTicks--;
        this.setDeltaMovement(0.0D, 0.04D, 0.0D);
        this.getNavigation().stop();
        sl.sendParticles(BLOOD, getX(), getY() + 0.2D, getZ(), 12, 0.6D, 0.2D, 0.6D, 0.0D);
        sl.sendParticles(DARK_BLOOD, getX(), getY() + 1.4D, getZ(), 6, 0.5D, 1.2D, 0.5D, 0.0D);
        if (riseTicks % 20 == 0) sl.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.HOSTILE, 2.0F, 0.4F);
        if (riseTicks == 0) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0F, 0.6F);
            setAction(NONE);
        }
    }

    private boolean checkAbandoned(ServerLevel sl, BlockPos altar) {
        if (sl.getNearestPlayer(this, 48.0D) != null) {
            idleTicks = 0;
            return false;
        }
        if (++idleTicks < ABANDON_TICKS) return false;
        sl.sendParticles(BLOOD, getX(), getY() + 1.0D, getZ(), 120, 0.8D, 1.5D, 0.8D, 0.0D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.HOSTILE, 2.0F, 0.3F);
        if (altar != null) DevilArena.resetObelisks(sl, altar);
        this.discard();
        return true;
    }

    private void tickCooldowns() {
        if (orbCd > 0) orbCd--;
        if (summonCd > 0) summonCd--;
        if (geyserCd > 0) geyserCd--;
        if (landCd > 0) landCd--;
        if (slamCd > 0) slamCd--;
        if (chainCd > 0) chainCd--;
        if (novaCd > 0) novaCd--;
        if (tideCd > 0) tideCd--;
    }

    private void updatePhase(ServerLevel sl, BlockPos altar) {
        float frac = this.getHealth() / this.getMaxHealth();
        int computed = frac > 0.66F ? 1 : frac > 0.33F ? 2 : 3;
        if (computed <= phase) return;
        phase = computed;
        this.entityData.set(PHASE, phase);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.6F, 0.6F);
        if (phase == 2) {
            landingTicks = 0;
            groundMode();
            setAction(TEAR);
            announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".devil.phase2.title").withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                    Component.translatable("boss." + BARMain.MOD_ID + ".devil.phase2.subtitle").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        } else {
            applyEnrage();
            groundMode();
            setAction(ROAR);
            if (altar != null) DevilArena.awakenObelisks(sl, altar);
            announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".devil.phase3.title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                    Component.translatable("boss." + BARMain.MOD_ID + ".devil.phase3.subtitle").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        }
    }

    private void tickTear(ServerLevel sl) {
        int e = ++actionTicks;
        groundMode();
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        if (e < TEAR_RIP && e % 6 == 0) {
            sl.sendParticles(BLOOD, getX(), getY() + 3.6D, getZ() + 0.0D, 10, 1.2D, 0.6D, 1.2D, 0.0D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 2.0F, 0.5F);
        }
        if (e == TEAR_RIP) {
            this.entityData.set(WINGS, false);
            sl.sendParticles(DARK_BLOOD, getX(), getY() + 3.6D, getZ(), 200, 1.5D, 1.0D, 1.5D, 0.0D);
            sl.sendParticles(BLOOD, getX(), getY() + 3.6D, getZ(), 160, 2.5D, 1.5D, 2.5D, 0.0D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 3.0F, 0.7F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 3.0F, 0.4F);
            shockwave(sl, 6.0D, Config.DEVIL_SLAM_DAMAGE.get().floatValue());
            spawnPool(sl, position());
        }
        if (e >= TEAR_TICKS) setAction(NONE);
    }

    private void tickRoar(ServerLevel sl, BlockPos altar) {
        int e = ++actionTicks;
        groundMode();
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        this.entityData.set(GROWTH, Mth.clamp(e / 40.0F, 0.0F, 1.0F));
        if (e % 5 == 0) {
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 5.2D, getZ(), 12, 0.8D, 0.3D, 0.8D, 0.03D);
            sl.sendParticles(BLOOD, getX(), getY() + 2.0D, getZ(), 20, 1.2D, 1.6D, 1.2D, 0.0D);
        }
        if (e == 10) sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.0F, 0.5F);
        if (e >= ROAR_TICKS) {
            setAction(NONE);
            novaCd = 0;
        }
    }

    private boolean tickAction(ServerLevel sl, LivingEntity target, BlockPos altar) {
        int action = action();
        if (action == NONE || action == DEATH || action == RISE) return false;
        int e = ++actionTicks;
        switch (action) {
            case CAST, CHAIN -> {
                if (e >= 16) setAction(NONE);
                return false;
            }
            case SLAM -> {
                hold();
                if (e % 2 == 0) ring(sl, getX(), getY() + 0.1D, getZ(), 5.0D, 20, DARK_BLOOD);
                if (e >= SLAM_WINDUP) {
                    doSlam(sl);
                    slamCd = phase == 1 ? 60 : 80;
                    setAction(NONE);
                }
                return true;
            }
            case NOVA -> {
                hold();
                if (e % 6 == 0) sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F + e / (float) NOVA_WINDUP);
                if (e >= NOVA_WINDUP) {
                    doNova(sl);
                    novaCd = 220;
                    setAction(NONE);
                }
                return true;
            }
            case TIDE -> {
                hold();
                if (e < TIDE_WINDUP) {
                    if (e % 10 == 0) sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_ULTRA_RARE, SoundSource.HOSTILE, 2.0F, 0.6F);
                    return true;
                }
                if (e == TIDE_WINDUP) {
                    tideHit.clear();
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 3.0F, 0.4F);
                }
                tickTide(sl, e);
                if (e >= TIDE_WINDUP + TIDE_TRAVEL) {
                    tideCd = 260;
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
        if (landingTicks > 0) {
            landingTicks--;
            groundMode();
            if (target != null && slamCd <= 0 && this.distanceToSqr(target) < 30.0D) {
                setAction(SLAM);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 1.8F, 0.5F);
            }
            if (landingTicks == 0) landCd = 220;
        } else {
            flyToward(target, altar, 0.42D);
            if (target != null && landCd <= 0) {
                landingTicks = LANDING_TICKS;
                groundMode();
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 2.0F, 0.5F);
            }
        }
        if (target == null) return;
        if (orbCd <= 0 && landingTicks == 0) {
            shootOrbs(target, 3);
            orbCd = 55;
        }
        if (geyserCd <= 0) {
            raiseGeysers(sl, altar, 1);
            geyserCd = 110;
        }
        if (summonCd <= 0) {
            summonMinions(sl, target, altar, 2, 1);
            summonCd = 320;
        }
    }

    private void phaseTwo(ServerLevel sl, LivingEntity target, BlockPos altar) {
        groundMode();
        if (target == null) return;
        double dist = this.distanceToSqr(target);
        if (slamCd <= 0 && dist < 30.0D) {
            setAction(SLAM);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 1.8F, 0.5F);
            return;
        }
        if (chainCd <= 0 && dist > 25.0D && dist < 324.0D) {
            bloodChains(sl);
            chainCd = 170;
        }
        if (geyserCd <= 0) {
            raiseGeysers(sl, altar, 1);
            geyserCd = 130;
        }
        if (summonCd <= 0) {
            summonMinions(sl, target, altar, 1, 1);
            summonCd = 380;
        }
    }

    private void phaseThree(ServerLevel sl, LivingEntity target, BlockPos altar) {
        groundMode();
        if (target == null) return;
        if (novaCd <= 0) {
            setAction(NOVA);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.8F, 0.5F);
            return;
        }
        if (tideCd <= 0) {
            setAction(TIDE);
            this.entityData.set(GAP, this.random.nextFloat() * 360.0F);
            return;
        }
        double dist = this.distanceToSqr(target);
        if (slamCd <= 0 && dist < 30.0D) {
            setAction(SLAM);
            return;
        }
        if (chainCd <= 0 && dist > 25.0D && dist < 324.0D) {
            bloodChains(sl);
            chainCd = 200;
        }
        if (orbCd <= 0) {
            shootOrbs(target, 5);
            orbCd = 40;
        }
        if (geyserCd <= 0) {
            raiseGeysers(sl, altar, 2);
            geyserCd = 80;
        }
        if (summonCd <= 0) {
            summonMinions(sl, target, altar, 0, 2);
            summonCd = 360;
        }
    }

    private void updateShield(ServerLevel sl, BlockPos altar) {
        if (altar == null) {
            setShielded(false);
            return;
        }
        List<BlockPos> standing = DevilArena.standingObelisks(sl, altar);
        boolean was = shielded;
        setShielded(!standing.isEmpty());
        if (was && !shielded) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
            announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".devil.unshielded.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                    Component.translatable("boss." + BARMain.MOD_ID + ".devil.unshielded.subtitle").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        if (shielded && this.tickCount % 20 == 0) {
            this.heal((float) (this.getMaxHealth() * Config.DEVIL_OBELISK_HEAL.get() * standing.size()));
        }
    }

    public void onObeliskShattered(BlockPos pos) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        BlockPos altar = home();
        int left = altar == null ? 0 : DevilArena.standingObelisks(sl, altar).size();
        Vec3 from = Vec3.atCenterOf(pos);
        Vec3 to = position().add(0.0D, 3.0D, 0.0D);
        for (int i = 0; i < 30; i++) {
            Vec3 p = from.lerp(to, i / 30.0D);
            sl.sendParticles(BLOOD, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.0);
        }
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_HURT, SoundSource.HOSTILE, 3.0F, 0.4F);
        if (altar == null) return;
        for (Player p : arenaPlayers(sl, altar)) {
            p.displayClientMessage(Component.translatable("boss." + BARMain.MOD_ID + ".devil.heart_bursts", left)
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        }
    }

    private void setShielded(boolean value) {
        shielded = value;
        if (shielded() != value) this.entityData.set(SHIELDED, value);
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
            if (flat.length() > DevilArena.RADIUS - 3) {
                flat = flat.normalize().scale(DevilArena.RADIUS - 3);
                desired = new Vec3(center.x + flat.x, desired.y, center.z + flat.z);
            }
        }
        Vec3 diff = desired.subtract(this.position());
        Vec3 want = diff.length() > 0.6D ? diff.normalize().scale(speed) : Vec3.ZERO;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.85D).add(want.scale(0.15D)));
        if (target != null) faceTarget(target);
    }

    private void doSlam(ServerLevel sl) {
        float dmg = Config.DEVIL_SLAM_DAMAGE.get().floatValue() * (enraged ? 1.3F : 1.0F);
        shockwave(sl, 5.0D, dmg);
        if (phase >= 2) spawnPool(sl, position());
        sl.sendParticles(DARK_BLOOD, getX(), getY() + 0.2D, getZ(), 80, 2.0D, 0.2D, 2.0D, 0.0D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.6F, 0.6F);
    }

    private void shockwave(ServerLevel sl, double radius, float dmg) {
        DamageSource src = this.damageSources().mobAttack(this);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius, 2.0D, radius))) {
            if (!isEnemy(e)) continue;
            e.hurt(src, dmg);
            Vec3 dir = e.position().subtract(this.position()).normalize();
            e.push(dir.x * 1.2D, 0.7D, dir.z * 1.2D);
            e.hurtMarked = true;
        }
    }

    private void spawnPool(ServerLevel sl, Vec3 at) {
        BloodPoolEntity pool = ModEntities.BLOOD_POOL.get().create(sl);
        if (pool == null) return;
        pool.moveTo(at.x, Math.floor(at.y) + 0.02D, at.z, 0.0F, 0.0F);
        sl.addFreshEntity(pool);
    }

    private void doNova(ServerLevel sl) {
        float dmg = Config.DEVIL_NOVA_DAMAGE.get().floatValue();
        DamageSource src = this.damageSources().mobAttack(this);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(NOVA_RADIUS, 14.0D, NOVA_RADIUS))) {
            if (!isEnemy(e)) continue;
            e.hurt(src, dmg);
            Vec3 dir = e.position().subtract(this.position()).normalize();
            e.push(dir.x * 1.3D, 0.3D, dir.z * 1.3D);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
        }
        for (int i = 1; i <= 4; i++) ring(sl, getX(), getY() + 1.0D, getZ(), i * 2.0D, 30 + i * 10, BLOOD);
        sl.sendParticles(DARK_BLOOD, getX(), getY() + 1.0D, getZ(), 160, 3.0D, 2.0D, 3.0D, 0.0D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.2F, 0.4F);
    }

    private void tickTide(ServerLevel sl, int e) {
        Vec3 center = tideCenter();
        double radius = tideRadius(e);
        float gap = tideGap();
        float dmg = Config.DEVIL_TIDE_DAMAGE.get().floatValue() * 2.0F;
        if (e % 2 == 0) {
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI * 2.0D / 40.0D;
                if (Math.abs(Mth.wrapDegrees((float) Math.toDegrees(a) - gap)) < TIDE_GAP) continue;
                sl.sendParticles(BLOOD, center.x + Math.cos(a) * radius, center.y + 0.3D + this.random.nextDouble() * 1.6D,
                        center.z + Math.sin(a) * radius, 1, 0.1, 0.1, 0.1, 0.0);
            }
        }
        List<Player> players = sl.getEntitiesOfClass(Player.class, new AABB(center, center).inflate(DevilArena.LOCK_RADIUS + 2.0D, 6.0D, DevilArena.LOCK_RADIUS + 2.0D), this::isEnemy);
        for (Player p : players) {
            if (tideHit.contains(p.getUUID())) continue;
            double dx = p.getX() - center.x, dz = p.getZ() - center.z;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (Math.abs(dist - radius) > 1.0D || p.getY() > center.y + 2.6D) continue;
            float angle = (float) Math.toDegrees(Math.atan2(dz, dx));
            if (Math.abs(Mth.wrapDegrees(angle - gap)) < TIDE_GAP) continue;
            tideHit.add(p.getUUID());
            p.hurt(this.damageSources().indirectMagic(this, this), dmg);
            p.setDeltaMovement(dx / dist * 1.2D, 0.5D, dz / dist * 1.2D);
            p.hurtMarked = true;
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
        }
    }

    private void shootOrbs(LivingEntity target, int count) {
        this.swing(InteractionHand.MAIN_HAND);
        setAction(CAST);
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.6F, 0.4F);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.5D) - this.getEyeY();
        double dz = target.getZ() - this.getZ();
        double baseYaw = Math.atan2(dz, dx);
        double flat = Math.sqrt(dx * dx + dz * dz);
        for (int i = 0; i < count; i++) {
            double yaw = baseYaw + (i - (count - 1) / 2.0D) * 0.2D;
            BloodOrbEntity orb = new BloodOrbEntity(this.level(), this, Math.cos(yaw) * flat, dy, Math.sin(yaw) * flat);
            orb.setPos(this.getX(), this.getEyeY() - 0.3D, this.getZ());
            this.level().addFreshEntity(orb);
        }
    }

    private void raiseGeysers(ServerLevel sl, BlockPos altar, int perPlayer) {
        List<Player> players = altar != null ? arenaPlayers(sl, altar)
                : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0D), this::isEnemy);
        float dmg = Config.DEVIL_GEYSER_DAMAGE.get().floatValue();
        for (Player p : players) {
            for (int i = 0; i < perPlayer; i++) {
                double ox = i == 0 ? 0.0D : (this.random.nextDouble() - 0.5D) * 5.0D;
                double oz = i == 0 ? 0.0D : (this.random.nextDouble() - 0.5D) * 5.0D;
                BlockPos pos = BlockPos.containing(p.getX() + ox, p.getY(), p.getZ() + oz);
                for (int k = 0; k < 6 && sl.getBlockState(pos.below()).isAir(); k++) pos = pos.below();
                BloodGeyserEntity geyser = ModEntities.BLOOD_GEYSER.get().create(sl);
                if (geyser == null) continue;
                geyser.moveTo(p.getX() + ox, pos.getY(), p.getZ() + oz, 0.0F, 0.0F);
                geyser.setup(this, dmg);
                sl.addFreshEntity(geyser);
            }
        }
        if (!players.isEmpty()) sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    private void bloodChains(ServerLevel sl) {
        setAction(CHAIN);
        List<Player> players = sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(18.0D), this::isEnemy);
        int slot = 0;
        for (Player p : players) {
            if (slot > 1) break;
            if (tether(slot) >= 0) {
                slot++;
                continue;
            }
            this.entityData.set(slot == 0 ? TETHER_A : TETHER_B, p.getId());
            this.entityData.set(slot == 0 ? STRAIN_A : STRAIN_B, 0.0F);
            chainAge[slot] = 0;
            p.displayClientMessage(Component.translatable("boss." + BARMain.MOD_ID + ".devil.chained").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
            slot++;
        }
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2.5F, 0.4F);
    }

    private void tickTethers(ServerLevel sl) {
        for (int slot = 0; slot < 2; slot++) {
            int id = tether(slot);
            if (id < 0) continue;
            Entity entity = sl.getEntity(id);
            if (!(entity instanceof Player p) || !p.isAlive() || p.distanceToSqr(this) > 30.0D * 30.0D) {
                clearTether(slot);
                continue;
            }
            Vec3 to = position().add(0.0D, 2.0D, 0.0D).subtract(p.position());
            Vec3 dir = to.normalize();
            Vec3 motion = p.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
            float strain = strain(slot);
            if (p.isSprinting() && motion.lengthSqr() > 1.0E-3D && motion.normalize().dot(dir) < -0.3D) strain += 1.0F;
            else strain = Math.max(0.0F, strain - 0.25F);
            this.entityData.set(slot == 0 ? STRAIN_A : STRAIN_B, strain);
            if (strain >= STRAIN_BREAK) {
                sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
                sl.sendParticles(BLOOD, p.getX(), p.getY() + 1.0D, p.getZ(), 30, 0.4, 0.4, 0.4, 0.0);
                p.displayClientMessage(Component.translatable("boss." + BARMain.MOD_ID + ".devil.chain_broken").withStyle(ChatFormatting.GOLD), true);
                clearTether(slot);
                continue;
            }
            if (++chainAge[slot] >= CHAIN_TICKS) {
                p.setDeltaMovement(dir.x * 1.7D, 0.45D, dir.z * 1.7D);
                p.hurtMarked = true;
                p.hurt(this.damageSources().mobAttack(this), 4.0F);
                sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
                clearTether(slot);
                continue;
            }
            p.push(dir.x * 0.045D, 0.0D, dir.z * 0.045D);
            p.hurtMarked = true;
        }
    }

    private void clearTether(int slot) {
        this.entityData.set(slot == 0 ? TETHER_A : TETHER_B, -1);
        this.entityData.set(slot == 0 ? STRAIN_A : STRAIN_B, 0.0F);
        chainAge[slot] = 0;
    }

    private void summonMinions(ServerLevel sl, LivingEntity target, BlockPos altar, int thralls, int wisps) {
        if (countLiveMinions(sl) >= Config.DEVIL_MAX_MINIONS.get()) return;
        setAction(CAST);
        for (int i = 0; i < thralls + wisps; i++) {
            boolean wisp = i >= thralls;
            Mob minion = wisp ? ModEntities.SANGUINE_WISP.get().create(sl) : ModEntities.HOLLOW_THRALL.get().create(sl);
            if (minion == null) continue;
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double x;
            double y;
            double z;
            if (altar != null && !wisp) {
                x = altar.getX() + 0.5D + Math.cos(a) * 7.0D;
                y = altar.getY() - 1.0D;
                z = altar.getZ() + 0.5D + Math.sin(a) * 7.0D;
            } else {
                x = getX() + Math.cos(a) * 2.5D;
                y = getY() + (wisp ? 1.0D : 0.0D);
                z = getZ() + Math.sin(a) * 2.5D;
            }
            minion.moveTo(x, y, z, this.getYRot(), 0.0F);
            minion.setTarget(target);
            minion.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
            sl.addFreshEntity(minion);
            trackMinion(minion);
            sl.sendParticles(BLOOD, x, y + 0.6D, z, 30, 0.4D, 0.6D, 0.4D, 0.0D);
        }
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.6F, 0.6F);
    }

    private void lockArena(ServerLevel sl, BlockPos altar) {
        double cx = altar.getX() + 0.5D;
        double cz = altar.getZ() + 0.5D;
        for (Player p : sl.getEntitiesOfClass(Player.class, new AABB(altar).inflate(DevilArena.LOCK_RADIUS + 8.0D, 24.0D, DevilArena.LOCK_RADIUS + 8.0D))) {
            if (p.isCreative() || p.isSpectator()) continue;
            double dx = p.getX() - cx;
            double dz = p.getZ() - cz;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < DevilArena.LOCK_RADIUS - 0.8D) continue;
            p.setDeltaMovement(-dx / dist * 0.8D, 0.35D, -dz / dist * 0.8D);
            p.hurtMarked = true;
            if (warnedPlayers.add(p.getUUID())) {
                p.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".arena_sealed")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
            }
        }
        if (this.tickCount % 4 != 0) return;
        for (int i = 0; i < 48; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            sl.sendParticles(BLOOD, cx + Math.cos(a) * DevilArena.LOCK_RADIUS, altar.getY() - 1.0D + this.random.nextDouble() * 7.0D,
                    cz + Math.sin(a) * DevilArena.LOCK_RADIUS, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private List<Player> arenaPlayers(ServerLevel sl, BlockPos altar) {
        return sl.getEntitiesOfClass(Player.class, new AABB(altar).inflate(DevilArena.LOCK_RADIUS, 16.0D, DevilArena.LOCK_RADIUS), this::isEnemy);
    }

    private boolean isEnemy(LivingEntity e) {
        if (e == this || !e.isAlive()) return false;
        if (e.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion")) return false;
        return !(e instanceof Player p) || (!p.isCreative() && !p.isSpectator());
    }

    private void ring(ServerLevel sl, double x, double y, double z, double radius, int points, DustParticleOptions dust) {
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2.0D / points;
            sl.sendParticles(dust, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && phase() >= 3 && action() != DEATH && this.random.nextInt(2) == 0) {
            float s = 1.0F + 0.25F * growth();
            this.level().addParticle(ParticleTypes.FLAME, getX() + (this.random.nextDouble() - 0.5D) * 0.8D, getY() + 4.3D * s,
                    getZ() + (this.random.nextDouble() - 0.5D) * 0.8D, 0, 0.04, 0);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) this.heal((float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.25D));
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        if (riseTicks > 0 || action() == TEAR || action() == ROAR) return false;
        if (phase == 3 && shielded) {
            if (source.getEntity() instanceof Player player && this.tickCount - lastShieldMessage > 30) {
                lastShieldMessage = this.tickCount;
                player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".devil_shielded")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
                this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 0.5F);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    private void applyEnrage() {
        if (enraged) return;
        enraged = true;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(ENRAGE_SPEED_ID) == null) {
            speed.addPermanentModifier(new AttributeModifier(ENRAGE_SPEED_ID, "enrage", 0.12D, AttributeModifier.Operation.ADDITION));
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
        BlockPos altar = home();
        if (altar != null && this.level() instanceof ServerLevel sl) DevilArena.resetObelisks(sl, altar);
        boolean byPlayer = this.lastHurtByPlayerTime > 0;
        super.die(source);
        if (!this.dead || !(this.level() instanceof ServerLevel sl)) return;
        killedByPlayer = byPlayer;
        clearTether(0);
        clearTether(1);
        setShielded(false);
        this.setNoGravity(true);
        this.setFlying(false);
        setAction(DEATH);
        quench(sl);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_HURT, SoundSource.HOSTILE, 2.5F, 0.4F);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (!(this.level() instanceof ServerLevel sl)) return;

        this.setDeltaMovement(Vec3.ZERO);
        int amount = 3 + deathTime / 8;
        sl.sendParticles(BLOOD, getX(), getY() + 1.4D, getZ(), amount, 0.5D, 0.9D, 0.5D, 0.0D);
        if (deathTime % 8 == 0) {
            sl.sendParticles(DARK_BLOOD, getX(), getY() + 1.2D, getZ(), 40, 0.8D, 1.0D, 0.8D, 0.0D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F + this.random.nextFloat() * 0.2F);
        }
        if (deathTime == 30) {
            for (int i = 1; i <= 5; i++) ring(sl, getX(), getY() + 1.0D, getZ(), i * 2.5D, 30 + i * 12, BLOOD);
            sl.sendParticles(DARK_BLOOD, getX(), getY() + 1.4D, getZ(), 220, 1.2D, 1.4D, 1.2D, 0.0D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 3.0F, 0.6F);
        }
        if (deathTime >= 50 && deathTime % 2 == 0) {
            ring(sl, getX(), getY() + 0.2D, getZ(), 1.0D + (deathTime - 50) / 8.0D, 20, DARK_BLOOD);
        }

        if (deathTime < DEATH_TICKS || this.isRemoved()) return;

        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.0D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.sendParticles(BLOOD, getX(), getY() + 1.0D, getZ(), 400, 2.5D, 2.5D, 2.5D, 0.0D);
        for (int i = 1; i <= 6; i++) ring(sl, getX(), getY() + 0.5D, getZ(), i * 3.0D, 40 + i * 12, DARK_BLOOD);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.5F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 2.0F, 0.7F);
        announce(sl, Component.translatable("boss." + BARMain.MOD_ID + ".devil.death.title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                Component.translatable("boss." + BARMain.MOD_ID + ".devil.death.subtitle").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));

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
        int r = DevilArena.RADIUS + 3;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -6, -r), center.offset(r, 16, r))) {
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
        tag.putInt("RiseTicks", this.riseTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ArenaKey")) this.arenaKey = tag.getLong("ArenaKey");
        if (tag.contains("Phase")) this.phase = tag.getInt("Phase");
        this.entityData.set(PHASE, this.phase);
        this.entityData.set(WINGS, this.phase < 2);
        this.entityData.set(GROWTH, this.phase >= 3 ? 1.0F : 0.0F);
        this.enraged = tag.getBoolean("Enraged");
        this.riseTicks = tag.getInt("RiseTicks");
        if (home() != null) this.entityData.set(HOME, Optional.of(home()));
    }

    @Override
    protected void applyConfiguredStats() {
        setBase(Attributes.MAX_HEALTH, Config.RISEN_DEVIL_HEALTH.get());
        setBase(Attributes.ATTACK_DAMAGE, Config.RISEN_DEVIL_DAMAGE.get());
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int lootingLevel, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, lootingLevel, recentlyHit);
        lootPending = true;
        if (this.level() instanceof ServerLevel sl && this.arenaKey != Long.MIN_VALUE) {
            DevilArenaData.get(sl).markCleared(this.arenaKey);
        }
    }

    private void spawnDeathLoot() {
        spawn(new ItemStack(ModItems.ESSENCE_OF_TORMENT.get(), Config.BOSS_ESSENCE_COUNT.get()));
        spawn(new ItemStack(ModItems.DEVIL_HEART.get()));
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
