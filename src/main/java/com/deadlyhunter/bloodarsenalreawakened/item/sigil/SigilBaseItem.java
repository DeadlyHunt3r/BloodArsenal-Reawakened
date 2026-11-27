package com.deadlyhunter.bloodarsenalreawakened.item.sigil;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import wayoftime.bloodmagic.common.item.IBindable;
import wayoftime.bloodmagic.core.data.Binding;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.util.helper.BindableHelper;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.List;

public class SigilBaseItem extends Item implements IBindable {
    public SigilBaseItem(Properties props) {
        super(props);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) return;
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + "." + key.getPath() + ".desc")
                .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
        Binding binding = getBinding(stack);
        if (binding != null) {
            tooltip.add(Component.translatable("tooltip.bloodmagic.currentOwner", binding.getOwnerName())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    public static SoulNetwork network(ItemStack stack, Player player) {
        Binding binding = Binding.fromStack(stack);
        if (binding == null) {
            BindableHelper.applyBinding(stack, player);
            binding = Binding.fromStack(stack);
        }
        return binding != null ? NetworkHelper.getSoulNetwork(binding) : NetworkHelper.getSoulNetwork(player);
    }

    public static class Toggleable extends SigilBaseItem {
        public static final String TAG_ACTIVATED = "Activated";

        public Toggleable(Properties props) {
            super(props.stacksTo(1));
        }

        public static boolean isActive(ItemStack stack) {
            return stack.getOrCreateTag().getBoolean(TAG_ACTIVATED);
        }

        public static void setActive(ItemStack stack, boolean value) {
            stack.getOrCreateTag().putBoolean(TAG_ACTIVATED, value);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                setActive(stack, !isActive(stack));
                player.displayClientMessage(Component.translatable(
                        isActive(stack) ? "message." + BARMain.MOD_ID + ".sigil_activated"
                                        : "message." + BARMain.MOD_ID + ".sigil_deactivated",
                        stack.getHoverName()), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Nullable
        public static ItemStack findActive(Player player, Class<? extends Toggleable> type) {
            for (ItemStack stack : player.getInventory().items) {
                if (type.isInstance(stack.getItem()) && isActive(stack)) return stack;
            }
            for (ItemStack stack : player.getInventory().offhand) {
                if (type.isInstance(stack.getItem()) && isActive(stack)) return stack;
            }
            for (ItemStack stack : player.getInventory().armor) {
                if (type.isInstance(stack.getItem()) && isActive(stack)) return stack;
            }
            return null;
        }

        public static void deactivateAll(Player player, Class<? extends Toggleable> type) {
            player.getInventory().items.forEach(s -> deactivateIfMatching(s, type));
            player.getInventory().offhand.forEach(s -> deactivateIfMatching(s, type));
            player.getInventory().armor.forEach(s -> deactivateIfMatching(s, type));
        }

        private static void deactivateIfMatching(ItemStack stack, Class<? extends Toggleable> type) {
            if (type.isInstance(stack.getItem()) && isActive(stack)) setActive(stack, false);
        }
    }

    public static class InstantUse extends SigilBaseItem {
        public InstantUse(Properties props) {
            super(props.stacksTo(1));
        }
    }
}
