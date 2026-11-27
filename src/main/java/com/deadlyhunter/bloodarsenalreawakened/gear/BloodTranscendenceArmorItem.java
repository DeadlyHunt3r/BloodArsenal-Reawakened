package com.deadlyhunter.bloodarsenalreawakened.gear;

import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodGearClient;
import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.config.SyncedConfig;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class BloodTranscendenceArmorItem extends ArmorItem {
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(BloodGearClient.armor());
    }

    public BloodTranscendenceArmorItem(ModArmorMaterials mat, Type type, Properties props) {
        super(mat, type, props);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return BARMain.MOD_ID + ":textures/models/armor/blood_transcendence.png";
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
        return 0;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return 0;
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int count = 0;
        Player clientPlayer = Minecraft.getInstance().player;
        if (clientPlayer != null) {
            count = countEquipped(clientPlayer);
        }

        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".armor_set")
                .withStyle(ChatFormatting.DARK_RED)
                .append(Component.literal(" (" + count + "/4)").withStyle(ChatFormatting.GRAY)));

        if (clientPlayer != null && SyncedConfig.get(Config.ARMOR_HEALTH_MODE) == Config.HealthMode.SET) {
            double hearts = BloodPrice.sacrificedHearts(clientPlayer);
            tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".blood_price",
                            BloodPrice.formatHearts(hearts), BloodPrice.formatPercent(BloodPrice.damageBonus(hearts)))
                    .withStyle(ChatFormatting.DARK_RED));
        }
        double lifesteal = SyncedConfig.get(Config.ARMOR_LIFESTEAL);
        if (lifesteal > 0.0D) {
            tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".lifesteal", BloodPrice.formatPercent(lifesteal))
                    .withStyle(ChatFormatting.RED));
        }

        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".armor_hint")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    public static int countEquipped(Player p) {
        int c = 0;
        ItemStack head = p.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack legs = p.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack feet = p.getItemBySlot(EquipmentSlot.FEET);

        if (head.is(ModItems.HELM_OF_BLOODSIGHT.get())) c++;
        if (chest.is(ModItems.BREASTPLATE_OF_FURY.get())) c++;
        if (legs.is(ModItems.HUNTERS_GREAVES.get())) c++;
        if (feet.is(ModItems.BOOTS_OF_THE_FROSTBLOOD.get())) c++;
        return c;
    }
}
