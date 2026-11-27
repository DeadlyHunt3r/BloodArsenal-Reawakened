package com.deadlyhunter.bloodarsenalreawakened.entity.sleeper;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.item.StarEyeItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.SleeperCryptData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class SleeperEntity extends Entity {
    public static final int DORMANT = 0;
    public static final int OPENING = 1;
    public static final int AWAKENING = 2;
    public static final int EXPOSED = 3;
    public static final int ERUPTION = 4;
    public static final int PETRIFYING = 5;
    public static final int PETRIFIED = 6;

    public static final int ACTION_NONE = 0;
    public static final int ACTION_SLAM_RIGHT = 1;
    public static final int ACTION_SLAM_LEFT = 2;
    public static final int ACTION_BEAM = 3;

    public static final int OPENING_TICKS = 70;
    public static final int ERUPTION_TICKS = 90;
    public static final int PETRIFY_TICKS = 200;
    public static final int SLAM_WINDUP = 28;
    public static final int SLAM_TICKS = 44;
    public static final int BEAM_WINDUP = 24;
    public static final int BEAM_TICKS = 110;
    public static final int DESCEND_TICKS = 40;
    public static final float WAVE_SPEED = 0.65F;
    public static final float WAVE_RANGE = 24.0F;
    public static final int CHAINS = 4;

    public static final double[][] SEAL_SPOTS = {
            {3.6, 1.6, 3.8}, {-3.6, 1.6, 3.8}, {4.6, 1.9, 0.4}, {-4.6, 1.9, 0.4}, {2.9, 1.6, -3.9}, {-2.9, 1.6, -3.9}
    };
    public static final double[][] HANDS = {{2.4, 0.0, 2.8}, {-2.4, 0.0, 2.8}};
    public static final Vec3 SPARK_CHEST = new Vec3(0.0D, 8.3D, 0.26D);
    public static final Vec3 SPARK_RISEN = new Vec3(0.0D, 8.5D, -0.7D);
    public static final Vec3 SPARK_FRONT = new Vec3(0.0D, 2.6D, 4.4D);
    public static final Vec3 EYES = new Vec3(0.0D, 13.4D, 1.6D);

    private static final ResourceKey<DamageType> CRUSH = ResourceKey.create(Registries.DAMAGE_TYPE, BARMain.id("sleeper"));
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.82F, 0.4F), 1.6F);
    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(1.0F, 0.95F, 0.8F), 1.2F);
    private static final double HALL = 24.0D;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE_AT = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TICK = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> METER = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_AT = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ACTION_ARG = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> WAVE_AT = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WAVE_SIDE = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RIP = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> BROKEN = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PULLER = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.INT);

    private final List<UUID> seals = new ArrayList<>();
    private final List<UUID> shades = new ArrayList<>();
    private final List<Debris> debris = new ArrayList<>();
    private final List<Trail> trail = new ArrayList<>();
    private final Set<UUID> waveHit = new HashSet<>();
    private ItemStack eye = ItemStack.EMPTY;
    private UUID starter;
    private UUID puller;
    private long cooldownUntil;
    private boolean rewarded;
    private int nextAction;
    private int nextShade;
    private int nextDebris;
    private int absent;
    private ServerBossEvent awakenBar;
    private ServerBossEvent ripBar;

    private record Debris(BlockPos pos, int dropAt) {}

    private record Trail(Vec3 pos, int until) {}

    public SleeperEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(STATE, DORMANT);
        this.entityData.define(STATE_AT, 0);
        this.entityData.define(TICK, 0);
        this.entityData.define(METER, 0.0F);
        this.entityData.define(ACTION, ACTION_NONE);
        this.entityData.define(ACTION_AT, 0);
        this.entityData.define(ACTION_ARG, 0.0F);
        this.entityData.define(WAVE_AT, -1000);
        this.entityData.define(WAVE_SIDE, 0);
        this.entityData.define(RIP, 0.0F);
        this.entityData.define(BROKEN, 0);
        this.entityData.define(PULLER, -1);
    }

    public int state() { return this.entityData.get(STATE); }
    public int stateAt() { return this.entityData.get(STATE_AT); }
    public int ticks() { return this.entityData.get(TICK); }
    public float meter() { return this.entityData.get(METER); }
    public int action() { return this.entityData.get(ACTION); }
    public int actionAt() { return this.entityData.get(ACTION_AT); }
    public float actionArg() { return this.entityData.get(ACTION_ARG); }
    public int waveAt() { return this.entityData.get(WAVE_AT); }
    public int waveSide() { return this.entityData.get(WAVE_SIDE); }
    public float rip() { return this.entityData.get(RIP); }
    public int brokenChains() { return this.entityData.get(BROKEN); }
    public int pullerId() { return this.entityData.get(PULLER); }

    public int phase() {
        float m = meter();
        return m < 1.0F / 3.0F ? 0 : m < 2.0F / 3.0F ? 1 : 2;
    }

    public boolean fighting() {
        int s = state();
        return s == AWAKENING || s == EXPOSED;
    }

    public float lift(float partial) {
        float t = ticks() + partial;
        return switch (state()) {
            case AWAKENING, EXPOSED -> smooth(Mth.clamp((meter() - 0.3F) / 0.6F, 0.0F, 1.0F));
            case ERUPTION -> {
                float k = (t - stateAt()) / ERUPTION_TICKS;
                yield k < 0.6F ? 1.0F : 1.0F - smooth((k - 0.6F) / 0.4F);
            }
            case PETRIFYING -> -0.35F * smooth(Mth.clamp((t - stateAt() - 40.0F) / 120.0F, 0.0F, 1.0F));
            case PETRIFIED -> -0.35F;
            default -> 0.0F;
        };
    }

    public float open(float partial) {
        float t = ticks() + partial;
        return switch (state()) {
            case DORMANT -> 0.0F;
            case OPENING -> smooth(Mth.clamp((t - stateAt() - 34.0F) / 8.0F, 0.0F, 1.0F));
            default -> 1.0F;
        };
    }

    public float descend(float partial) {
        if (state() != EXPOSED) return state() == PETRIFYING ? 1.0F : 0.0F;
        return smooth(Mth.clamp((ticks() + partial - stateAt()) / DESCEND_TICKS, 0.0F, 1.0F));
    }

    private static float smooth(float x) {
        return x * x * (3.0F - 2.0F * x);
    }

    public Vec3 local(double right, double up, double forward) {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double rx = -Mth.cos(yaw), rz = -Mth.sin(yaw);
        return new Vec3(getX() + rx * right + fx * forward, getY() + up, getZ() + rz * right + fz * forward);
    }

    public Vec3 local(Vec3 v) {
        return local(v.x, v.y, v.z);
    }

    public Vec3 sparkOffset(float partial) {
        Vec3 chest = SPARK_CHEST.lerp(SPARK_RISEN, Math.max(0.0F, lift(partial)));
        return chest.lerp(SPARK_FRONT, descend(partial));
    }

    public Vec3 sparkPos(float partial) {
        return local(sparkOffset(partial));
    }

    public Vec3 sealSpot(int index) {
        double[] s = SEAL_SPOTS[index];
        return local(s[0], s[1], s[2]);
    }

    public Vec3 hand(int side) {
        double[] h = HANDS[side];
        return local(h[0], h[1], h[2]);
    }

    public Vec3 beamTarget(int beam, float partial) {
        float t = ticks() + partial - actionAt() - BEAM_WINDUP;
        float k = Mth.clamp(t / (BEAM_TICKS - BEAM_WINDUP), 0.0F, 1.0F);
        float sweep = actionArg() + (beam == 0 ? 1 : -1) * (12.0F + 118.0F * k);
        double radius = 11.0D + 5.5D * Math.sin(t * 0.09D + beam * 1.7D);
        float a = sweep * Mth.DEG_TO_RAD;
        return local(Math.sin(a) * radius, 0.05D, Math.cos(a) * radius);
    }

    public boolean beamActive() {
        return action() == ACTION_BEAM && ticks() - actionAt() >= BEAM_WINDUP;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (this.level().isClientSide) return held.getItem() instanceof StarEyeItem || state() == PETRIFIED ? InteractionResult.SUCCESS : InteractionResult.PASS;
        ServerLevel level = (ServerLevel) this.level();
        if (state() == PETRIFIED) {
            say(player, "sleeper.blood_arsenal_reawakened.stone", ChatFormatting.GRAY);
            return InteractionResult.SUCCESS;
        }
        if (!(held.getItem() instanceof StarEyeItem)) return InteractionResult.PASS;
        if (state() != DORMANT) return InteractionResult.SUCCESS;
        if (!player.isShiftKeyDown()) {
            say(player, "sleeper.blood_arsenal_reawakened.sneak", ChatFormatting.GOLD);
            return InteractionResult.SUCCESS;
        }
        if (level.getGameTime() < cooldownUntil) {
            say(player, "sleeper.blood_arsenal_reawakened.light_sleep", ChatFormatting.DARK_AQUA);
            return InteractionResult.SUCCESS;
        }
        rewarded = false;
        eye = held.copyWithCount(1);
        if (!player.isCreative()) held.shrink(1);
        starter = player.getUUID();
        this.entityData.set(METER, 0.0F);
        this.entityData.set(RIP, 0.0F);
        this.entityData.set(BROKEN, 0);
        setState(OPENING);
        play(SoundEvents.BEACON_ACTIVATE, 3.0F, 0.4F);
        play(SoundEvents.WARDEN_HEARTBEAT, 4.0F, 0.5F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || isRemoved()) return false;
        if (source.getEntity() instanceof Player player && fighting() && this.tickCount % 10 == 0) {
            say(player, "sleeper.blood_arsenal_reawakened.unharmed", ChatFormatting.GRAY);
            play(SoundEvents.DEEPSLATE_HIT, 1.5F, 0.5F);
        }
        return false;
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
        switch (state()) {
            case DORMANT -> tickDormant(level, t);
            case OPENING -> tickOpening(level, t);
            case AWAKENING, EXPOSED -> tickFight(level, t);
            case ERUPTION -> tickEruption(level, t);
            case PETRIFYING -> tickPetrifying(level, t);
            default -> {
            }
        }
    }

    private void tickDormant(ServerLevel level, int t) {
        if (t % 90 == 0 && !level.getEntitiesOfClass(Player.class, hall(), p -> !p.isSpectator()).isEmpty()) {
            play(SoundEvents.WARDEN_HEARTBEAT, 1.0F, 0.45F);
            Vec3 spark = sparkPos(0.0F);
            level.sendParticles(GOLD, spark.x, spark.y, spark.z, 6, 0.6, 0.6, 0.6, 0.0);
        }
    }

    private void tickOpening(ServerLevel level, int t) {
        int e = t - stateAt();
        Vec3 spark = sparkPos(0.0F);
        if (e % 8 == 0) play(SoundEvents.WARDEN_HEARTBEAT, 2.0F + e * 0.04F, 0.5F + e * 0.006F);
        if (e < 34 && e % 3 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()),
                    spark.x, spark.y, spark.z, 12, 1.2, 1.2, 0.8, 0.1);
        }
        if (e == 36) {
            play(SoundEvents.GENERIC_EXPLODE, 3.0F, 0.5F);
            play(SoundEvents.BEACON_POWER_SELECT, 3.0F, 0.5F);
            level.sendParticles(ParticleTypes.FLASH, spark.x, spark.y, spark.z, 2, 0, 0, 0, 0);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()),
                    spark.x, spark.y, spark.z, 120, 1.5, 1.5, 1.5, 0.4);
            level.sendParticles(GOLD, spark.x, spark.y, spark.z, 80, 1.5, 1.5, 1.5, 0.0);
        }
        if (e == 50) spawnSeals(level);
        if (e < OPENING_TICKS) return;
        for (ServerPlayer player : participants(level)) {
            player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".stirs")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
        }
        nextAction = t + 60;
        nextShade = t + 200;
        nextDebris = t + 40;
        absent = 0;
        setState(AWAKENING);
    }

    private void spawnSeals(ServerLevel level) {
        seals.clear();
        for (int i = 0; i < SEAL_SPOTS.length; i++) {
            SleeperSealEntity seal = ModEntities.SLEEPER_SEAL.get().create(level);
            if (seal == null) continue;
            Vec3 at = sealSpot(i);
            seal.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            seal.setup(this, i, Config.SLEEPER_SEAL_HEALTH.get().floatValue());
            level.addFreshEntity(seal);
            seals.add(seal.getUUID());
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 20, 0.3, 0.3, 0.3, 0.05);
        }
        play(SoundEvents.CHAIN_PLACE, 3.0F, 0.5F);
        play(SoundEvents.RESPAWN_ANCHOR_CHARGE, 2.0F, 0.6F);
    }

    private void tickFight(ServerLevel level, int t) {
        List<ServerPlayer> players = participants(level);
        updateBars(players);
        if (players.isEmpty()) {
            if (++absent > 200) {
                abandon(level);
                return;
            }
        } else {
            absent = 0;
        }

        int living = livingShades(level);
        float rate = 1.0F / (Config.SLEEPER_AWAKEN_SECONDS.get() * 20.0F) * (1.0F + 0.12F * living);
        if (state() == EXPOSED) rate *= 1.5F;
        float meter = Math.min(1.0F, meter() + rate);
        this.entityData.set(METER, meter);
        updateChains(level, meter);

        int interval = Math.round(Mth.lerp(meter, 60.0F, 12.0F));
        if (t % interval == 0) play(SoundEvents.WARDEN_HEARTBEAT, 1.5F + 3.0F * meter, 0.5F + 0.35F * meter);

        tickAction(level, t, players);
        tickWave(level, t, players);
        tickTrail(level, t, players);
        if (phase() >= 1 && t >= nextShade) {
            spawnShades(level, players, 2);
            nextShade = t + 150;
        }
        if (phase() >= 2) tickDebris(level, t, players);

        int intact = intactSeals(level);
        if (t % 5 == 0) lockSeals(level, intact);
        if (t % 40 == 0 && intact < SEAL_SPOTS.length) appointMender(level);
        if (state() == EXPOSED && intact > 0) {
            setState(AWAKENING);
            this.entityData.set(RIP, 0.0F);
            play(SoundEvents.CHAIN_PLACE, 3.0F, 0.4F);
            for (ServerPlayer player : players) {
                player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".spark_pulled")
                        .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD), true);
            }
        }
        if (state() == AWAKENING && intact == 0 && !seals.isEmpty() && t - stateAt() > 5) {
            setState(EXPOSED);
            play(SoundEvents.ENDER_DRAGON_GROWL, 2.0F, 1.6F);
            for (ServerPlayer player : players) {
                player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".exposed")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
            }
        }
        if (state() == EXPOSED) tickRip(level, t, players);
        if (meter >= 1.0F && state() != PETRIFYING) erupt(level, players);
    }

    private void tickAction(ServerLevel level, int t, List<ServerPlayer> players) {
        int act = action();
        int e = t - actionAt();
        if (act == ACTION_SLAM_RIGHT || act == ACTION_SLAM_LEFT) {
            int side = act == ACTION_SLAM_RIGHT ? 0 : 1;
            Vec3 hand = hand(side);
            if (e < SLAM_WINDUP && e % 4 == 0) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                        hand.x, hand.y + 2.0D + e * 0.15D, hand.z, 6, 0.6, 0.4, 0.6, 0.1);
            }
            if (e == SLAM_WINDUP) {
                play(SoundEvents.GENERIC_EXPLODE, 3.0F, 0.45F);
                play(SoundEvents.ANVIL_LAND, 2.0F, 0.3F);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, hand.x, hand.y + 0.5D, hand.z, 1, 0, 0, 0, 0);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                        hand.x, hand.y + 0.3D, hand.z, 80, 2.0, 0.3, 2.0, 0.3);
                this.entityData.set(WAVE_AT, t);
                this.entityData.set(WAVE_SIDE, side);
                waveHit.clear();
            }
            if (e >= SLAM_TICKS) endAction(t);
            return;
        }
        if (act == ACTION_BEAM) {
            if (e == 1) play(SoundEvents.BEACON_ACTIVATE, 3.0F, 1.8F);
            if (e >= BEAM_WINDUP) {
                if (e % 6 == 0) play(SoundEvents.BLAZE_SHOOT, 1.5F, 0.4F);
                Vec3 eyes = local(EYES);
                for (int beam = 0; beam < 2; beam++) {
                    Vec3 hit = beamTarget(beam, 0.0F);
                    level.sendParticles(ParticleTypes.END_ROD, hit.x, hit.y + 0.2D, hit.z, 3, 0.3, 0.1, 0.3, 0.02);
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, hit.x, hit.y + 0.1D, hit.z, 2, 0.4, 0.05, 0.4, 0.01);
                    if (e % 2 == 0) trail.add(new Trail(hit, t + 40));
                    for (ServerPlayer player : players) {
                        if (distanceToSegment(player.position().add(0.0D, 0.9D, 0.0D), eyes, hit) < 1.1D
                                || player.position().distanceTo(hit) < 1.8D) {
                            burn(player, Config.SLEEPER_BEAM_DAMAGE.get().floatValue() * 1.5F);
                        }
                    }
                }
            }
            if (e >= BEAM_TICKS) endAction(t);
            return;
        }
        if (t < nextAction || players.isEmpty()) return;
        boolean beam = phase() >= 1 && this.random.nextFloat() < (phase() == 1 ? 0.45F : 0.55F);
        if (beam) {
            this.entityData.set(ACTION_ARG, (this.random.nextFloat() - 0.5F) * 40.0F);
            this.entityData.set(ACTION, ACTION_BEAM);
        } else {
            ServerPlayer target = players.get(this.random.nextInt(players.size()));
            Vec3 rel = target.position().subtract(position());
            float yaw = getYRot() * Mth.DEG_TO_RAD;
            double right = rel.x * -Mth.cos(yaw) + rel.z * -Mth.sin(yaw);
            this.entityData.set(ACTION, right >= 0 ? ACTION_SLAM_RIGHT : ACTION_SLAM_LEFT);
            play(SoundEvents.WARDEN_ANGRY, 2.0F, 0.4F);
        }
        this.entityData.set(ACTION_AT, t);
    }

    private void endAction(int t) {
        this.entityData.set(ACTION, ACTION_NONE);
        this.entityData.set(ACTION_AT, t);
        int pause = switch (phase()) {
            case 0 -> 80;
            case 1 -> 55;
            default -> 35;
        };
        nextAction = t + pause + this.random.nextInt(40);
    }

    private void tickWave(ServerLevel level, int t, List<ServerPlayer> players) {
        int e = t - waveAt();
        float radius = e * WAVE_SPEED;
        if (e < 0 || radius > WAVE_RANGE) return;
        Vec3 origin = hand(waveSide());
        if (e % 2 == 0) {
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI * 2.0D / 24.0D + e * 0.05D;
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                        origin.x + Math.cos(a) * radius, origin.y + 0.2D, origin.z + Math.sin(a) * radius, 1, 0.1, 0.1, 0.1, 0.05);
            }
        }
        for (ServerPlayer player : players) {
            if (waveHit.contains(player.getUUID())) continue;
            double d = Math.hypot(player.getX() - origin.x, player.getZ() - origin.z);
            if (Math.abs(d - radius) > 0.9D || player.getY() > origin.y + 1.2D || !player.onGround()) continue;
            waveHit.add(player.getUUID());
            if (player.hurt(crush(), Config.SLEEPER_SLAM_DAMAGE.get().floatValue())) {
                Vec3 push = player.position().subtract(origin).multiply(1.0D, 0.0D, 1.0D).normalize().scale(0.6D);
                player.setDeltaMovement(push.x, 0.65D, push.z);
                player.hurtMarked = true;
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
            }
        }
    }

    private void tickTrail(ServerLevel level, int t, List<ServerPlayer> players) {
        Iterator<Trail> it = trail.iterator();
        while (it.hasNext()) {
            Trail mark = it.next();
            if (t > mark.until()) {
                it.remove();
                continue;
            }
            if (t % 5 == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, mark.pos().x, mark.pos().y + 0.1D, mark.pos().z, 1, 0.3, 0.02, 0.3, 0.0);
            if (t % 10 != 0) continue;
            for (ServerPlayer player : players) {
                if (player.position().distanceToSqr(mark.pos()) < 1.4D * 1.4D) burn(player, Config.SLEEPER_BEAM_DAMAGE.get().floatValue() * 0.5F);
            }
        }
    }

    private void burn(ServerPlayer player, float damage) {
        if (player.invulnerableTime > 10) return;
        if (player.hurt(crush(), damage)) player.setSecondsOnFire(3);
    }

    private void tickDebris(ServerLevel level, int t, List<ServerPlayer> players) {
        if (t >= nextDebris && !players.isEmpty()) {
            nextDebris = t + 22 + this.random.nextInt(18);
            for (ServerPlayer player : players) {
                if (this.random.nextFloat() < 0.35F) continue;
                BlockPos floor = BlockPos.containing(player.getX() + (this.random.nextDouble() - 0.5D) * 6.0D, player.getY(),
                        player.getZ() + (this.random.nextDouble() - 0.5D) * 6.0D);
                debris.add(new Debris(floor, t + 30));
            }
        }
        Iterator<Debris> it = debris.iterator();
        while (it.hasNext()) {
            Debris d = it.next();
            if (t < d.dropAt()) {
                if (t % 3 == 0) {
                    for (int i = 0; i < 10; i++) {
                        double a = i * Math.PI / 5.0D;
                        level.sendParticles(WARN, d.pos().getX() + 0.5D + Math.cos(a) * 1.3D, d.pos().getY() + 0.1D,
                                d.pos().getZ() + 0.5D + Math.sin(a) * 1.3D, 1, 0, 0, 0, 0);
                    }
                }
                continue;
            }
            it.remove();
            dropStalactite(level, d.pos());
        }
    }

    private void dropStalactite(ServerLevel level, BlockPos floor) {
        BlockPos top = null;
        for (int dy = 2; dy < 24; dy++) {
            BlockPos at = floor.above(dy);
            if (!level.getBlockState(at).isAir()) {
                top = at.below();
                break;
            }
        }
        if (top == null || top.getY() - floor.getY() < 3 || !level.getBlockState(top).isAir()) return;
        BlockState state = Blocks.POINTED_DRIPSTONE.defaultBlockState()
                .setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN)
                .setValue(PointedDripstoneBlock.THICKNESS, DripstoneThickness.TIP);
        FallingBlockEntity falling = FallingBlockEntity.fall(level, top, state);
        falling.setHurtsEntities(0.8F, 10);
        falling.dropItem = false;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                top.getX() + 0.5D, top.getY() + 0.8D, top.getZ() + 0.5D, 20, 0.6, 0.2, 0.6, 0.05);
        level.playSound(null, top, SoundEvents.POINTED_DRIPSTONE_FALL, SoundSource.HOSTILE, 2.0F, 0.7F);
    }

    private void tickRip(ServerLevel level, int t, List<ServerPlayer> players) {
        int e = t - stateAt();
        if (e < DESCEND_TICKS) return;
        Vec3 spark = sparkPos(0.0F);
        int pulling = 0;
        ServerPlayer last = null;
        for (ServerPlayer player : players) {
            if (!player.isShiftKeyDown() || player.getEyePosition().distanceTo(spark) > 5.5D) continue;
            Vec3 look = player.getViewVector(1.0F);
            Vec3 to = spark.subtract(player.getEyePosition()).normalize();
            if (look.dot(to) < 0.88D) continue;
            pulling++;
            last = player;
        }
        float rip = rip();
        if (pulling > 0) {
            rip += Math.min(2, pulling) / 90.0F;
            puller = last.getUUID();
            if (t % 4 == 0) {
                play(SoundEvents.CHAIN_HIT, 1.5F, 0.4F + rip);
                level.sendParticles(GOLD, spark.x, spark.y, spark.z, 6, 0.3, 0.3, 0.3, 0.0);
            }
            if (t % 10 == 0) {
                last.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".tearing",
                        Math.round(Math.min(1.0F, rip) * 100.0F)).withStyle(ChatFormatting.GOLD), true);
            }
        } else {
            rip = Math.max(0.0F, rip - 1.0F / 220.0F);
            if (t % 40 == 0) {
                for (ServerPlayer player : players) {
                    player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".tear_hint")
                            .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
                }
            }
        }
        this.entityData.set(RIP, Math.min(1.0F, rip));
        if (rip >= 1.0F) victory(level, players);
    }

    private void updateChains(ServerLevel level, float meter) {
        int broken = meter >= 0.92F ? 4 : meter >= 0.84F ? 3 : meter >= 0.76F ? 2 : meter >= 0.68F ? 1 : 0;
        if (broken > brokenChains()) {
            this.entityData.set(BROKEN, broken);
            play(SoundEvents.CHAIN_BREAK, 3.0F, 0.4F);
            play(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2.0F, 0.5F);
            Vec3 top = local(0.0D, 19.0D, 0.0D);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHAIN.defaultBlockState()),
                    top.x, top.y, top.z, 40, 3.0, 1.0, 3.0, 0.2);
        }
    }

    private void spawnShades(ServerLevel level, List<ServerPlayer> players, int count) {
        if (livingShades(level) >= 6) return;
        for (int i = 0; i < count; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 9.0D + this.random.nextDouble() * 6.0D;
            BlockPos at = BlockPos.containing(getX() + Math.cos(a) * r, getY() + 0.5D, getZ() + Math.sin(a) * r);
            if (!level.getBlockState(at).isAir() || !level.getBlockState(at.above()).isAir()) continue;
            SleeperShadeEntity shade = ModEntities.SLEEPER_SHADE.get().create(level);
            if (shade == null) continue;
            shade.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, this.random.nextFloat() * 360.0F, 0.0F);
            shade.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null, null);
            shade.bind(this, this.random.nextBoolean());
            if (!players.isEmpty()) shade.setTarget(players.get(this.random.nextInt(players.size())));
            level.addFreshEntity(shade);
            shades.add(shade.getUUID());
            level.sendParticles(ParticleTypes.SCULK_SOUL, at.getX() + 0.5D, at.getY() + 0.5D, at.getZ() + 0.5D, 25, 0.4, 0.8, 0.4, 0.05);
            level.playSound(null, at, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 1.5F, 0.6F);
        }
    }

    private int livingShades(ServerLevel level) {
        int alive = 0;
        Iterator<UUID> it = shades.iterator();
        while (it.hasNext()) {
            UUID id = it.next();
            if (level.getEntity(id) instanceof SleeperShadeEntity shade && shade.isAlive()) alive++;
            else if (this.tickCount % 20 == 0) it.remove();
        }
        return alive;
    }

    public void onShadeKilled(SleeperShadeEntity shade) {
        shades.remove(shade.getUUID());
        if (!fighting()) return;
        this.entityData.set(METER, Math.max(0.0F, meter() - 0.035F));
        if (this.level() instanceof ServerLevel level) {
            Vec3 spark = sparkPos(0.0F);
            level.sendParticles(ParticleTypes.SCULK_SOUL, shade.getX(), shade.getY() + 1.0D, shade.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
            level.sendParticles(GOLD, spark.x, spark.y, spark.z, 10, 0.4, 0.4, 0.4, 0.0);
        }
        play(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.35F);
    }

    public void onSealHurt(SleeperSealEntity seal) {
        if (!fighting()) return;
        this.entityData.set(METER, Math.min(1.0F, meter() + 0.002F));
    }

    public void onSealBroken(SleeperSealEntity seal) {
        play(SoundEvents.CHAIN_BREAK, 3.0F, 0.6F);
        play(SoundEvents.RESPAWN_ANCHOR_DEPLETE.get(), 2.0F, 0.7F);
        if (this.level() instanceof ServerLevel level) {
            int broken = SEAL_SPOTS.length - intactSeals(level);
            for (ServerPlayer player : participants(level)) {
                player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".seal_broken",
                        broken, SEAL_SPOTS.length).withStyle(ChatFormatting.GOLD), true);
            }
        }
    }

    public void onSealMended(SleeperSealEntity seal) {
        play(SoundEvents.SCULK_CATALYST_BLOOM, 3.0F, 0.5F);
        play(SoundEvents.CHAIN_PLACE, 3.0F, 0.6F);
        if (this.level() instanceof ServerLevel level) {
            for (ServerPlayer player : participants(level)) {
                player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".seal_mended")
                        .withStyle(ChatFormatting.DARK_AQUA), true);
            }
        }
    }

    public void onMendStarted(SleeperShadeEntity shade) {
        if (!(this.level() instanceof ServerLevel level)) return;
        level.playSound(null, shade.getX(), shade.getY(), shade.getZ(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 2.0F, 1.3F);
        for (ServerPlayer player : participants(level)) {
            player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".shade_mending")
                    .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
        }
    }

    public int intactSeals(ServerLevel level) {
        int intact = 0;
        for (UUID id : seals) {
            Entity e = level.getEntity(id);
            if (!(e instanceof SleeperSealEntity seal) || !seal.broken()) intact++;
        }
        return intact;
    }

    private void lockSeals(ServerLevel level, int intact) {
        boolean locked = phase() < 1 && intact <= 2;
        for (UUID id : seals) {
            if (level.getEntity(id) instanceof SleeperSealEntity seal) seal.setLocked(locked && !seal.broken());
        }
    }

    private void appointMender(ServerLevel level) {
        SleeperShadeEntity candidate = null;
        for (UUID id : shades) {
            if (!(level.getEntity(id) instanceof SleeperShadeEntity shade) || !shade.isAlive()) continue;
            if (shade.mender()) return;
            candidate = shade;
        }
        if (candidate != null) candidate.setMender(true);
    }

    @Nullable
    public SleeperSealEntity brokenSealFor(SleeperShadeEntity shade) {
        if (!(this.level() instanceof ServerLevel level) || !fighting()) return null;
        SleeperSealEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (UUID id : seals) {
            if (!(level.getEntity(id) instanceof SleeperSealEntity seal) || !seal.broken()) continue;
            if (!seal.claimableBy(shade)) continue;
            double d = seal.distanceToSqr(shade);
            if (d < bestDistance) {
                bestDistance = d;
                best = seal;
            }
        }
        if (best != null) best.claim(shade);
        return best;
    }

    public boolean ownsSeal(UUID id) {
        return seals.contains(id);
    }

    private void erupt(ServerLevel level, List<ServerPlayer> players) {
        clearMinions(level);
        Vec3 spark = sparkPos(0.0F);
        level.sendParticles(ParticleTypes.FLASH, spark.x, spark.y, spark.z, 6, 2, 2, 2, 0);
        level.sendParticles(ParticleTypes.END_ROD, spark.x, spark.y, spark.z, 200, 3, 3, 3, 0.4);
        play(SoundEvents.WARDEN_ROAR, 4.0F, 0.5F);
        play(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.4F);
        play(SoundEvents.GENERIC_EXPLODE, 4.0F, 0.3F);
        for (ServerPlayer player : players) {
            Vec3 away = player.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
            player.setDeltaMovement(away.x * 2.4D, 1.1D, away.z * 2.4D);
            player.hurtMarked = true;
            float damage = Math.min(player.getHealth() - 1.0F, player.getHealth() * 0.5F);
            if (damage > 0.0F) player.hurt(crush(), damage);
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, false));
            player.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".erupts")
                    .withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD), true);
        }
        returnEye(level);
        cooldownUntil = level.getGameTime() + Config.SLEEPER_COOLDOWN_SECONDS.get() * 20L;
        removeBars();
        setState(ERUPTION);
    }

    private void tickEruption(ServerLevel level, int t) {
        int e = t - stateAt();
        if (e < 30 && e % 3 == 0) {
            Vec3 spark = sparkPos(0.0F);
            level.sendParticles(ParticleTypes.END_ROD, spark.x, spark.y, spark.z, 30, 4, 4, 4, 0.2);
        }
        if (e == 60) play(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.4F);
        float meter = Math.max(0.0F, meter() - 1.0F / ERUPTION_TICKS);
        this.entityData.set(METER, meter);
        if (e < ERUPTION_TICKS) return;
        this.entityData.set(METER, 0.0F);
        this.entityData.set(BROKEN, 0);
        this.entityData.set(RIP, 0.0F);
        setState(DORMANT);
    }

    private void victory(ServerLevel level, List<ServerPlayer> players) {
        clearMinions(level);
        removeBars();
        ServerPlayer winner = puller == null ? null : (ServerPlayer) level.getPlayerByUUID(puller);
        this.entityData.set(PULLER, winner == null ? -1 : winner.getId());
        play(SoundEvents.BEACON_DEACTIVATE, 4.0F, 0.4F);
        play(SoundEvents.WARDEN_DEATH, 3.0F, 0.4F);
        for (ServerPlayer player : players) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 3, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 70, 3, false, false));
        }
        eye = ItemStack.EMPTY;
        setState(PETRIFYING);
    }

    private void tickPetrifying(ServerLevel level, int t) {
        int e = t - stateAt();
        if (e >= 40 && !rewarded) {
            rewarded = true;
            ServerPlayer winner = puller == null ? null : (ServerPlayer) level.getPlayerByUUID(puller);
            ItemStack spark = new ItemStack(ModItems.REAGENT_DIVINITY_UNAWAKENED.get());
            if (winner != null) {
                if (!winner.getInventory().add(spark)) winner.drop(spark, false);
                winner.displayClientMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".claimed")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
                level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("sleeper." + BARMain.MOD_ID + ".announce",
                        winner.getDisplayName()).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), false);
            } else {
                Vec3 at = local(0.0D, 1.0D, 4.0D);
                ItemEntity drop = new ItemEntity(level, at.x, at.y, at.z, spark);
                drop.setInvulnerable(true);
                level.addFreshEntity(drop);
            }
            play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 0.7F);
            play(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.5F);
        }
        if (e > 40 && e % 20 == 0) {
            play(SoundEvents.DEEPSLATE_BREAK, 2.5F, 0.4F + e * 0.002F);
            Vec3 at = local((this.random.nextDouble() - 0.5D) * 5.0D, 2.0D + this.random.nextDouble() * 10.0D, (this.random.nextDouble() - 0.5D) * 4.0D);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), at.x, at.y, at.z, 30, 0.8, 0.8, 0.8, 0.1);
        }
        if (e < PETRIFY_TICKS) return;
        SleeperCryptData.get(level).markEmptied(new ChunkPos(blockPosition()));
        setState(PETRIFIED);
    }

    private void abandon(ServerLevel level) {
        clearMinions(level);
        removeBars();
        returnEye(level);
        this.entityData.set(METER, 0.0F);
        this.entityData.set(BROKEN, 0);
        this.entityData.set(RIP, 0.0F);
        setState(DORMANT);
        play(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.4F);
    }

    private void returnEye(ServerLevel level) {
        if (eye.isEmpty()) return;
        ServerPlayer owner = starter == null ? null : (ServerPlayer) level.getPlayerByUUID(starter);
        ItemStack stack = eye;
        eye = ItemStack.EMPTY;
        if (owner != null && owner.distanceToSqr(this) < 64.0D * 64.0D) {
            if (!owner.getInventory().add(stack)) owner.drop(stack, false);
            return;
        }
        Vec3 at = local(0.0D, 1.0D, 5.0D);
        ItemEntity drop = new ItemEntity(level, at.x, at.y, at.z, stack);
        drop.setInvulnerable(true);
        level.addFreshEntity(drop);
    }

    private void clearMinions(ServerLevel level) {
        for (UUID id : seals) {
            if (level.getEntity(id) instanceof SleeperSealEntity seal) seal.discard();
        }
        seals.clear();
        for (UUID id : shades) {
            if (level.getEntity(id) instanceof SleeperShadeEntity shade) {
                level.sendParticles(ParticleTypes.SCULK_SOUL, shade.getX(), shade.getY() + 1.0D, shade.getZ(), 15, 0.3, 0.6, 0.3, 0.05);
                shade.discard();
            }
        }
        shades.clear();
        debris.clear();
        trail.clear();
        this.entityData.set(ACTION, ACTION_NONE);
        this.entityData.set(WAVE_AT, -1000);
    }

    private void updateBars(List<ServerPlayer> players) {
        if (awakenBar == null) {
            awakenBar = new ServerBossEvent(Component.translatable("entity." + BARMain.MOD_ID + ".sleeper"),
                    BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_6);
            awakenBar.setDarkenScreen(true);
        }
        awakenBar.setProgress(meter());
        awakenBar.setColor(phase() == 0 ? BossEvent.BossBarColor.YELLOW : phase() == 1 ? BossEvent.BossBarColor.PINK : BossEvent.BossBarColor.RED);
        if (state() == EXPOSED) {
            if (ripBar == null) {
                ripBar = new ServerBossEvent(Component.translatable("sleeper." + BARMain.MOD_ID + ".rip_bar"),
                        BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
            }
            ripBar.setProgress(rip());
        }
        if (this.tickCount % 10 != 0) return;
        sync(awakenBar, players);
        if (ripBar != null) sync(ripBar, players);
    }

    private static void sync(ServerBossEvent bar, List<ServerPlayer> players) {
        for (ServerPlayer player : List.copyOf(bar.getPlayers())) {
            if (!players.contains(player)) bar.removePlayer(player);
        }
        for (ServerPlayer player : players) bar.addPlayer(player);
    }

    private void removeBars() {
        if (awakenBar != null) awakenBar.removeAllPlayers();
        if (ripBar != null) ripBar.removeAllPlayers();
        awakenBar = null;
        ripBar = null;
    }

    private AABB hall() {
        return new AABB(getX() - HALL, getY() - 3.0D, getZ() - HALL, getX() + HALL, getY() + 22.0D, getZ() + HALL);
    }

    private List<ServerPlayer> participants(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        AABB box = hall();
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && box.contains(player.position())) out.add(player);
        }
        return out;
    }

    private DamageSource crush() {
        return new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(CRUSH), this);
    }

    private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double k = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1.0E-6D, ab.lengthSqr()), 0.0D, 1.0D);
        return p.distanceTo(a.add(ab.scale(k)));
    }

    private void setState(int state) {
        this.entityData.set(STATE, state);
        this.entityData.set(STATE_AT, ticks());
    }

    private void play(SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, getX(), getY() + 6.0D, getZ(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    private static void say(Player player, String key, ChatFormatting color) {
        player.displayClientMessage(Component.translatable(key).withStyle(color, ChatFormatting.ITALIC), true);
    }

    private void clientTick() {
        if (state() == PETRIFIED || this.random.nextInt(3) != 0) return;
        Vec3 spark = sparkPos(0.0F);
        if (state() == DORMANT) {
            if (this.random.nextInt(4) == 0) {
                this.level().addParticle(ParticleTypes.SCULK_SOUL, getX() + (this.random.nextDouble() - 0.5D) * 6.0D, getY() + 0.3D,
                        getZ() + (this.random.nextDouble() - 0.5D) * 6.0D, 0, 0.02, 0);
            }
            return;
        }
        this.level().addParticle(ParticleTypes.END_ROD, spark.x + (this.random.nextDouble() - 0.5D) * 1.5D, spark.y + (this.random.nextDouble() - 0.5D) * 1.5D,
                spark.z + (this.random.nextDouble() - 0.5D) * 1.5D, 0, 0.02, 0);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160.0D * 160.0D;
    }

    @Override
    public void remove(RemovalReason reason) {
        removeBars();
        super.remove(reason);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        int state = tag.getInt("State");
        if (state == ERUPTION) state = DORMANT;
        this.entityData.set(STATE, state);
        this.entityData.set(TICK, tag.getInt("Tick"));
        this.entityData.set(STATE_AT, state == OPENING || state == PETRIFYING ? tag.getInt("Tick") : tag.getInt("StateAt"));
        this.rewarded = tag.getBoolean("Rewarded");
        this.entityData.set(METER, state == DORMANT ? 0.0F : tag.getFloat("Meter"));
        this.entityData.set(RIP, tag.getFloat("Rip"));
        this.entityData.set(BROKEN, state == DORMANT ? 0 : tag.getInt("Broken"));
        this.cooldownUntil = tag.getLong("Cooldown");
        this.eye = tag.contains("Eye") ? ItemStack.of(tag.getCompound("Eye")) : ItemStack.EMPTY;
        this.starter = tag.hasUUID("Starter") ? tag.getUUID("Starter") : null;
        this.puller = tag.hasUUID("Puller") ? tag.getUUID("Puller") : null;
        this.seals.clear();
        for (Tag id : tag.getList("Seals", Tag.TAG_INT_ARRAY)) this.seals.add(NbtUtils.loadUUID(id));
        this.shades.clear();
        for (Tag id : tag.getList("Shades", Tag.TAG_INT_ARRAY)) this.shades.add(NbtUtils.loadUUID(id));
        this.nextAction = ticks() + 60;
        this.nextShade = ticks() + 200;
        this.nextDebris = ticks() + 40;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("State", state());
        tag.putInt("Tick", ticks());
        tag.putInt("StateAt", stateAt());
        tag.putFloat("Meter", meter());
        tag.putFloat("Rip", rip());
        tag.putInt("Broken", brokenChains());
        tag.putLong("Cooldown", cooldownUntil);
        tag.putBoolean("Rewarded", rewarded);
        if (!eye.isEmpty()) tag.put("Eye", eye.save(new CompoundTag()));
        if (starter != null) tag.putUUID("Starter", starter);
        if (puller != null) tag.putUUID("Puller", puller);
        ListTag sealIds = new ListTag();
        for (UUID id : seals) sealIds.add(NbtUtils.createUUID(id));
        tag.put("Seals", sealIds);
        ListTag shadeIds = new ListTag();
        for (UUID id : shades) shadeIds.add(NbtUtils.createUUID(id));
        tag.put("Shades", shadeIds);
    }
}
