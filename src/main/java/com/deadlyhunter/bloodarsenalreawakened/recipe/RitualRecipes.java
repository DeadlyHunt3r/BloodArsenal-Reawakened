package com.deadlyhunter.bloodarsenalreawakened.recipe;

import com.deadlyhunter.bloodarsenalreawakened.registry.ModRecipes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RitualRecipes {
    public static final String CRIMSON_HEART = "crimson_heart";
    public static final String SANGUINE_HEART = "sanguine_heart";
    public static final String ASCENSION_HEART = "ascension_heart";
    public static final String SOUL_ANCHOR_FORGE = "soul_anchor_forge";
    public static final String ABYSSAL_FORGE = "abyssal_forge";
    public static final String ASCENDANT_FORGE = "ascendant_forge";
    public static final String CONVERGENCE = "convergence";
    public static final String APOTHEOSIS = "apotheosis";
    public static final String ECLIPSE = "eclipse";

    public static final List<String> DROPPED_CATALYST_RITUALS =
            List.of(ABYSSAL_FORGE, ASCENDANT_FORGE, CONVERGENCE, APOTHEOSIS, ECLIPSE);

    private RitualRecipes() {}

    public static List<GroundRitualRecipe> all(Level level) {
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.GROUND_RITUAL.get());
    }

    public static List<GroundRitualRecipe> forRitual(Level level, String ritual) {
        List<GroundRitualRecipe> out = new ArrayList<>();
        for (GroundRitualRecipe recipe : all(level)) {
            if (recipe.ritual().equals(ritual)) out.add(recipe);
        }
        out.sort(Comparator.comparingInt(GroundRitualRecipe::totalOfferings).reversed()
                .thenComparing(r -> r.getId().toString()));
        return out;
    }

    @Nullable
    public static GroundRitualRecipe withCatalyst(Level level, List<String> rituals, ItemStack held) {
        if (held.isEmpty()) return null;
        for (GroundRitualRecipe recipe : all(level)) {
            if (rituals.contains(recipe.ritual()) && recipe.hasCatalyst() && recipe.catalyst().test(held)) {
                return recipe;
            }
        }
        return null;
    }

    @Nullable
    public static Map<ItemEntity, Integer> plan(GroundRitualRecipe recipe, List<ItemEntity> drops) {
        Map<ItemEntity, Integer> plan = new LinkedHashMap<>();
        for (CountedIngredient offering : recipe.offerings()) {
            int needed = offering.count();
            for (ItemEntity drop : drops) {
                if (needed <= 0) break;
                if (!drop.isAlive() || !offering.ingredient().test(drop.getItem())) continue;
                int available = drop.getItem().getCount() - plan.getOrDefault(drop, 0);
                if (available <= 0) continue;
                int take = Math.min(available, needed);
                plan.merge(drop, take, Integer::sum);
                needed -= take;
            }
            if (needed > 0) return null;
        }
        return plan;
    }

    public static List<ItemStack> consume(Map<ItemEntity, Integer> plan) {
        List<ItemStack> taken = new ArrayList<>();
        plan.forEach((entity, amount) -> {
            ItemStack stack = entity.getItem();
            ItemStack removed = stack.copy();
            removed.setCount(amount);
            taken.add(removed);
            stack.shrink(amount);
            if (stack.isEmpty()) entity.discard();
            else entity.setItem(stack);
        });
        return taken;
    }

    public static Component describe(GroundRitualRecipe recipe) {
        Component list = Component.empty();
        boolean first = true;
        for (CountedIngredient offering : recipe.offerings()) {
            ItemStack shown = offering.display();
            if (shown.isEmpty()) continue;
            if (!first) list = list.copy().append(", ");
            list = list.copy().append(offering.count() + "x ").append(shown.getHoverName());
            first = false;
        }
        return list;
    }
}
