package com.deadlyhunter.bloodarsenalreawakened.entity.eclipse;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.network.ModNetwork;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EclipseRitualEntity extends Entity {
    public static final int DARKEN = 0;
    public static final int BIND = 1;
    public static final int FALL = 2;
    public static final int CAUGHT = 3;

    public static final int DARKEN_TICKS = 140;
    public static final int SNAP_TICKS = 40;
    public static final int FALL_TICKS = 95;
    public static final int CAUGHT_TICKS = 60;
    public static final int PILLARS = 4;
    public static final double PILLAR_OFFSET = 7.0D;
    public static final double STAR_HIGH = 60.0D;
    public static final double STAR_LOW = 14.0D;
    public static final int[] WAVES = {4, 6, 8};
    public static final int TOTAL = 18;

    private static final int REGEN_TICKS = 600;
    private static final double LEASH = 64.0D;
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.85F, 0.45F), 1.8F);

    private static final EntityDataAccessor<Integer> TICK = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE_AT = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> PROGRESS = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SUN_X = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SUN_Y = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LAND_X = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LAND_Y = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LAND_Z = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> CATCHER = SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.INT);
    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Float>[] PILLAR = new EntityDataAccessor[]{
            SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT),
            SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT),
            SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT),
            SynchedEntityData.defineId(EclipseRitualEntity.class, EntityDataSerializers.FLOAT)
    };

    private UUID owner;
    private ItemStack result = ItemStack.EMPTY;
    private final List<ItemStack> escrow = new ArrayList<>();
    private final List<UUID> seraphs = new ArrayList<>();
    private final Map<UUID, Integer> missing = new HashMap<>();
    private final float[] health = new float[PILLARS];
    private final int[] regen = new int[PILLARS];
    private int wave;
    private int toSpawn;
    private int killed;
    private int waveKilled;
    private int nextSpawn;
    private int nextWave = -1;
    private ServerBossEvent bar;

    public EclipseRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TICK, 0);
        this.entityData.define(STAGE, DARKEN);
        this.entityData.define(STAGE_AT, 0);
        this.entityData.define(PROGRESS, 0.0F);
        this.entityData.define(SUN_X, 0.0F);
        this.entityData.define(SUN_Y, 90.0F);
        this.entityData.define(LAND_X, 0.0F);
        this.entityData.define(LAND_Y, 0.0F);
        this.entityData.define(LAND_Z, 0.0F);
        this.entityData.define(CATCHER, -1);
        for (EntityDataAccessor<Float> p : PILLAR) this.entityData.define(p, 1.0F);
    }

    public void setup(ServerPlayer player, ItemStack result, List<ItemStack> offerings) {
        this.owner = player.getUUID();
        this.result = result.copy();
        this.escrow.clear();
        offerings.forEach(stack -> this.escrow.add(stack.copy()));
        float max = Config.ECLIPSE_PILLAR_HEALTH.get();
        for (int i = 0; i < PILLARS; i++) {
            health[i] = max;
            this.entityData.set(PILLAR[i], 1.0F);
        }
        float angle = player.level().getTimeOfDay(1.0F) * Mth.TWO_PI;
        Vec3 sun = new Vec3(-Mth.sin(angle), Mth.cos(angle), 0.0D).scale(110.0D);
        this.entityData.set(SUN_X, (float) sun.x);
        this.entityData.set(SUN_Y, (float) Math.max(45.0D, sun.y));
    }

    public int ticks() { return this.entityData.get(TICK); }
    public int stage() { return this.entityData.get(STAGE); }
    public int stageAt() { return this.entityData.get(STAGE_AT); }
    public float progress() { return this.entityData.get(PROGRESS); }
    public float pillar(int i) { return this.entityData.get(PILLAR[i]); }
    public int catcherId() { return this.entityData.get(CATCHER); }

    public boolean pillarStanding(int i) {
        return pillar(i) > 0.0F;
    }

    public Vec3 pillarBase(int i) {
        double a = Math.PI / 4.0D + i * Math.PI / 2.0D;
        return position().add(Math.cos(a) * PILLAR_OFFSET, 0.0D, Math.sin(a) * PILLAR_OFFSET);
    }

    public Vec3 pillarCrystal(int i) {
        return pillarBase(i).add(0.0D, 3.2D, 0.0D);
    }

    public Vec3 starOffset(float partial) {
        float t = ticks() + partial;
        int stage = stage();
        Vec3 above = new Vec3(0.0D, Mth.lerp(progress(), STAR_HIGH, STAR_LOW), 0.0D);
        if (stage == DARKEN) {
            Vec3 sun = new Vec3(this.entityData.get(SUN_X), this.entityData.get(SUN_Y), 0.0D);
            float k = Mth.clamp((t - stageAt()) / DARKEN_TICKS, 0.0F, 1.0F);
            k = k * k * (3.0F - 2.0F * k);
            return sun.lerp(new Vec3(0.0D, STAR_HIGH, 0.0D), k);
        }
        if (stage == FALL) {
            float e = t - stageAt() - SNAP_TICKS;
            if (e <= 0.0F) return new Vec3(0.0D, STAR_LOW + Mth.sin(t * 0.6F) * 0.15F * (e + SNAP_TICKS) / SNAP_TICKS, 0.0D);
            float k = Mth.clamp(e / FALL_TICKS, 0.0F, 1.0F);
            Vec3 land = new Vec3(this.entityData.get(LAND_X), this.entityData.get(LAND_Y) + 0.5D, this.entityData.get(LAND_Z));
            double x = land.x * k, z = land.z * k;
            double y = land.y + (STAR_LOW - land.y) * (1.0D - Math.pow(k, 1.6D)) + 4.0D * Math.sin(k * Math.PI) * (1.0D - k);
            return new Vec3(x, y, z);
        }
        if (stage == CAUGHT) {
            Entity catcher = this.level().getEntity(catcherId());
            if (catcher != null) return catcher.getPosition(partial).add(0.0D, 1.2D, 0.0D).subtract(position());
            return above;
        }
        return above;
    }

    public Vec3 starPos() {
        return position().add(starOffset(0.0F));
    }

    public int snapped(float partial) {
        if (stage() != FALL) return stage() == CAUGHT ? PILLARS : 0;
        return Mth.clamp((int) ((ticks() + partial - stageAt()) / (SNAP_TICKS / (float) PILLARS)), 0, PILLARS);
    }

    public int pickPillar(RandomSource random) {
        int best = -1;
        float most = 0.0F;
        for (int i = 0; i < PILLARS; i++) {
            float hp = health[i] + random.nextFloat() * 20.0F;
            if (pillarStanding(i) && hp > most) {
                most = hp;
                best = i;
            }
        }
        return best;
    }

    public void drainPillar(int i, float amount) {
        if (stage() != BIND || !pillarStanding(i)) return;
        health[i] -= amount;
        float max = Config.ECLIPSE_PILLAR_HEALTH.get();
        if (health[i] <= 0.0F) {
            health[i] = 0.0F;
            regen[i] = REGEN_TICKS;
            this.entityData.set(PILLAR[i], -0.0001F);
            this.entityData.set(PROGRESS, Math.max(0.0F, progress() - 0.15F));
            if (this.level() instanceof ServerLevel level) {
                Vec3 c = pillarCrystal(i);
                level.sendParticles(ParticleTypes.FLASH, c.x, c.y, c.z, 1, 0, 0, 0, 0);
                level.sendParticles(GOLD, c.x, c.y, c.z, 60, 0.6, 2.0, 0.6, 0.0);
                level.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
                level.playSound(null, c.x, c.y, c.z, SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2.0F, 0.8F);
                broadcast(level, Component.translatable("eclipse." + BARMain.MOD_ID + ".pillar_falls").withStyle(ChatFormatting.RED));
            }
        } else {
            this.entityData.set(PILLAR[i], health[i] / max);
        }
    }

    public void onSeraphKilled(EclipseSeraphEntity seraph) {
        seraphs.remove(seraph.getUUID());
        killed++;
        waveKilled++;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            clientTick();
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        int t = ticks() + 1;
        this.entityData.set(TICK, t);
        if (t % 40 == 1) {
            for (ServerPlayer player : level.players()) ModNetwork.sendEclipse(player, true);
        }
        ServerPlayer player = owner == null ? null : (ServerPlayer) level.getPlayerByUUID(owner);
        if (player == null || !player.isAlive()) {
            abort(level, null, "lost", true);
            return;
        }
        if (player.distanceToSqr(this) > LEASH * LEASH) {
            abort(level, player, "fled", true);
            return;
        }
        switch (stage()) {
            case DARKEN -> tickDarken(level, player, t);
            case BIND -> tickBind(level, player, t);
            case FALL -> tickFall(level, player, t);
            case CAUGHT -> tickCaught(level, t);
            default -> {
            }
        }
    }

    private void tickDarken(ServerLevel level, ServerPlayer player, int t) {
        int e = t - stageAt();
        if (e == 1) {
            broadcast(level, Component.translatable("eclipse." + BARMain.MOD_ID + ".begins", player.getDisplayName())
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
            for (ServerPlayer other : level.players()) {
                other.playNotifySound(SoundEvents.BEACON_DEACTIVATE, SoundSource.AMBIENT, 1.0F, 0.4F);
                other.playNotifySound(SoundEvents.AMBIENT_CAVE.get(), SoundSource.AMBIENT, 1.0F, 0.6F);
            }
        }
        if (e % 20 == 0) play(SoundEvents.BEACON_AMBIENT, 3.0F, 0.5F);
        if (e < DARKEN_TICKS) return;
        play(SoundEvents.BEACON_POWER_SELECT, 3.0F, 0.6F);
        play(SoundEvents.CHAIN_PLACE, 3.0F, 0.5F);
        bar = new ServerBossEvent(Component.translatable("eclipse." + BARMain.MOD_ID + ".bar", 1, WAVES.length),
                BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
        startWave(0, t);
        setStage(BIND, t);
    }

    private void startWave(int index, int t) {
        wave = index;
        toSpawn = WAVES[index];
        waveKilled = 0;
        nextSpawn = t + 10;
        nextWave = -1;
        if (bar != null) bar.setName(Component.translatable("eclipse." + BARMain.MOD_ID + ".bar", index + 1, WAVES.length));
        if (this.level() instanceof ServerLevel level) {
            broadcastNear(level, Component.translatable("eclipse." + BARMain.MOD_ID + ".wave", index + 1, WAVES.length)
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }
        play(SoundEvents.RAID_HORN.get(), 4.0F, 1.6F);
    }

    private void tickBind(ServerLevel level, ServerPlayer player, int t) {
        updateBar(level);
        if (toSpawn > 0 && t >= nextSpawn) {
            spawnSeraph(level, player, WAVES[wave] - toSpawn);
            toSpawn--;
            nextSpawn = t + 12;
        }
        float target = (float) killed / TOTAL;
        float progress = progress();
        if (progress < target) this.entityData.set(PROGRESS, Math.min(target, progress + 0.004F));
        float max = Config.ECLIPSE_PILLAR_HEALTH.get();
        boolean any = false;
        for (int i = 0; i < PILLARS; i++) {
            if (pillarStanding(i)) {
                any = true;
                continue;
            }
            if (--regen[i] <= 0) {
                health[i] = max * 0.5F;
                this.entityData.set(PILLAR[i], 0.5F);
                Vec3 c = pillarCrystal(i);
                level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 30, 0.3, 1.0, 0.3, 0.05);
                level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5F, 1.4F);
            } else if (regen[i] % 5 == 0) {
                this.entityData.set(PILLAR[i], -0.0001F - (1.0F - (float) regen[i] / REGEN_TICKS) * 0.999F);
            }
        }
        if (!any) {
            Vec3 star = starPos();
            level.sendParticles(ParticleTypes.FLASH, star.x, star.y, star.z, 3, 0, 0, 0, 0);
            abort(level, player, "escaped", false);
            return;
        }
        livingSeraphs(level);
        if (toSpawn == 0 && waveKilled >= WAVES[wave] && nextWave < 0) {
            nextWave = t + 60;
            play(SoundEvents.BEACON_POWER_SELECT, 3.0F, 1.2F);
        }
        if (nextWave > 0 && t >= nextWave) {
            if (wave + 1 < WAVES.length) {
                startWave(wave + 1, t);
            } else if (progress() >= 0.995F) {
                if (bar != null) bar.removeAllPlayers();
                bar = null;
                land(level);
                setStage(FALL, t);
                broadcastNear(level, Component.translatable("eclipse." + BARMain.MOD_ID + ".falls")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                play(SoundEvents.ENDER_DRAGON_GROWL, 3.0F, 1.8F);
            }
        }
    }

    private void land(ServerLevel level) {
        double a = this.random.nextDouble() * Math.PI * 2.0D;
        double r = 10.0D + this.random.nextDouble() * 6.0D;
        double x = Math.cos(a) * r, z = Math.sin(a) * r;
        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(getX() + x), Mth.floor(getZ() + z));
        this.entityData.set(LAND_X, (float) x);
        this.entityData.set(LAND_Y, (float) Math.max(-6.0D, Math.min(24.0D, ground - getY())));
        this.entityData.set(LAND_Z, (float) z);
    }

    private void spawnSeraph(ServerLevel level, ServerPlayer player, int index) {
        EclipseSeraphEntity seraph = ModEntities.ECLIPSE_SERAPH.get().create(level);
        if (seraph == null) return;
        Vec3 star = starPos();
        double a = this.random.nextDouble() * Math.PI * 2.0D;
        seraph.moveTo(star.x + Math.cos(a) * 3.0D, star.y - 2.0D, star.z + Math.sin(a) * 3.0D, this.random.nextFloat() * 360.0F, 0.0F);
        seraph.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(star)), MobSpawnType.MOB_SUMMONED, null, null);
        seraph.bind(this, index % 2 == 0 ? EclipseSeraphEntity.DRAINER : EclipseSeraphEntity.HUNTER);
        seraph.setDeltaMovement(Math.cos(a) * 0.4D, -0.5D, Math.sin(a) * 0.4D);
        level.addFreshEntity(seraph);
        seraphs.add(seraph.getUUID());
        level.sendParticles(ParticleTypes.END_ROD, seraph.getX(), seraph.getY() + 1.0D, seraph.getZ(), 30, 0.4, 0.8, 0.4, 0.1);
        level.playSound(null, seraph.getX(), seraph.getY(), seraph.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 3.0F, 1.5F);
    }

    private void livingSeraphs(ServerLevel level) {
        if (this.tickCount % 20 != 0) return;
        for (UUID id : List.copyOf(seraphs)) {
            if (level.getEntity(id) != null) {
                missing.remove(id);
                continue;
            }
            int gone = missing.merge(id, 20, Integer::sum);
            if (gone >= 200) {
                missing.remove(id);
                seraphs.remove(id);
                killed++;
                waveKilled++;
            }
        }
    }

    private void tickFall(ServerLevel level, ServerPlayer player, int t) {
        int e = t - stageAt();
        if (e < SNAP_TICKS) {
            if (e % (SNAP_TICKS / PILLARS) == 0) {
                int i = e / (SNAP_TICKS / PILLARS);
                Vec3 c = pillarCrystal(i);
                level.playSound(null, c.x, c.y, c.z, SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 3.0F, 0.6F);
                level.sendParticles(GOLD, c.x, c.y + 2.0D, c.z, 30, 0.5, 2.0, 0.5, 0.0);
            }
            return;
        }
        Vec3 star = starPos();
        if (e % 2 == 0) level.sendParticles(ParticleTypes.END_ROD, star.x, star.y, star.z, 6, 0.3, 0.3, 0.3, 0.02);
        if (e % 10 == 0) play(SoundEvents.AMETHYST_BLOCK_CHIME, 3.0F, 0.5F + (e - SNAP_TICKS) / (float) FALL_TICKS);
        AABB box = new AABB(star, star).inflate(1.0D);
        for (Player p : level.getEntitiesOfClass(Player.class, box.inflate(2.0D), p -> p.isAlive() && !p.isSpectator())) {
            if (p.getBoundingBox().inflate(0.9D).contains(star)) {
                caught(level, (ServerPlayer) p, t);
                return;
            }
        }
        if (e - SNAP_TICKS >= FALL_TICKS) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, star.x, star.y, star.z, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.END_ROD, star.x, star.y, star.z, 150, 1.5, 1.0, 1.5, 0.3);
            level.playSound(null, star.x, star.y, star.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 4.0F, 0.5F);
            level.playSound(null, star.x, star.y, star.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.8F);
            abort(level, player, "shattered", false);
        }
    }

    private void caught(ServerLevel level, ServerPlayer catcher, int t) {
        this.entityData.set(CATCHER, catcher.getId());
        Vec3 star = starPos();
        level.sendParticles(ParticleTypes.FLASH, star.x, star.y, star.z, 2, 0, 0, 0, 0);
        level.playSound(null, star.x, star.y, star.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
        catcher.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false));
        catcher.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
        setStage(CAUGHT, t);
    }

    private void tickCaught(ServerLevel level, int t) {
        int e = t - stageAt();
        if (e < CAUGHT_TICKS) return;
        Entity catcher = level.getEntity(catcherId());
        ItemStack eye = result.isEmpty() ? new ItemStack(ModItems.STAR_EYE.get()) : result.copy();
        if (catcher instanceof ServerPlayer player) {
            if (!player.getInventory().add(eye)) player.drop(eye, false);
            player.displayClientMessage(Component.translatable("eclipse." + BARMain.MOD_ID + ".caught")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
            level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("eclipse." + BARMain.MOD_ID + ".announce",
                    player.getDisplayName()).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), false);
        } else {
            ItemEntity drop = new ItemEntity(level, getX(), getY() + 1.0D, getZ(), eye);
            drop.setInvulnerable(true);
            level.addFreshEntity(drop);
        }
        escrow.clear();
        finish(level);
    }

    private void abort(ServerLevel level, ServerPlayer player, String reason, boolean refund) {
        for (UUID id : seraphs) {
            if (level.getEntity(id) instanceof EclipseSeraphEntity seraph) {
                level.sendParticles(ParticleTypes.END_ROD, seraph.getX(), seraph.getY() + 1.0D, seraph.getZ(), 30, 0.4, 0.8, 0.4, 0.1);
                seraph.discard();
            }
        }
        seraphs.clear();
        if (refund) {
            for (ItemStack stack : escrow) {
                if (stack.isEmpty()) continue;
                ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.5D, getZ(), stack.copy());
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);
            }
        }
        escrow.clear();
        Component why = Component.translatable("eclipse." + BARMain.MOD_ID + ".reason." + reason);
        if (player != null) {
            player.displayClientMessage(Component.translatable("eclipse." + BARMain.MOD_ID + ".failed", why).withStyle(ChatFormatting.RED), true);
        }
        broadcastNear(level, why.copy().withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        play(SoundEvents.BEACON_DEACTIVATE, 3.0F, 0.4F);
        finish(level);
    }

    private void finish(ServerLevel level) {
        if (bar != null) bar.removeAllPlayers();
        bar = null;
        for (ServerPlayer player : level.players()) ModNetwork.sendEclipse(player, false);
        this.discard();
    }

    private void updateBar(ServerLevel level) {
        if (bar == null) {
            bar = new ServerBossEvent(Component.translatable("eclipse." + BARMain.MOD_ID + ".bar", wave + 1, WAVES.length),
                    BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
        }
        bar.setProgress(Mth.clamp(progress(), 0.0F, 1.0F));
        if (this.tickCount % 10 != 0) return;
        AABB box = getBoundingBox().inflate(48.0D, 64.0D, 48.0D);
        List<ServerPlayer> near = level.getEntitiesOfClass(ServerPlayer.class, box, p -> p.isAlive() && !p.isSpectator());
        for (ServerPlayer p : List.copyOf(bar.getPlayers())) if (!near.contains(p)) bar.removePlayer(p);
        for (ServerPlayer p : near) bar.addPlayer(p);
    }

    private void broadcast(ServerLevel level, Component message) {
        for (ServerPlayer player : level.players()) player.sendSystemMessage(message);
    }

    private void broadcastNear(ServerLevel level, Component message) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(64.0D))) {
            player.displayClientMessage(message, true);
        }
    }

    private void setStage(int stage, int t) {
        this.entityData.set(STAGE, stage);
        this.entityData.set(STAGE_AT, t);
    }

    private void play(SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, getX(), getY() + 4.0D, getZ(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    private void clientTick() {
        Vec3 star = position().add(starOffset(0.0F));
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ParticleTypes.END_ROD, star.x + (this.random.nextDouble() - 0.5D) * 1.5D,
                    star.y + (this.random.nextDouble() - 0.5D) * 1.5D, star.z + (this.random.nextDouble() - 0.5D) * 1.5D, 0, -0.05, 0);
        }
        if (this.random.nextInt(2) == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            this.level().addParticle(ParticleTypes.WAX_OFF, getX() + Math.cos(a) * 9.0D, getY() + 0.2D, getZ() + Math.sin(a) * 9.0D, 0, 0.05, 0);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (bar != null) bar.removeAllPlayers();
        if (this.level() instanceof ServerLevel level && reason.shouldDestroy()) {
            for (ServerPlayer player : level.players()) ModNetwork.sendEclipse(player, false);
        }
        super.remove(reason);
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
        return distance < 256.0D * 256.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.result = tag.contains("Result") ? ItemStack.of(tag.getCompound("Result")) : ItemStack.EMPTY;
        if (tag.hasUUID("Owner")) this.owner = tag.getUUID("Owner");
        this.entityData.set(TICK, tag.getInt("Tick"));
        int stage = tag.getInt("Stage");
        if (stage == FALL || stage == CAUGHT) stage = BIND;
        this.entityData.set(STAGE, stage);
        this.entityData.set(STAGE_AT, tag.getInt("StageAt"));
        this.entityData.set(PROGRESS, tag.getFloat("Progress"));
        this.entityData.set(SUN_X, tag.getFloat("SunX"));
        this.entityData.set(SUN_Y, tag.contains("SunY") ? tag.getFloat("SunY") : 90.0F);
        this.wave = tag.getInt("Wave");
        this.killed = tag.getInt("Killed");
        this.waveKilled = tag.getInt("WaveKilled");
        this.toSpawn = tag.getInt("ToSpawn");
        this.nextWave = stage == BIND && this.killed >= TOTAL ? ticks() + 20 : -1;
        float max = Config.ECLIPSE_PILLAR_HEALTH.get();
        for (int i = 0; i < PILLARS; i++) {
            health[i] = tag.contains("Pillar" + i) ? tag.getFloat("Pillar" + i) : max;
            regen[i] = tag.getInt("Regen" + i);
            this.entityData.set(PILLAR[i], health[i] > 0.0F ? health[i] / max : -0.0001F);
        }
        this.seraphs.clear();
        for (Tag id : tag.getList("Seraphs", Tag.TAG_INT_ARRAY)) this.seraphs.add(NbtUtils.loadUUID(id));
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
        tag.putInt("Tick", ticks());
        tag.putInt("Stage", stage());
        tag.putInt("StageAt", stageAt());
        tag.putFloat("Progress", progress());
        tag.putFloat("SunX", this.entityData.get(SUN_X));
        tag.putFloat("SunY", this.entityData.get(SUN_Y));
        tag.putInt("Wave", wave);
        tag.putInt("Killed", killed);
        tag.putInt("WaveKilled", waveKilled);
        tag.putInt("ToSpawn", toSpawn);
        for (int i = 0; i < PILLARS; i++) {
            tag.putFloat("Pillar" + i, health[i]);
            tag.putInt("Regen" + i, regen[i]);
        }
        ListTag ids = new ListTag();
        for (UUID id : seraphs) ids.add(NbtUtils.createUUID(id));
        tag.put("Seraphs", ids);
        ListTag list = new ListTag();
        for (ItemStack stack : escrow) list.add(stack.save(new CompoundTag()));
        tag.put("Escrow", list);
    }
}
