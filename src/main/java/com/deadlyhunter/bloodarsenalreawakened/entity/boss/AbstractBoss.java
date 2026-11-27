package com.deadlyhunter.bloodarsenalreawakened.entity.boss;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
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

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class AbstractBoss extends Monster {
    private final ServerBossEvent bossEvent;

    private final List<UUID> minions = new ArrayList<>();

    private BlockPos home;
    private int leashRadius;

    protected AbstractBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.bossEvent = new ServerBossEvent(this.bossBarName(), this.bossBarColor(),
                BossEvent.BossBarOverlay.PROGRESS);
        this.setPersistenceRequired();
        this.xpReward = Config.BOSS_XP_REWARD.get();
    }

    protected abstract Component bossBarName();

    protected abstract BossEvent.BossBarColor bossBarColor();

    protected abstract void applyConfiguredStats();

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType reason,
            net.minecraft.world.entity.SpawnGroupData data,
            CompoundTag tag) {
        net.minecraft.world.entity.SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        applyConfiguredStats();
        this.setHealth(this.getMaxHealth());
        return result;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.home != null && this.tickCount % 20 == 0 && this.level() instanceof ServerLevel level) {
            leashToHome(level);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        this.bossEvent.removeAllPlayers();
        super.remove(reason);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Nullable
    protected BlockPos home() {
        return this.home;
    }

    protected ServerBossEvent bossEvent() {
        return this.bossEvent;
    }

    public void setHome(BlockPos home, int leashRadius) {
        this.home = home.immutable();
        this.leashRadius = leashRadius;
    }

    private void leashToHome(ServerLevel level) {
        double dx = this.getX() - (this.home.getX() + 0.5D);
        double dz = this.getZ() - (this.home.getZ() + 0.5D);
        if (dx * dx + dz * dz <= (double) this.leashRadius * this.leashRadius) return;
        level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 40, 0.5D, 1.0D, 0.5D, 0.2D);
        this.teleportTo(this.home.getX() + 0.5D, this.home.getY(), this.home.getZ() + 0.5D);
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 40, 0.5D, 1.0D, 0.5D, 0.2D);
    }

    protected void trackMinion(Entity minion) {
        minions.add(minion.getUUID());
    }

    protected int countLiveMinions(ServerLevel level) {
        minions.removeIf(uuid -> {
            Entity entity = level.getEntity(uuid);
            return entity == null || !entity.isAlive();
        });
        return minions.size();
    }

    @Override
    public void die(DamageSource source) {
        if (Config.BOSS_MINIONS_DESPAWN_ON_DEATH.get() && this.level() instanceof ServerLevel level) {
            for (UUID uuid : minions) {
                Entity minion = level.getEntity(uuid);
                if (minion != null && minion.isAlive()) {
                    level.sendParticles(ParticleTypes.LARGE_SMOKE,
                            minion.getX(), minion.getY() + 0.5, minion.getZ(), 12, 0.3, 0.3, 0.3, 0.02);
                    level.sendParticles(ParticleTypes.SOUL,
                            minion.getX(), minion.getY() + 0.8, minion.getZ(), 8, 0.2, 0.4, 0.2, 0.03);
                    minion.clearFire();
                    minion.kill();
                }
            }
            minions.clear();
        }
        super.die(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag list = new ListTag();
        minions.forEach(uuid -> list.add(NbtUtils.createUUID(uuid)));
        tag.put("Minions", list);
        if (this.home != null) {
            tag.put("Home", NbtUtils.writeBlockPos(this.home));
            tag.putInt("LeashRadius", this.leashRadius);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        minions.clear();
        ListTag list = tag.getList("Minions", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < list.size(); i++) {
            minions.add(NbtUtils.loadUUID(list.get(i)));
        }
        if (tag.contains("Home", Tag.TAG_COMPOUND)) {
            this.home = NbtUtils.readBlockPos(tag.getCompound("Home"));
            this.leashRadius = tag.getInt("LeashRadius");
        }
    }

    protected void setBase(net.minecraft.world.entity.ai.attributes.Attribute attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance == null || instance.getBaseValue() == value) return;
        boolean wasFull = attribute == Attributes.MAX_HEALTH && this.getHealth() >= this.getMaxHealth();
        instance.setBaseValue(value);
        if (wasFull) this.setHealth(this.getMaxHealth());
    }
}
