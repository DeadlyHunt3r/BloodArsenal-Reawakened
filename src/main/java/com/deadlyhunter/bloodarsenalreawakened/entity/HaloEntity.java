package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class HaloEntity extends Projectile implements ItemSupplier {
    private static final int MAX_AGE = 140;
    private static final double SPEED = 0.85D;

    private Vec3 target = Vec3.ZERO;
    private boolean returning;
    private int age;
    private final Set<UUID> hit = new HashSet<>();

    public HaloEntity(EntityType<? extends HaloEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public HaloEntity(Level level, LivingEntity owner, Vec3 target) {
        this(ModEntities.HALO.get(), level);
        this.setOwner(owner);
        this.target = target;
        this.setPos(owner.getX(), owner.getEyeY(), owner.getZ());
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
            return;
        }
        Entity owner = this.getOwner();
        if (owner == null || !owner.isAlive() || ++age > MAX_AGE) {
            this.discard();
            return;
        }
        Vec3 goal = returning ? owner.position().add(0.0D, owner.getBbHeight() * 0.7D, 0.0D) : target;
        Vec3 diff = goal.subtract(this.position());
        if (!returning && diff.length() < 1.0D) {
            returning = true;
            hit.clear();
            this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 1.4F, 1.6F);
        } else if (returning && diff.length() < 1.6D) {
            this.discard();
            return;
        }
        Vec3 velocity = diff.lengthSqr() > 1.0E-4D ? diff.normalize().scale(SPEED) : Vec3.ZERO;
        this.setDeltaMovement(velocity);
        this.setPos(this.position().add(velocity));

        float damage = Config.ANGEL_HALO_DAMAGE.get().floatValue();
        LivingEntity source = owner instanceof LivingEntity living ? living : null;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6D))) {
            if (e == owner || !e.isAlive() || e.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion")) continue;
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (!hit.add(e.getUUID())) continue;
            e.hurt(this.damageSources().mobProjectile(this, source), damage);
            e.setDeltaMovement(e.getDeltaMovement().add(velocity.normalize().scale(0.6D)).add(0.0D, 0.25D, 0.0D));
            e.hurtMarked = true;
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FLASH, e.getX(), e.getY() + 1.0D, e.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (age % 6 == 0) {
            this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.8F, 1.8F);
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.age = MAX_AGE;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.SERAPH_HALO.get());
    }
}
