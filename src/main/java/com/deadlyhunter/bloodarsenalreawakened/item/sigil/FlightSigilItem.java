package com.deadlyhunter.bloodarsenalreawakened.item.sigil;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;

import java.util.Map;
import java.util.WeakHashMap;

public class FlightSigilItem extends SigilBaseItem.Toggleable {
    private static final DustParticleOptions WING = new DustParticleOptions(new Vector3f(0.75F, 0.03F, 0.06F), 0.9F);
    private static final int DASH_COOLDOWN = 40;
    private static final double SHOCK_HEIGHT = 8.0D;
    private static final Map<Player, Double> PEAK = new WeakHashMap<>();

    public FlightSigilItem(Item.Properties props) {
        super(props.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isActive(stack) && player.getAbilities().flying && !player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer sp) dash(stack, sp);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide && !isActive(stack)) {
            SoulNetwork network = network(stack, player);
            if (network.getCurrentEssence() < Config.FLIGHT_MIN_ACTIVATION.get()) {
                player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".not_enough_lp",
                        Config.FLIGHT_MIN_ACTIVATION.get()).withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }
        }
        return super.use(level, player, hand);
    }

    private void dash(ItemStack stack, ServerPlayer player) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        SoulNetwork network = network(stack, player);
        int cost = Config.FLIGHT_DASH_LP.get();
        if (network.getCurrentEssence() < cost) {
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".not_enough_lp", cost)
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        network.syphon(SoulTicket.item(stack, cost));
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(player.getDeltaMovement().add(look.scale(1.8D)));
        player.hurtMarked = true;
        ServerLevel level = player.serverLevel();
        level.sendParticles(WING, player.getX(), player.getY() + 1.0D, player.getZ(), 40, 0.4, 0.6, 0.4, 0.0);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0D, player.getZ(), 1, 0, 0, 0, 0);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.5F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.5F);
        player.getCooldowns().addCooldown(this, DASH_COOLDOWN);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) return;
        if (!isActive(stack)) {
            PEAK.remove(player);
            return;
        }

        boolean flying = player.getAbilities().flying;
        SoulNetwork network = network(stack, player);
        int costPerSecond = Config.FLIGHT_PER_TICK.get() * 20;
        if (flying && player.isSprinting()) costPerSecond *= Config.FLIGHT_SPRINT_MULTIPLIER.get();

        if (network.getCurrentEssence() < costPerSecond) {
            setActive(stack, false);
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".flight_fades")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (player.tickCount % 20 == 0 && flying) {
            network.syphon(SoulTicket.item(stack, costPerSecond));
        }

        trackLanding(player, flying);
    }

    private static void trackLanding(ServerPlayer player, boolean flying) {
        if (!player.onGround()) {
            if (flying || PEAK.containsKey(player)) PEAK.merge(player, player.getY(), Math::max);
            return;
        }
        Double peak = PEAK.remove(player);
        if (peak == null || peak - player.getY() < SHOCK_HEIGHT) return;
        ServerLevel level = player.serverLevel();
        double drop = peak - player.getY();
        float damage = (float) Math.min(12.0D, 2.0D + drop * 0.3D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4.0D),
                e -> e != player && e.isAlive() && !(e instanceof Player))) {
            target.hurt(player.damageSources().playerAttack(player), damage);
            Vec3 away = target.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
            away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
            target.setDeltaMovement(away.x * 1.2D, 0.5D, away.z * 1.2D);
            target.hurtMarked = true;
        }
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI * 2.0D / 32.0D;
            level.sendParticles(WING, player.getX() + Math.cos(a) * 2.5D, player.getY() + 0.2D, player.getZ() + Math.sin(a) * 2.5D,
                    2, 0.1, 0.05, 0.1, 0.0);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.3D, player.getZ(), 1, 0, 0, 0, 0);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.6F, 0.5F);
    }

    @Nullable
    public static ItemStack findActive(Player player) {
        return SigilBaseItem.Toggleable.findActive(player, FlightSigilItem.class);
    }

    public static boolean isActiveOn(Player player) {
        return findActive(player) != null;
    }
}
