package com.deadlyhunter.bloodarsenalreawakened.item;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.DimensionGateEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.SacrificialRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.util.RitualScan;
import com.deadlyhunter.bloodarsenalreawakened.world.GateLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class DormantAbyssalCoreItem extends Item {
    public DormantAbyssalCoreItem(Properties props) {
        super(props);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level().isClientSide || !entity.onGround()) return false;
        if (!RitualScan.shouldScan(entity)) return false;

        Level level = entity.level();
        Entity thrower = entity.getOwner();
        Player player = thrower instanceof Player p ? p : null;
        if (level.dimension() == ModDimensions.BLACK_VOID || level.dimension() == ModDimensions.WHITE_DAY) {
            return RitualScan.hint(player, entity, text("well_wrong_place"));
        }

        BlockPos at = entity.blockPosition();
        BlockPos center = GateLayout.findWellCenter(level, at);
        if (center == null) center = GateLayout.findWellCenter(level, at.below());
        if (center == null) {
            String problem = GateLayout.wellProblem(level, at);
            return RitualScan.hint(player, entity, Component.translatable("message." + BARMain.MOD_ID + ".well_unfinished",
                    Component.translatable("ritual." + BARMain.MOD_ID + ".problem." + problem)).withStyle(ChatFormatting.DARK_RED));
        }
        AABB around = new AABB(center).inflate(2.0D);
        if (!level.getEntitiesOfClass(SacrificialRitualEntity.class, around).isEmpty()
                || !level.getEntitiesOfClass(DimensionGateEntity.class, around).isEmpty()) {
            return RitualScan.hint(player, entity, text("well_busy"));
        }

        SacrificialRitualEntity ritual = new SacrificialRitualEntity(ModEntities.SACRIFICIAL_RITUAL.get(), level);
        ritual.setCenter(center);
        if (thrower != null) ritual.setOwner(thrower.getUUID());
        level.addFreshEntity(ritual);
        level.playSound(null, center, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 0.4F);
        level.playSound(null, center, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.6F);
        if (player != null) player.displayClientMessage(text("well_awakened"), true);

        RitualScan.consume(entity, 1);
        return true;
    }

    private static Component text(String key) {
        return Component.translatable("message." + BARMain.MOD_ID + "." + key).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC);
    }
}
