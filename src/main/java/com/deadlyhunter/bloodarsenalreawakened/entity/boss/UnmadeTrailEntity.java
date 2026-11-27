package com.deadlyhunter.bloodarsenalreawakened.entity.boss;

import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UnmadeTrailEntity extends LivingEntity {
    private static final DustParticleOptions VOID_DUST = new DustParticleOptions(new Vector3f(0.7F, 0.3F, 0.95F), 1.2F);
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(UnmadeTrailEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private final List<Vec3> path = new ArrayList<>();
    private int step;
    private int hitCooldown;
    private float damage = 5.0F;

    public UnmadeTrailEntity(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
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

    public void setup(ServerPlayer owner, List<Vec3> path, float damage) {
        this.entityData.set(OWNER, Optional.of(owner.getUUID()));
        this.path.clear();
        this.path.addAll(path);
        this.damage = damage;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (step >= path.size()) {
            level.sendParticles(VOID_DUST, getX(), getY() + 1.0D, getZ(), 30, 0.3, 0.8, 0.3, 0.0);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 1.0F, 1.4F);
            this.discard();
            return;
        }
        Vec3 next = path.get(step++);
        Vec3 delta = next.subtract(position());
        if (delta.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Math.atan2(delta.z, delta.x) * (180.0D / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
        this.setPos(next.x, next.y, next.z);
        if (this.tickCount % 2 == 0) level.sendParticles(VOID_DUST, getX(), getY() + 0.2D, getZ(), 2, 0.2, 0.1, 0.2, 0.0);
        if (hitCooldown > 0) {
            hitCooldown--;
            return;
        }
        Player owner = owner().map(level::getPlayerByUUID).orElse(null);
        if (owner == null || !owner.isAlive() || owner.isCreative() || owner.isSpectator()) return;
        if (owner.getBoundingBox().intersects(this.getBoundingBox().deflate(0.1D))) {
            owner.hurt(this.damageSources().magic(), damage);
            hitCooldown = 15;
            level.sendParticles(VOID_DUST, owner.getX(), owner.getY() + 1.0D, owner.getZ(), 20, 0.3, 0.5, 0.3, 0.0);
            level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.0F, 0.6F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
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
