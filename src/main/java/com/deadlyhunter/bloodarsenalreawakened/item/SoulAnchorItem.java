package com.deadlyhunter.bloodarsenalreawakened.item;

import com.deadlyhunter.bloodarsenalreawakened.entity.SoulAnchorEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModEntities;
import com.deadlyhunter.bloodarsenalreawakened.util.RitualScan;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public class SoulAnchorItem extends Item {
    private static final double OWNER_SEARCH_RADIUS = 8.0D;

    public SoulAnchorItem(Properties props) {
        super(props);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level().isClientSide || !entity.onGround()) return false;
        if (!RitualScan.shouldScan(entity)) return false;
        if (!(entity.level() instanceof ServerLevel level)) return false;

        UUID owner = resolveOwner(level, entity);
        if (owner == null) return false;

        SoulAnchorEntity anchor = new SoulAnchorEntity(ModEntities.SOUL_ANCHOR.get(), level);
        anchor.setPos(entity.getX(), entity.getY() + 1.2, entity.getZ());
        anchor.setOwner(owner);
        level.addFreshEntity(anchor);

        RitualScan.consume(entity, 1);
        return true;
    }

    private static UUID resolveOwner(ServerLevel level, ItemEntity entity) {
        Entity thrower = entity.getOwner();
        if (thrower instanceof Player player) return player.getUUID();

        Player nearest = level.getNearestPlayer(entity, OWNER_SEARCH_RADIUS);
        return nearest == null ? null : nearest.getUUID();
    }
}
