package com.deadlyhunter.bloodarsenalreawakened.block;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.DevilArena;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class AbyssalAltarBlock extends Block {
    public AbyssalAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean effigy = held.is(ModItems.BLEEDING_EFFIGY.get());
        if (level.isClientSide) return effigy ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        if (!(level instanceof ServerLevel server)) return InteractionResult.PASS;

        if (!effigy) {
            tell(player, "altar_needs_effigy", ChatFormatting.DARK_PURPLE);
            return InteractionResult.CONSUME;
        }
        if (server.dimension() != ModDimensions.BLACK_VOID) {
            tell(player, "altar_wrong_place", ChatFormatting.DARK_PURPLE);
            return InteractionResult.CONSUME;
        }
        if (DevilArena.devilPresent(server, pos)) {
            tell(player, "altar_busy", ChatFormatting.RED);
            return InteractionResult.CONSUME;
        }

        if (!player.isCreative()) held.shrink(1);
        DevilArena.summon(server, pos, Long.MIN_VALUE);
        server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                60, 0.4D, 0.6D, 0.4D, 0.05D);
        server.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.4F, 0.5F);
        return InteractionResult.CONSUME;
    }

    private static void tell(Player player, String key, ChatFormatting color) {
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + "." + key)
                .withStyle(color, ChatFormatting.ITALIC), true);
    }
}
