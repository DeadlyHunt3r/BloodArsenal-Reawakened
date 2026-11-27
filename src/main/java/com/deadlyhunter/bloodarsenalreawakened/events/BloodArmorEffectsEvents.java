package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.gear.BloodPrice;
import com.deadlyhunter.bloodarsenalreawakened.gear.BloodTranscendenceArmorItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.util.EffectRefresh;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.FrostWalkerEnchantment;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BloodArmorEffectsEvents {
    private static final int EFFECT_DURATION = 260;
    private static final Vector3f BLOOD = new Vector3f(0.65F, 0.05F, 0.05F);

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
        Player player = event.player;

        boolean helm = player.getInventory().armor.get(3).is(ModItems.HELM_OF_BLOODSIGHT.get());
        boolean chest = player.getInventory().armor.get(2).is(ModItems.BREASTPLATE_OF_FURY.get());
        boolean legs = player.getInventory().armor.get(1).is(ModItems.HUNTERS_GREAVES.get());
        boolean boots = player.getInventory().armor.get(0).is(ModItems.BOOTS_OF_THE_FROSTBLOOD.get());
        boolean fullSet = helm && chest && legs && boots;

        if (helm && Config.ARMOR_HELMET_NIGHT_VISION.get()) {
            give(player, MobEffects.NIGHT_VISION, 1);
        }
        if (chest) {
            give(player, MobEffects.DIG_SPEED, Config.ARMOR_CHEST_HASTE_LEVEL.get());
        }
        if (legs) {
            give(player, MobEffects.MOVEMENT_SPEED, Config.ARMOR_LEGS_SPEED_LEVEL.get());
        }
        if (boots && player.tickCount % Config.ARMOR_FROST_WALKER_INTERVAL.get() == 0) {
            FrostWalkerEnchantment.onEntityMoved(player, player.level(), player.blockPosition(), 2);
        }

        if (fullSet) {
            give(player, MobEffects.DAMAGE_BOOST, Config.ARMOR_STRENGTH_LEVEL.get());
            give(player, MobEffects.REGENERATION, Config.ARMOR_REGEN_LEVEL.get());
            give(player, MobEffects.DAMAGE_RESISTANCE, Config.ARMOR_RESISTANCE_LEVEL.get());
            if (Config.ARMOR_FIRE_RES.get()) give(player, MobEffects.FIRE_RESISTANCE, 1);
            if (Config.ARMOR_SATURATION.get()) give(player, MobEffects.SATURATION, 1);
            if (Config.ARMOR_WATER_BREATHING.get()) give(player, MobEffects.WATER_BREATHING, 1);
        }

        updateSetHealth(player, fullSet);
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (!Config.ARMOR_NEGATES_FALL.get()) return;
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        if (BloodTranscendenceArmorItem.countEquipped(player) != 4) return;

        event.setDistance(0.0F);
        event.setDamageMultiplier(0.0F);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onBloodPriceHit(LivingHurtEvent event) {
        Player player = wearerBehind(event.getSource().getEntity(), event.getEntity());
        if (player == null) return;

        double bonus = BloodPrice.damageBonus(player);
        if (bonus <= 0.0D) return;
        event.setAmount((float) (event.getAmount() * (1.0D + bonus)));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLifesteal(LivingDamageEvent event) {
        if (event.isCanceled()) return;
        LivingEntity target = event.getEntity();
        if (target instanceof ArmorStand) return;

        Player player = wearerBehind(event.getSource().getEntity(), target);
        if (player == null || !player.isAlive()) return;

        double fraction = Config.ARMOR_LIFESTEAL.get();
        if (fraction <= 0.0D) return;

        float dealt = Math.min(event.getAmount(), target.getHealth());
        float heal = (float) Math.min(dealt * fraction, Config.ARMOR_LIFESTEAL_MAX_PER_HIT.get());
        if (heal <= 0.0F || player.getHealth() >= player.getMaxHealth()) return;

        player.heal(heal);
        if (player.level() instanceof ServerLevel level) {
            drawBloodStream(level, target, player, heal);
        }
    }

    private static Player wearerBehind(Entity attacker, LivingEntity target) {
        if (!(attacker instanceof Player player)) return null;
        if (player == target || player.level().isClientSide()) return null;
        if (BloodTranscendenceArmorItem.countEquipped(player) != 4) return null;
        return player;
    }

    private static void drawBloodStream(ServerLevel level, LivingEntity from, Player to, float heal) {
        Vec3 start = from.position().add(0.0D, from.getBbHeight() * 0.6D, 0.0D);
        Vec3 end = to.position().add(0.0D, to.getBbHeight() * 0.6D, 0.0D);
        Vec3 dir = end.subtract(start);
        int points = Math.min(16, 4 + (int) (heal * 3.0F));
        for (int i = 0; i < points; i++) {
            Vec3 p = start.add(dir.scale(i / (double) points));
            level.sendParticles(new DustParticleOptions(BLOOD, 1.2F), p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
    }

    private static void updateSetHealth(Player player, boolean fullSet) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) return;

        Config.HealthMode mode = Config.ARMOR_HEALTH_MODE.get();
        double value = Config.ARMOR_HEALTH_VALUE.get();
        AttributeModifier existing = maxHealth.getModifier(BloodPrice.SET_HEALTH_UUID);

        if (!fullSet || mode == Config.HealthMode.NONE) {
            if (existing != null) {
                maxHealth.removeModifier(BloodPrice.SET_HEALTH_UUID);
                clampHealth(player);
                if (existing.getAmount() < 0.0D) announceReturn(player);
            }
            return;
        }

        double withoutOurs = BloodPrice.healthWithoutSet(player);
        double delta = mode == Config.HealthMode.SET ? value - withoutOurs : value;

        if (existing != null && Math.abs(existing.getAmount() - delta) < 1.0E-4D) {
            return;
        }
        if (existing != null) {
            maxHealth.removeModifier(BloodPrice.SET_HEALTH_UUID);
        }
        maxHealth.addTransientModifier(new AttributeModifier(
                BloodPrice.SET_HEALTH_UUID, BloodPrice.SET_HEALTH_NAME, delta, AttributeModifier.Operation.ADDITION));
        clampHealth(player);

        if (existing == null && delta < 0.0D) {
            announcePayment(player, -delta / 2.0D);
        }
    }

    private static void announcePayment(Player player, double hearts) {
        double bonus = BloodPrice.damageBonus(hearts);
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".blood_price_paid",
                        BloodPrice.formatHearts(hearts), BloodPrice.formatPercent(bonus))
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.6F, 0.7F);
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(new DustParticleOptions(BLOOD, 1.6F), player.getX(), player.getY() + 1.0D,
                    player.getZ(), 40, 0.4D, 0.7D, 0.4D, 0.0D);
        }
    }

    private static void announceReturn(Player player) {
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".blood_price_returned")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    private static void clampHealth(Player player) {
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void give(Player player, MobEffect effect, int level) {
        if (level <= 0) return;
        EffectRefresh.apply(player, effect, EFFECT_DURATION, level - 1, false, false, false);
    }

    private BloodArmorEffectsEvents() {}
}
