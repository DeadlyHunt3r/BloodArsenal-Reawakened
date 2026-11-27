package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class BloodGearClient {
    private static BloodArmorModel armor;

    private BloodGearClient() {}

    public static IClientItemExtensions armor() {
        return new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (armor == null) armor = new BloodArmorModel(Minecraft.getInstance().getEntityModels().bakeLayer(BloodArmorModel.LAYER));
                return armor.show(slot);
            }
        };
    }

    public static IClientItemExtensions weapon() {
        return new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return BloodWeaponRenderer.get();
            }
        };
    }
}
