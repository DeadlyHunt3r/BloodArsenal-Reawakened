package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ConvergenceRitualEntity extends Entity {
    public static final int STAGE_RISING = 0;
    public static final int STAGE_BALANCE = 1;
    public static final int STAGE_FINALE = 2;

    public static final int RISE_TICKS = 50;
    public static final int FINALE_TICKS = 90;
    public static final int BALANCE_TICKS = 20 * 40;
    public static final double PILLAR_OFFSET = 6.5D;
    public static final float BALANCED = 0.3F;

    private static final int MAX_TICKS = 20 * 240;
    private static final double LEASH = 24.0D;
    private static final int MAX_PER_SIDE = 4;
    private static final float WEIGHT = 0.0016F;
    private static final Vector3f PURITY = new Vector3f(1.0F, 0.88F, 0.45F);
    private static final Vector3f TORMENT = new Vector3f(0.75F, 0.04F, 0.06F);
    private static final Vector3f AWAKENED = new Vector3f(0.7F, 0.3F, 0.95F);

    private static final EntityDataAccessor<Integer> TICK =
            SynchedEntityData.defineId(ConvergenceRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(ConvergenceRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE_AT =
            SynchedEntityData.defineId(ConvergenceRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TILT =
            SynchedEntityData.defineId(ConvergenceRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PROGRESS =
            SynchedEntityData.defineId(ConvergenceRitualEntity.class, EntityDataSerializers.FLOAT);

    private UUID owner;
    private ItemStack result = ItemStack.EMPTY;
    private final List<ItemStack> escrow = new ArrayList<>();
    private final List<UUID> lightMinions = new ArrayList<>();
    private final List<UUID> bloodMinions = new ArrayList<>();
    private float drift;
    private float finaleTiltStart;

    public ConvergenceRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TICK, 0);
        this.entityData.define(STAGE, STAGE_RISING);
        this.entityData.define(STAGE_AT, 0);
        this.entityData.define(TILT, 0.0F);
        this.entityData.define(PROGRESS, 0.0F);
    }

    public void setup(ServerPlayer player, ItemStack result, List<ItemStack> offerings) {
        this.owner = player.getUUID();
        this.result = result.copy();
        this.escrow.clear();
        offerings.forEach(stack -> this.escrow.add(stack.copy()));
    }

    public int ticksElapsed() { return this.entityData.get(TICK); }
    public int stage() { return this.entityData.get(STAGE); }
    public int stageAt() { return this.entityData.get(STAGE_AT); }
    public float tilt() { return this.entityData.get(TILT); }
    public float progress() { return this.entityData.get(PROGRESS); }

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
        if (stage() != STAGE_FINALE && player.distanceToSqr(this) > LEASH * LEASH) {
            abort(level, player, "strayed");
            return;
        }
        if (t > MAX_TICKS) {
            abort(level, player, "forge_cold");
            return;
        }

        switch (stage()) {
            case STAGE_RISING -> {
                if (t == 1) {
                    level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5F, 0.6F);
                    level.playSound(null, getX(), getY(), getZ(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.5F, 0.4F);
                }
                if (t % 10 == 0) level.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 0.5F);
                if (t >= RISE_TICKS) {
                    setStage(STAGE_BALANCE, t);
                    player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".convergence_begin")
                            .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
                }
            }
            case STAGE_BALANCE -> tickBalance(level, player, t);
            case STAGE_FINALE -> tickFinale(level, player, t);
        }
    }

    private void tickBalance(ServerLevel level, ServerPlayer player, int t) {
        int since = t - stageAt();
        prune(level, lightMinions);
        prune(level, bloodMinions);

        if (since % 60 == 1) drift = (this.random.nextFloat() - 0.5F) * 0.007F;
        if (since > 20 && since % 70 == 0) {
            spawnMinion(level, true);
            spawnMinion(level, false);
        }
        if (since > 40 && since % 110 == 0) spawnMinion(level, this.random.nextBoolean());

        float tilt = tilt() + drift + WEIGHT * (lightMinions.size() - bloodMinions.size());
        this.entityData.set(TILT, tilt);

        if (Math.abs(tilt) >= 1.0F) {
            tear(level, player, tilt > 0.0F);
            return;
        }

        if (Math.abs(tilt) < BALANCED) {
            float progress = Math.min(1.0F, progress() + 1.0F / BALANCE_TICKS);
            this.entityData.set(PROGRESS, progress);
            if (since % 20 == 0) {
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE,
                        1.0F, 0.6F + progress * 0.8F);
            }
            if (progress >= 1.0F) {
                finaleTiltStart = tilt;
                setStage(STAGE_FINALE, t);
                clearMinions(level);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.6F);
            }
        } else if (since % 10 == 0) {
            float danger = (Math.abs(tilt) - BALANCED) / (1.0F - BALANCED);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 1.0F + danger, 0.5F + danger * 0.5F);
            if (danger > 0.6F && since % 20 == 0) {
                player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + (tilt > 0 ? ".convergence_light" : ".convergence_blood"))
                        .withStyle(ChatFormatting.RED), true);
            }
        }
    }

    private void spawnMinion(ServerLevel level, boolean light) {
        List<UUID> side = light ? lightMinions : bloodMinions;
        if (side.size() >= MAX_PER_SIDE) return;
        EntityType<? extends Mob> type = light
                ? (this.random.nextBoolean() ? ModEntities.LUMEN_WISP.get() : ModEntities.CHERUB.get())
                : (this.random.nextBoolean() ? ModEntities.HOLLOW_THRALL.get() : ModEntities.SANGUINE_WISP.get());
        Mob mob = type.create(level);
        if (mob == null) return;
        double x = getX() + (light ? PILLAR_OFFSET : -PILLAR_OFFSET) + (this.random.nextDouble() - 0.5D) * 2.0D;
        double z = getZ() + (this.random.nextDouble() - 0.5D) * 2.0D;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, getY(), z));
        double y = Math.abs(top.getY() - getY()) <= 4 ? top.getY() : getY();
        mob.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        mob.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        side.add(mob.getUUID());
        level.sendParticles(new DustParticleOptions(light ? PURITY : TORMENT, 2.0F), x, y + 1.0D, z, 30, 0.4, 0.8, 0.4, 0.0);
        level.playSound(null, x, y, z, light ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.HOSTILE, 1.5F, 0.6F);
    }

    private static void prune(ServerLevel level, List<UUID> side) {
        side.removeIf(id -> !(level.getEntity(id) instanceof Mob mob) || !mob.isAlive());
    }

    private void clearMinions(ServerLevel level) {
        for (List<UUID> side : List.of(lightMinions, bloodMinions)) {
            for (UUID id : side) {
                if (level.getEntity(id) instanceof Mob mob) {
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 0.8D, mob.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
                    mob.discard();
                }
            }
            side.clear();
        }
    }

    private void tear(ServerLevel level, ServerPlayer player, boolean light) {
        Vec3 core = position().add(0.0D, 3.6D, 0.0D);
        level.sendParticles(new DustParticleOptions(light ? PURITY : TORMENT, 2.6F), core.x, core.y, core.z, 80, 0.8, 0.8, 0.8, 0.0);
        level.sendParticles(ParticleTypes.FLASH, core.x, core.y, core.z, 1, 0, 0, 0, 0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 2.0F, 0.5F);
        abort(level, player, light ? "torn_light" : "torn_blood");
    }

    private void tickFinale(ServerLevel level, ServerPlayer player, int t) {
        int elapsed = t - stageAt();
        float k = Mth.clamp(elapsed / 30.0F, 0.0F, 1.0F);
        this.entityData.set(TILT, Mth.lerp(k, finaleTiltStart, 0.0F));
        Vec3 core = position().add(0.0D, 3.6D, 0.0D);

        if (elapsed > 20 && elapsed < 60 && elapsed % 2 == 0) {
            for (int side = -1; side <= 1; side += 2) {
                Vec3 pan = position().add(side * 3.0D, 1.3D, 0.0D);
                Vec3 dir = core.subtract(pan);
                for (int i = 0; i < 6; i++) {
                    Vec3 p = pan.add(dir.scale(this.random.nextDouble()));
                    level.sendParticles(new DustParticleOptions(side > 0 ? PURITY : TORMENT, 1.6F), p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0);
                }
            }
        }
        if (elapsed == 60) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(getX(), getY(), getZ());
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
            level.sendParticles(ParticleTypes.FLASH, core.x, core.y, core.z, 3, 0, 0, 0, 0);
            level.sendParticles(new DustParticleOptions(AWAKENED, 2.6F), core.x, core.y, core.z, 120, 1.2, 1.2, 1.2, 0.0);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 2.5F, 0.6F);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 1.2F);
        }
        if (elapsed < FINALE_TICKS) return;

        escrow.clear();
        ItemStack reagent = result.isEmpty() ? new ItemStack(ModItems.REAGENT_DIVINITY.get()) : result.copy();
        ItemEntity drop = new ItemEntity(level, getX(), getY() + 1.2D, getZ(), reagent);
        drop.setDeltaMovement(0.0D, 0.3D, 0.0D);
        drop.setGlowingTag(true);
        drop.setInvulnerable(true);
        level.addFreshEntity(drop);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.HOSTILE, 1.5F, 1.0F);
        player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".convergence_done")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
        this.discard();
    }

    private void setStage(int stage, int t) {
        this.entityData.set(STAGE, stage);
        this.entityData.set(STAGE_AT, t);
    }

    private void abort(ServerLevel level, ServerPlayer player, String reason) {
        clearMinions(level);
        for (ItemStack stack : escrow) {
            if (stack.isEmpty()) continue;
            ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.5D, getZ(), stack.copy());
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
        escrow.clear();
        if (player != null) {
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".failed",
                    Component.translatable("rite." + BARMain.MOD_ID + ".reason." + reason)).withStyle(ChatFormatting.RED), true);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.5D, getZ(), 60, 1.0, 1.0, 1.0, 0.03);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 0.5F);
        this.discard();
    }

    private void clientParticles() {
        if (stage() != STAGE_BALANCE || this.random.nextInt(3) != 0) return;
        double y = getY() + this.random.nextDouble() * 6.0D;
        this.level().addParticle(ParticleTypes.END_ROD, getX() + PILLAR_OFFSET, y, getZ(), 0, 0.05, 0);
        this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, getX() - PILLAR_OFFSET, y, getZ(), 0, 0, 0);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0D * 128.0D;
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
        this.entityData.set(TILT, tag.getFloat("Tilt"));
        this.entityData.set(PROGRESS, tag.getFloat("Progress"));
        this.finaleTiltStart = tag.getFloat("FinaleTilt");
        readIds(tag.getList("Light", Tag.TAG_INT_ARRAY), lightMinions);
        readIds(tag.getList("Blood", Tag.TAG_INT_ARRAY), bloodMinions);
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
        tag.putFloat("Tilt", tilt());
        tag.putFloat("Progress", progress());
        tag.putFloat("FinaleTilt", finaleTiltStart);
        tag.put("Light", writeIds(lightMinions));
        tag.put("Blood", writeIds(bloodMinions));
        ListTag list = new ListTag();
        for (ItemStack stack : escrow) list.add(stack.save(new CompoundTag()));
        tag.put("Escrow", list);
    }

    private static ListTag writeIds(List<UUID> ids) {
        ListTag list = new ListTag();
        for (UUID id : ids) list.add(net.minecraft.nbt.NbtUtils.createUUID(id));
        return list;
    }

    private static void readIds(ListTag list, List<UUID> into) {
        into.clear();
        for (Tag tag : list) into.add(net.minecraft.nbt.NbtUtils.loadUUID(tag));
    }
}
