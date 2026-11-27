package com.deadlyhunter.bloodarsenalreawakened.item.sigil;

import org.joml.Vector3f;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;

public class SigilOfDecayedBloodItem extends SigilBaseItem.InstantUse {
    private static final String TAG_DIM   = "TargetDim";
    private static final String TAG_X     = "TargetX";
    private static final String TAG_Y     = "TargetY";
    private static final String TAG_Z     = "TargetZ";
    private static final String TAG_YAW   = "TargetYaw";
    private static final String TAG_PITCH = "TargetPitch";

    private static final int COOLDOWN_TP = 20;
    private static final double OFFSET_CENTER = 0.5d;
    private static final DustParticleOptions DECAY = new DustParticleOptions(new Vector3f(0.35F, 0.02F, 0.05F), 1.3F);

    public SigilOfDecayedBloodItem(Item.Properties props) {
        super(props.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            SoulNetwork network = network(stack, serverPlayer);

            if (serverPlayer.isShiftKeyDown()) {
                if (network.getCurrentEssence() < Config.DECAYED_SAVE.get()) {
                    serverPlayer.displayClientMessage(Component.translatable(
                            "message." + BARMain.MOD_ID + ".not_enough_lp", Config.DECAYED_SAVE.get())
                            .withStyle(ChatFormatting.RED), true);
                    return InteractionResultHolder.fail(stack);
                }

                network.syphon(SoulTicket.item(stack, Config.DECAYED_SAVE.get()));
                saveHere(stack, serverPlayer);

                serverPlayer.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".location_stored")
                        .withStyle(ChatFormatting.GREEN), true);
                serverPlayer.getCooldowns().addCooldown(this, 10);
                return InteractionResultHolder.sidedSuccess(stack, false);
            }

            if (!hasSaved(stack)) {
                serverPlayer.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".no_location")
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }

            if (network.getCurrentEssence() < Config.DECAYED_TELEPORT.get()) {
                serverPlayer.displayClientMessage(Component.translatable(
                        "message." + BARMain.MOD_ID + ".not_enough_lp", Config.DECAYED_TELEPORT.get())
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }

            serverPlayer.startUsingItem(hand);
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.SOUL_ESCAPE,
                    SoundSource.PLAYERS, 1.2F, 0.5F);
            return InteractionResultHolder.consume(stack);
        }
        if (level.isClientSide && !player.isShiftKeyDown() && hasSaved(stack)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return Config.DECAYED_CHANNEL_TICKS.get();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel server)) return;
        int total = getUseDuration(stack);
        float progress = 1.0F - remaining / (float) total;
        int count = 2 + Math.round(progress * 10);
        server.sendParticles(ParticleTypes.ASH, living.getX(), living.getY() + living.getBbHeight() * progress, living.getZ(),
                count * 2, 0.35, 0.15, 0.35, 0.02);
        server.sendParticles(ParticleTypes.SMOKE, living.getX(), living.getY() + 0.2D + progress * 1.6D, living.getZ(),
                count, 0.3, 0.3, 0.3, 0.01);
        server.sendParticles(DECAY, living.getX(), living.getY() + 1.0D, living.getZ(), count, 0.35, 0.7, 0.35, 0.0);
        if (remaining % 15 == 0) {
            level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.SAND_BREAK, SoundSource.PLAYERS,
                    0.8F, 0.5F + progress * 0.5F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!(living instanceof ServerPlayer sp)) return stack;
        SoulNetwork network = network(stack, sp);
        if (network.getCurrentEssence() < Config.DECAYED_TELEPORT.get()) {
            sp.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".not_enough_lp",
                    Config.DECAYED_TELEPORT.get()).withStyle(ChatFormatting.RED), true);
            return stack;
        }
        ServerLevel from = sp.serverLevel();
        from.sendParticles(ParticleTypes.ASH, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 80, 0.4, 0.9, 0.4, 0.05);
        if (teleportToSaved(stack, sp, network)) {
            sp.serverLevel().sendParticles(DECAY, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 40, 0.4, 0.9, 0.4, 0.0);
            sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.5F, 1.2F);
            sp.getCooldowns().addCooldown(this, COOLDOWN_TP);
        }
        return stack;
    }

    public static boolean channeling(Player player) {
        return player.isUsingItem() && player.getUseItem().getItem() instanceof SigilOfDecayedBloodItem;
    }

    @Nullable
    public static Vec3 savedPosition(ItemStack stack, Level level) {
        if (!hasSaved(stack)) return null;
        var tag = stack.getTag();
        if (!level.dimension().location().toString().equals(tag.getString(TAG_DIM))) return null;
        return new Vec3(tag.getDouble(TAG_X) + OFFSET_CENTER, tag.getDouble(TAG_Y), tag.getDouble(TAG_Z) + OFFSET_CENTER);
    }

    private static void saveHere(ItemStack stack, Player p) {
        var tag = stack.getOrCreateTag();
        ResourceLocation dimKey = p.level().dimension().location();
        tag.putString(TAG_DIM, dimKey.toString());
        tag.putDouble(TAG_X, p.getX());
        tag.putDouble(TAG_Y, p.getY());
        tag.putDouble(TAG_Z, p.getZ());
        tag.putFloat(TAG_YAW, p.getYRot());
        tag.putFloat(TAG_PITCH, p.getXRot());
    }

    private static boolean hasSaved(ItemStack stack) {
        return stack.hasTag() && stack.getTag().contains(TAG_DIM);
    }

    private static boolean teleportToSaved(ItemStack stack, ServerPlayer sp, SoulNetwork network) {
        var tag = stack.getTag();
        if (tag == null) return false;

        String dimStr = tag.getString(TAG_DIM);
        double x = tag.getDouble(TAG_X);
        double y = tag.getDouble(TAG_Y);
        double z = tag.getDouble(TAG_Z);
        float yaw = tag.getFloat(TAG_YAW);
        float pitch = tag.getFloat(TAG_PITCH);

        ResourceLocation rl = ResourceLocation.tryParse(dimStr);
        if (rl == null) return false;

        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, rl);
        @Nullable ServerLevel target = sp.server.getLevel(key);

        if (target == null) {
            sp.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".dimension_missing")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }

        network.syphon(SoulTicket.item(stack, Config.DECAYED_TELEPORT.get()));

        if (sp.isPassenger()) sp.stopRiding();
        sp.setShiftKeyDown(false);

        double tx = x + OFFSET_CENTER;
        double ty = Math.max(target.getMinBuildHeight() + 1, y);
        double tz = z + OFFSET_CENTER;

        sp.teleportTo(target, tx, ty, tz, yaw, pitch);
        sp.setDeltaMovement(0, 0, 0);
        sp.hurtMarked = true;

        return true;
    }
}
