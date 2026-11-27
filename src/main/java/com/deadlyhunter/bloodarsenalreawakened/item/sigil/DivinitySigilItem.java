package com.deadlyhunter.bloodarsenalreawakened.item.sigil;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import org.joml.Vector3f;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.util.EffectRefresh;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;

public class DivinitySigilItem extends SigilBaseItem.Toggleable {
    private static final String TAG_CHARGE = "DivineCharge";
    private static final int EFFECT_DURATION = 40;

    public DivinitySigilItem(Item.Properties props) {
        super(props.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        if (isActive(stack)) {
            setActive(stack, false);
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".divinity_off")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        SoulNetwork network = network(stack, player);
        int activation = Config.DIVINITY_ACTIVATION.get();
        if (network.getCurrentEssence() < activation) {
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".not_enough_lp", activation)
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        network.syphon(SoulTicket.item(stack, activation));
        setActive(stack, true);
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".divinity_on")
                .withStyle(ChatFormatting.GOLD), true);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) return;
        if (!isActive(stack)) return;

        SoulNetwork network = network(stack, player);
        int upkeepPerSecond = Config.DIVINITY_UPKEEP.get() * 20;

        if (network.getCurrentEssence() < upkeepPerSecond) {
            burnOut(stack, player);
            return;
        }

        applyEffects(player);

        if (player.tickCount % 20 == 0) {
            network.syphon(SoulTicket.item(stack, upkeepPerSecond));
        }
    }

    private void applyEffects(ServerPlayer player) {
        int resistance = Config.DIVINITY_RESISTANCE_LEVEL.get();
        if (resistance > 0) {
            EffectRefresh.apply(player, MobEffects.DAMAGE_RESISTANCE, EFFECT_DURATION, resistance - 1, false, false, true);
        }
        int regeneration = Config.DIVINITY_REGENERATION_LEVEL.get();
        if (regeneration > 0) {
            EffectRefresh.apply(player, MobEffects.REGENERATION, EFFECT_DURATION, regeneration - 1, false, false, true);
        }
        if (Config.DIVINITY_FEEDS_YOU.get()) {
            EffectRefresh.apply(player, MobEffects.SATURATION, EFFECT_DURATION, 0, false, false, true);
        }
    }

    public static void charge(ItemStack stack, ServerPlayer player, float amount) {
        float max = Config.DIVINITY_BURST_CHARGE.get().floatValue();
        float charge = stack.getOrCreateTag().getFloat(TAG_CHARGE) + amount;
        if (charge < max) {
            stack.getOrCreateTag().putFloat(TAG_CHARGE, charge);
            return;
        }
        stack.getOrCreateTag().putFloat(TAG_CHARGE, 0.0F);
        ServerLevel level = player.serverLevel();
        float damage = Config.DIVINITY_BURST_DAMAGE.get().floatValue();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5.0D),
                e -> e != player && e.isAlive() && !(e instanceof Player))) {
            target.hurt(player.damageSources().magic(), damage);
            Vec3 away = target.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
            away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
            target.setDeltaMovement(away.x * 1.4D, 0.5D, away.z * 1.4D);
            target.hurtMarked = true;
        }
        level.sendParticles(ParticleTypes.FLASH, player.getX(), player.getY() + 1.0D, player.getZ(), 2, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 80, 0.4, 0.6, 0.4, 0.35);
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI * 2.0D / 40.0D;
            level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.5F), 1.6F),
                    player.getX() + Math.cos(a) * 4.5D, player.getY() + 0.3D, player.getZ() + Math.sin(a) * 4.5D, 1, 0, 0.1, 0, 0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.5F, 1.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.6F);
    }

    public static void burnOut(ItemStack stack, Player player) {
        setActive(stack, false);
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".divinity_fades")
                .withStyle(ChatFormatting.RED), true);
    }

    @Nullable
    public static ItemStack findActive(Player player) {
        return SigilBaseItem.Toggleable.findActive(player, DivinitySigilItem.class);
    }

    public static boolean isActiveOn(Player player) {
        return findActive(player) != null;
    }
}
