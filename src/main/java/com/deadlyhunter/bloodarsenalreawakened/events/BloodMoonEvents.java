package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.network.ModNetwork;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.BloodMoonData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BloodMoonEvents {
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.75F, 0.02F, 0.05F), 1.2F);
    private static final String EXTRA = BARMain.MOD_ID + ":bloodmoon_extra";

    private BloodMoonEvents() {}

    public static boolean isNight(long dayTime) {
        long t = Math.floorMod(dayTime, 24000L);
        return t >= 13000L && t < 23000L;
    }

    public static boolean active(ServerLevel level) {
        return BloodMoonData.get(level).active();
    }

    public static void setActive(ServerLevel level, boolean active) {
        BloodMoonData data = BloodMoonData.get(level);
        if (data.active() == active) return;
        data.setActive(active);
        for (ServerPlayer player : level.players()) ModNetwork.sendBloodMoon(player, active);
        Component text = Component.translatable("message." + BARMain.MOD_ID + (active ? ".bloodmoon_rises" : ".bloodmoon_ends"))
                .withStyle(active ? ChatFormatting.DARK_RED : ChatFormatting.GOLD, ChatFormatting.BOLD);
        for (ServerPlayer player : level.players()) player.displayClientMessage(text, true);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        BloodMoonData data = BloodMoonData.get(level);
        if (data.lapsing()) {
            level.setDayTime(level.getDayTime() + data.lapseStep());
            if (data.tickLapse()) setActive(level, data.startsMoon());
            return;
        }
        if (data.active() && level.getGameTime() % 20 == 0 && !isNight(level.getDayTime())) {
            setActive(level, false);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.sendBloodMoon(player, active(player.serverLevel()));
        }
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.sendBloodMoon(player, active(player.serverLevel()));
        }
    }

    @SubscribeEvent
    public static void onSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL) return;
        Mob mob = event.getEntity();
        if (!(mob instanceof Enemy)) return;
        ServerLevel level = event.getLevel().getLevel();
        if (!active(level)) return;
        mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 24000, 0));
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 0));
        if (mob.getPersistentData().getBoolean(EXTRA)) return;
        if (level.random.nextDouble() >= Config.BLOODMOON_EXTRA_SPAWN_CHANCE.get()) return;
        Entity copy = mob.getType().create(level);
        if (!(copy instanceof Mob extra)) return;
        extra.moveTo(mob.getX() + level.random.nextDouble() - 0.5D, mob.getY(), mob.getZ() + level.random.nextDouble() - 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        extra.getPersistentData().putBoolean(EXTRA, true);
        extra.finalizeSpawn(level, level.getCurrentDifficultyAt(extra.blockPosition()), MobSpawnType.EVENT, null, null);
        extra.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 24000, 0));
        extra.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 0));
        level.addFreshEntity(extra);
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead instanceof Enemy) || !(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (!(dead.level() instanceof ServerLevel level) || !active(level)) return;
        int gain = Config.BLOODMOON_KILL_LP.get();
        if (gain <= 0) return;
        SoulNetwork network = NetworkHelper.getSoulNetwork(player);
        network.add(SoulTicket.item(new ItemStack(ModItems.SIGIL_OF_THE_BLOODMOON.get()), gain), NetworkHelper.getCurrentMaxOrb(network));
        Vec3 from = dead.position().add(0.0D, dead.getBbHeight() * 0.6D, 0.0D);
        Vec3 dir = player.position().add(0.0D, 1.0D, 0.0D).subtract(from);
        for (int i = 0; i < 14; i++) {
            Vec3 p = from.add(dir.scale(i / 14.0D));
            level.sendParticles(BLOOD, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 0.5F, 0.6F);
    }
}
