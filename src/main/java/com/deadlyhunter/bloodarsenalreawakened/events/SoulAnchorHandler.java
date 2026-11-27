package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.SoulAnchorEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.SoulAnchorData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.List;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SoulAnchorHandler {
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        int cost = Config.SOUL_ANCHOR_REVIVE_LP.get();
        SoulNetwork network = NetworkHelper.getSoulNetwork(player);
        if (network.getCurrentEssence() < cost) return;

        for (ServerLevel level : player.server.getAllLevels()) {
            BlockPos anchorPos = SoulAnchorData.get(level).find(player.getUUID());
            if (anchorPos == null) continue;

            event.setCanceled(true);
            network.syphon(SoulTicket.item(new ItemStack(ModItems.SOUL_ANCHOR.get()), cost));

            player.setHealth(player.getMaxHealth());
            player.getFoodData().setFoodLevel(Math.max(player.getFoodData().getFoodLevel(), 6));
            player.removeAllEffects();
            player.clearFire();
            player.fallDistance = 0.0F;
            player.setDeltaMovement(0, 0, 0);
            player.teleportTo(level, anchorPos.getX() + 0.5, anchorPos.getY(), anchorPos.getZ() + 0.5,
                    player.getYRot(), player.getXRot());

            SoulAnchorEntity.soulColumn(level, new Vec3(anchorPos.getX() + 0.5, anchorPos.getY() - 1.0, anchorPos.getZ() + 0.5));
            level.playSound(null, anchorPos, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.6F);

            if (Config.SOUL_ANCHOR_CONSUMED_ON_USE.get()) {
                consumeAnchor(level, player, anchorPos);
            } else {
                anchorsOf(level, player, anchorPos).forEach(anchor -> anchor.tighten(level));
            }

            player.sendSystemMessage(Component.translatable("message." + BARMain.MOD_ID + ".soul_anchor_saved")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
            return;
        }
    }

    private static void consumeAnchor(ServerLevel level, ServerPlayer player, BlockPos pos) {
        List<SoulAnchorEntity> anchors = anchorsOf(level, player, pos);
        anchors.forEach(anchor -> {
            anchor.snapChains(level);
            anchor.discard();
        });
        if (anchors.isEmpty()) {
            SoulAnchorData.get(level).unregister(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead instanceof Player || dead instanceof SoulAnchorEntity) return;
        if (!(event.getSource().getEntity() instanceof Player)) return;
        if (!(dead.level() instanceof ServerLevel level)) return;
        double r = SoulAnchorEntity.BARRIER_RADIUS;
        for (SoulAnchorEntity anchor : level.getEntitiesOfClass(SoulAnchorEntity.class, dead.getBoundingBox().inflate(r + 1.0D),
                SoulAnchorEntity::isRitualActive)) {
            if (anchor.distanceToSqr(dead) <= (r + 0.5D) * (r + 0.5D)) {
                anchor.feedSoul(level, dead.position().add(0.0D, dead.getBbHeight() * 0.6D, 0.0D));
                return;
            }
        }
    }

    private static List<SoulAnchorEntity> anchorsOf(ServerLevel level, ServerPlayer player, BlockPos pos) {
        AABB box = new AABB(pos).inflate(3.0D);
        return level.getEntitiesOfClass(SoulAnchorEntity.class, box,
                anchor -> player.getUUID().equals(anchor.getOwnerUUID()));
    }

    private SoulAnchorHandler() {}
}
