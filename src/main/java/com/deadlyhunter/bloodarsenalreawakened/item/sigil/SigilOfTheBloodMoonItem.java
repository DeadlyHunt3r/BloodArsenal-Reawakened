package com.deadlyhunter.bloodarsenalreawakened.item.sigil;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.events.BloodMoonEvents;
import com.deadlyhunter.bloodarsenalreawakened.world.BloodMoonData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;

public class SigilOfTheBloodMoonItem extends SigilBaseItem.InstantUse {
    private static final long TIME_MIDNIGHT = 18000L;
    private static final long TIME_SUNRISE = 23500L;
    private static final int CHANNEL_TICKS = 40;
    private static final int LAPSE_TICKS = 100;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.8F, 0.03F, 0.06F), 1.4F);
    private static final DustParticleOptions SUN = new DustParticleOptions(new Vector3f(1.0F, 0.8F, 0.35F), 1.4F);

    public SigilOfTheBloodMoonItem(Properties props) {
        super(props.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && BloodMoonData.get(serverLevel).lapsing()) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return CHANNEL_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        int used = CHANNEL_TICKS - remaining;
        boolean night = BloodMoonEvents.isNight(level.getDayTime());
        DustParticleOptions dust = night ? SUN : BLOOD;
        double r = 1.5D - used / (double) CHANNEL_TICKS;
        for (int i = 0; i < 3; i++) {
            double a = used * 0.4D + i * Math.PI * 2.0D / 3.0D;
            serverLevel.sendParticles(dust, living.getX() + Math.cos(a) * r, living.getY() + 0.3D + used * 0.05D,
                    living.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
        if (used % 10 == 0) {
            level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.WARDEN_HEARTBEAT,
                    SoundSource.PLAYERS, 1.2F, 0.6F + used / (float) CHANNEL_TICKS * 0.6F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!(level instanceof ServerLevel serverLevel) || !(living instanceof ServerPlayer player)) return stack;
        SoulNetwork network = network(stack, player);
        int cost = Config.BLOODMOON_COST.get();
        if (network.getCurrentEssence() < cost) {
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".not_enough_lp", cost)
                    .withStyle(ChatFormatting.RED), true);
            return stack;
        }
        BloodMoonData data = BloodMoonData.get(serverLevel);
        if (data.lapsing()) return stack;
        network.syphon(SoulTicket.item(stack, cost));

        long now = Math.floorMod(serverLevel.getDayTime(), 24000L);
        boolean night = BloodMoonEvents.isNight(now);
        long target = night ? TIME_SUNRISE : TIME_MIDNIGHT;
        long delta = Math.floorMod(target - now, 24000L);
        if (delta == 0L) delta = 24000L;
        data.startLapse(delta, LAPSE_TICKS, !night);

        serverLevel.sendParticles(night ? SUN : BLOOD, player.getX(), player.getY() + 2.0D, player.getZ(), 60, 0.6, 1.5, 0.6, 0.0);
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                night ? SoundEvents.BEACON_POWER_SELECT : SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.0F, night ? 1.4F : 0.5F);
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + (night ? ".sun_rises" : ".bloodmoon"))
                .withStyle(night ? ChatFormatting.YELLOW : ChatFormatting.DARK_RED), true);
        player.getCooldowns().addCooldown(this, Config.BLOODMOON_COOLDOWN.get());
        return stack;
    }
}
