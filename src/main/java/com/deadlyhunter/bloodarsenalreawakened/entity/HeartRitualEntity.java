package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.ritual.HeartRite;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HeartRitualEntity extends Entity {
    public static final int STAGE_FORMING = 0;
    public static final int STAGE_ACTIVE = 1;
    public static final int STAGE_FINALE = 2;
    public static final int STAGE_RIPPING = 3;

    public static final int FORM_TICKS = 40;
    public static final int CRIMSON_FINALE_TICKS = 40;
    public static final int ASCENSION_FINALE_TICKS = 60;
    public static final int RIP_TICKS = 24;
    public static final double HEART_Y = 2.0D;

    private static final int STRIKE_GAP = 14;
    private static final double CATCH_RADIUS = 1.7D;

    private static final EntityDataAccessor<Integer> TICK =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RITE =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE_AT =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> PROGRESS =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> PULSE_AT =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MISS_AT =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CUE_AT =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CUE_LEN =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> CUE_X =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CUE_Y =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CUE_Z =
            SynchedEntityData.defineId(HeartRitualEntity.class, EntityDataSerializers.FLOAT);

    private UUID playerUUID;
    private final List<ItemStack> escrow = new ArrayList<>();
    private ItemStack reward = ItemStack.EMPTY;
    private int lpPaid;
    private int beatIndex;
    private boolean beatResolved;
    private int hits;
    private int misses;
    private boolean wasSneaking;
    private int charges;
    private int strikes;
    private int nextStrikeAt;
    private int nextSanguineBeat;

    public HeartRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TICK, 0);
        this.entityData.define(RITE, 0);
        this.entityData.define(STAGE, STAGE_FORMING);
        this.entityData.define(STAGE_AT, 0);
        this.entityData.define(PROGRESS, 0.0F);
        this.entityData.define(PULSE_AT, -100);
        this.entityData.define(MISS_AT, -100);
        this.entityData.define(CUE_AT, -1);
        this.entityData.define(CUE_LEN, 1);
        this.entityData.define(CUE_X, 0.0F);
        this.entityData.define(CUE_Y, 0.0F);
        this.entityData.define(CUE_Z, 0.0F);
    }

    public void setup(ServerPlayer player, HeartRite rite, List<ItemStack> takenOfferings, ItemStack reward) {
        this.reward = reward.copy();
        this.playerUUID = player.getUUID();
        this.entityData.set(RITE, rite.ordinal());
        this.escrow.clear();
        takenOfferings.forEach(stack -> this.escrow.add(stack.copy()));
        this.wasSneaking = player.isShiftKeyDown();
    }

    public HeartRite rite() {
        return HeartRite.byOrdinal(this.entityData.get(RITE));
    }

    public int ticksElapsed() {
        return this.entityData.get(TICK);
    }

    public int stage() {
        return this.entityData.get(STAGE);
    }

    public int stageAt() {
        return this.entityData.get(STAGE_AT);
    }

    public float progress() {
        return this.entityData.get(PROGRESS);
    }

    public int pulseAt() {
        return this.entityData.get(PULSE_AT);
    }

    public int missAt() {
        return this.entityData.get(MISS_AT);
    }

    public int cueAt() {
        return this.entityData.get(CUE_AT);
    }

    public int cueLength() {
        return this.entityData.get(CUE_LEN);
    }

    public Vec3 cuePosition() {
        return new Vec3(this.entityData.get(CUE_X), this.entityData.get(CUE_Y), this.entityData.get(CUE_Z));
    }

    public Vec3 heartPosition() {
        return this.position().add(0.0D, HEART_Y, 0.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            clientParticles();
            return;
        }

        ServerLevel level = (ServerLevel) this.level();
        HeartRite rite = rite();
        int t = ticksElapsed() + 1;
        this.entityData.set(TICK, t);

        ServerPlayer player = playerUUID == null ? null : (ServerPlayer) level.getPlayerByUUID(playerUUID);
        if (player == null || !player.isAlive()) {
            abort(level, null, reason("channeller_lost"));
            return;
        }

        int stage = stage();
        if (stage != STAGE_FINALE && stage != STAGE_RIPPING) {
            if (player.distanceToSqr(this) > rite.leash() * rite.leash()) {
                abort(level, player, reason("strayed"));
                return;
            }
            Component broken = rite.checkConditions(level, this.blockPosition());
            if (broken != null) {
                abort(level, player, broken);
                return;
            }
        }

        boolean sneaking = player.isShiftKeyDown();
        boolean pressed = sneaking && !wasSneaking;
        wasSneaking = sneaking;

        if (stage == STAGE_FORMING) {
            tickForming(level, rite, t);
            if (t >= FORM_TICKS) setStage(STAGE_ACTIVE, t);
            return;
        }

        switch (rite) {
            case CRIMSON -> tickCrimson(level, player, t, pressed);
            case SANGUINE -> tickSanguine(level, player, t);
            case ASCENSION -> tickAscension(level, player, t);
        }
    }

    private void tickForming(ServerLevel level, HeartRite rite, int t) {
        this.entityData.set(PROGRESS, 0.05F);
        Vec3 heart = heartPosition();
        DustParticleOptions dust = new DustParticleOptions(rite.color(), 1.4F);
        for (int i = 0; i < 4; i++) {
            double a = t * 0.31 + i * Math.PI / 2.0;
            double r = 3.2 * (1.0 - t / (double) FORM_TICKS) + 0.3;
            Vec3 from = new Vec3(getX() + Math.cos(a) * r, getY() + 0.2, getZ() + Math.sin(a) * r);
            stream(level, dust, from, heart, 3);
        }
        if (rite == HeartRite.ASCENSION && t % 2 == 0) {
            for (int i = 0; i < 6; i++) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                double r = 2.0 + this.random.nextDouble() * 6.0 * (1.0 - t / (double) FORM_TICKS);
                level.sendParticles(ParticleTypes.CLOUD, getX() + Math.cos(a) * r, getY() + 9.0, getZ() + Math.sin(a) * r,
                        1, 0.2, 0.1, 0.2, 0.0);
            }
        }
        if (t % 10 == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.8F, 0.6F);
        }
        if (t == 1) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.0F, 0.5F);
        }
    }

    private void tickCrimson(ServerLevel level, ServerPlayer player, int t, boolean pressed) {
        int total = HeartRite.crimsonBeats();
        if (stage() == STAGE_FINALE) {
            tickCrimsonFinale(level, player, t);
            return;
        }

        if (cueAt() < 0) scheduleBeat(t);
        int cue = cueAt();
        int window = HeartRite.CRIMSON_BEAT_WINDOW;

        if (pressed) {
            if (!beatResolved && Math.abs(t - cue) <= window) {
                beatResolved = true;
                hits++;
                crimsonHit(level, player);
            } else if (Math.abs(t - cue) > window) {
                if (crimsonMiss(level, player, t)) return;
            }
        }

        if (t == cue) {
            this.entityData.set(PULSE_AT, t);
            float pitch = 0.7F + phase() * 0.2F;
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2.0F, pitch);
        }

        if (t > cue + window) {
            if (!beatResolved && crimsonMiss(level, player, t)) return;
            beatIndex++;
            beatResolved = false;
            if (!pay(level, player, beatIndex / (double) total)) return;
            if (beatIndex >= total) {
                this.entityData.set(CUE_AT, -1);
                setStage(STAGE_FINALE, t);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 3.0F, 0.5F);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.PLAYERS, 1.5F, 0.6F);
                return;
            }
            scheduleBeat(cue);
        }
        this.entityData.set(PROGRESS, 0.15F + 0.85F * hits / (float) total);
    }

    private int phase() {
        return Mth.clamp(beatIndex / HeartRite.CRIMSON_BEATS_PER_PHASE, 0, HeartRite.CRIMSON_BEAT_INTERVALS.length - 1);
    }

    private void scheduleBeat(int from) {
        int interval = HeartRite.CRIMSON_BEAT_INTERVALS[phase()];
        this.entityData.set(CUE_LEN, interval);
        this.entityData.set(CUE_AT, from + interval);
    }

    private void crimsonHit(ServerLevel level, ServerPlayer player) {
        Vec3 heart = heartPosition();
        Vec3 chest = player.position().add(0.0D, player.getBbHeight() * 0.6D, 0.0D);
        stream(level, new DustParticleOptions(rite().color(), 1.6F), chest, heart, 14);
        level.sendParticles(new DustParticleOptions(rite().color(), 2.2F), heart.x, heart.y, heart.z, 16, 0.3, 0.3, 0.3, 0.0);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                SoundSource.PLAYERS, 0.8F, 0.6F + hits * 0.05F);
    }

    private boolean crimsonMiss(ServerLevel level, ServerPlayer player, int t) {
        misses++;
        this.entityData.set(MISS_AT, t);
        bleed(player, Config.CRIMSON_RITUAL_MISS_DAMAGE.get().floatValue(), player.damageSources().magic());
        level.sendParticles(new DustParticleOptions(new Vector3f(0.45F, 0.0F, 0.0F), 1.8F),
                player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.35, 0.5, 0.35, 0.0);
        Vec3 heart = heartPosition();
        stream(level, new DustParticleOptions(new Vector3f(0.45F, 0.0F, 0.0F), 1.2F),
                player.position().add(0.0D, 1.0D, 0.0D), heart, 10);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SLIME_BLOCK_BREAK,
                SoundSource.PLAYERS, 1.2F, 0.5F);
        if (misses > Config.CRIMSON_RITUAL_MAX_MISSES.get()) {
            abort(level, player, reason("rejected"));
            return true;
        }
        return false;
    }

    private void tickCrimsonFinale(ServerLevel level, ServerPlayer player, int t) {
        int elapsed = t - stageAt();
        Vec3 heart = heartPosition();
        if (elapsed % 3 == 0) {
            level.sendParticles(new DustParticleOptions(new Vector3f(0.35F, 0.0F, 0.02F), 1.3F),
                    heart.x, heart.y - 0.3, heart.z, 3, 0.2, 0.1, 0.2, 0.0);
        }
        if (elapsed % 8 == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 1.0F, 0.5F);
        }
        if (elapsed >= CRIMSON_FINALE_TICKS) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.DEEPSLATE_BREAK, SoundSource.PLAYERS, 1.2F, 0.7F);
            complete(level, player);
        }
    }

    private void tickSanguine(ServerLevel level, ServerPlayer player, int t) {
        if (stage() == STAGE_RIPPING) {
            tickRipping(level, player, t);
            return;
        }

        int duration = Math.max(1, Config.SANGUINE_RITUAL_TICKS.get());
        int elapsed = t - stageAt();
        float p = Math.min(1.0F, elapsed / (float) duration);
        this.entityData.set(PROGRESS, 0.15F + 0.85F * p);
        if (!pay(level, player, p)) return;

        if (t >= nextSanguineBeat) {
            this.entityData.set(PULSE_AT, t);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.6F, 0.7F + p * 0.6F);
            nextSanguineBeat = t + Math.max(5, Math.round(30 * (1.0F - p)));
        }

        if (t % 4 == 0) {
            Vec3 heart = heartPosition();
            DustParticleOptions dust = new DustParticleOptions(rite().color(), 1.0F);
            List<LivingEntity> living = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10.0D),
                    e -> e.isAlive() && !(e instanceof PulseThiefEntity));
            for (LivingEntity entity : living) {
                Vec3 from = entity.position().add(0.0D, entity.getBbHeight() * 0.6D, 0.0D);
                stream(level, dust, from, heart, 4);
            }
        }

        if (elapsed >= duration) {
            setStage(STAGE_RIPPING, t);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, 1.5F, 0.5F);
        }
    }

    private void tickRipping(ServerLevel level, ServerPlayer player, int t) {
        int elapsed = t - stageAt();
        Vec3 heart = heartPosition();
        if (elapsed % 2 == 0) {
            this.entityData.set(PULSE_AT, t);
            level.sendParticles(new DustParticleOptions(rite().color(), 1.8F), heart.x, heart.y, heart.z, 6, 0.4, 0.4, 0.4, 0.0);
        }
        if (elapsed % 6 == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2.0F, 1.6F);
        }
        if (elapsed < RIP_TICKS) return;

        level.sendParticles(ParticleTypes.FLASH, heart.x, heart.y, heart.z, 1, 0, 0, 0, 0);
        level.sendParticles(new DustParticleOptions(rite().color(), 2.5F), heart.x, heart.y, heart.z, 80, 0.8, 0.8, 0.8, 0.0);
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, heart.x, heart.y, heart.z, 20, 0.5, 0.5, 0.5, 0.2);
        level.playSound(null, heart.x, heart.y, heart.z, SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 2.0F, 0.4F);
        level.playSound(null, heart.x, heart.y, heart.z, SoundEvents.VEX_CHARGE, SoundSource.HOSTILE, 2.0F, 0.5F);

        PulseThiefEntity thief = new PulseThiefEntity(ModEntities.PULSE_THIEF.get(), level);
        thief.moveTo(heart.x, heart.y - 0.4D, heart.z, player.getYRot() + 180.0F, 0.0F);
        thief.carry(rewardFor(), player);
        level.addFreshEntity(thief);

        player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".thief_flees")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        escrow.clear();
        this.discard();
    }

    private void tickAscension(ServerLevel level, ServerPlayer player, int t) {
        int needed = Config.ASCENSION_RITUAL_CHARGES.get();
        if (stage() == STAGE_FINALE) {
            tickAscensionFinale(level, player, t);
            return;
        }

        if (t % 3 == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = this.random.nextDouble() * 5.0;
            level.sendParticles(ParticleTypes.CLOUD, getX() + Math.cos(a) * r, getY() + 9.0, getZ() + Math.sin(a) * r,
                    1, 0.3, 0.1, 0.3, 0.0);
        }

        int cue = cueAt();
        if (cue < 0) {
            if (t >= nextStrikeAt) prepareStrike(level, t);
            return;
        }

        if (t < cue) {
            if ((cue - t) % 10 == 0) {
                Vec3 spot = cuePosition();
                level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 1.2F, 2.0F);
            }
            return;
        }

        Vec3 spot = cuePosition();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(spot.x, spot.y, spot.z);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        strikes++;

        double dx = player.getX() - spot.x;
        double dz = player.getZ() - spot.z;
        boolean caught = dx * dx + dz * dz <= CATCH_RADIUS * CATCH_RADIUS && Math.abs(player.getY() - spot.y) < 3.0D;
        if (caught) {
            charges++;
            this.entityData.set(PULSE_AT, t);
            bleed(player, Config.ASCENSION_RITUAL_STRIKE_DAMAGE.get().floatValue(), player.damageSources().lightningBolt());
            stream(level, ParticleTypes.ELECTRIC_SPARK, player.position().add(0.0D, 1.0D, 0.0D), heartPosition(), 18);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.4, 0.6, 0.4, 0.2);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.2F, 1.4F);
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".charge", charges, needed)
                    .withStyle(ChatFormatting.GOLD), true);
        } else {
            charges = Math.max(0, charges - 1);
            this.entityData.set(MISS_AT, t);
            Vec3 heart = heartPosition();
            level.sendParticles(ParticleTypes.LARGE_SMOKE, heart.x, heart.y, heart.z, 12, 0.3, 0.3, 0.3, 0.02);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".charge_lost", charges, needed)
                    .withStyle(ChatFormatting.GRAY), true);
        }

        this.entityData.set(PROGRESS, 0.15F + 0.85F * charges / (float) needed);
        this.entityData.set(CUE_AT, -1);
        nextStrikeAt = t + STRIKE_GAP;

        if (!pay(level, player, charges / (double) needed)) return;

        if (charges >= needed) {
            setStage(STAGE_FINALE, t);
            player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 0, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, false));
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 2.0F, 0.6F);
            return;
        }
        if (strikes >= Config.ASCENSION_RITUAL_MAX_STRIKES.get()) {
            abort(level, player, reason("storm_spent"));
        }
    }

    private void prepareStrike(ServerLevel level, int t) {
        int len = strikes < 3 ? 40 : 30;
        double a = this.random.nextDouble() * Math.PI * 2.0;
        double r = 1.5D + this.random.nextDouble() * 3.0D;
        double x = getX() + Math.cos(a) * r;
        double z = getZ() + Math.sin(a) * r;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(x, getY(), z));
        double y = Math.abs(top.getY() - getY()) <= 3 ? top.getY() : getY();
        this.entityData.set(CUE_X, (float) x);
        this.entityData.set(CUE_Y, (float) y);
        this.entityData.set(CUE_Z, (float) z);
        this.entityData.set(CUE_LEN, len);
        this.entityData.set(CUE_AT, t + len);
        level.playSound(null, x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.4F, 1.8F);
    }

    private void tickAscensionFinale(ServerLevel level, ServerPlayer player, int t) {
        int elapsed = t - stageAt();
        Vec3 heart = heartPosition();
        if (elapsed == 12) {
            for (int i = 0; i < 4; i++) {
                double angle = i * Math.PI / 2.0 + Math.PI / 4.0;
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt == null) continue;
                bolt.moveTo(getX() + Math.cos(angle) * 3.0, getY(), getZ() + Math.sin(angle) * 3.0);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
        }
        if (elapsed % 2 == 0) {
            double crownY = player.getY() + player.getBbHeight() + 0.5;
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI * 2.0 / 10.0 + elapsed * 0.15;
                level.sendParticles(ParticleTypes.END_ROD, player.getX() + Math.cos(a) * 0.55, crownY,
                        player.getZ() + Math.sin(a) * 0.55, 1, 0, 0, 0, 0);
            }
            stream(level, ParticleTypes.ELECTRIC_SPARK, heart, player.position().add(0.0D, player.getBbHeight() + 0.5D, 0.0D), 6);
        }
        if (elapsed >= ASCENSION_FINALE_TICKS) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS, 1.0F, 1.0F);
            complete(level, player);
        }
    }

    private void setStage(int stage, int t) {
        this.entityData.set(STAGE, stage);
        this.entityData.set(STAGE_AT, t);
    }

    private boolean pay(ServerLevel level, ServerPlayer player, double fraction) {
        int target = (int) Math.round(rite().lpCost() * Mth.clamp(fraction, 0.0D, 1.0D));
        int due = target - lpPaid;
        if (due <= 0) return true;
        SoulNetwork network = NetworkHelper.getSoulNetwork(player);
        if (network.getCurrentEssence() < due) {
            abort(level, player, reason("network_dry"));
            return false;
        }
        network.syphon(SoulTicket.item(rewardFor(), due));
        lpPaid = target;
        return true;
    }

    private static void bleed(Player player, float amount, DamageSource source) {
        float allowed = Math.min(amount, player.getHealth() - 1.0F);
        if (allowed > 0.0F) player.hurt(source, allowed);
    }

    private static void stream(ServerLevel level, ParticleOptions particle, Vec3 from, Vec3 to, int count) {
        Vec3 dir = to.subtract(from);
        for (int i = 0; i < count; i++) {
            double f = (i + level.random.nextDouble()) / count;
            Vec3 p = from.add(dir.scale(f));
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    private void complete(ServerLevel level, ServerPlayer player) {
        escrow.clear();
        HeartRite rite = rite();
        Vec3 heart = heartPosition();

        level.sendParticles(ParticleTypes.FLASH, heart.x, heart.y, heart.z, 2, 0, 0, 0, 0);
        for (int ring = 1; ring <= 6; ring++) {
            double r = ring * 0.7;
            int count = (int) (r * 14);
            for (int i = 0; i < count; i++) {
                double a = i * Math.PI * 2.0 / count;
                level.sendParticles(new DustParticleOptions(rite.color(), 2.4F),
                        getX() + Math.cos(a) * r, getY() + 0.3, getZ() + Math.sin(a) * r, 1, 0, 0.05, 0, 0.03);
            }
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 0.7F);

        ItemStack result = rewardFor();
        if (!player.getInventory().add(result)) {
            ItemEntity drop = new ItemEntity(level, heart.x, heart.y - 0.5, heart.z, result);
            drop.setNoPickUpDelay();
            level.addFreshEntity(drop);
        }

        player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".complete", rite.title())
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        this.discard();
    }

    private ItemStack rewardFor() {
        return this.reward.isEmpty() ? rite().rewardStack() : this.reward.copy();
    }

    private static Component reason(String key) {
        return Component.translatable("rite." + BARMain.MOD_ID + ".reason." + key);
    }

    private void abort(ServerLevel level, ServerPlayer player, Component reason) {
        for (ItemStack stack : escrow) {
            if (stack.isEmpty()) continue;
            ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.5, getZ(), stack.copy());
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
        escrow.clear();

        if (player != null) {
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".failed", reason)
                    .withStyle(ChatFormatting.RED), true);
        }
        Vec3 heart = heartPosition();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, heart.x, heart.y, heart.z, 60, 0.6, 0.6, 0.6, 0.03);
        level.sendParticles(new DustParticleOptions(rite().color(), 1.5F), heart.x, heart.y, heart.z, 40, 0.5, 0.5, 0.5, 0.0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 0.6F);
        this.discard();
    }

    private void clientParticles() {
        Vec3 heart = heartPosition();
        HeartRite rite = rite();
        if (rite == HeartRite.ASCENSION) {
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        heart.x + (this.random.nextDouble() - 0.5) * 0.9, heart.y + (this.random.nextDouble() - 0.5) * 0.9,
                        heart.z + (this.random.nextDouble() - 0.5) * 0.9, 0, 0, 0);
            }
            return;
        }
        if (this.random.nextInt(4) == 0) {
            this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA,
                    heart.x + (this.random.nextDouble() - 0.5) * 0.4, heart.y - 0.35,
                    heart.z + (this.random.nextDouble() - 0.5) * 0.4, 0, 0, 0);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96.0D * 96.0D;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(TICK, tag.getInt("Tick"));
        this.entityData.set(RITE, tag.getInt("Rite"));
        this.entityData.set(STAGE, tag.getInt("Stage"));
        this.entityData.set(STAGE_AT, tag.getInt("StageAt"));
        this.entityData.set(PROGRESS, tag.getFloat("Progress"));
        this.lpPaid = tag.getInt("LpPaid");
        this.beatIndex = tag.getInt("Beat");
        this.hits = tag.getInt("Hits");
        this.misses = tag.getInt("Misses");
        this.charges = tag.getInt("Charges");
        this.strikes = tag.getInt("Strikes");
        if (tag.hasUUID("Player")) this.playerUUID = tag.getUUID("Player");
        this.reward = tag.contains("Reward") ? ItemStack.of(tag.getCompound("Reward")) : ItemStack.EMPTY;

        this.escrow.clear();
        ListTag list = tag.getList("Escrow", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.of(list.getCompound(i));
            if (!stack.isEmpty()) this.escrow.add(stack);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Tick", ticksElapsed());
        tag.putInt("Rite", this.entityData.get(RITE));
        tag.putInt("Stage", stage());
        tag.putInt("StageAt", stageAt());
        tag.putFloat("Progress", progress());
        tag.putInt("LpPaid", this.lpPaid);
        tag.putInt("Beat", this.beatIndex);
        tag.putInt("Hits", this.hits);
        tag.putInt("Misses", this.misses);
        tag.putInt("Charges", this.charges);
        tag.putInt("Strikes", this.strikes);
        if (playerUUID != null) tag.putUUID("Player", playerUUID);
        if (!this.reward.isEmpty()) tag.put("Reward", this.reward.save(new CompoundTag()));

        ListTag list = new ListTag();
        for (ItemStack stack : escrow) {
            list.add(stack.save(new CompoundTag()));
        }
        tag.put("Escrow", list);
    }
}
