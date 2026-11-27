package com.deadlyhunter.bloodarsenalreawakened.compat.jei;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.recipe.CountedIngredient;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;

public class GroundRitualCategory implements IRecipeCategory<GroundRitualRecipe> {
    private static final int WIDTH = 160;
    private static final int GRID_TOP = 12;
    private static final int SLOT = 18;
    private static final int COLUMNS = 3;
    private static final int TEXT_TOP = GRID_TOP + SLOT * COLUMNS + 4;
    private static final int LINE_HEIGHT = 10;
    private static final int MAX_LINES = 8;
    private static final int HEIGHT = TEXT_TOP + MAX_LINES * LINE_HEIGHT;
    private static final int CATALYST_X = 66;
    private static final int OUTPUT_X = 128;
    private static final int MIDDLE_Y = GRID_TOP + SLOT;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int NAME_COLOR = 0xFF7A1620;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slot;

    public GroundRitualCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.SOUL_ANCHOR.get()));
        this.slot = guiHelper.getSlotDrawable();
    }

    @Override
    public RecipeType<GroundRitualRecipe> getRecipeType() {
        return BARJeiPlugin.GROUND_RITUAL;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei." + BARMain.MOD_ID + ".ground_ritual");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, GroundRitualRecipe recipe, IFocusGroup focuses) {
        List<CountedIngredient> offerings = recipe.offerings();
        for (int i = 0; i < offerings.size(); i++) {
            CountedIngredient offering = offerings.get(i);
            List<ItemStack> stacks = Arrays.stream(offering.ingredient().getItems())
                    .map(stack -> stack.copyWithCount(offering.count()))
                    .toList();
            builder.addSlot(RecipeIngredientRole.INPUT, gridX(i) + 1, gridY(i) + 1)
                    .addIngredients(VanillaTypes.ITEM_STACK, stacks);
        }
        if (recipe.hasCatalyst()) {
            builder.addSlot(RecipeIngredientRole.INPUT, CATALYST_X + 1, MIDDLE_Y + 1)
                    .addIngredients(recipe.catalyst());
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X + 1, MIDDLE_Y + 1)
                .addItemStack(recipe.result());
    }

    @Override
    public void draw(GroundRitualRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        String key = "jei." + BARMain.MOD_ID + ".ritual." + recipe.ritual();

        graphics.drawString(font, Component.translatable(key), 0, 0, NAME_COLOR, false);

        for (int i = 0; i < recipe.offerings().size(); i++) {
            slot.draw(graphics, gridX(i), gridY(i));
        }
        if (recipe.hasCatalyst()) {
            slot.draw(graphics, CATALYST_X, MIDDLE_Y);
            graphics.drawString(font, "+", CATALYST_X - 9, MIDDLE_Y + 5, TEXT_COLOR, false);
        }
        slot.draw(graphics, OUTPUT_X, MIDDLE_Y);
        graphics.drawString(font, "→", OUTPUT_X - 22, MIDDLE_Y + 5, NAME_COLOR, false);

        List<FormattedCharSequence> lines = font.split(Component.translatable(key + ".how"), WIDTH);
        int y = TEXT_TOP;
        for (int i = 0; i < Math.min(MAX_LINES, lines.size()); i++) {
            graphics.drawString(font, lines.get(i), 0, y + i * LINE_HEIGHT, TEXT_COLOR, false);
        }
    }

    private static int gridX(int index) {
        return (index % COLUMNS) * SLOT;
    }

    private static int gridY(int index) {
        return GRID_TOP + (index / COLUMNS) * SLOT;
    }
}
