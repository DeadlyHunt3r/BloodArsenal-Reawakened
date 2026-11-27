package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArenaSpawnBlocker {
    private static final ResourceKey<Structure> DEVIL_ARENA = ResourceKey.create(Registries.STRUCTURE, BARMain.id("devil_arena"));
    private static final ResourceKey<Structure> ANGEL_ARENA = ResourceKey.create(Registries.STRUCTURE, BARMain.id("angel_arena"));

    private ArenaSpawnBlocker() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onSpawn(MobSpawnEvent.FinalizeSpawn event) {
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) return;
        ServerLevel level = event.getLevel().getLevel();
        ResourceKey<Structure> arena = level.dimension() == ModDimensions.BLACK_VOID ? DEVIL_ARENA
                : level.dimension() == ModDimensions.WHITE_DAY ? ANGEL_ARENA : null;
        if (arena == null) return;
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        if (level.structureManager().getStructureWithPieceAt(pos, arena).isValid()) {
            event.setSpawnCancelled(true);
        }
    }
}
