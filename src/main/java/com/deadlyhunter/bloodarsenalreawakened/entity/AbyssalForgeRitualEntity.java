package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.HollowThrallEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AbyssalForgeRitualEntity extends Entity {
    public static final int STAGE_FORMING = 0;
    public static final int STAGE_ACTIVE = 1;
    public static final int STAGE_QUENCH = 2;

    public static final int FORM_TICKS = 40;
    public static final int QUENCH_TICKS = 50;
    public static final int CYCLE = 50;
    public static final int HEAT_UP = 30;
    public static final int GLOW_TICKS = 14;
    public static final double CORE_HEIGHT = 1.7D;
    public static final double PIT_RADIUS = 2.0D;
    public static final double CHAIN_RADIUS = 2.6D;

    private static final int MAX_TICKS = 20 * 180;
    private static final double LEASH = 24.0D;
    private static final double THRALL_SPAWN_RADIUS = 7.0D;
    private static final int MAX_THRALLS = 4;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.6F, 0.0F, 0.04F), 1.8F);

    private static final EntityDataAccessor<Integer> TICK =
            SynchedEntityData.defineId(AbyssalForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(AbyssalForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE_AT =
            SynchedEntityData.defineId(AbyssalForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STRIKES =
            SynchedEntityData.defineId(AbyssalForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STRUCK_AT =
            SynchedEntityData.defineId(AbyssalForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DRAINED_AT =
            SynchedEntityData.defineId(AbyssalForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> GROUND =
            SynchedEntityData.defineId(AbyssalForgeRitualEntity.class, EntityDataSerializers.FLOAT);

    private UUID owner;
    private ItemStack result = ItemStack.EMPTY;
    private final List<ItemStack> escrow = new ArrayList<>();
    private final List<UUID> thralls = new ArrayList<>();
    private int lastStruckCycle = -1;

    public AbyssalForgeRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TICK, 0);
        this.entityData.define(STAGE, STAGE_FORMING);
        this.entityData.define(STAGE_AT, 0);
        this.entityData.define(STRIKES, 0);
        this.entityData.define(STRUCK_AT, -100);
        this.entityData.define(DRAINED_AT, -100);
        this.entityData.define(GROUND, 0.0F);
    }

    public void setup(ServerPlayer player, double groundY, ItemStack result, List<ItemStack> offerings) {
        this.owner = player.getUUID();
        this.result = result.copy();
        this.entityData.set(GROUND, (float) groundY);
        this.escrow.clear();
        offerings.forEach(stack -> this.escrow.add(stack.copy()));
    }

    public int ticksElapsed() { return this.entityData.get(TICK); }
    public int stage() { return this.entityData.get(STAGE); }
    public int stageAt() { return this.entityData.get(STAGE_AT); }
    public int strikes() { return this.entityData.get(STRIKES); }
    public int struckAt() { return this.entityData.get(STRUCK_AT); }
    public int drainedAt() { return this.entityData.get(DRAINED_AT); }
    public double groundY() { return this.entityData.get(GROUND); }

    public static float heat(float sinceActive) {
        if (sinceActive < 0.0F) return 0.0F;
        float p = sinceActive % CYCLE;
        if (p < HEAT_UP) return 0.6F * p / HEAT_UP;
        if (p < HEAT_UP + GLOW_TICKS) return 1.0F;
        return Mth.lerp((p - HEAT_UP - GLOW_TICKS) / (CYCLE - HEAT_UP - GLOW_TICKS), 1.0F, 0.0F);
    }

    private boolean glowing(int t) {
        if (stage() != STAGE_ACTIVE) return false;
        int p = (t - stageAt()) % CYCLE;
        return p >= HEAT_UP && p < HEAT_UP + GLOW_TICKS;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            clientParticles();
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        int t = ticksElapsed() + 1;
        this.entityData.set(TICK, t);

        ServerPlayer player = owner == null ? null : (ServerPlayer) level.getPlayerByUUID(owner);
        if (player == null || !player.isAlive()) {
            abort(level, null, "channeller_lost");
            return;
        }
        if (stage() != STAGE_QUENCH && player.distanceToSqr(this) > LEASH * LEASH) {
            abort(level, player, "strayed");
            return;
        }
        if (t > MAX_TICKS) {
            abort(level, player, "forge_cold");
            return;
        }

        switch (stage()) {
            case STAGE_FORMING -> tickForming(level, t);
            case STAGE_ACTIVE -> tickActive(level, player, t);
            case STAGE_QUENCH -> tickQuench(level, player, t);
        }
    }

    private void tickForming(ServerLevel level, int t) {
        double ground = groundY();
        if (t % 2 == 0) {
            double r = PIT_RADIUS * t / FORM_TICKS;
            for (int i = 0; i < 8; i++) {
                double a = this.random.nextDouble() * Math.PI * 2.0D;
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                        getX() + Math.cos(a) * r, ground + 0.1D, getZ() + Math.sin(a) * r, 1, 0, 0.1, 0, 0.1);
            }
        }
        if (t % 8 == 0) level.playSound(null, getX(), ground, getZ(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 1.2F, 0.5F);
        if (t == 1) level.playSound(null, getX(), ground, getZ(), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.5F, 0.5F);
        if (t >= FORM_TICKS) {
            setStage(STAGE_ACTIVE, t);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 1.2F, 0.5F);
        }
    }

    private void tickActive(ServerLevel level, ServerPlayer player, int t) {
        int sinceActive = t - stageAt();
        int p = sinceActive % CYCLE;
        if (p == HEAT_UP) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.2F, 0.6F);
            level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.5D, getZ(), 6, 0.3, 0.3, 0.3, 0.0);
        }
        if (glowing(t) && t % 3 == 0) {
            level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.5D, getZ(), 3, 0.35, 0.35, 0.35, 0.01);
        }
        if (t % 30 == 0) {
            level.playSound(null, getX(), groundY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.8F, 0.5F);
        }

        int interval = Config.ABYSSAL_FORGE_THRALL_INTERVAL.get();
        if (sinceActive > 40 && sinceActive % interval == 0) {
            int count = 1 + (strikes() >= Config.ABYSSAL_FORGE_STRIKES.get() / 2 ? 1 : 0);
            for (int i = 0; i < count; i++) spawnThrall(level);
        }
        if (t % 10 == 0) steerThralls(level);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || stage() != STAGE_ACTIVE) return false;
        if (!(source.getEntity() instanceof Player player) || source.getDirectEntity() != player) return false;
        ServerLevel level = (ServerLevel) this.level();
        int t = ticksElapsed();
        int cycle = (t - stageAt()) / CYCLE;

        if (glowing(t) && cycle != lastStruckCycle) {
            lastStruckCycle = cycle;
            int strikes = strikes() + 1;
            this.entityData.set(STRIKES, strikes);
            this.entityData.set(STRUCK_AT, t);
            level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.5D, getZ(), 14, 0.2, 0.2, 0.2, 0.0);
            level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.5D, getZ(), 30, 0.3, 0.3, 0.3, 0.6);
            level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 0.5D, getZ(), 1, 0, 0, 0, 0);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.5F, 0.5F + strikes * 0.06F);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1.2F, 0.6F);
            if (player instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".forge_strike", strikes,
                        Config.ABYSSAL_FORGE_STRIKES.get()).withStyle(ChatFormatting.GOLD), true);
            }
            if (strikes >= Config.ABYSSAL_FORGE_STRIKES.get()) {
                setStage(STAGE_QUENCH, t);
                clearThralls(level);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.5F, 0.6F);
            }
            return true;
        }

        level.sendParticles(ParticleTypes.SMALL_FLAME, player.getX(), player.getY() + 1.2D, player.getZ(), 20, 0.3, 0.4, 0.3, 0.05);
        level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.5D, getZ(), 4, 0.2, 0.2, 0.2, 0.0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.4F);
        float allowed = Math.min(2.0F, player.getHealth() - 1.0F);
        if (allowed > 0.0F) player.hurt(level.damageSources().inFire(), allowed);
        player.setRemainingFireTicks(Math.max(player.getRemainingFireTicks(), 20));
        return true;
    }

    private void spawnThrall(ServerLevel level) {
        thralls.removeIf(id -> !(level.getEntity(id) instanceof HollowThrallEntity thrall) || !thrall.isAlive());
        if (thralls.size() >= MAX_THRALLS) return;
        double a = this.random.nextDouble() * Math.PI * 2.0D;
        double x = getX() + Math.cos(a) * THRALL_SPAWN_RADIUS;
        double z = getZ() + Math.sin(a) * THRALL_SPAWN_RADIUS;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, groundY(), z));
        double y = Math.abs(top.getY() - groundY()) <= 4 ? top.getY() : groundY();
        HollowThrallEntity thrall = ModEntities.HOLLOW_THRALL.get().create(level);
        if (thrall == null) return;
        thrall.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
        thrall.finalizeSpawn(level, level.getCurrentDifficultyAt(thrall.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        thrall.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
        level.addFreshEntity(thrall);
        thralls.add(thrall.getUUID());
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                x, y + 0.2D, z, 30, 0.4, 0.1, 0.4, 0.1);
        level.playSound(null, x, y, z, SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundSource.HOSTILE, 1.2F, 0.5F);
    }

    private void steerThralls(ServerLevel level) {
        for (UUID id : new ArrayList<>(thralls)) {
            if (!(level.getEntity(id) instanceof HollowThrallEntity thrall) || !thrall.isAlive()) {
                thralls.remove(id);
                continue;
            }
            double dx = thrall.getX() - getX();
            double dz = thrall.getZ() - getZ();
            if (dx * dx + dz * dz < 2.2D * 2.2D) {
                drain(level, thrall);
                thralls.remove(id);
                continue;
            }
            if (thrall.getLastHurtByMob() == null) {
                thrall.setTarget(null);
                thrall.getNavigation().moveTo(getX(), groundY(), getZ(), 1.0D);
            }
        }
    }

    private void drain(ServerLevel level, HollowThrallEntity thrall) {
        int strikes = Math.max(0, strikes() - 1);
        this.entityData.set(STRIKES, strikes);
        this.entityData.set(DRAINED_AT, ticksElapsed());
        Vec3 from = thrall.position().add(0.0D, 1.0D, 0.0D);
        Vec3 dir = position().add(0.0D, 0.5D, 0.0D).subtract(from);
        for (int i = 0; i < 12; i++) {
            Vec3 p = from.add(dir.scale(i / 12.0D));
            level.sendParticles(BLOOD, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, thrall.getX(), thrall.getY() + 1.0D, thrall.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_DRINK, SoundSource.HOSTILE, 1.5F, 0.4F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 0.6F);
        thrall.discard();
        ServerPlayer player = owner == null ? null : (ServerPlayer) level.getPlayerByUUID(owner);
        if (player != null) {
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".forge_drained", strikes,
                    Config.ABYSSAL_FORGE_STRIKES.get()).withStyle(ChatFormatting.RED), true);
        }
    }

    private void clearThralls(ServerLevel level) {
        for (UUID id : thralls) {
            if (level.getEntity(id) instanceof HollowThrallEntity thrall) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, thrall.getX(), thrall.getY() + 1.0D, thrall.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
                thrall.discard();
            }
        }
        thralls.clear();
    }

    private void tickQuench(ServerLevel level, ServerPlayer player, int t) {
        int elapsed = t - stageAt();
        double ground = groundY();
        if (elapsed > 20 && elapsed % 2 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, getX(), ground + 0.4D, getZ(), 4, 0.6, 0.2, 0.6, 0.05);
            level.sendParticles(BLOOD, getX(), ground + 0.2D, getZ(), 6, 1.0, 0.1, 1.0, 0.0);
        }
        if (elapsed == 22) {
            level.playSound(null, getX(), ground, getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 2.0F, 0.5F);
            level.playSound(null, getX(), ground, getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.5F, 0.4F);
        }
        if (elapsed % 10 == 0 && elapsed > 22) {
            level.playSound(null, getX(), ground, getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 0.7F);
        }
        if (elapsed < QUENCH_TICKS) return;

        escrow.clear();
        ItemStack core = result.isEmpty() ? new ItemStack(ModItems.DORMANT_ABYSSAL_CORE.get()) : result.copy();
        ItemEntity drop = new ItemEntity(level, getX(), ground + 0.6D, getZ(), core);
        drop.setDeltaMovement(0.0D, 0.35D, 0.0D);
        drop.setGlowingTag(true);
        level.addFreshEntity(drop);
        level.sendParticles(ParticleTypes.FLASH, getX(), ground + 0.8D, getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(BLOOD, getX(), ground + 0.8D, getZ(), 50, 0.8, 0.5, 0.8, 0.0);
        level.playSound(null, getX(), ground, getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.2F, 0.5F);
        player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".forge_done")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        this.discard();
    }

    private void setStage(int stage, int t) {
        this.entityData.set(STAGE, stage);
        this.entityData.set(STAGE_AT, t);
    }

    private void abort(ServerLevel level, ServerPlayer player, String reason) {
        clearThralls(level);
        for (ItemStack stack : escrow) {
            if (stack.isEmpty()) continue;
            ItemEntity drop = new ItemEntity(level, getX(), groundY() + 0.5D, getZ(), stack.copy());
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
        escrow.clear();
        if (player != null) {
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".failed",
                    Component.translatable("rite." + BARMain.MOD_ID + ".reason." + reason)).withStyle(ChatFormatting.RED), true);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.5D, getZ(), 50, 0.6, 0.6, 0.6, 0.03);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.2F, 0.5F);
        this.discard();
    }

    private void clientParticles() {
        if (stage() == STAGE_ACTIVE && this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA,
                    getX() + (this.random.nextDouble() - 0.5D) * 0.5D, getY() + 0.1D,
                    getZ() + (this.random.nextDouble() - 0.5D) * 0.5D, 0, 0, 0);
        }
        if (this.random.nextInt(6) == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = this.random.nextDouble() * PIT_RADIUS;
            this.level().addParticle(ParticleTypes.BUBBLE_POP, getX() + Math.cos(a) * r, groundY() + 0.05D,
                    getZ() + Math.sin(a) * r, 0, 0.02, 0);
        }
    }

    @Override
    public boolean isPickable() {
        return stage() == STAGE_ACTIVE;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96.0D * 96.0D;
    }

    public void setResult(ItemStack result) {
        this.result = result.copy();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.result = tag.contains("Result") ? ItemStack.of(tag.getCompound("Result")) : ItemStack.EMPTY;
        if (tag.hasUUID("Owner")) this.owner = tag.getUUID("Owner");
        this.entityData.set(TICK, tag.getInt("Tick"));
        this.entityData.set(STAGE, tag.getInt("Stage"));
        this.entityData.set(STAGE_AT, tag.getInt("StageAt"));
        this.entityData.set(STRIKES, tag.getInt("Strikes"));
        this.entityData.set(GROUND, tag.getFloat("Ground"));
        this.lastStruckCycle = tag.getInt("LastCycle");
        this.escrow.clear();
        ListTag list = tag.getList("Escrow", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.of(list.getCompound(i));
            if (!stack.isEmpty()) this.escrow.add(stack);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (!this.result.isEmpty()) tag.put("Result", this.result.save(new CompoundTag()));
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putInt("Tick", ticksElapsed());
        tag.putInt("Stage", stage());
        tag.putInt("StageAt", stageAt());
        tag.putInt("Strikes", strikes());
        tag.putFloat("Ground", (float) groundY());
        tag.putInt("LastCycle", lastStruckCycle);
        ListTag list = new ListTag();
        for (ItemStack stack : escrow) list.add(stack.save(new CompoundTag()));
        tag.put("Escrow", list);
    }
}
