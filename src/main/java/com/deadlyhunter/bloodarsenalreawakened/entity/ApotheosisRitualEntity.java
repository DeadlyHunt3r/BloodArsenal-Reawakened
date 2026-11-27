package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeFinalEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ApotheosisRitualEntity extends Entity {
    public static final int STAGE_OPENING = 0;
    public static final int STAGE_FIGHT = 1;
    public static final int STAGE_ASCEND = 2;
    public static final int STAGE_FINAL = 3;

    public static final int OPENING_TICKS = 70;
    public static final int ASCEND_TICKS = 100;
    public static final double ARENA_RADIUS = 12.0D;
    public static final double FINAL_RADIUS = 7.0D;
    private static final int SHRINK_TICKS = 900;

    private static final int MAX_TICKS = 20 * 600;
    private static final double LEASH = 48.0D;
    private static final DustParticleOptions VOID = new DustParticleOptions(new Vector3f(0.7F, 0.3F, 0.95F), 2.0F);

    private static final EntityDataAccessor<Integer> TICK =
            SynchedEntityData.defineId(ApotheosisRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(ApotheosisRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE_AT =
            SynchedEntityData.defineId(ApotheosisRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS =
            SynchedEntityData.defineId(ApotheosisRitualEntity.class, EntityDataSerializers.FLOAT);

    private UUID owner;
    private ItemStack result = ItemStack.EMPTY;
    private final List<ItemStack> escrow = new ArrayList<>();
    private final List<UUID> unmade = new ArrayList<>();
    private boolean defeated;
    private int missing;
    private Vec3 deathPos;
    private UUID finalForm;
    private boolean finalDone;
    private ServerBossEvent bossBar;

    public ApotheosisRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TICK, 0);
        this.entityData.define(STAGE, STAGE_OPENING);
        this.entityData.define(STAGE_AT, 0);
        this.entityData.define(RADIUS, (float) ARENA_RADIUS);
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
    public float arenaRadius() { return this.entityData.get(RADIUS); }

    public void registerUnmade(UnmadeEntity entity) {
        if (!unmade.contains(entity.getUUID())) unmade.add(entity.getUUID());
    }

    public void onUnmadeDeath(UnmadeEntity entity) {
        if (!(this.level() instanceof ServerLevel level)) return;
        boolean anyAlive = false;
        for (UUID id : unmade) {
            if (id.equals(entity.getUUID())) continue;
            if (level.getEntity(id) instanceof UnmadeEntity other && other.isAlive()) anyAlive = true;
        }
        if (!anyAlive) {
            defeated = true;
            deathPos = entity.position().add(0.0D, 1.0D, 0.0D);
        }
    }

    public void onFinalDefeated(UnmadeFinalEntity entity) {
        finalDone = true;
        deathPos = entity.position().add(0.0D, 1.6D, 0.0D);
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
            abort(level, null, "lost");
            return;
        }
        if (player.distanceToSqr(this) > LEASH * LEASH) {
            abort(level, player, "fled");
            return;
        }
        if (t > MAX_TICKS) {
            abort(level, player, "lost");
            return;
        }

        if (stage() != STAGE_ASCEND) holdArena(level, player);

        switch (stage()) {
            case STAGE_OPENING -> tickOpening(level, player, t);
            case STAGE_FIGHT -> tickFight(level, player, t);
            case STAGE_ASCEND -> tickAscend(level, player, t);
            case STAGE_FINAL -> tickFinal(level, player, t);
        }
    }

    private void holdArena(ServerLevel level, ServerPlayer player) {
        Vec3 center = position();
        double radius = arenaRadius();
        Vec3 fromCenter = player.position().subtract(center).multiply(1.0D, 0.0D, 1.0D);
        if (fromCenter.length() > radius - 0.5D && !player.isCreative() && !player.isSpectator()) {
            Vec3 push = fromCenter.normalize().scale(-0.8D);
            player.setDeltaMovement(push.x, 0.2D, push.z);
            player.hurtMarked = true;
            if (this.tickCount % 10 == 0) {
                level.sendParticles(VOID, player.getX(), player.getY() + 1.0D, player.getZ(), 10, 0.3, 0.6, 0.3, 0.0);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 1.0F, 0.5F);
            }
        }
        AABB box = getBoundingBox().inflate(radius + 2.0D, 8.0D, radius + 2.0D);
        for (Player other : level.getEntitiesOfClass(Player.class, box, p -> p != player && p.isAlive() && !p.isSpectator() && !p.isCreative())) {
            Vec3 out = other.position().subtract(center).multiply(1.0D, 0.0D, 1.0D);
            if (out.length() >= radius + 1.0D) continue;
            Vec3 dir = out.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : out.normalize();
            other.setDeltaMovement(dir.x * 1.4D, 0.5D, dir.z * 1.4D);
            other.hurtMarked = true;
        }
    }

    private void tickOpening(ServerLevel level, ServerPlayer player, int t) {
        if (t == 1) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 2.0F, 0.4F);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 0.5F);
            player.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + ".gather")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC), true);
        }
        if (t % 4 == 0) {
            level.sendParticles(VOID, getX(), getY() + 6.0D - (t % 40) * 0.15D, getZ(), 10, 0.4, 0.4, 0.4, 0.0);
        }
        if (t % 20 == 0) level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.5F);
        if (t < OPENING_TICKS) return;

        UnmadeEntity echo = ModEntities.UNMADE.get().create(level);
        if (echo == null) {
            abort(level, player, "lost");
            return;
        }
        echo.moveTo(getX(), getY(), getZ(), player.getYRot() + 180.0F, 0.0F);
        echo.setup(player, position(), ARENA_RADIUS, getUUID(), UnmadeEntity.WHOLE, Config.UNMADE_HEALTH.get());
        level.addFreshEntity(echo);
        unmade.add(echo.getUUID());

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(getX(), getY(), getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 2, 0, 0, 0, 0);
        level.sendParticles(VOID, getX(), getY() + 1.0D, getZ(), 80, 0.6, 1.2, 0.6, 0.0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 1.4F);
        player.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + ".phase_mirror")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);

        bossBar = new ServerBossEvent(echo.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
        bossBar.addPlayer(player);
        setStage(STAGE_FIGHT, t);
    }

    private void tickFight(ServerLevel level, ServerPlayer player, int t) {
        float health = 0.0F;
        float max = 0.0F;
        boolean any = false;
        for (UUID id : unmade) {
            if (level.getEntity(id) instanceof UnmadeEntity echo && echo.isAlive()) {
                any = true;
                health += echo.fallen() ? 0.0F : echo.getHealth();
                max += echo.getMaxHealth();
            }
        }
        if (bossBar == null) {
            bossBar = new ServerBossEvent(Component.translatable("entity." + BARMain.MOD_ID + ".unmade"),
                    BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
            bossBar.addPlayer(player);
        }
        if (max > 0.0F) {
            float total = (float) (double) Config.UNMADE_HEALTH.get();
            bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, health / Math.max(total, max))));
        }

        if (defeated && !any) {
            spawnFinal(level, player, t);
            return;
        }
        if (!any) {
            if (++missing > 100) abort(level, player, "lost");
        } else {
            missing = 0;
        }
    }

    private void spawnFinal(ServerLevel level, ServerPlayer player, int t) {
        UnmadeFinalEntity form = ModEntities.UNMADE_FINAL.get().create(level);
        if (form == null) {
            ascend(level, player, t);
            return;
        }
        Vec3 at = deathPos == null ? position() : deathPos.subtract(0.0D, 1.0D, 0.0D);
        form.moveTo(at.x, at.y + 0.5D, at.z, player.getYRot() + 180.0F, 0.0F);
        form.setup(player, position(), getUUID());
        level.addFreshEntity(form);
        finalForm = form.getUUID();
        missing = 0;
        level.sendParticles(ParticleTypes.FLASH, at.x, at.y + 2.0D, at.z, 3, 0, 0, 0, 0);
        level.sendParticles(VOID, at.x, at.y + 2.0D, at.z, 150, 1.0, 2.0, 1.0, 0.0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2.0F, 0.6F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 2.0F, 0.8F);
        player.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + ".phase_final")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), true);
        bossBar.setName(Component.translatable("entity." + BARMain.MOD_ID + ".unmade_final"));
        bossBar.setProgress(1.0F);
        setStage(STAGE_FINAL, t);
    }

    private void tickFinal(ServerLevel level, ServerPlayer player, int t) {
        float shrink = Math.min(1.0F, (t - stageAt()) / (float) SHRINK_TICKS);
        this.entityData.set(RADIUS, (float) (ARENA_RADIUS + (FINAL_RADIUS - ARENA_RADIUS) * shrink));
        if (bossBar == null) {
            bossBar = new ServerBossEvent(Component.translatable("entity." + BARMain.MOD_ID + ".unmade_final"),
                    BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
            bossBar.addPlayer(player);
        }
        if (finalDone) {
            ascend(level, player, t);
            return;
        }
        if (finalForm != null && level.getEntity(finalForm) instanceof UnmadeFinalEntity form && form.isAlive()) {
            missing = 0;
            bossBar.setProgress(form.ending() > 0 ? 0.0F : Math.max(0.0F, Math.min(1.0F, form.getHealth() / form.getMaxHealth())));
        } else if (++missing > 100) {
            abort(level, player, "lost");
        }
    }

    private void ascend(ServerLevel level, ServerPlayer player, int t) {
        if (bossBar != null) bossBar.removeAllPlayers();
        if (deathPos == null) deathPos = position().add(0.0D, 1.0D, 0.0D);
        this.entityData.set(RADIUS, (float) ARENA_RADIUS);
        setStage(STAGE_ASCEND, t);
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 220, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 4, false, false));
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.5F, 0.6F);
    }

    private void tickAscend(ServerLevel level, ServerPlayer player, int t) {
        int elapsed = t - stageAt();
        Vec3 chest = player.position().add(0.0D, 1.0D, 0.0D);
        if (elapsed < 40 && deathPos != null && elapsed % 2 == 0) {
            Vec3 dir = chest.subtract(deathPos);
            for (int i = 0; i < 8; i++) {
                Vec3 p = deathPos.add(dir.scale(this.random.nextDouble()));
                level.sendParticles(VOID, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        if (elapsed % 2 == 0) {
            double y = player.getY() + player.getBbHeight() + 0.45D;
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI * 2.0D / 12.0D + elapsed * 0.12D;
                level.sendParticles(ParticleTypes.END_ROD, player.getX() + Math.cos(a) * 0.6D, y, player.getZ() + Math.sin(a) * 0.6D, 1, 0, 0, 0, 0);
            }
        }
        if (elapsed == 45) {
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3.0D;
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt == null) continue;
                bolt.moveTo(getX() + Math.cos(a) * ARENA_RADIUS * 0.8D, getY(), getZ() + Math.sin(a) * ARENA_RADIUS * 0.8D);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
            level.sendParticles(ParticleTypes.FLASH, chest.x, chest.y, chest.z, 3, 0, 0, 0, 0);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.8F);
        }
        if (elapsed < ASCEND_TICKS) return;

        escrow.clear();
        ItemStack sigil = result.isEmpty() ? new ItemStack(ModItems.DIVINITY_SIGIL.get()) : result.copy();
        if (!player.getInventory().add(sigil)) {
            ItemEntity drop = new ItemEntity(level, player.getX(), player.getY() + 0.5D, player.getZ(), sigil);
            drop.setNoPickUpDelay();
            drop.setInvulnerable(true);
            level.addFreshEntity(drop);
        }
        player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2, false, false));
        player.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + ".complete")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        Component announce = Component.translatable("apotheosis." + BARMain.MOD_ID + ".announce", player.getDisplayName())
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC);
        level.getServer().getPlayerList().broadcastSystemMessage(announce, false);
        this.discard();
    }

    private void setStage(int stage, int t) {
        this.entityData.set(STAGE, stage);
        this.entityData.set(STAGE_AT, t);
    }

    private void abort(ServerLevel level, ServerPlayer player, String reason) {
        for (UUID id : unmade) {
            if (level.getEntity(id) instanceof UnmadeEntity echo) {
                level.sendParticles(VOID, echo.getX(), echo.getY() + 1.0D, echo.getZ(), 30, 0.4, 0.8, 0.4, 0.0);
                echo.discard();
            }
        }
        unmade.clear();
        if (finalForm != null && level.getEntity(finalForm) instanceof UnmadeFinalEntity form) form.discard();
        if (bossBar != null) bossBar.removeAllPlayers();
        for (ItemStack stack : escrow) {
            if (stack.isEmpty()) continue;
            ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.5D, getZ(), stack.copy());
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
        escrow.clear();
        if (player != null) {
            player.displayClientMessage(Component.translatable("apotheosis." + BARMain.MOD_ID + ".failed",
                    Component.translatable("apotheosis." + BARMain.MOD_ID + ".reason." + reason)).withStyle(ChatFormatting.RED), true);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0D, getZ(), 60, 1.0, 1.0, 1.0, 0.03);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 0.4F);
        this.discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (bossBar != null) bossBar.removeAllPlayers();
        super.remove(reason);
    }

    private void clientParticles() {
        if (this.random.nextInt(2) != 0) return;
        double a = this.random.nextDouble() * Math.PI * 2.0D;
        this.level().addParticle(ParticleTypes.REVERSE_PORTAL, getX() + Math.cos(a) * arenaRadius(), getY() + 0.2D,
                getZ() + Math.sin(a) * arenaRadius(), 0, 0.05, 0);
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
        this.defeated = tag.getBoolean("Defeated");
        this.finalDone = tag.getBoolean("FinalDone");
        this.finalForm = tag.hasUUID("Final") ? tag.getUUID("Final") : null;
        this.entityData.set(RADIUS, tag.contains("Radius") ? tag.getFloat("Radius") : (float) ARENA_RADIUS);
        this.unmade.clear();
        for (Tag id : tag.getList("Unmade", Tag.TAG_INT_ARRAY)) this.unmade.add(NbtUtils.loadUUID(id));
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
        tag.putBoolean("Defeated", defeated);
        tag.putBoolean("FinalDone", finalDone);
        if (finalForm != null) tag.putUUID("Final", finalForm);
        tag.putFloat("Radius", arenaRadius());
        ListTag ids = new ListTag();
        for (UUID id : unmade) ids.add(NbtUtils.createUUID(id));
        tag.put("Unmade", ids);
        ListTag list = new ListTag();
        for (ItemStack stack : escrow) list.add(stack.save(new CompoundTag()));
        tag.put("Escrow", list);
    }
}
