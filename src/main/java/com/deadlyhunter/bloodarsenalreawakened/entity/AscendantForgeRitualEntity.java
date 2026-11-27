package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.FlightSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AscendantForgeRitualEntity extends Entity {
    public static final int STAGE_FORMING = 0;
    public static final int STAGE_FLIGHT = 1;
    public static final int STAGE_FINALE = 2;

    public static final int FORM_TICKS = 40;
    public static final int FINALE_TICKS = 60;
    public static final float RING_RADIUS = 1.8F;
    public static final double RING_BASE = 6.0D;
    public static final double RING_STEP = 4.0D;

    private static final double CATCH = 2.1D;
    private static final double LEASH = 48.0D;
    private static final String FORGE_FLIGHT = "forge_flight";

    private static final EntityDataAccessor<Integer> TICK =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE_AT =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CHARGES =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RING_AT =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RING_LIFE =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RING_X =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RING_Y =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RING_Z =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RING_YAW =
            SynchedEntityData.defineId(AscendantForgeRitualEntity.class, EntityDataSerializers.FLOAT);

    private UUID owner;
    private ItemStack result = ItemStack.EMPTY;
    private final List<ItemStack> escrow = new ArrayList<>();
    private double ringAngle;

    public AscendantForgeRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TICK, 0);
        this.entityData.define(STAGE, STAGE_FORMING);
        this.entityData.define(STAGE_AT, 0);
        this.entityData.define(CHARGES, 0);
        this.entityData.define(RING_AT, -1);
        this.entityData.define(RING_LIFE, 1);
        this.entityData.define(RING_X, 0.0F);
        this.entityData.define(RING_Y, 0.0F);
        this.entityData.define(RING_Z, 0.0F);
        this.entityData.define(RING_YAW, 0.0F);
    }

    public void setup(ServerPlayer player, ItemStack result, List<ItemStack> offerings) {
        this.owner = player.getUUID();
        this.result = result.copy();
        this.escrow.clear();
        offerings.forEach(stack -> this.escrow.add(stack.copy()));
        this.ringAngle = this.random.nextDouble() * Math.PI * 2.0D;
    }

    public int ticksElapsed() { return this.entityData.get(TICK); }
    public int stage() { return this.entityData.get(STAGE); }
    public int stageAt() { return this.entityData.get(STAGE_AT); }
    public int charges() { return this.entityData.get(CHARGES); }
    public int ringAt() { return this.entityData.get(RING_AT); }
    public int ringLife() { return this.entityData.get(RING_LIFE); }
    public float ringYaw() { return this.entityData.get(RING_YAW); }

    public Vec3 ringPosition() {
        return new Vec3(this.entityData.get(RING_X), this.entityData.get(RING_Y), this.entityData.get(RING_Z));
    }

    public static double ringHeight(int index) {
        return RING_BASE + index * RING_STEP;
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
            abort(level, player, "channeller_lost");
            return;
        }
        double dx = player.getX() - getX();
        double dz = player.getZ() - getZ();
        if (dx * dx + dz * dz > LEASH * LEASH) {
            abort(level, player, "strayed");
            return;
        }

        switch (stage()) {
            case STAGE_FORMING -> {
                if (t % 5 == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.5D, getZ(), 6, 0.3, 2.0, 0.3, 0.05);
                }
                if (t == 1) level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0F, 1.4F);
                if (t >= FORM_TICKS) {
                    setStage(STAGE_FLIGHT, t);
                    grantFlight(player);
                    placeRing(level, t);
                    player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".ascend_begin")
                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
                }
            }
            case STAGE_FLIGHT -> tickFlight(level, player, t);
            case STAGE_FINALE -> tickFinale(level, player, t);
        }
    }

    private void tickFlight(ServerLevel level, ServerPlayer player, int t) {
        keepFlight(player);
        if (t - stageAt() > Config.ASCENDANT_FORGE_SECONDS.get() * 20) {
            abort(level, player, "light_fades");
            return;
        }

        Vec3 ring = ringPosition();
        Vec3 body = player.position().add(0.0D, player.getBbHeight() * 0.5D, 0.0D);
        if (body.distanceToSqr(ring) <= CATCH * CATCH) {
            int charges = charges() + 1;
            this.entityData.set(CHARGES, charges);
            level.sendParticles(ParticleTypes.END_ROD, ring.x, ring.y, ring.z, 40, 0.8, 0.8, 0.8, 0.15);
            level.sendParticles(ParticleTypes.FLASH, ring.x, ring.y, ring.z, 1, 0, 0, 0, 0);
            level.playSound(null, ring.x, ring.y, ring.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 2.0F, 0.8F + charges * 0.12F);
            level.playSound(null, ring.x, ring.y, ring.z, SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.8F, 1.6F);
            int needed = Config.ASCENDANT_FORGE_RINGS.get();
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".ascend_ring", charges, needed)
                    .withStyle(ChatFormatting.YELLOW), true);
            if (charges >= needed) {
                setStage(STAGE_FINALE, t);
                this.entityData.set(RING_AT, -1);
                level.playSound(null, ring.x, ring.y, ring.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 3.0F, 1.4F);
                level.playSound(null, ring.x, ring.y, ring.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.2F);
                return;
            }
            placeRing(level, t);
            return;
        }

        if (t - ringAt() >= ringLife()) {
            level.sendParticles(ParticleTypes.SMOKE, ring.x, ring.y, ring.z, 20, 0.8, 0.8, 0.8, 0.02);
            level.playSound(null, ring.x, ring.y, ring.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.5F, 1.8F);
            placeRing(level, t);
            return;
        }

        if (t % 4 == 0) {
            Vec3 dir = ring.subtract(body);
            double len = dir.length();
            if (len > 3.0D) {
                Vec3 step = dir.normalize();
                for (int i = 1; i <= 4; i++) {
                    Vec3 p = body.add(step.scale(1.0D + i * 0.6D));
                    level.sendParticles(player, ParticleTypes.END_ROD, true, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
            }
        }
        if ((t - ringAt()) % 20 == 0) {
            level.playSound(null, ring.x, ring.y, ring.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2F, 1.2F);
        }
    }

    private void placeRing(ServerLevel level, int t) {
        int index = charges();
        ringAngle += 1.6D + this.random.nextDouble() * 0.9D;
        double radius = 6.5D + this.random.nextDouble() * 3.0D;
        double x = getX() + Math.cos(ringAngle) * radius;
        double z = getZ() + Math.sin(ringAngle) * radius;
        double y = getY() + ringHeight(index);
        this.entityData.set(RING_X, (float) x);
        this.entityData.set(RING_Y, (float) y);
        this.entityData.set(RING_Z, (float) z);
        this.entityData.set(RING_YAW, (float) Math.toDegrees(ringAngle));
        this.entityData.set(RING_AT, t);
        this.entityData.set(RING_LIFE, Math.max(110, 200 - index * 12));
        level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5F, 1.4F);
    }

    private void tickFinale(ServerLevel level, ServerPlayer player, int t) {
        keepFlight(player);
        int elapsed = t - stageAt();
        if (elapsed % 3 == 0) {
            double y = getY() + coreHeight(elapsed + 0.0F, Config.ASCENDANT_FORGE_RINGS.get());
            level.sendParticles(ParticleTypes.END_ROD, getX(), y, getZ(), 4, 0.3, 0.3, 0.3, 0.02);
        }
        if (elapsed < FINALE_TICKS) return;

        escrow.clear();
        ItemStack core = result.isEmpty() ? new ItemStack(ModItems.ASCENDANT_CORE.get()) : result.copy();
        ItemEntity drop = new ItemEntity(level, getX(), getY() + 1.5D, getZ(), core);
        drop.setDeltaMovement(0.0D, 0.1D, 0.0D);
        drop.setGlowingTag(true);
        drop.setNoGravity(false);
        level.addFreshEntity(drop);
        level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.5D, getZ(), 2, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5D, getZ(), 120, 1.0, 1.0, 1.0, 0.2);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.5F, 1.2F);
        revokeFlight(player);
        player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".ascend_done")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        this.discard();
    }

    public static double coreHeight(float sinceFinale, int rings) {
        double top = ringHeight(rings - 1);
        float k = Math.min(1.0F, Math.max(0.0F, sinceFinale / FINALE_TICKS));
        return top + (1.5D - top) * k * k;
    }

    private void grantFlight(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) return;
        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            setForgeFlight(player, true);
        }
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
    }

    private void keepFlight(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || player.getAbilities().mayfly) return;
        player.getAbilities().mayfly = true;
        setForgeFlight(player, true);
        player.onUpdateAbilities();
    }

    public static void revokeFlight(Player player) {
        if (!player.getPersistentData().getCompound(BARMain.MOD_ID).getBoolean(FORGE_FLIGHT)) return;
        setForgeFlight(player, false);
        if (player.isCreative() || player.isSpectator() || FlightSigilItem.isActiveOn(player)) return;
        player.getAbilities().mayfly = false;
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));
    }

    private static void setForgeFlight(Player player, boolean value) {
        CompoundTag root = player.getPersistentData().getCompound(BARMain.MOD_ID);
        root.putBoolean(FORGE_FLIGHT, value);
        player.getPersistentData().put(BARMain.MOD_ID, root);
    }

    private void setStage(int stage, int t) {
        this.entityData.set(STAGE, stage);
        this.entityData.set(STAGE_AT, t);
    }

    private void abort(ServerLevel level, ServerPlayer player, String reason) {
        for (ItemStack stack : escrow) {
            if (stack.isEmpty()) continue;
            ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.5D, getZ(), stack.copy());
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
        escrow.clear();
        if (player != null) {
            revokeFlight(player);
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".failed",
                    Component.translatable("rite." + BARMain.MOD_ID + ".reason." + reason)).withStyle(ChatFormatting.RED), true);
        }
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.0D, getZ(), 40, 0.4, 1.5, 0.4, 0.02);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.5F, 1.2F);
        this.discard();
    }

    private void clientParticles() {
        if (this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.GLOW, getX() + (this.random.nextDouble() - 0.5D) * 1.5D,
                    getY() + 0.1D, getZ() + (this.random.nextDouble() - 0.5D) * 1.5D, 0, 0.08, 0);
        }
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
        return distance < 160.0D * 160.0D;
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
        this.entityData.set(CHARGES, tag.getInt("Charges"));
        this.ringAngle = tag.getDouble("RingAngle");
        this.entityData.set(RING_AT, -1000);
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
        tag.putInt("Charges", charges());
        tag.putDouble("RingAngle", ringAngle);
        ListTag list = new ListTag();
        for (ItemStack stack : escrow) list.add(stack.save(new CompoundTag()));
        tag.put("Escrow", list);
    }
}
