package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.SoulAnchorData;
import net.minecraft.ChatFormatting;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class SoulAnchorEntity extends LivingEntity {
    public static final int RITUAL_DURATION = 300;
    public static final double BARRIER_RADIUS = 8.0D;
    public static final double CHAIN_RADIUS = 1.6D;
    public static final double HEART_OFFSET = 0.25D;
    private static final byte EVENT_TAUT = 60;
    private static final double INGREDIENT_RADIUS = 3.0D;
    private static final double MOB_AGGRO_RADIUS = 32.0D;
    private static final int MOB_AGGRO_CHECK_INTERVAL = 20;

    private static final Vector3f COLOR_SOUL = new Vector3f(0.45f, 0.85f, 0.90f);
    private static final Vector3f COLOR_BLOOD = new Vector3f(0.65f, 0.05f, 0.05f);

    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(SoulAnchorEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> RITUAL_ACTIVE =
            SynchedEntityData.defineId(SoulAnchorEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> RITUAL_TICKS =
            SynchedEntityData.defineId(SoulAnchorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SOULS =
            SynchedEntityData.defineId(SoulAnchorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DRAINED_AT =
            SynchedEntityData.defineId(SoulAnchorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> GROUND_Y =
            SynchedEntityData.defineId(SoulAnchorEntity.class, EntityDataSerializers.FLOAT);

    private int ritualTimer = 0;
    private ResourceLocation pending;
    private Match lastMatch;
    private boolean indexed;
    private int lastAttackWarning = -200;
    private boolean grounded;
    private int tautUntil;
    private final List<UUID> lostSouls = new ArrayList<>();

    public SoulAnchorEntity(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER_UUID, Optional.empty());
        this.entityData.define(RITUAL_ACTIVE, false);
        this.entityData.define(RITUAL_TICKS, 0);
        this.entityData.define(SOULS, 0);
        this.entityData.define(DRAINED_AT, -100);
        this.entityData.define(GROUND_Y, Float.NaN);
    }

    private record Match(ResourceLocation recipe, List<ItemEntity> items, List<Integer> amounts, ItemStack reward) {}

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(0, Math.sin(this.tickCount * 0.1) * 0.015, 0);

        if (this.level().isClientSide) {
            clientIdleParticles();
            if (this.entityData.get(RITUAL_ACTIVE)) clientRitualParticles();
            return;
        }

        ServerLevel level = (ServerLevel) this.level();
        if (!indexed) {
            indexInWorld(level);
            indexed = true;
        }
        if (!grounded) {
            findGround(level);
            grounded = true;
        }
        if (!this.entityData.get(RITUAL_ACTIVE) && this.tickCount % 30 == 0) {
            level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.25f, 0.7f);
        }

        if (this.entityData.get(RITUAL_ACTIVE)) {
            tickActiveRitual(level);
        } else if (shouldScan()) {
            Match match = findMatch(level);
            if (match != null) startRitual(level, match);
        }
    }

    private boolean shouldScan() {
        int interval = Config.RITUAL_SCAN_INTERVAL.get();
        return interval <= 1 || this.tickCount % interval == 0;
    }

    private void tickActiveRitual(ServerLevel level) {
        if (shouldScan()) {
            Match match = findMatch(level);
            if (match == null || !match.recipe().equals(pending)) {
                failRitual(level, "forge_scattered");
                return;
            }
            lastMatch = match;
        }
        if (lastMatch == null) {
            cancelRitual();
            return;
        }

        ritualTimer++;
        this.entityData.set(RITUAL_TICKS, ritualTimer);
        if (ritualTimer > Config.SOUL_FORGE_SECONDS.get() * 20) {
            failRitual(level, "forge_starved");
            return;
        }

        float progress = ritualProgress();
        int beat = Math.max(8, Math.round(30 - 22 * progress));
        if (ritualTimer % beat == 0) {
            level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.0f, 0.7f + progress * 0.5f);
        }
        lastMatch.items().forEach(item -> {
            pullItemToCenter(item);
            item.setPickUpDelay(40);
        });
        drawItemStreams(level, lastMatch.items());
        renderBarrier(level);

        if (this.tickCount % MOB_AGGRO_CHECK_INTERVAL == 0) {
            aggroNearbyMonsters(level);
        }
        if (ritualTimer % 100 == 20) spawnLostSoul(level);
    }

    private void spawnLostSoul(ServerLevel level) {
        lostSouls.removeIf(id -> !(level.getEntity(id) instanceof Mob mob) || !mob.isAlive());
        if (lostSouls.size() >= 5) return;
        EntityType<? extends Mob> type = this.random.nextBoolean() ? EntityType.HUSK : ModEntities.HOLLOW_THRALL.get();
        Mob mob = type.create(level);
        if (mob == null) return;
        double a = this.random.nextDouble() * Math.PI * 2.0D;
        double x = getX() + Math.cos(a) * (BARRIER_RADIUS - 1.0D);
        double z = getZ() + Math.sin(a) * (BARRIER_RADIUS - 1.0D);
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, groundY(), z));
        double y = Math.abs(top.getY() - groundY()) <= 4 ? top.getY() : groundY();
        mob.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        mob.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        mob.setTarget(this);
        mob.setPersistenceRequired();
        mob.getPersistentData().putBoolean(BARMain.MOD_ID + ":minion", true);
        level.addFreshEntity(mob);
        lostSouls.add(mob.getUUID());
        level.sendParticles(ParticleTypes.SOUL, x, y + 0.5D, z, 20, 0.3, 0.6, 0.3, 0.05);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.1D, z, 15, 0.3, 0.05, 0.3, 0.02);
        level.playSound(null, x, y, z, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.6F);
    }

    public void feedSoul(ServerLevel level, Vec3 from) {
        int needed = Config.SOUL_FORGE_SOULS.get();
        int souls = Math.min(needed, this.entityData.get(SOULS) + 1);
        this.entityData.set(SOULS, souls);
        Vec3 to = heartPosition();
        Vec3 dir = to.subtract(from);
        for (int i = 0; i < 16; i++) {
            Vec3 p = from.add(dir.scale(i / 16.0D));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        level.sendParticles(ParticleTypes.SOUL, from.x, from.y, from.z, 6, 0.2, 0.3, 0.2, 0.03);
        level.playSound(null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.BLOCKS, 1.5f, 0.8f + souls * 0.05f);
        notifyOwner(level, Component.translatable("message." + BARMain.MOD_ID + ".forge_soul", souls, needed)
                .withStyle(ChatFormatting.AQUA));
        if (souls >= needed) completeRitual(level);
    }

    private void drainSoul(ServerLevel level) {
        int souls = Math.max(0, this.entityData.get(SOULS) - 1);
        this.entityData.set(SOULS, souls);
        this.entityData.set(DRAINED_AT, this.tickCount);
        level.sendParticles(new DustParticleOptions(COLOR_BLOOD, 1.6f), getX(), getY() + 0.3D, getZ(), 20, 0.4, 0.4, 0.4, 0.0);
        level.playSound(null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0f, 1.4f);
        notifyOwner(level, Component.translatable("message." + BARMain.MOD_ID + ".forge_soul_lost", souls, Config.SOUL_FORGE_SOULS.get())
                .withStyle(ChatFormatting.RED));
    }

    private void notifyOwner(ServerLevel level, Component text) {
        UUID id = getOwnerUUID();
        if (id == null) return;
        Player owner = level.getPlayerByUUID(id);
        if (owner instanceof ServerPlayer sp) sp.displayClientMessage(text, true);
    }

    private void completeRitual(ServerLevel level) {
        if (lastMatch == null) return;
        List<ItemEntity> items = lastMatch.items();
        List<Integer> amounts = lastMatch.amounts();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i).getItem();
            stack.shrink(amounts.get(i));
            if (stack.isEmpty()) items.get(i).discard();
            else items.get(i).setItem(stack);
        }
        performRitualFinal(lastMatch.reward());
    }

    private void failRitual(ServerLevel level, String reason) {
        notifyOwner(level, Component.translatable("rite." + BARMain.MOD_ID + ".failed",
                Component.translatable("rite." + BARMain.MOD_ID + ".reason." + reason)).withStyle(ChatFormatting.RED));
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3D, getZ(), 30, 0.4, 0.4, 0.4, 0.02);
        level.playSound(null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.2f, 0.6f);
        if (lastMatch != null) lastMatch.items().forEach(item -> item.setPickUpDelay(0));
        cancelRitual();
    }

    private void startRitual(ServerLevel level, Match match) {
        this.pending = match.recipe();
        this.lastMatch = match;
        this.entityData.set(RITUAL_ACTIVE, true);
        this.ritualTimer = 0;
        this.entityData.set(RITUAL_TICKS, 0);
        this.entityData.set(SOULS, 0);
        notifyOwner(level, Component.translatable("message." + BARMain.MOD_ID + ".forge_begin", Config.SOUL_FORGE_SOULS.get())
                .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
        level.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 0.6f);
        level.playSound(null, this.blockPosition(), SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 1.2f, 0.5f);
    }

    private void cancelRitual() {
        this.entityData.set(RITUAL_ACTIVE, false);
        this.ritualTimer = 0;
        this.entityData.set(RITUAL_TICKS, 0);
        this.entityData.set(SOULS, 0);
        if (this.level() instanceof ServerLevel level) {
            for (UUID id : lostSouls) {
                if (level.getEntity(id) instanceof Mob mob) {
                    level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + 0.8D, mob.getZ(), 8, 0.2, 0.4, 0.2, 0.02);
                    mob.discard();
                }
            }
        }
        lostSouls.clear();
        this.pending = null;
        this.lastMatch = null;
    }

    @Nullable
    private Match findMatch(ServerLevel level) {
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class,
                this.getBoundingBox().inflate(INGREDIENT_RADIUS),
                e -> e.isAlive() && !e.getItem().isEmpty());
        if (drops.isEmpty()) return null;

        for (GroundRitualRecipe recipe : RitualRecipes.forRitual(level, RitualRecipes.SOUL_ANCHOR_FORGE)) {
            Map<ItemEntity, Integer> plan = RitualRecipes.plan(recipe, drops);
            if (plan == null) continue;
            return new Match(recipe.getId(), new ArrayList<>(plan.keySet()), new ArrayList<>(plan.values()),
                    recipe.result());
        }
        return null;
    }

    private int currentPhase() {
        double f = ritualProgress();
        if (f < 0.34) return 0;
        if (f < 0.67) return 1;
        return 2;
    }

    private void pullItemToCenter(ItemEntity item) {
        if (!item.isAlive()) return;
        Vec3 center = this.position().add(0, 0.5, 0);
        Vec3 motion = center.subtract(item.position());
        if (motion.lengthSqr() < 1.0E-4) return;
        item.setDeltaMovement(motion.normalize().scale(0.12));
    }

    private void drawItemStreams(ServerLevel level, List<ItemEntity> items) {
        Vec3 to = this.position().add(0, 0.7, 0);
        int pointsPerItem = 2 + currentPhase() * 2;

        for (ItemEntity ie : items) {
            if (ie == null || !ie.isAlive()) continue;
            Vec3 from = ie.position().add(0, 0.2, 0);
            Vec3 dir = to.subtract(from);
            for (int i = 0; i < pointsPerItem; i++) {
                double t = this.random.nextDouble();
                Vec3 p = from.add(dir.scale(t));
                Vector3f color = (i % 2 == 0) ? COLOR_SOUL : COLOR_BLOOD;
                level.sendParticles(new DustParticleOptions(color, 1.4f), p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
            }
        }
    }

    private void renderBarrier(ServerLevel level) {
        if (this.tickCount % 4 != 0) return;
        int points = 1 + currentPhase();
        for (int i = 0; i < points; i++) {
            double yaw = this.random.nextDouble() * Math.PI * 2.0;
            double pitch = (this.random.nextDouble() - 0.5) * Math.PI;
            double cx = getX() + Math.cos(yaw) * Math.cos(pitch) * BARRIER_RADIUS;
            double cy = getY() + Math.sin(pitch) * BARRIER_RADIUS;
            double cz = getZ() + Math.sin(yaw) * Math.cos(pitch) * BARRIER_RADIUS;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 1, 0, 0, 0, 0);
        }
    }

    private void aggroNearbyMonsters(ServerLevel level) {
        AABB scan = new AABB(getX() - MOB_AGGRO_RADIUS, getY() - 16, getZ() - MOB_AGGRO_RADIUS,
                getX() + MOB_AGGRO_RADIUS, getY() + 16, getZ() + MOB_AGGRO_RADIUS);
        List<Mob> monsters = level.getEntitiesOfClass(Mob.class, scan, m -> m.isAlive() && m instanceof Enemy);

        for (Mob mob : monsters) {
            if (mob.getTarget() != this) {
                mob.setTarget(this);
                mob.setLastHurtByMob(this);
            }
        }
    }

    private void clientIdleParticles() {
        if (this.random.nextInt(25) == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = this.random.nextDouble() * 1.6;
            this.level().addParticle(ParticleTypes.SOUL, getX() + Math.cos(a) * r, groundY() + 0.1,
                    getZ() + Math.sin(a) * r, 0, 0.04, 0);
        }
    }

    private void clientRitualParticles() {
        double angle = this.tickCount * 0.4;
        double r = 1.2;
        if (this.tickCount % 3 == 0) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    getX() + Math.cos(angle) * r, getY() + 0.5, getZ() + Math.sin(angle) * r, 0, 0.08, 0);
        }
        if (this.tickCount % 6 == 0) {
            this.level().addParticle(ParticleTypes.WITCH,
                    getX() + Math.cos(-angle * 0.7) * (r + 0.4), getY() + 0.5,
                    getZ() + Math.sin(-angle * 0.7) * (r + 0.4), 0, 0.1, 0);
        }
    }

    private void performRitualFinal(ItemStack rewardStack) {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        serverLevel.sendParticles(ParticleTypes.SOUL, getX(), getY() + 0.5, getZ(), 200, 0.6, 0.8, 0.6, 0.2);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.5, getZ(), 120, 0.5, 0.7, 0.5, 0.15);
        serverLevel.sendParticles(ParticleTypes.FLASH, getX(), getY() + 0.5, getZ(), 3, 0, 0, 0, 0);

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(serverLevel);
        if (lightning != null) {
            lightning.moveTo(this.position());
            lightning.setVisualOnly(true);
            serverLevel.addFreshEntity(lightning);
        }

        serverLevel.playSound(null, this.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.BLOCKS, 1.2f, 0.5f);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 2.0f, 0.6f);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.5f, 0.8f);

        ItemEntity reward = new ItemEntity(serverLevel, getX(), getY() + 0.8, getZ(), rewardStack);
        reward.setNoPickUpDelay();
        reward.setDeltaMovement(0, 0.4, 0);
        serverLevel.addFreshEntity(reward);
        tighten(serverLevel);
        cancelRitual();
    }

    private void findGround(ServerLevel level) {
        if (!Float.isNaN(this.entityData.get(GROUND_Y))) return;
        BlockPos start = this.blockPosition();
        for (int dy = 0; dy <= 8; dy++) {
            BlockPos pos = start.below(dy);
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (!shape.isEmpty()) {
                this.entityData.set(GROUND_Y, (float) (pos.getY() + shape.max(Direction.Axis.Y)));
                return;
            }
        }
        this.entityData.set(GROUND_Y, (float) (getY() - 1.2D));
    }

    public double groundY() {
        float y = this.entityData.get(GROUND_Y);
        return Float.isNaN(y) ? getY() - 1.2D : y;
    }

    public boolean isRitualActive() {
        return this.entityData.get(RITUAL_ACTIVE);
    }

    public float ritualProgress() {
        return Math.min(1.0F, this.entityData.get(SOULS) / (float) Math.max(1, Config.SOUL_FORGE_SOULS.get()));
    }

    public int souls() {
        return this.entityData.get(SOULS);
    }

    public boolean recentlyDrained() {
        return this.tickCount - this.entityData.get(DRAINED_AT) < 10;
    }

    public boolean isTaut() {
        return this.tickCount < tautUntil;
    }

    public Vec3 heartPosition() {
        return this.position().add(0.0D, HEART_OFFSET, 0.0D);
    }

    public Vec3 chainAnchor(int index) {
        double a = Math.PI / 4.0D + index * Math.PI / 2.0D;
        return new Vec3(getX() + Math.cos(a) * CHAIN_RADIUS, groundY(), getZ() + Math.sin(a) * CHAIN_RADIUS);
    }

    public void tighten(ServerLevel level) {
        level.broadcastEntityEvent(this, EVENT_TAUT);
        level.playSound(null, this.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.5f, 0.5f);
        level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 2.0f, 0.6f);
    }

    public void snapChains(ServerLevel level) {
        ItemParticleOption links = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.CHAIN));
        Vec3 heart = heartPosition();
        for (int i = 0; i < 4; i++) {
            Vec3 dir = chainAnchor(i).subtract(heart);
            for (int k = 0; k < 10; k++) {
                Vec3 p = heart.add(dir.scale(k / 10.0D));
                level.sendParticles(links, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.15);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, heart.x, heart.y, heart.z, 1, 0, 0, 0, 0);
        level.sendParticles(new DustParticleOptions(COLOR_BLOOD, 2.2f), heart.x, heart.y, heart.z, 50, 0.4, 0.4, 0.4, 0.0);
        level.playSound(null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 2.0f, 0.5f);
        level.playSound(null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.5f, 0.4f);
    }

    public static void soulColumn(ServerLevel level, Vec3 base) {
        for (int i = 0; i < 40; i++) {
            double y = base.y + i * 0.15D;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, base.x, y, base.z, 2, 0.25, 0.05, 0.25, 0.01);
        }
        level.sendParticles(ParticleTypes.SOUL, base.x, base.y + 1.0D, base.z, 60, 0.4, 1.2, 0.4, 0.05);
        level.sendParticles(new DustParticleOptions(COLOR_SOUL, 1.8f), base.x, base.y + 1.0D, base.z, 40, 0.5, 1.0, 0.5, 0.0);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_TAUT) {
            tautUntil = this.tickCount + 20;
            return;
        }
        super.handleEntityEvent(id);
    }

    private void indexInWorld(ServerLevel level) {
        UUID owner = getOwnerUUID();
        if (owner != null) {
            SoulAnchorData.get(level).register(owner, this.blockPosition());
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && this.level() instanceof ServerLevel level) {
            SoulAnchorData.get(level).unregister(getOwnerUUID());
        }
        super.remove(reason);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (!hurt || this.level().isClientSide) return hurt;
        if (isRitualActive()) {
            if (source.getEntity() instanceof Enemy && this.level() instanceof ServerLevel level) drainSoul(level);
            return true;
        }

        UUID ownerUUID = getOwnerUUID();
        if (ownerUUID == null || this.level().getServer() == null) return true;
        Player owner = this.level().getServer().getPlayerList().getPlayer(ownerUUID);
        if (owner == null) return true;

        owner.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
        owner.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));

        if (this.tickCount - lastAttackWarning >= 100) {
            lastAttackWarning = this.tickCount;
            owner.sendSystemMessage(Component.translatable("message." + BARMain.MOD_ID + ".anchor_attacked")
                    .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
            owner.playNotifySound(SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.5f, 0.5f);
        }
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && isOwner(player)) {
            this.spawnAtLocation(ModItems.SOUL_ANCHOR.get());
            this.discard();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    public void setOwner(UUID uuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
        if (this.level() instanceof ServerLevel level && uuid != null) {
            SoulAnchorData.get(level).register(uuid, this.blockPosition());
            this.indexed = true;
        }
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.entityData.get(OWNER_UUID).orElse(null);
    }

    public boolean isOwner(Player player) {
        return player.getUUID().equals(getOwnerUUID());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (getOwnerUUID() != null) nbt.putUUID("OwnerUUID", getOwnerUUID());
        float ground = this.entityData.get(GROUND_Y);
        if (!Float.isNaN(ground)) nbt.putFloat("GroundY", ground);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.hasUUID("OwnerUUID")) setOwner(nbt.getUUID("OwnerUUID"));
        if (nbt.contains("GroundY")) this.entityData.set(GROUND_Y, nbt.getFloat("GroundY"));
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return Collections.emptyList();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
}
