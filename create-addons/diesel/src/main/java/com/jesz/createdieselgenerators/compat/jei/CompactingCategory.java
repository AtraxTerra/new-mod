package com.jesz.createdieselgenerators.compat.jei;

import com.jesz.createdieselgenerators.recipe.CompactingRecipe;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.client.compat.jei.category.BasinCategory;
import com.zurrtum.create.client.compat.jei.renderer.TwoIconRenderer;
import com.zurrtum.create.client.foundation.gui.render.PressBasinRenderState;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.joml.Matrix3x2f;

/** Compacting which gives fluids: it looks like that of Create, next to which it stands. */
public class CompactingCategory extends CDGCategory<CompactingRecipe> {
    @Override
    public IRecipeType<RecipeHolder<CompactingRecipe>> getRecipeType() {
        return CDGJeiPlugin.COMPACTING;
    }

    @Override
    public Component getTitle() {
        return CreateLang.translateDirect("recipe.packing");
    }

    @Override
    public IDrawable getIcon() {
        return new TwoIconRenderer(AllItems.MECHANICAL_PRESS, AllItems.BASIN);
    }

    @Override
    public int getHeight() {
        return 103;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CompactingRecipe> entry, IFocusGroup focuses) {
        CompactingRecipe recipe = entry.value();
        BasinCategory.addIngredientSlots(builder, recipe);
        addOutputs(builder, recipe, size(recipe) <= 4 ? 51 : 60);
        BasinCategory.addHeatSlots(builder, recipe);
    }

    private static int size(CompactingRecipe recipe) {
        return recipe.getRollableResults().size() + recipe.getFluidResults().size();
    }

    @Override
    public void draw(RecipeHolder<CompactingRecipe> entry, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        CompactingRecipe recipe = entry.value();
        BasinCategory.drawBackground(recipe, graphics, size(recipe));
        graphics.guiRenderState.addPicturesInPictureState(new PressBasinRenderState(new Matrix3x2f(graphics.pose()), 91, -5));
    }
}
