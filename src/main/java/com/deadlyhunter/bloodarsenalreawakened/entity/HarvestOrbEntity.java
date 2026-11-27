package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.UUID;

public class HarvestOrbEntity extends Entity {
    private static final DustParticleOptions CORE = new DustParticleOptions(new Vector3f(1.0F, 0.12F, 0.15F), 1.6F);
    private static final DustParticleOptions TRAIL = new DustParticleOptions(new Vector3f(0.55F, 0.0F, 0.04F), 1.0F);
    private static final int DELAY = 8;
    private static final int LIFETIME = 200;

    private UUID owner;

    public HarvestOrbEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        this.setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.2D, 0.25D, (this.random.nextDouble() - 0.5D) * 0.2D);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(CORE, getX(), getY(), getZ(), 0, 0, 0);
            this.level().addParticle(TRAIL, getX() + (this.random.nextDouble() - 0.5D) * 0.2D, getY(),
                    getZ() + (this.random.nextDouble() - 0.5D) * 0.2D, 0, 0, 0);
            return;
        }

        ServerLevel level = (ServerLevel) this.level();
        ServerPlayer player = owner == null ? null : (ServerPlayer) level.getPlayerByUUID(owner);
        if (player == null || !player.isAlive() || this.tickCount > LIFETIME || player.distanceToSqr(this) > 64.0D * 64.0D) {
            this.discard();
            return;
        }

        Vec3 motion = getDeltaMovement();
        if (this.tickCount > DELAY) {
            Vec3 to = player.position().add(0.0D, player.getBbHeight() * 0.6D, 0.0D).subtract(position());
            double distance = to.length();
            if (distance < 0.8D) {
                collect(level, player);
                return;
            }
            double speed = Math.min(1.2D, 0.15D + (this.tickCount - DELAY) * 0.03D);
            motion = motion.scale(0.6D).add(to.normalize().scale(speed * 0.4D));
        } else {
            motion = motion.scale(0.85D);
        }
        this.setDeltaMovement(motion);
        this.setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);
    }

    private void collect(ServerLevel level, ServerPlayer player) {
        int gain = Config.SCYTHE_LP_PER_KILL.get();
        if (gain > 0) {
            SoulNetwork network = NetworkHelper.getSoulNetwork(player);
            network.add(SoulTicket.item(new ItemStack(ModItems.SANGUINE_SCYTHE.get()), gain), NetworkHelper.getCurrentMaxOrb(network));
        }
        float heal = Config.HARVEST_HEAL.get().floatValue();
        if (heal > 0.0F) player.heal(heal);
        level.sendParticles(CORE, player.getX(), player.getY() + 1.0D, player.getZ(), 12, 0.3, 0.4, 0.3, 0.0);
        level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 2.0D, player.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 0.6F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4F, 0.5F);
        this.discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
    }
}
