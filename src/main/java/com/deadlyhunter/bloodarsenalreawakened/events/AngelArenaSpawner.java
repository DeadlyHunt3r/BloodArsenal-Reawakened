package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.FallenAngelEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import com.deadlyhunter.bloodarsenalreawakened.world.AngelArenaData;
import com.deadlyhunter.bloodarsenalreawakened.world.SeraphArena;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.WhiteDayStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AngelArenaSpawner {
    private static final ResourceKey<Structure> ANGEL_ARENA =
            ResourceKey.create(Registries.STRUCTURE, BARMain.id("angel_arena"));

    private AngelArenaSpawner() {}

    public static BlockPos altarOf(StructureStart start) {
        BoundingBox bb = start.getBoundingBox();
        int cx = (bb.minX() + bb.maxX()) / 2;
        int cz = (bb.minZ() + bb.maxZ()) / 2;
        return new BlockPos(cx, bb.minY() + WhiteDayStructure.Variant.SERAPH_ARENA.below + 1, cz);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0 || player.isCreative() || player.isSpectator()) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (level.dimension() != ModDimensions.WHITE_DAY) return;

        StructureStart start = level.structureManager().getStructureWithPieceAt(player.blockPosition(), ANGEL_ARENA);
        if (!start.isValid()) return;

        long key = start.getChunkPos().toLong();
        if (AngelArenaData.get(level).isCleared(key)) return;

        BlockPos altar = altarOf(start);
        double dx = player.getX() - (altar.getX() + 0.5D);
        double dz = player.getZ() - (altar.getZ() + 0.5D);
        if (dx * dx + dz * dz > (SeraphArena.RADIUS - 6) * (SeraphArena.RADIUS - 6)) return;
        if (player.getY() < altar.getY() - 2) return;
        if (SeraphArena.seraphPresent(level, altar)) return;

        SeraphArena.summon(level, altar, key);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != ModDimensions.WHITE_DAY) return;
        BlockPos bell = event.getPos();
        if (!level.getBlockState(bell).is(Blocks.BELL)) return;
        for (FallenAngelEntity seraph : level.getEntitiesOfClass(FallenAngelEntity.class, new AABB(bell).inflate(48.0D), FallenAngelEntity::isAlive)) {
            seraph.onBellRung(level, bell.immutable(), event.getEntity());
        }
    }
}
