package com.deadlyhunter.bloodarsenalreawakened.combat;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.HarvestOrbEntity;
import com.deadlyhunter.bloodarsenalreawakened.item.SanguineScytheItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WeaponEvents {
    private static final String BLEEDER = BARMain.MOD_ID + "_bleeder";
    private static final DustParticleOptions SLASH = new DustParticleOptions(new Vector3f(0.9F, 0.05F, 0.1F), 1.3F);
    private static final Map<Player, Float> STRENGTH = new WeakHashMap<>();

    public static float lastStrength(Player player) {
        return STRENGTH.getOrDefault(player, 1.0F);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        float strength = player.getAttackStrengthScale(0.5F);
        STRENGTH.put(player, strength);
        if (strength < 0.85F) return;
        if (!(player.getMainHandItem().getItem() instanceof SanguineScytheItem)) return;
        if (!(event.getTarget() instanceof LivingEntity main)) return;
        cleave(player, main);
    }

    private static void cleave(Player player, LivingEntity main) {
        ServerLevel level = (ServerLevel) player.level();
        double range = Config.SCYTHE_CLEAVE_RANGE.get();
        float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) * Config.SCYTHE_CLEAVE_FRACTION.get());
        Vec3 look = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();

        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range, 1.0D, range),
                e -> e != player && e != main && e.isAlive() && isFoe(player, e))) {
            Vec3 to = other.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
            if (to.lengthSqr() > range * range || to.lengthSqr() < 1.0E-4D) continue;
            if (to.normalize().dot(look) < 0.45D) continue;
            other.hurt(player.damageSources().playerAttack(player), damage);
            bleed(other, player);
        }

        double base = Math.atan2(look.z, look.x);
        double y = player.getY() + player.getBbHeight() * 0.55D;
        for (int i = 0; i <= 18; i++) {
            double a = base - 1.1D + 2.2D * i / 18.0D;
            for (double r = 1.4D; r <= range; r += 0.7D) {
                level.sendParticles(SLASH, player.getX() + Math.cos(a) * r, y + (i - 9) * 0.02D, player.getZ() + Math.sin(a) * r,
                        1, 0, 0, 0, 0);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    public static boolean isFoe(Player player, LivingEntity entity) {
        if (entity instanceof Player || entity instanceof ArmorStand) return false;
        if (entity instanceof TamableAnimal pet && pet.isOwnedBy(player)) return false;
        return !entity.isAlliedTo(player);
    }

    public static void bleed(LivingEntity target, Player source) {
        int max = Config.BLEED_MAX_STACKS.get() - 1;
        MobEffectInstance current = target.getEffect(ModEffects.BLEEDING.get());
        int amplifier = current == null ? 0 : Math.min(max, current.getAmplifier() + 1);
        target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), Config.BLEED_SECONDS.get() * 20, amplifier), source);
        target.getPersistentData().putUUID(BLEEDER, source.getUUID());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        if (!dead.hasEffect(ModEffects.BLEEDING.get())) return;
        if (!dead.getPersistentData().hasUUID(BLEEDER)) return;
        UUID owner = dead.getPersistentData().getUUID(BLEEDER);
        Entity player = level.getPlayerByUUID(owner);
        if (player == null) return;
        HarvestOrbEntity orb = new HarvestOrbEntity(ModEntities.HARVEST_ORB.get(), level);
        orb.setPos(dead.getX(), dead.getY() + dead.getBbHeight() * 0.6D, dead.getZ());
        orb.setOwner(owner);
        level.addFreshEntity(orb);
    }

    private WeaponEvents() {}
}
