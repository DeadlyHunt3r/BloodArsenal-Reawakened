package com.deadlyhunter.bloodarsenalreawakened.ritual;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.AbyssalForgeRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.ApotheosisRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.AscendantForgeRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.ConvergenceRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class DroppedRituals {
    private static final double FORGE_RADIUS = 4.0D;
    private static final double CONVERGENCE_RADIUS = 4.0D;
    private static final double APOTHEOSIS_RADIUS = 5.0D;
    private static final double ECLIPSE_RADIUS = 5.0D;

    private DroppedRituals() {}

    public static void tryStart(ServerPlayer player, ItemStack held, GroundRitualRecipe recipe) {
        ServerLevel level = player.serverLevel();
        double radius = switch (recipe.ritual()) {
            case RitualRecipes.APOTHEOSIS -> APOTHEOSIS_RADIUS;
            case RitualRecipes.ECLIPSE -> ECLIPSE_RADIUS;
            case RitualRecipes.CONVERGENCE -> CONVERGENCE_RADIUS;
            default -> FORGE_RADIUS;
        };
        AABB box = player.getBoundingBox().inflate(radius, 2.0D, radius);
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, box, e -> e.isAlive() && !e.getItem().isEmpty());
        Map<ItemEntity, Integer> plan = RitualRecipes.plan(recipe, drops);
        if (plan == null) {
            deny(player, Component.translatable("rite." + BARMain.MOD_ID + ".reason.offerings", RitualRecipes.describe(recipe)));
            return;
        }
        Vec3 center = center(plan, player);

        switch (recipe.ritual()) {
            case RitualRecipes.ABYSSAL_FORGE -> abyssalForge(level, player, held, recipe, plan, center);
            case RitualRecipes.ASCENDANT_FORGE -> ascendantForge(level, player, held, recipe, plan, center);
            case RitualRecipes.CONVERGENCE -> convergence(level, player, held, recipe, plan, center);
            case RitualRecipes.APOTHEOSIS -> apotheosis(level, player, held, recipe, plan, center);
            case RitualRecipes.ECLIPSE -> eclipse(level, player, held, recipe, plan, center);
            default -> {
            }
        }
    }

    private static void abyssalForge(ServerLevel level, ServerPlayer player, ItemStack held, GroundRitualRecipe recipe,
                                     Map<ItemEntity, Integer> plan, Vec3 center) {
        if (busy(level, AbyssalForgeRitualEntity.class, center, 12.0D)) {
            deny(player, reason("already_running"));
            return;
        }
        AbyssalForgeRitualEntity ritual = new AbyssalForgeRitualEntity(ModEntities.ABYSSAL_FORGE_RITUAL.get(), level);
        ritual.setPos(center.x, center.y + AbyssalForgeRitualEntity.CORE_HEIGHT, center.z);
        ritual.setup(player, center.y, recipe.result(), take(player, held, plan));
        level.addFreshEntity(ritual);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 1.5F, 0.5F);
        player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".forge_begin")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
    }

    private static void ascendantForge(ServerLevel level, ServerPlayer player, ItemStack held, GroundRitualRecipe recipe,
                                       Map<ItemEntity, Integer> plan, Vec3 center) {
        if (!level.canSeeSky(BlockPos.containing(center))) {
            deny(player, reason("open_sky"));
            return;
        }
        if (busy(level, AscendantForgeRitualEntity.class, center, 20.0D)) {
            deny(player, reason("already_running"));
            return;
        }
        AscendantForgeRitualEntity ritual = new AscendantForgeRitualEntity(ModEntities.ASCENDANT_FORGE_RITUAL.get(), level);
        ritual.setPos(center.x, center.y, center.z);
        ritual.setup(player, recipe.result(), take(player, held, plan));
        level.addFreshEntity(ritual);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5F, 1.6F);
    }

    private static void convergence(ServerLevel level, ServerPlayer player, ItemStack held, GroundRitualRecipe recipe,
                                    Map<ItemEntity, Integer> plan, Vec3 center) {
        if (!level.canSeeSky(BlockPos.containing(center))) {
            deny(player, reason("open_sky"));
            return;
        }
        if (busy(level, ConvergenceRitualEntity.class, center, 20.0D)) {
            deny(player, reason("already_running"));
            return;
        }
        ConvergenceRitualEntity ritual = new ConvergenceRitualEntity(ModEntities.CONVERGENCE_RITUAL.get(), level);
        ritual.setPos(center.x, center.y, center.z);
        ritual.setup(player, recipe.result(), take(player, held, plan));
        level.addFreshEntity(ritual);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5F, 0.5F);
    }

    private static void apotheosis(ServerLevel level, ServerPlayer player, ItemStack held, GroundRitualRecipe recipe,
                                   Map<ItemEntity, Integer> plan, Vec3 center) {
        if (!level.canSeeSky(BlockPos.containing(center))) {
            deny(player, reason("open_sky"));
            return;
        }
        if (busy(level, ApotheosisRitualEntity.class, center, 30.0D)) {
            deny(player, reason("already_running"));
            return;
        }
        SoulNetwork network = NetworkHelper.getSoulNetwork(player);
        int cost = Config.APOTHEOSIS_TOTAL_LP.get();
        if (network.getCurrentEssence() < cost) {
            deny(player, Component.translatable("rite." + BARMain.MOD_ID + ".reason.lp", cost));
            return;
        }

        ApotheosisRitualEntity ritual = new ApotheosisRitualEntity(ModEntities.APOTHEOSIS_RITUAL.get(), level);
        ritual.setPos(center.x, center.y, center.z);
        List<ItemStack> taken = take(player, held, plan);
        ritual.setup(player, recipe.result(), taken);
        level.addFreshEntity(ritual);
        if (cost > 0) network.syphon(SoulTicket.item(taken.get(taken.size() - 1), cost));

        level.playSound(null, center.x, center.y, center.z, SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 2.0F, 0.4F);
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".apotheosis_begins")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
    }

    private static void eclipse(ServerLevel level, ServerPlayer player, ItemStack held, GroundRitualRecipe recipe,
                                Map<ItemEntity, Integer> plan, Vec3 center) {
        if (level.dimension() != Level.OVERWORLD) {
            deny(player, reason("overworld"));
            return;
        }
        if (!level.isDay()) {
            deny(player, reason("daylight"));
            return;
        }
        if (!level.canSeeSky(BlockPos.containing(center))) {
            deny(player, reason("open_sky"));
            return;
        }
        if (!level.getEntities(ModEntities.ECLIPSE_RITUAL.get(), e -> e.isAlive()).isEmpty()) {
            deny(player, reason("eclipse_running"));
            return;
        }
        EclipseRitualEntity ritual = new EclipseRitualEntity(ModEntities.ECLIPSE_RITUAL.get(), level);
        ritual.setPos(center.x, center.y, center.z);
        ritual.setup(player, recipe.result(), take(player, held, plan));
        level.addFreshEntity(ritual);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 0.4F);
    }

    private static Vec3 center(Map<ItemEntity, Integer> plan, ServerPlayer player) {
        if (plan.isEmpty()) return player.position();
        double x = 0.0D, z = 0.0D, y = Double.MAX_VALUE;
        for (ItemEntity item : plan.keySet()) {
            x += item.getX();
            z += item.getZ();
            y = Math.min(y, item.getY());
        }
        return new Vec3(x / plan.size(), y, z / plan.size());
    }

    private static boolean busy(ServerLevel level, Class<? extends Entity> type, Vec3 center, double range) {
        return !level.getEntitiesOfClass(type, new AABB(center, center).inflate(range)).isEmpty();
    }

    private static List<ItemStack> take(ServerPlayer player, ItemStack held, Map<ItemEntity, Integer> plan) {
        List<ItemStack> taken = new ArrayList<>(RitualRecipes.consume(plan));
        ItemStack one = held.copy();
        one.setCount(1);
        taken.add(one);
        if (!player.isCreative()) held.shrink(1);
        return taken;
    }

    private static Component reason(String key) {
        return Component.translatable("rite." + BARMain.MOD_ID + ".reason." + key);
    }

    private static void deny(ServerPlayer player, Component reason) {
        player.displayClientMessage(reason.copy().withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), true);
        player.playNotifySound(SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.4F);
    }
}
