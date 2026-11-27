package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.ritual.HeartRite;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class PulseThiefEntity extends Vex {
    private static final DustParticleOptions TRAIL = new DustParticleOptions(new Vector3f(0.6F, 0.0F, 0.05F), 1.3F);
    private static final int SINK_TICKS = 30;

    private UUID ownerUUID;
    private ItemStack loot = ItemStack.EMPTY;
    private int life;
    private int sinking = -1;
    private int dashCooldown;

    public PulseThiefEntity(EntityType<? extends Vex> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    public void carry(ItemStack heart, ServerPlayer owner) {
        this.loot = heart.copy();
        this.ownerUUID = owner.getUUID();
        this.life = Config.SANGUINE_THIEF_SECONDS.get() * 20;
        this.setItemSlot(EquipmentSlot.MAINHAND, heart.copy());
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        double health = Config.SANGUINE_THIEF_HEALTH.get();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        this.setHealth((float) health);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FleeGoal());
    }

    @Override
    protected void populateDefaultEquipmentSlots(net.minecraft.util.RandomSource random, DifficultyInstance difficulty) {
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        this.noPhysics = false;
        super.move(type, movement);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        ServerLevel level = (ServerLevel) this.level();

        if (sinking >= 0) {
            tickSinking(level);
            return;
        }

        level.sendParticles(TRAIL, getX(), getY() + 0.3, getZ(), 2, 0.15, 0.1, 0.15, 0.0);
        if (this.tickCount % 20 == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.5F, 1.1F);
        }
        if (this.tickCount % 30 == 0) drain(level);
        if (dashCooldown > 0) dashCooldown--;

        if (--life <= 0) {
            sinking = 0;
            this.setNoAi(true);
            this.setDeltaMovement(Vec3.ZERO);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.VEX_DEATH, SoundSource.HOSTILE, 1.5F, 0.4F);
        }
    }

    private void drain(ServerLevel level) {
        List<LivingEntity> prey = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.0D),
                e -> e.isAlive() && e != this && !(e instanceof Player) && !(e instanceof ArmorStand));
        if (prey.isEmpty()) return;
        LivingEntity victim = prey.get(this.random.nextInt(prey.size()));
        victim.hurt(this.damageSources().magic(), 3.0F);
        this.heal(3.0F);
        Vec3 from = victim.position().add(0.0D, victim.getBbHeight() * 0.6D, 0.0D);
        Vec3 dir = position().add(0.0D, 0.5D, 0.0D).subtract(from);
        DustParticleOptions dust = new DustParticleOptions(HeartRite.SANGUINE.color(), 1.2F);
        for (int i = 0; i < 12; i++) {
            Vec3 p = from.add(dir.scale(i / 12.0D));
            level.sendParticles(dust, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_DRINK, SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    private void tickSinking(ServerLevel level) {
        sinking++;
        this.setPos(getX(), getY() - 0.07D, getZ());
        level.sendParticles(TRAIL, getX(), getY() + 0.5, getZ(), 8, 0.3, 0.3, 0.3, 0.0);
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.3, getZ(), 3, 0.2, 0.1, 0.2, 0.01);
        if (sinking < SINK_TICKS) return;
        ServerPlayer owner = owner(level);
        if (owner != null) {
            owner.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".thief_escaped")
                    .withStyle(ChatFormatting.RED), true);
        }
        this.loot = ItemStack.EMPTY;
        this.discard();
    }

    private ServerPlayer owner(ServerLevel level) {
        return ownerUUID == null ? null : (ServerPlayer) level.getPlayerByUUID(ownerUUID);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide && !loot.isEmpty() && this.level() instanceof ServerLevel level) {
            ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.3, getZ(), loot.copy());
            drop.setNoPickUpDelay();
            drop.setGlowingTag(true);
            level.addFreshEntity(drop);
            level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 0.5, getZ(), 1, 0, 0, 0, 0);
            level.sendParticles(new DustParticleOptions(HeartRite.SANGUINE.color(), 2.4F), getX(), getY() + 0.5, getZ(),
                    60, 0.6, 0.6, 0.6, 0.0);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 0.7F);
            ServerPlayer owner = owner(level);
            if (owner != null) {
                owner.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".complete", HeartRite.SANGUINE.title())
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
            }
            loot = ItemStack.EMPTY;
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        super.die(source);
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + this.random.nextFloat() * 0.2F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
        if (!loot.isEmpty()) tag.put("Loot", loot.save(new CompoundTag()));
        tag.putInt("Life", life);
        tag.putInt("Sinking", sinking);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) ownerUUID = tag.getUUID("Owner");
        loot = tag.contains("Loot") ? ItemStack.of(tag.getCompound("Loot")) : ItemStack.EMPTY;
        life = tag.getInt("Life");
        sinking = tag.contains("Sinking") ? tag.getInt("Sinking") : -1;
        if (sinking >= 0) this.setNoAi(true);
    }

    class FleeGoal extends Goal {
        FleeGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            PulseThiefEntity thief = PulseThiefEntity.this;
            if (thief.tickCount % 5 != 0) return;
            Player threat = thief.level().getNearestPlayer(thief, 24.0D);
            Vec3 away;
            if (threat != null) {
                away = thief.position().subtract(threat.position()).multiply(1.0D, 0.0D, 1.0D);
                if (away.lengthSqr() < 0.01D) away = new Vec3(1.0D, 0.0D, 0.0D);
                away = away.normalize();
            } else {
                double a = thief.random.nextDouble() * Math.PI * 2.0;
                away = new Vec3(Math.cos(a), 0.0D, Math.sin(a));
            }

            Vec3 best = null;
            double bestScore = -Double.MAX_VALUE;
            for (int i = 0; i < 8; i++) {
                double a = Math.atan2(away.z, away.x) + (thief.random.nextDouble() - 0.5D) * 2.2D;
                double dist = 6.0D + thief.random.nextDouble() * 4.0D;
                double x = thief.getX() + Math.cos(a) * dist;
                double z = thief.getZ() + Math.sin(a) * dist;
                BlockPos ground = thief.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        BlockPos.containing(x, thief.getY(), z));
                double y = ground.getY() + 1.2D;
                if (Math.abs(y - thief.getY()) > 6.0D) continue;
                double score = threat == null ? 0.0D : threat.distanceToSqr(x, y, z);
                if (score > bestScore) {
                    bestScore = score;
                    best = new Vec3(x, y, z);
                }
            }
            if (best == null) return;

            boolean close = threat != null && threat.distanceToSqr(thief) < 16.0D;
            double speed = 0.4D;
            if (close && dashCooldown <= 0) {
                speed = 0.75D;
                dashCooldown = 120;
                thief.playSound(SoundEvents.VEX_CHARGE, 1.2F, 0.6F);
            } else if (dashCooldown > 100) {
                speed = 0.75D;
            }
            thief.getMoveControl().setWantedPosition(best.x, best.y, best.z, speed);
            thief.getLookControl().setLookAt(best.x, best.y, best.z, 30.0F, 30.0F);
        }
    }
}
