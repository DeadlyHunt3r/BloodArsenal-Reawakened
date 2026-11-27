package com.deadlyhunter.bloodarsenalreawakened.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

public class EnderEchoEntity extends LivingEntity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(EnderEchoEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private int life = 80;

    public EnderEchoEntity(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER, Optional.empty());
    }

    public Optional<UUID> owner() {
        return this.entityData.get(OWNER);
    }

    public static void leave(ServerPlayer player, int seconds, EntityType<EnderEchoEntity> type) {
        if (seconds <= 0) return;
        ServerLevel level = player.serverLevel();
        EnderEchoEntity echo = type.create(level);
        if (echo == null) return;
        echo.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        echo.yBodyRot = player.yBodyRot;
        echo.yHeadRot = player.getYHeadRot();
        echo.entityData.set(OWNER, Optional.of(player.getUUID()));
        echo.life = seconds * 20;
        level.addFreshEntity(echo);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0D),
                m -> m.isAlive() && m.getTarget() == player)) {
            mob.setTarget(echo);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.random.nextInt(2) == 0) {
                this.level().addParticle(ParticleTypes.PORTAL, getRandomX(0.5D), getRandomY(), getRandomZ(0.5D),
                        (this.random.nextDouble() - 0.5D) * 0.5D, -this.random.nextDouble(), (this.random.nextDouble() - 0.5D) * 0.5D);
            }
            return;
        }
        if (--life <= 0) {
            ((ServerLevel) this.level()).sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0D, getZ(), 40, 0.3, 0.8, 0.3, 0.05);
            this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 1.6F);
            this.discard();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0D, getZ(), 6, 0.3, 0.6, 0.3, 0.02);
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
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

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
