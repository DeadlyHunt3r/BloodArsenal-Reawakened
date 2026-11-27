package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.UUID;

public class GuillotineEntity extends Entity {
    public static final int HOVER_TICKS = 22;
    public static final int FALL_TICKS = 5;
    public static final int LINGER_TICKS = 12;
    public static final double HOVER_HEIGHT = 7.0D;

    private static final EntityDataAccessor<Integer> TARGET =
            SynchedEntityData.defineId(GuillotineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TICK =
            SynchedEntityData.defineId(GuillotineEntity.class, EntityDataSerializers.INT);

    private UUID owner;
    private float multiplier = 1.0F;
    private Vec3 lastTargetPos;
    private double lastTargetTop;

    public GuillotineEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void drop(ServerLevel level, ServerPlayer owner, LivingEntity target, float multiplier) {
        GuillotineEntity blade = new GuillotineEntity(ModEntities.GUILLOTINE.get(), level);
        blade.owner = owner.getUUID();
        blade.multiplier = multiplier;
        blade.entityData.set(TARGET, target.getId());
        blade.lastTargetPos = target.position();
        blade.lastTargetTop = target.getBbHeight();
        blade.setPos(target.getX(), target.getY() + target.getBbHeight() + HOVER_HEIGHT, target.getZ());
        level.addFreshEntity(blade);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.5F, 0.5F);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TARGET, -1);
        this.entityData.define(TICK, 0);
    }

    public int ticksElapsed() {
        return this.entityData.get(TICK);
    }

    public LivingEntity target() {
        Entity entity = this.level().getEntity(this.entityData.get(TARGET));
        return entity instanceof LivingEntity living ? living : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        ServerLevel level = (ServerLevel) this.level();
        int t = ticksElapsed() + 1;
        this.entityData.set(TICK, t);

        LivingEntity target = target();
        if (target != null && target.isAlive() && t <= HOVER_TICKS + FALL_TICKS) {
            lastTargetPos = target.position();
            lastTargetTop = target.getBbHeight();
        }
        if (lastTargetPos == null) {
            this.discard();
            return;
        }

        if (t <= HOVER_TICKS) {
            setPos(lastTargetPos.x, lastTargetPos.y + lastTargetTop + HOVER_HEIGHT, lastTargetPos.z);
            if (t % 4 == 0) {
                level.sendParticles(new DustParticleOptions(new Vector3f(0.7F, 0.0F, 0.05F), 1.4F),
                        getX(), getY(), getZ(), 4, 0.3, 0.3, 0.3, 0.0);
            }
            if (t == HOVER_TICKS) {
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 2.0F, 0.4F);
            }
            return;
        }

        if (t <= HOVER_TICKS + FALL_TICKS) {
            float f = (t - HOVER_TICKS) / (float) FALL_TICKS;
            double top = lastTargetPos.y + lastTargetTop;
            setPos(lastTargetPos.x, Mth.lerp(f * f, top + HOVER_HEIGHT, top - 0.3D), lastTargetPos.z);
            if (t == HOVER_TICKS + FALL_TICKS) impact(level, target);
            return;
        }

        if (t >= HOVER_TICKS + FALL_TICKS + LINGER_TICKS) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 8, 0.2, 0.4, 0.2, 0.01);
            this.discard();
        }
    }

    private void impact(ServerLevel level, LivingEntity target) {
        ServerPlayer player = owner == null ? null : (ServerPlayer) level.getPlayerByUUID(owner);
        Vec3 at = lastTargetPos;
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.6F, 0.5F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.5F, 0.6F);
        level.sendParticles(new DustParticleOptions(new Vector3f(0.75F, 0.0F, 0.04F), 2.4F),
                at.x, at.y + lastTargetTop * 0.6D, at.z, 60, 0.6, 0.6, 0.6, 0.0);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                at.x, at.y + 0.2D, at.z, 40, 0.8, 0.1, 0.8, 0.15);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + lastTargetTop * 0.5D, at.z, 1, 0, 0, 0, 0);

        if (target == null || !target.isAlive() || player == null) return;

        double missing = target.getMaxHealth() - target.getHealth();
        if (target.getMaxHealth() > Config.GUILLOTINE_BOSS_HEALTH.get()) {
            missing = Math.min(missing, Config.GUILLOTINE_BOSS_MISSING_CAP.get());
        }
        float damage = (float) ((Config.GUILLOTINE_DAMAGE.get() + missing * Config.GUILLOTINE_MISSING_HEALTH.get()) * multiplier);
        target.invulnerableTime = 0;
        target.hurt(player.damageSources().playerAttack(player), damage);

        if (!target.isAlive()) {
            int gain = Config.EXECUTE_LP_GAIN.get();
            if (gain > 0) {
                SoulNetwork network = NetworkHelper.getSoulNetwork(player);
                network.add(SoulTicket.item(new ItemStack(ModItems.BLOOD_BOUND_EXECUTIONER.get()), gain),
                        NetworkHelper.getCurrentMaxOrb(network));
            }
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".executed", gain)
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, at.x, at.y + 1.0D, at.z, 15, 0.3, 0.3, 0.3, 0.1);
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
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
