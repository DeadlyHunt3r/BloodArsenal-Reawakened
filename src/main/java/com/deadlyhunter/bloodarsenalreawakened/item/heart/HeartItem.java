package com.deadlyhunter.bloodarsenalreawakened.item.heart;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HeartItem extends Item {
    public enum Type {
        CRIMSON("crimson"),
        SANGUINE("sanguine"),
        ASCENSION("ascension");

        public final String id;
        Type(String id) { this.id = id; }
    }

    private final Type type;
    private static final FoodProperties FOOD = new FoodProperties.Builder()
            .nutrition(0).saturationMod(0.0f).alwaysEat().build();

    public HeartItem(Properties props, Type type) {
        super(props.food(FOOD).stacksTo(16));
        this.type = type;
    }

    public Type getHeartType() { return type; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            int used = HeartUtils.getUses(player, type);
            if (used >= HeartUtils.maxUses(type)) {
                int punishment = Config.HEART_OVEREAT_DAMAGE.get();
                if (punishment > 0) {
                    player.hurt(player.damageSources().magic(), punishment);
                }

                player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".heart_limit",
                        HeartUtils.maxUses(type)).withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }
        }

        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            int used = HeartUtils.getUses(player, type);
            if (used < HeartUtils.maxUses(type)) {
                HeartUtils.setUses(player, type, used + 1);
                HeartUtils.applyAllHeartBonuses(player);

                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
                player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".heart_consumed",
                        stack.getHoverName(), used + 1, HeartUtils.maxUses(type)), true);
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
