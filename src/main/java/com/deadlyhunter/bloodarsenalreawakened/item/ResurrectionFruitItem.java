package com.deadlyhunter.bloodarsenalreawakened.item;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ResurrectionFruitItem extends Item {
    public static final int ASCEND_TICKS = 160;

    public static final FoodProperties FOOD = new FoodProperties.Builder()
            .nutrition(4)
            .saturationMod(0.6f)
            .alwaysEat()
            .build();

    public ResurrectionFruitItem(Properties props) {
        super(props.food(FOOD));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        ItemStack result = super.finishUsingItem(stack, level, user);

        if (!level.isClientSide) {
            user.addEffect(new MobEffectInstance(
                    ModEffects.ASCENSION.get(),
                    ASCEND_TICKS,
                    0,
                    false,
                    true,
                    true
            ));
            level.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.4f);
        }

        return result;
    }
}
