package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

public class BloodGlobEntity extends ThrowableItemProjectile {
    private static final float DAMAGE = 4.0F;
    private static final int PUDDLE_TICKS = 80;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.7F, 0.03F, 0.05F), 1.2F);

    public BloodGlobEntity(EntityType<? extends BloodGlobEntity> type, Level level) {
        super(type, level);
    }

    public BloodGlobEntity(Level level, LivingEntity owner) {
        super(ModEntities.BLOOD_GLOB.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.BLOOD_CLOT.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(BLOOD, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity hit = result.getEntity();
        Entity owner = this.getOwner();
        if (hit == owner) return;
        hit.hurt(this.damageSources().thrown(this, owner), DAMAGE);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        AreaEffectCloud cloud = new AreaEffectCloud(level, getX(), getY(), getZ());
        if (this.getOwner() instanceof LivingEntity owner) cloud.setOwner(owner);
        cloud.setParticle(BLOOD);
        cloud.setRadius(1.8F);
        cloud.setDuration(PUDDLE_TICKS);
        cloud.setWaitTime(4);
        cloud.setRadiusPerTick(-0.9F / PUDDLE_TICKS);
        cloud.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), 40, 0));
        level.addFreshEntity(cloud);
        level.sendParticles(BLOOD, getX(), getY(), getZ(), 25, 0.4D, 0.2D, 0.4D, 0.0D);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 1.2F, 0.5F);
        this.discard();
    }
}
