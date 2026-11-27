package com.deadlyhunter.bloodarsenalreawakened.item.sigil;

import org.joml.Vector3f;
import net.minecraft.core.particles.DustParticleOptions;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.util.EffectRefresh;
import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID)
public class BloodLustSigilItem extends SigilBaseItem.InstantUse {
    private static final String NBT_ROOT       = BARMain.MOD_ID + ":bloodlust";
    private static final String NBT_PHASE      = "phase";
    private static final String NBT_REMAINING  = "remaining";
    private static final String NBT_BONUS      = "bonus";

    private static final int PHASE_NONE     = 0;
    private static final int PHASE_POWER    = 1;
    private static final int PHASE_CRASH    = 2;
    private static final int PHASE_COOLDOWN = 3;

    private static final MobEffect[] POWER_EFFECT_TYPES = {
            MobEffects.DAMAGE_BOOST,
            MobEffects.DAMAGE_RESISTANCE,
            MobEffects.REGENERATION,
            MobEffects.MOVEMENT_SPEED,
            MobEffects.SATURATION,
            MobEffects.JUMP,
    };
    private static final MobEffect[] CRASH_EFFECT_TYPES = {
            MobEffects.WEAKNESS,
            MobEffects.MOVEMENT_SLOWDOWN,
            MobEffects.DIG_SLOWDOWN,
    };

    private static EffectSpec[] powerEffects() {
        return new EffectSpec[]{
                spec(MobEffects.DAMAGE_BOOST, Config.BLOODLUST_STRENGTH_LEVEL.get()),
                spec(MobEffects.DAMAGE_RESISTANCE, Config.BLOODLUST_RESISTANCE_LEVEL.get()),
                spec(MobEffects.REGENERATION, Config.BLOODLUST_REGEN_LEVEL.get()),
                spec(MobEffects.MOVEMENT_SPEED, Config.BLOODLUST_SPEED_LEVEL.get()),
                spec(MobEffects.SATURATION, Config.BLOODLUST_SATURATION.get() ? 1 : 0),
                spec(MobEffects.JUMP, Config.BLOODLUST_JUMP_LEVEL.get()),
        };
    }

    private static EffectSpec[] crashEffects() {
        return new EffectSpec[]{
                spec(MobEffects.WEAKNESS, Config.BLOODLUST_WEAKNESS_LEVEL.get()),
                spec(MobEffects.MOVEMENT_SLOWDOWN, Config.BLOODLUST_SLOWNESS_LEVEL.get()),
                spec(MobEffects.DIG_SLOWDOWN, Config.BLOODLUST_FATIGUE_LEVEL.get()),
        };
    }

    private static EffectSpec spec(MobEffect effect, int level) {
        return new EffectSpec(effect, level);
    }

    public BloodLustSigilItem(Properties props) {
        super(props.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp))
            return InteractionResultHolder.sidedSuccess(stack, false);

        int phase = getPhase(sp);

        if (phase != PHASE_NONE) {
            Component msg = switch (phase) {
                case PHASE_POWER -> Component.translatable("message." + BARMain.MOD_ID + ".bloodlust_burning");
                case PHASE_CRASH -> Component.translatable("message." + BARMain.MOD_ID + ".bloodlust_broken");
                case PHASE_COOLDOWN -> Component.translatable("message." + BARMain.MOD_ID + ".bloodlust_sleeping",
                        formatTime(getRemaining(sp)));
                default -> Component.empty();
            };
            sp.displayClientMessage(msg.copy().withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        SoulNetwork network = network(stack, sp);
        if (network.getCurrentEssence() < Config.BLOODLUST_ACTIVATION.get()) {
            sp.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".not_enough_lp",
                    Config.BLOODLUST_ACTIVATION.get()).withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        network.syphon(SoulTicket.item(stack, Config.BLOODLUST_ACTIVATION.get()));

        startPower(sp);

        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1.2f, 0.7f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (e.player.level().isClientSide) return;
        if (!(e.player instanceof ServerPlayer sp)) return;

        int phase = getPhase(sp);
        if (phase == PHASE_NONE) return;

        int remaining = getRemaining(sp);
        remaining--;

        switch (phase) {
            case PHASE_POWER -> {
                applyEffects(sp, powerEffects());
                EffectRefresh.apply(sp, ModEffects.BLOOD_RAGE.get(), 40, 0, false, false, true);
                if (remaining <= 0) {
                    transitionToCrash(sp);
                } else if (remaining == 200) {
                    actionBar(sp, "bloodlust_fading", ChatFormatting.GOLD);
                    sp.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.7f);
                    setRemaining(sp, remaining);
                } else {
                    setRemaining(sp, remaining);
                }
            }
            case PHASE_CRASH -> {
                applyEffects(sp, crashEffects());
                if (remaining <= 0) {
                    transitionToCooldown(sp);
                } else setRemaining(sp, remaining);
            }
            case PHASE_COOLDOWN -> {
                if (remaining <= 0) {
                    setPhase(sp, PHASE_NONE);
                    setRemaining(sp, 0);
                    actionBar(sp, "bloodlust_ready", ChatFormatting.DARK_RED);
                    sp.playNotifySound(SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.6f, 1.5f);
                } else setRemaining(sp, remaining);
            }
        }
    }

    private static void startPower(ServerPlayer sp) {
        setPhase(sp, PHASE_POWER);
        setRemaining(sp, Config.BLOODLUST_POWER_TICKS.get());
        root(sp).putInt(NBT_BONUS, 0);
        applyEffects(sp, powerEffects());
        actionBar(sp, "bloodlust_ignites", ChatFormatting.DARK_RED);
    }

    private static void transitionToCrash(ServerPlayer sp) {
        clearEffects(sp, POWER_EFFECT_TYPES);
        sp.removeEffect(ModEffects.BLOOD_RAGE.get());

        setPhase(sp, PHASE_CRASH);
        setRemaining(sp, Config.BLOODLUST_CRASH_TICKS.get() + root(sp).getInt(NBT_BONUS));
        applyEffects(sp, crashEffects());
        actionBar(sp, "bloodlust_crash", ChatFormatting.DARK_PURPLE);
        sp.playNotifySound(SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 1.0f, 0.5f);
    }

    private static void transitionToCooldown(ServerPlayer sp) {
        clearEffects(sp, CRASH_EFFECT_TYPES);

        setPhase(sp, PHASE_COOLDOWN);
        setRemaining(sp, Config.BLOODLUST_COOLDOWN_TICKS.get());
        actionBar(sp, "bloodlust_resting", ChatFormatting.GRAY);
        sp.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.2f);
    }

    private static void applyEffects(ServerPlayer sp, EffectSpec[] specs) {
        for (EffectSpec s : specs) {
            if (s.level() <= 0) continue;
            EffectRefresh.apply(sp, s.effect(), 40, s.level() - 1, false, false, true);
        }
    }

    private static void clearEffects(ServerPlayer sp, MobEffect[] effects) {
        for (MobEffect effect : effects) {
            sp.removeEffect(effect);
        }
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent e) {
        if (e.getEntity() instanceof Player) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer sp) || getPhase(sp) != PHASE_POWER) return;
        int extend = Config.BLOODLUST_KILL_EXTEND_TICKS.get();
        if (extend <= 0) return;
        setRemaining(sp, getRemaining(sp) + extend);
        root(sp).putInt(NBT_BONUS, root(sp).getInt(NBT_BONUS) + extend);
        sp.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.8F, 0.02F, 0.05F), 1.4F),
                sp.getX(), sp.getY() + 1.0D, sp.getZ(), 12, 0.4, 0.6, 0.4, 0.0);
        sp.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.0F, 1.4F);
        sp.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".bloodlust_feeds", getRemaining(sp) / 20)
                .withStyle(ChatFormatting.DARK_RED), true);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;
        if (getPhase(sp) == PHASE_NONE) return;

        clearEffects(sp, POWER_EFFECT_TYPES);
        clearEffects(sp, CRASH_EFFECT_TYPES);
        sp.removeEffect(ModEffects.BLOOD_RAGE.get());

        setPhase(sp, PHASE_NONE);
        setRemaining(sp, 0);
    }

    private static CompoundTag root(ServerPlayer sp) {
        CompoundTag data = sp.getPersistentData();
        CompoundTag forge = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (!data.contains(Player.PERSISTED_NBT_TAG)) {
            data.put(Player.PERSISTED_NBT_TAG, forge);
        }
        CompoundTag ours = forge.getCompound(NBT_ROOT);
        if (!forge.contains(NBT_ROOT)) {
            forge.put(NBT_ROOT, ours);
        }
        return ours;
    }

    public static int getPhase(ServerPlayer sp)        { return root(sp).getInt(NBT_PHASE); }
    public static void setPhase(ServerPlayer sp, int v){ root(sp).putInt(NBT_PHASE, v); }
    public static int getRemaining(ServerPlayer sp)    { return root(sp).getInt(NBT_REMAINING); }
    public static void setRemaining(ServerPlayer sp,int v){ root(sp).putInt(NBT_REMAINING, v); }

    private static void actionBar(ServerPlayer sp, String key, ChatFormatting color) {
        sp.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + "." + key)
                .withStyle(color, ChatFormatting.BOLD), true);
    }

    private static String formatTime(int ticks) {
        int seconds = ticks / 20;
        int min = seconds / 60;
        int sec = seconds % 60;
        return String.format("%d:%02d", min, sec);
    }

    private record EffectSpec(MobEffect effect, int level) {}
}
