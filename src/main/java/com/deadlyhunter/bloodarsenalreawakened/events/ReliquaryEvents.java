package com.deadlyhunter.bloodarsenalreawakened.events;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReliquaryEvents {
    private static final ResourceKey<Structure> RELIQUARY =
            ResourceKey.create(Registries.STRUCTURE, BARMain.id("reliquary"));
    private static final Map<Long, Integer> PROGRESS = new HashMap<>();

    private ReliquaryEvents() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != ModDimensions.WHITE_DAY) return;
        BlockPos bell = event.getPos();
        if (!level.getBlockState(bell).is(Blocks.BELL)) return;

        StructureStart start = level.structureManager().getStructureWithPieceAt(bell, RELIQUARY);
        if (!start.isValid()) return;

        int index = candlesBeside(level, bell);
        if (index <= 0) return;

        long key = start.getChunkPos().toLong();
        int expected = PROGRESS.getOrDefault(key, 1);
        if (index != expected) {
            PROGRESS.put(key, 1);
            level.playSound(null, bell, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 1.5F, 0.5F);
            level.sendParticles(ParticleTypes.SMOKE, bell.getX() + 0.5D, bell.getY() + 1.0D, bell.getZ() + 0.5D, 12, 0.3D, 0.3D, 0.3D, 0.01D);
            return;
        }

        level.playSound(null, bell, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0F, 0.6F + expected * 0.2F);
        level.sendParticles(ParticleTypes.END_ROD, bell.getX() + 0.5D, bell.getY() + 1.0D, bell.getZ() + 0.5D, 10, 0.3D, 0.3D, 0.3D, 0.02D);
        if (expected < 4) {
            PROGRESS.put(key, expected + 1);
            return;
        }

        PROGRESS.remove(key);
        if (openSeals(level, start.getBoundingBox()) > 0) {
            level.playSound(null, bell, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0F, 1.2F);
            event.getEntity().displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".reliquary_opened")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
        }
    }

    private static int candlesBeside(ServerLevel level, BlockPos bell) {
        for (int dy = 0; dy >= -1; dy--) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockState state = level.getBlockState(bell.relative(dir).above(dy));
                if (state.getBlock() instanceof CandleBlock) return state.getValue(CandleBlock.CANDLES);
            }
        }
        return 0;
    }

    private static int openSeals(ServerLevel level, BoundingBox bb) {
        int opened = 0;
        for (BlockPos pos : BlockPos.betweenClosed(bb.minX(), bb.minY(), bb.minZ(), bb.maxX(), bb.maxY(), bb.maxZ())) {
            if (!level.getBlockState(pos).is(ModBlocks.RELIQUARY_SEAL.get())) continue;
            level.removeBlock(pos, false);
            level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.05D);
            opened++;
        }
        return opened;
    }
}
