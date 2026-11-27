package com.deadlyhunter.bloodarsenalreawakened.block;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModDimensions;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.SeraphArena;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CelestialAltarBlock extends Block {
    public CelestialAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean effigy = held.is(ModItems.GILDED_EFFIGY.get());
        if (level.isClientSide) return effigy ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        if (!(level instanceof ServerLevel server)) return InteractionResult.PASS;

        if (!effigy) {
            tell(player, "celestial_altar_needs_effigy", ChatFormatting.GOLD);
            return InteractionResult.CONSUME;
        }
        if (server.dimension() != ModDimensions.WHITE_DAY) {
            tell(player, "celestial_altar_wrong_place", ChatFormatting.GOLD);
            return InteractionResult.CONSUME;
        }
        if (SeraphArena.seraphPresent(server, pos)) {
            tell(player, "celestial_altar_busy", ChatFormatting.YELLOW);
            return InteractionResult.CONSUME;
        }

        if (!player.isCreative()) held.shrink(1);
        SeraphArena.summon(server, pos, Long.MIN_VALUE);
        server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 80, 0.4D, 1.5D, 0.4D, 0.05D);
        server.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 0.6F);
        return InteractionResult.CONSUME;
    }

    private static void tell(Player player, String key, ChatFormatting color) {
        player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + "." + key)
                .withStyle(color, ChatFormatting.ITALIC), true);
    }
}
