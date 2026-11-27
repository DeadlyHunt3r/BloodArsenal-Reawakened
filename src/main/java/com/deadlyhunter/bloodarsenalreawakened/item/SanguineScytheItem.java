package com.deadlyhunter.bloodarsenalreawakened.item;

import java.util.function.Consumer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodGearClient;
import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.combat.WeaponEvents;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

public class SanguineScytheItem extends SwordItem {
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(BloodGearClient.weapon());
    }

    private static final DustParticleOptions SPIRAL = new DustParticleOptions(new Vector3f(0.9F, 0.05F, 0.1F), 1.4F);
    private static final DustParticleOptions SPIRAL_DARK = new DustParticleOptions(new Vector3f(0.45F, 0.0F, 0.1F), 1.2F);
    private static final int USE_DURATION = 72000;

    public SanguineScytheItem(Tier tier, int attackDamage, float attackSpeed, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND) {
            return super.getDefaultAttributeModifiers(slot);
        }
        double damage = Config.SCYTHE_DAMAGE.get() + this.getTier().getAttackDamageBonus();
        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID,
                        "Weapon modifier", damage, AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID,
                        "Weapon modifier", Config.SCYTHE_SPEED.get(), AttributeModifier.Operation.ADDITION))
                .build();
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) {
        return action != ToolActions.SWORD_SWEEP && super.canPerformAction(stack, action);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide && target.isAlive()
                && WeaponEvents.lastStrength(player) >= 0.85F) {
            WeaponEvents.bleed(target, player);
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EVOKER_PREPARE_ATTACK,
                    SoundSource.PLAYERS, 0.8F, 1.4F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (level.isClientSide || !(living instanceof Player player)) return;
        ServerLevel server = (ServerLevel) level;
        int ticks = USE_DURATION - remaining;
        double radius = Config.VORTEX_RADIUS.get();
        Vec3 center = player.position();

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> e != player && e.isAlive() && WeaponEvents.isFoe(player, e))) {
            Vec3 to = center.subtract(target.position());
            double distance = to.length();
            if (distance > radius || distance < 1.0E-3D) continue;
            Vec3 tangent = new Vec3(-to.z, 0.0D, to.x).normalize().scale(0.18D);
            Vec3 pull = to.normalize().scale(distance > 1.6D ? 0.28D : 0.0D);
            target.setDeltaMovement(target.getDeltaMovement().scale(0.5D).add(pull).add(tangent).add(0.0D, 0.02D, 0.0D));
            target.hurtMarked = true;
            if (ticks % 10 == 0) {
                target.invulnerableTime = 0;
                target.hurt(player.damageSources().playerAttack(player), Config.VORTEX_DAMAGE.get().floatValue());
                WeaponEvents.bleed(target, player);
            }
        }

        double spin = ticks * 0.45D;
        for (int arm = 0; arm < 3; arm++) {
            for (int k = 0; k < 6; k++) {
                double r = 0.8D + k * (radius - 0.8D) / 6.0D;
                double a = spin + arm * Math.PI * 2.0D / 3.0D - k * 0.35D;
                server.sendParticles(k % 2 == 0 ? SPIRAL : SPIRAL_DARK, center.x + Math.cos(a) * r,
                        center.y + 0.6D + Math.sin(ticks * 0.3D + k) * 0.15D, center.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
        }
        if (ticks % 4 == 0) {
            server.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x + Math.cos(spin) * 1.5D, center.y + 0.9D,
                    center.z + Math.sin(spin) * 1.5D, 1, 0, 0, 0, 0);
            level.playSound(null, center.x, center.y, center.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS,
                    0.7F, 0.6F + Math.min(0.8F, ticks / 80.0F));
        }

        if (ticks % 20 == 19 && !player.isCreative()) {
            float cost = Config.VORTEX_SELF_DAMAGE.get().floatValue();
            float allowed = Math.min(cost, player.getHealth() - 1.0F);
            if (allowed > 0.0F) player.hurt(level.damageSources().magic(), allowed);
        }

        if (ticks >= Config.VORTEX_MAX_TICKS.get()) {
            player.releaseUsingItem();
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int remaining) {
        if (level.isClientSide || !(living instanceof Player player)) return;
        int ticks = USE_DURATION - remaining;
        float share = Math.max(0.4F, Math.min(1.0F, ticks / (float) Config.VORTEX_MAX_TICKS.get()));
        player.getCooldowns().addCooldown(this, Math.round(Config.VORTEX_COOLDOWN.get() * share));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG,
                SoundSource.PLAYERS, 1.0F, 0.5F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".sanguine_scythe.title")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".sanguine_scythe.desc")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".sanguine_scythe.vortex")
                .withStyle(ChatFormatting.DARK_RED));
    }
}
