package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import com.deadlyhunter.bloodarsenalreawakened.world.DevilArena;
import com.deadlyhunter.bloodarsenalreawakened.world.DevilArenaData;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.BlackVoidStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DevilArenaSpawner {
    private static final ResourceKey<Structure> DEVIL_ARENA =
            ResourceKey.create(Registries.STRUCTURE, new ResourceLocation(BARMain.MOD_ID, "devil_arena"));

    private DevilArenaSpawner() {}

    public static BlockPos altarOf(StructureStart start) {
        BoundingBox bb = start.getBoundingBox();
        int cx = (bb.minX() + bb.maxX()) / 2;
        int cz = (bb.minZ() + bb.maxZ()) / 2;
        return new BlockPos(cx, bb.minY() + BlackVoidStructure.Variant.BLOOD_ALTAR_ARENA.below + 1, cz);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0 || player.isCreative() || player.isSpectator()) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (level.dimension() != ModDimensions.BLACK_VOID) return;

        StructureStart start = level.structureManager().getStructureWithPieceAt(player.blockPosition(), DEVIL_ARENA);
        if (!start.isValid()) return;

        long key = start.getChunkPos().toLong();
        if (DevilArenaData.get(level).isCleared(key)) return;

        BlockPos altar = altarOf(start);
        double dx = player.getX() - (altar.getX() + 0.5D);
        double dz = player.getZ() - (altar.getZ() + 0.5D);
        if (dx * dx + dz * dz > (DevilArena.RADIUS - 2) * (DevilArena.RADIUS - 2)) return;
        if (player.getY() < altar.getY() - 2) return;
        if (DevilArena.devilPresent(level, altar)) return;

        DevilArena.summon(level, altar, key);
    }
}
