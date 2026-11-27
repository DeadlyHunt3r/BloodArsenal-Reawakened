package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.item.heart.HeartItem;
import com.deadlyhunter.bloodarsenalreawakened.item.heart.HeartUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class HeartEvents {
    private static final String SHIELD_READY_AT = "ascension_shield_ready_at";

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        if (!e.isWasDeath()) return;
        Player oldP = e.getOriginal();
        Player newP = e.getEntity();

        CompoundTag oldData = oldP.getPersistentData();
        CompoundTag newData = newP.getPersistentData();

        if (oldData.contains(BARMain.MOD_ID)) {
            newData.put(BARMain.MOD_ID, oldData.getCompound(BARMain.MOD_ID).copy());
        }

        if (!newP.level().isClientSide()) {
            HeartUtils.applyAllHeartBonuses(newP);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerLoggedInEvent e) {
        Player p = e.getEntity();
        if (!p.level().isClientSide()) {
            HeartUtils.applyAllHeartBonuses(p);
        }
    }

    @SubscribeEvent
    public static void onLifesteal(LivingHurtEvent e) {
        if (!(e.getSource().getEntity() instanceof Player player) || player.level().isClientSide()) return;
        if (e.getEntity() == player) return;
        int uses = HeartUtils.getUses(player, HeartItem.Type.SANGUINE);
        if (uses <= 0 || e.getAmount() <= 0.0F) return;
        float heal = e.getAmount() * uses * Config.SANGUINE_LIFESTEAL_PER_HEART.get().floatValue();
        if (heal > 0.0F) player.heal(heal);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLethalDamage(LivingDamageEvent e) {
        if (!(e.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)) return;
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (e.getAmount() - player.getAbsorptionAmount() < player.getHealth()) return;
        int uses = HeartUtils.getUses(player, HeartItem.Type.ASCENSION);
        if (uses <= 0) return;

        CompoundTag root = player.getPersistentData().getCompound(BARMain.MOD_ID);
        long now = level.getGameTime();
        if (now < root.getLong(SHIELD_READY_AT)) return;

        e.setCanceled(true);
        long cooldown = Config.ASCENSION_SHIELD_COOLDOWN.get() * 20L / uses;
        root.putLong(SHIELD_READY_AT, now + cooldown);
        player.getPersistentData().put(BARMain.MOD_ID, root);

        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 4, false, false));
        player.setRemainingFireTicks(0);

        float damage = Config.ASCENSION_SHIELD_DAMAGE.get().floatValue();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4.0D),
                t -> t != player && t.isAlive() && !(t instanceof Player))) {
            target.hurt(level.damageSources().lightningBolt(), damage);
            target.knockback(1.2D, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI * 2.0 / 3.0;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt == null) continue;
            bolt.moveTo(player.getX() + Math.cos(a) * 2.0, player.getY(), player.getZ() + Math.sin(a) * 2.0);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.8, 1.0, 0.8, 0.3);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.5F, 1.2F);
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".ascension_shield")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
    }

    private HeartEvents() {}
}
