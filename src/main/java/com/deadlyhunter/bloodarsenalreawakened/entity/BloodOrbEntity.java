package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.RisenDevilEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

public class BloodOrbEntity extends AbstractHurtingProjectile implements ItemSupplier {
    private static final DustParticleOptions TRAIL = new DustParticleOptions(new Vector3f(0.6F, 0.02F, 0.04F), 1.4F);

    public BloodOrbEntity(EntityType<? extends BloodOrbEntity> type, Level level) {
        super(type, level);
    }

    public BloodOrbEntity(Level level, LivingEntity owner, double dx, double dy, double dz) {
        super(ModEntities.BLOOD_ORB.get(), owner, dx, dy, dz, level);
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return TRAIL;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) return;
        Entity hit = result.getEntity();
        if (hit instanceof RisenDevilEntity || hit == this.getOwner()) return;
        if (hit.getPersistentData().getBoolean(BARMain.MOD_ID + ":minion")) return;
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        if (hit.hurt(this.damageSources().mobProjectile(this, owner), Config.DEVIL_ORB_DAMAGE.get().floatValue())
                && hit instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 1), owner);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(TRAIL, getX(), getY(), getZ(), 30, 0.4D, 0.4D, 0.4D, 0.0D);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
            this.discard();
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
    public ItemStack getItem() {
        return new ItemStack(ModItems.BLOOD_CLOT.get());
    }
}
