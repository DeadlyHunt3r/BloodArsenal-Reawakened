package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.world.DevilArena;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ObeliskStrikeEvents {
    private ObeliskStrikeEvents() {}

    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        if (!event.getLevel().getBlockState(event.getPos()).is(ModBlocks.BLOOD_OBELISK.get())) return;
        if (event.getEntity().isCreative()) return;
        if (event.getLevel() instanceof ServerLevel level) DevilArena.strike(level, event.getPos(), event.getEntity());
        event.getEntity().swing(event.getHand());
    }

    @SubscribeEvent
    public static void onProjectile(ProjectileImpactEvent event) {
        HitResult hit = event.getRayTraceResult();
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return;
        Projectile projectile = event.getProjectile();
        if (!(projectile.level() instanceof ServerLevel level)) return;
        if (!level.getBlockState(blockHit.getBlockPos()).is(ModBlocks.BLOOD_OBELISK.get())) return;
        if (!(projectile.getOwner() instanceof Player)) return;
        DevilArena.strike(level, blockHit.getBlockPos(), projectile.getOwner());
    }
}
