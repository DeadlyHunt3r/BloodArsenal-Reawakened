package com.deadlyhunter.bloodarsenalreawakened.item;

import java.util.function.Consumer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodGearClient;
import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.combat.BloodMarks;
import com.deadlyhunter.bloodarsenalreawakened.combat.WeaponEvents;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.GuillotineEntity;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

public class BloodBoundExecutionerItem extends SwordItem {
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(BloodGearClient.weapon());
    }

    private static final DustParticleOptions MARK_HIT = new DustParticleOptions(new Vector3f(0.85F, 0.02F, 0.05F), 1.6F);

    public BloodBoundExecutionerItem(Tier tier, int attackDamage, float attackSpeed, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND) {
            return super.getDefaultAttributeModifiers(slot);
        }
        double damage = Config.EXECUTIONER_DAMAGE.get() + this.getTier().getAttackDamageBonus();
        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID,
                        "Weapon modifier", damage, AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID,
                        "Weapon modifier", Config.EXECUTIONER_SPEED.get(), AttributeModifier.Operation.ADDITION))
                .build();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!(attacker instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) {
            return super.hurtEnemy(stack, target, attacker);
        }
        if (!target.isAlive() || WeaponEvents.lastStrength(player) < 0.8F) return true;

        int marks = BloodMarks.add(target, player);
        level.sendParticles(MARK_HIT, target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                10, 0.25, 0.3, 0.25, 0.0);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS,
                1.0F, 0.5F + marks * 0.1F);

        if (marks >= Config.EXECUTIONER_MARKS.get()) {
            BloodMarks.take(target);
            GuillotineEntity.drop(level, player, target, 1.0F);
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }

        EntityHitResult hit = lookTarget(serverPlayer, Config.GUILLOTINE_CALL_RANGE.get());
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) {
            serverPlayer.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".guillotine_no_target")
                    .withStyle(ChatFormatting.DARK_RED), true);
            serverPlayer.playNotifySound(SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 0.6F, 1.4F);
            return InteractionResultHolder.fail(stack);
        }

        float cost = Config.GUILLOTINE_CALL_HEALTH.get().floatValue();
        float allowed = Math.min(cost, serverPlayer.getHealth() - 1.0F);
        if (allowed > 0.0F && !serverPlayer.isCreative()) {
            serverPlayer.hurt(level.damageSources().magic(), allowed);
        }

        int marks = BloodMarks.take(target);
        float multiplier = 1.0F + marks * Config.GUILLOTINE_MARK_BONUS.get().floatValue();
        GuillotineEntity.drop((ServerLevel) level, serverPlayer, target, multiplier);
        serverPlayer.getCooldowns().addCooldown(this, Config.GUILLOTINE_CALL_COOLDOWN.get());
        return InteractionResultHolder.success(stack);
    }

    private static EntityHitResult lookTarget(Player player, double range) {
        Vec3 start = player.getEyePosition(1.0F);
        Vec3 dir = player.getViewVector(1.0F).scale(range);
        AABB box = player.getBoundingBox().expandTowards(dir).inflate(1.0D);
        return ProjectileUtil.getEntityHitResult(player.level(), player, start, start.add(dir), box,
                e -> e instanceof LivingEntity && e != player && e.isPickable());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canBeDepleted() {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".blood_bound_executioner.desc",
                Config.EXECUTIONER_MARKS.get()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".blood_bound_executioner.call")
                .withStyle(ChatFormatting.DARK_RED));
    }
}
