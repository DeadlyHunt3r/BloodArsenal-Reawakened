package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.HeartRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.ritual.HeartRite;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class HeartRitualHandler {
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (handle(event.getEntity(), event.getItemStack())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (handle(event.getEntity(), event.getItemStack())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean handle(Player player, ItemStack held) {
        if (!player.isShiftKeyDown()) return false;
        GroundRitualRecipe recipe = RitualRecipes.withCatalyst(player.level(), HeartRite.ritualIds(), held);
        if (recipe == null) return false;
        if (player.level().isClientSide()) return true;
        if (player instanceof ServerPlayer serverPlayer && player.level() instanceof ServerLevel level) {
            tryStart(serverPlayer, level, held, recipe);
        }
        return true;
    }

    private static void tryStart(ServerPlayer player, ServerLevel level, ItemStack held, GroundRitualRecipe recipe) {
        HeartRite rite = HeartRite.byRitual(recipe.ritual());
        if (rite == null) return;

        AABB busyBox = player.getBoundingBox().inflate(rite.leash() * 2.0D);
        if (!level.getEntitiesOfClass(HeartRitualEntity.class, busyBox).isEmpty()) {
            deny(player, Component.translatable("rite." + BARMain.MOD_ID + ".reason.already_running"));
            return;
        }

        Vec3 center = ritualCenter(player, level);
        Component blocked = rite.checkConditions(level, BlockPos.containing(center));
        if (blocked != null) {
            deny(player, blocked);
            return;
        }

        SoulNetwork network = NetworkHelper.getSoulNetwork(player);
        if (network.getCurrentEssence() < rite.lpCost()) {
            deny(player, Component.translatable("rite." + BARMain.MOD_ID + ".reason.lp", rite.lpCost()));
            return;
        }

        AABB box = player.getBoundingBox().inflate(HeartRite.OFFERING_RADIUS);
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, box,
                e -> e.isAlive() && !e.getItem().isEmpty());
        Map<ItemEntity, Integer> plan = RitualRecipes.plan(recipe, drops);
        if (plan == null) {
            deny(player, Component.translatable("rite." + BARMain.MOD_ID + ".reason.offerings",
                    RitualRecipes.describe(recipe)));
            return;
        }

        List<ItemStack> taken = RitualRecipes.consume(plan);
        ItemStack catalyst = held.copy();
        catalyst.setCount(1);
        taken.add(catalyst);
        if (!player.isCreative()) held.shrink(1);

        HeartRitualEntity ritual = new HeartRitualEntity(ModEntities.HEART_RITUAL.get(), level);
        ritual.setPos(center.x, center.y, center.z);
        ritual.setup(player, rite, taken, recipe.result());
        level.addFreshEntity(ritual);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.4F, 0.6F);
        player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".begins", rite.title())
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
    }

    private static Vec3 ritualCenter(ServerPlayer player, ServerLevel level) {
        Vec3 look = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        if (look.lengthSqr() < 1.0E-4D) look = new Vec3(0.0D, 0.0D, 1.0D);
        Vec3 ahead = player.position().add(look.normalize().scale(2.5D));
        BlockPos pos = BlockPos.containing(ahead);
        for (int dy = 1; dy >= -2; dy--) {
            BlockPos candidate = pos.above(dy);
            if (level.getBlockState(candidate).getCollisionShape(level, candidate).isEmpty()
                    && level.getBlockState(candidate.above()).getCollisionShape(level, candidate.above()).isEmpty()
                    && !level.getBlockState(candidate.below()).getCollisionShape(level, candidate.below()).isEmpty()) {
                return new Vec3(ahead.x, candidate.getY() + 0.01D, ahead.z);
            }
        }
        return player.position().add(0.0D, 0.01D, 0.0D);
    }

    private static void deny(ServerPlayer player, Component reason) {
        player.displayClientMessage(reason.copy().withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), true);
        player.playNotifySound(SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.4F);
    }

    private HeartRitualHandler() {}
}
