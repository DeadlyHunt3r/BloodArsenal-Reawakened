package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.util.DimensionTeleporter;
import com.deadlyhunter.bloodarsenalreawakened.world.GateLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class DimensionGateEntity extends Entity {
    public static final int TRAVEL_TICKS = 40;
    public static final int LIFT_TICKS = 60;
    private static final double LIFT_HEIGHT = 14.0D;
    private static final String COOLDOWN = BARMain.MOD_ID + ":gate_cooldown";
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.55F, 0.02F, 0.05F), 1.4F);

    private static final EntityDataAccessor<Boolean> LIGHT =
            SynchedEntityData.defineId(DimensionGateEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DORMANT =
            SynchedEntityData.defineId(DimensionGateEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID ownerUUID;
    private BlockPos center;
    private ResourceKey<Level> linkDimension;
    private BlockPos linkCenter;
    private final Map<UUID, Integer> travellers = new HashMap<>();

    public DimensionGateEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static DimensionGateEntity create(Level level, BlockPos center, boolean light, UUID owner) {
        DimensionGateEntity gate = new DimensionGateEntity(ModEntities.DIMENSION_GATE.get(), level);
        gate.center = center.immutable();
        gate.ownerUUID = owner;
        gate.entityData.set(LIGHT, light);
        gate.setPos(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D);
        return gate;
    }

    public void link(ResourceKey<Level> dimension, BlockPos otherCenter) {
        this.linkDimension = dimension;
        this.linkCenter = otherCenter.immutable();
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(LIGHT, false);
        this.entityData.define(DORMANT, false);
    }

    public boolean isLight() { return this.entityData.get(LIGHT); }
    public boolean isDormant() { return this.entityData.get(DORMANT); }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (center == null) center = this.blockPosition();

        if (this.tickCount % 40 == 0) {
            boolean intact = isLight() ? GateLayout.prismsAligned(level, center) : GateLayout.pillarsStand(level, center);
            if (intact == isDormant()) {
                this.entityData.set(DORMANT, !intact);
                level.playSound(null, center, intact ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
                        SoundSource.BLOCKS, 1.2F, isLight() ? 1.3F : 0.5F);
            }
        }
        if (isDormant()) {
            if (this.tickCount % 20 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.6D, getZ(), 6, 0.6D, 0.2D, 0.6D, 0.01D);
            }
            travellers.clear();
            return;
        }
        ambient(level);
        tickTravellers(level);
    }

    private void ambient(ServerLevel level) {
        if (this.tickCount % 3 != 0) return;
        if (isLight()) {
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.2D + this.random.nextDouble() * 4.0D, getZ(), 2, 0.25D, 0.4D, 0.25D, 0.01D);
        } else {
            level.sendParticles(BLOOD, getX(), getY() + 0.9D, getZ(), 3, 1.0D, 0.1D, 1.0D, 0.0D);
            if (this.random.nextInt(4) == 0) {
                level.sendParticles(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, getX(), getY() + 1.4D, getZ(), 1, 1.0D, 0.3D, 1.0D, 0.0D);
            }
        }
    }

    private AABB triggerBox() {
        if (isLight()) {
            return new AABB(center.getX() - 0.1D, center.getY(), center.getZ() - 0.1D, center.getX() + 1.1D, center.getY() + 3.0D, center.getZ() + 1.1D);
        }
        return new AABB(center.getX() - 1.0D, center.getY(), center.getZ() - 1.0D, center.getX() + 2.0D, center.getY() + 0.9D, center.getZ() + 2.0D);
    }

    private AABB carryBox() {
        if (!isLight()) return triggerBox();
        return new AABB(center).inflate(2.5D, 0.0D, 2.5D).expandTowards(0.0D, LIFT_HEIGHT + 4.0D, 0.0D);
    }

    private void tickTravellers(ServerLevel level) {
        long now = level.getGameTime();
        AABB entry = triggerBox();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, carryBox(), p -> p.isAlive() && !p.isSpectator())) {
            if (player.getPersistentData().getLong(COOLDOWN) > now) continue;
            boolean carried = travellers.containsKey(player.getUUID());
            if (!carried && !player.getBoundingBox().intersects(entry)) continue;
            int t = travellers.getOrDefault(player.getUUID(), 0) + 1;
            travellers.put(player.getUUID(), t);
            if (isLight()) {
                lift(level, player, t);
            } else {
                player.setDeltaMovement(player.getDeltaMovement().multiply(0.3D, 1.0D, 0.3D));
                if (t == 1) player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
                level.sendParticles(BLOOD, player.getX(), player.getY() + 0.8D, player.getZ(), 6, 0.3D, 0.6D, 0.3D, 0.0D);
            }
            if (t == 1) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        isLight() ? SoundEvents.BEACON_AMBIENT : SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.5F, isLight() ? 1.4F : 0.5F);
            }
            int needed = isLight() ? LIFT_TICKS : TRAVEL_TICKS;
            if (t >= needed) {
                travellers.remove(player.getUUID());
                if (isLight()) {
                    level.sendParticles(ParticleTypes.FLASH, player.getX(), player.getY() + 1.0D, player.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    player.removeEffect(MobEffects.LEVITATION);
                }
                travel(level, player);
            }
        }
        AABB keep = carryBox();
        Iterator<Map.Entry<UUID, Integer>> it = travellers.entrySet().iterator();
        while (it.hasNext()) {
            Player p = level.getPlayerByUUID(it.next().getKey());
            if (p == null || !p.isAlive() || !p.getBoundingBox().intersects(keep)) it.remove();
        }
    }

    private void lift(ServerLevel level, ServerPlayer player, int t) {
        double pullX = (center.getX() + 0.5D - player.getX()) * 0.25D;
        double pullZ = (center.getZ() + 0.5D - player.getZ()) * 0.25D;
        double rise = Math.min(0.35D, 0.1D + t * 0.004D);
        player.setDeltaMovement(pullX, rise, pullZ);
        player.hurtMarked = true;
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10, 3, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.5D, player.getZ(), 6, 0.3D, 0.8D, 0.3D, 0.03D);
        if (t % 10 == 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2F, 0.8F + t / 60.0F);
        }
    }

    private void travel(ServerLevel level, ServerPlayer player) {
        boolean inTrial = level.dimension() == ModDimensions.BLACK_VOID || level.dimension() == ModDimensions.WHITE_DAY;
        ResourceKey<Level> targetKey = inTrial ? linkDimension : (isLight() ? ModDimensions.WHITE_DAY : ModDimensions.BLACK_VOID);
        if (targetKey == null) targetKey = Level.OVERWORLD;
        ServerLevel target = level.getServer().getLevel(targetKey);
        if (target == null) return;

        if (!inTrial && (linkCenter == null || linkDimension != targetKey)) {
            BlockPos spawn = DimensionTeleporter.findSafeSpawn(target, this.random);
            BlockPos otherCenter = isLight() ? spawn : spawn.below();
            link(targetKey, otherCenter);
        }
        if (!inTrial) ensureReturnGate(level, target);

        BlockPos dest = linkCenter != null ? linkCenter : target.getSharedSpawnPos();
        BlockPos arrival = GateLayout.standNear(target, isLight() ? dest.south(2) : dest.offset(0, 1, -3));
        player.getPersistentData().putLong(COOLDOWN, level.getGameTime() + 100);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                isLight() ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 1.2F, isLight() ? 1.6F : 0.5F);
        DimensionTeleporter.sendToExact(player, target, arrival.getX() + 0.5D, arrival.getY(), arrival.getZ() + 0.5D,
                player.getYRot(), player.getXRot());
        player.getPersistentData().putLong(COOLDOWN, target.getGameTime() + 100);
        if (isLight()) player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false));
        target.playSound(null, arrival, isLight() ? SoundEvents.BEACON_POWER_SELECT : SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.5F, isLight() ? 1.2F : 0.6F);
    }

    private void ensureReturnGate(ServerLevel home, ServerLevel target) {
        target.getChunk(linkCenter.getX() >> 4, linkCenter.getZ() >> 4);
        boolean exists = !target.getEntitiesOfClass(DimensionGateEntity.class, new AABB(linkCenter).inflate(3.0D)).isEmpty();
        if (exists) return;
        if (isLight()) GateLayout.buildLadder(target, linkCenter);
        else GateLayout.buildWell(target, linkCenter);
        DimensionGateEntity back = create(target, linkCenter, isLight(), ownerUUID);
        back.link(home.dimension(), center);
        target.addFreshEntity(back);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level().isClientSide) return InteractionResult.SUCCESS;
        boolean owner = ownerUUID == null || player.getUUID().equals(ownerUUID);
        boolean home = this.level().dimension() != ModDimensions.BLACK_VOID && this.level().dimension() != ModDimensions.WHITE_DAY;
        if (player.isShiftKeyDown() && owner && home && isDormant()) {
            ItemStack core = new ItemStack(isLight() ? ModItems.ASCENDANT_CORE.get() : ModItems.DORMANT_ABYSSAL_CORE.get());
            ItemEntity drop = new ItemEntity(this.level(), getX(), getY() + 1.0D, getZ(), core);
            this.level().addFreshEntity(drop);
            this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 0.6F);
            this.discard();
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + (isDormant() ? ".gate_dormant" : ".gate_enter"))
                .withStyle(isLight() ? ChatFormatting.GOLD : ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
        return InteractionResult.SUCCESS;
    }

    @Override public boolean isPickable() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean hurt(DamageSource source, float amount) { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 256.0D * 256.0D; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(LIGHT, tag.getBoolean("Light"));
        this.entityData.set(DORMANT, tag.getBoolean("Dormant"));
        if (tag.hasUUID("Owner")) this.ownerUUID = tag.getUUID("Owner");
        if (tag.contains("Center")) this.center = NbtUtils.readBlockPos(tag.getCompound("Center"));
        if (tag.contains("LinkDimension")) {
            this.linkDimension = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("LinkDimension")));
            this.linkCenter = NbtUtils.readBlockPos(tag.getCompound("LinkCenter"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Light", isLight());
        tag.putBoolean("Dormant", isDormant());
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
        if (center != null) tag.put("Center", NbtUtils.writeBlockPos(center));
        if (linkDimension != null && linkCenter != null) {
            tag.putString("LinkDimension", linkDimension.location().toString());
            tag.put("LinkCenter", NbtUtils.writeBlockPos(linkCenter));
        }
    }
}
