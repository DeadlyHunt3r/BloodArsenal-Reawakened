package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.HollowThrallEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.GateLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class SacrificialRitualEntity extends Entity {
    public static final double SACRIFICE_RADIUS = 8.0D;
    public static final int VILLAGER_BLOOD = 12;
    public static final int THRALL_THEFT = 5;
    private static final int WAVE_INTERVAL = 220;
    private static final String MINION = BARMain.MOD_ID + ":minion";
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.6F, 0.02F, 0.05F), 1.2F);

    private UUID ownerUUID;
    private BlockPos center;
    private int blood;
    private int waveTimer = 120;
    private int shownCells = -1;
    private final List<UUID> thralls = new ArrayList<>();
    private final ServerBossEvent bar = new ServerBossEvent(
            Component.translatable("ritual." + BARMain.MOD_ID + ".crimson_well").withStyle(ChatFormatting.DARK_RED),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    public SacrificialRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.bar.setDarkenScreen(true);
    }

    public void setOwner(UUID uuid) { this.ownerUUID = uuid; }
    public UUID getOwnerUUID() { return ownerUUID; }

    public void setCenter(BlockPos center) {
        this.center = center.immutable();
        this.setPos(center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D);
    }

    @Override
    protected void defineSynchedData() {
    }

    private int needed() {
        return Config.CRIMSON_WELL_BLOOD.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (center == null) center = this.blockPosition();

        if (this.tickCount % 20 == 0) {
            String problem = GateLayout.wellProblem(level, center);
            if (problem != null && !"well_pit".equals(problem)) {
                collapse(level, problem);
                return;
            }
            updateBar(level);
        }

        rain(level);
        tickThralls(level);
        updatePool(level);

        Player owner = owner(level);
        if (owner != null && owner.distanceToSqr(this) < 32 * 32 && --waveTimer <= 0) {
            spawnWave(level, owner);
            waveTimer = WAVE_INTERVAL - Math.min(120, blood);
        }

        if (blood >= needed()) complete(level);
    }

    private Player owner(ServerLevel level) {
        return ownerUUID == null ? null : level.getPlayerByUUID(ownerUUID);
    }

    public static void onDeath(LivingEntity victim) {
        if (!(victim.level() instanceof ServerLevel level) || victim instanceof Player) return;
        if (victim.getPersistentData().getBoolean(MINION)) return;
        AABB box = victim.getBoundingBox().inflate(SACRIFICE_RADIUS);
        for (SacrificialRitualEntity rite : level.getEntitiesOfClass(SacrificialRitualEntity.class, box)) {
            rite.feed(level, victim);
            return;
        }
    }

    private void feed(ServerLevel level, LivingEntity victim) {
        int gained = victim instanceof AbstractVillager || victim instanceof AbstractIllager || victim instanceof Witch
                ? VILLAGER_BLOOD : Math.max(1, Math.round(victim.getMaxHealth() / 6.0F));
        blood = Math.min(needed(), blood + gained);
        Vec3 from = victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D);
        Vec3 to = this.position();
        for (int i = 0; i < 24; i++) {
            Vec3 p = from.add(to.subtract(from).scale(i / 24.0D));
            level.sendParticles(BLOOD, p.x, p.y + Math.sin(i / 24.0D * Math.PI) * 1.5D, p.z, 2, 0.05D, 0.05D, 0.05D, 0.0D);
        }
        level.playSound(null, center, SoundEvents.HONEY_DRINK, SoundSource.HOSTILE, 1.5F, 0.4F);
        updateBar(level);
    }

    private void rain(ServerLevel level) {
        if (this.tickCount % 2 != 0) return;
        double radius = 10.0D;
        for (int i = 0; i < 4; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = this.random.nextDouble() * radius;
            level.sendParticles(ParticleTypes.FALLING_DRIPSTONE_LAVA, getX() + Math.cos(a) * r, getY() + 8.0D + this.random.nextDouble() * 4.0D,
                    getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.tickCount % 10 == 0) {
            for (BlockPos p : GateLayout.pillars(center)) {
                level.sendParticles(BLOOD, p.getX() + 0.5D, p.getY() + 1.1D, p.getZ() + 0.5D, 3, 0.1D, 0.2D, 0.1D, 0.0D);
            }
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 0.5D, getZ(), 1, 0.6D, 0.2D, 0.6D, 0.01D);
        }
    }

    private void updatePool(ServerLevel level) {
        int cells = Math.min(9, blood * 9 / Math.max(1, needed()));
        if (cells == shownCells) return;
        shownCells = cells;
        List<BlockPos> pit = GateLayout.pitCells(center);
        for (int i = 0; i < pit.size(); i++) {
            BlockPos p = pit.get(i);
            boolean full = i < cells;
            boolean isBlood = level.getBlockState(p).is(ModBlocks.ABYSSAL_BLOOD.get());
            if (full && !isBlood) {
                level.setBlock(p, ModBlocks.ABYSSAL_BLOOD.get().defaultBlockState(), 3);
                level.sendParticles(BLOOD, p.getX() + 0.5D, p.getY() + 0.8D, p.getZ() + 0.5D, 12, 0.3D, 0.2D, 0.3D, 0.0D);
            } else if (!full && isBlood) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private void spawnWave(ServerLevel level, Player owner) {
        int alive = thralls.size();
        int max = Config.CRIMSON_WELL_MAX_THRALLS.get();
        int count = Math.min(max - alive, 1 + this.random.nextInt(2) + blood / 50);
        for (int i = 0; i < count; i++) {
            HollowThrallEntity thrall = ModEntities.HOLLOW_THRALL.get().create(level);
            if (thrall == null) continue;
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 7.0D + this.random.nextDouble() * 4.0D;
            BlockPos cell = GateLayout.standNear(level, BlockPos.containing(getX() + Math.cos(a) * r, center.getY() + 1, getZ() + Math.sin(a) * r));
            thrall.moveTo(cell.getX() + 0.5D, cell.getY(), cell.getZ() + 0.5D, (float) Math.toDegrees(a) + 90.0F, 0.0F);
            thrall.finalizeSpawn(level, level.getCurrentDifficultyAt(cell), MobSpawnType.MOB_SUMMONED, null, null);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, cell.getX() + 0.5D, cell.getY() + 0.2D, cell.getZ() + 0.5D, 15, 0.4D, 0.2D, 0.4D, 0.02D);
            thrall.getPersistentData().putBoolean(MINION, true);
            thrall.setPersistenceRequired();
            level.addFreshEntity(thrall);
            thralls.add(thrall.getUUID());
            level.sendParticles(BLOOD, thrall.getX(), thrall.getY() + 1.0D, thrall.getZ(), 30, 0.4D, 0.8D, 0.4D, 0.0D);
        }
        if (count > 0) {
            level.playSound(null, center, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
            level.playSound(null, center, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.4F, 0.5F);
            owner.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".well_thralls")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
        }
    }

    private void tickThralls(ServerLevel level) {
        Iterator<UUID> it = thralls.iterator();
        while (it.hasNext()) {
            Entity e = level.getEntity(it.next());
            if (!(e instanceof HollowThrallEntity thrall) || !thrall.isAlive()) {
                it.remove();
                continue;
            }
            double dx = thrall.getX() - getX();
            double dz = thrall.getZ() - getZ();
            double flat = dx * dx + dz * dz;
            if (flat < 2.6D && Math.abs(thrall.getY() - center.getY()) < 2.0D) {
                blood = Math.max(0, blood - THRALL_THEFT);
                level.sendParticles(BLOOD, thrall.getX(), thrall.getY() + 1.0D, thrall.getZ(), 40, 0.4D, 0.6D, 0.4D, 0.0D);
                level.playSound(null, center, SoundEvents.GENERIC_DRINK, SoundSource.HOSTILE, 1.5F, 0.5F);
                thrall.discard();
                it.remove();
                updateBar(level);
                continue;
            }
            if (this.tickCount % 20 == 0) {
                LivingEntity target = thrall.getTarget();
                if (target == null || target.distanceToSqr(thrall) > 36.0D) {
                    thrall.setTarget(null);
                    thrall.getNavigation().moveTo(getX(), center.getY(), getZ(), 1.1D);
                }
            }
        }
    }

    private void updateBar(ServerLevel level) {
        bar.setProgress(Math.min(1.0F, blood / (float) needed()));
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(this) < 40 * 40) bar.addPlayer(p);
            else bar.removePlayer(p);
        }
    }

    private void complete(ServerLevel level) {
        Player owner = owner(level);
        int cost = Config.CRIMSON_WELL_LP.get();
        if (cost > 0) {
            if (owner == null) return;
            SoulNetwork network = NetworkHelper.getSoulNetwork(owner);
            if (network.getCurrentEssence() < cost) {
                if (this.tickCount % 60 == 0) {
                    owner.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".gate_needs_lp", cost)
                            .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC), true);
                }
                return;
            }
            network.syphon(SoulTicket.item(new ItemStack(ModItems.DORMANT_ABYSSAL_CORE.get()), cost));
        }
        killThralls(level);
        for (BlockPos p : GateLayout.pitCells(center)) level.setBlock(p, ModBlocks.ABYSSAL_BLOOD.get().defaultBlockState(), 3);
        level.playSound(null, center, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.6F, 0.6F);
        level.playSound(null, center, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 1.4F, 0.6F);
        level.sendParticles(BLOOD, getX(), getY() + 1.0D, getZ(), 300, 1.5D, 2.0D, 1.5D, 0.0D);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.5D, getZ(), 80, 1.2D, 0.6D, 1.2D, 0.05D);
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(this) < 40 * 40) {
                p.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".well_complete")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
            }
        }
        level.addFreshEntity(DimensionGateEntity.create(level, center, false, ownerUUID));
        bar.removeAllPlayers();
        this.discard();
    }

    private void collapse(ServerLevel level, String problem) {
        killThralls(level);
        for (BlockPos p : GateLayout.pitCells(center)) {
            if (level.getBlockState(p).is(ModBlocks.ABYSSAL_BLOOD.get())) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.5D, getZ(), new ItemStack(ModItems.DORMANT_ABYSSAL_CORE.get()));
        level.addFreshEntity(drop);
        level.playSound(null, center, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.0F, 0.5F);
        Player owner = owner(level);
        if (owner != null) {
            owner.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".well_broken",
                    Component.translatable("ritual." + BARMain.MOD_ID + ".problem." + problem)).withStyle(ChatFormatting.RED, ChatFormatting.ITALIC), true);
        }
        bar.removeAllPlayers();
        this.discard();
    }

    private void killThralls(ServerLevel level) {
        for (UUID id : thralls) {
            Entity e = level.getEntity(id);
            if (e != null && e.isAlive()) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, e.getX(), e.getY() + 0.8D, e.getZ(), 10, 0.3D, 0.5D, 0.3D, 0.01D);
                e.discard();
            }
        }
        thralls.clear();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level().isClientSide) return InteractionResult.SUCCESS;
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.PASS;
        boolean owner = ownerUUID == null || player.getUUID().equals(ownerUUID);
        if (player.isShiftKeyDown() && owner) {
            collapse(level, "cancelled");
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".well_progress", blood, needed())
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        super.remove(reason);
    }

    @Override public boolean isPickable() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean hurt(DamageSource source, float amount) { return false; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) this.ownerUUID = tag.getUUID("Owner");
        if (tag.contains("Center")) this.center = NbtUtils.readBlockPos(tag.getCompound("Center"));
        this.blood = tag.getInt("Blood");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
        if (center != null) tag.put("Center", NbtUtils.writeBlockPos(center));
        tag.putInt("Blood", blood);
    }
}
