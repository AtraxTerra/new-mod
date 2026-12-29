// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.recipe;

import com.jesz.createdieselgenerators.foundation.CDGInv;
import com.zurrtum.create.content.processing.basin.BasinInput;
import com.zurrtum.create.content.processing.basin.BasinRecipe;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import com.zurrtum.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** A recipe of a basin which may give items and fluids. Nothing is taken unless all of the results have room. */
public abstract class CDGBasinRecipe extends CDGProcessingRecipe<BasinInput> implements BasinRecipe {
    protected CDGBasinRecipe(CDGRecipeParams params) {
        super(params);
    }

    /** What the recipe asks for besides its ingredients and its heat. */
    protected boolean allows(BasinInput input) {
        return true;
    }

    @Override
    public HeatCondition heat() {
        return getRequiredHeat();
    }

    @Override
    public boolean matches(BasinInput input, Level level) {
        if (!allows(input) || !heat().testBlazeBurner(input.heat()))
            return false;
        ServerFilteringBehaviour filter = input.filter();
        if (filter == null)
            return false;
        if (getRollableResults().isEmpty()) {
            if (!filter.test(getFluidResults().getFirst()))
                return false;
        } else if (!filter.test(getRollableResults().getFirst().create()))
            return false;
        List<ItemStack> outputs = BasinRecipe.tryCraft(input, ingredients());
        if (outputs == null || !BasinRecipe.matchFluidIngredient(input, fluidIngredients()))
            return false;
        ProcessingOutput.rollOutput(input.random(), getRollableResults(), outputs::add);
        return hasRoom(input, outputs);
    }

    @Override
    public boolean apply(BasinInput input) {
        if (!allows(input) || !heat().testBlazeBurner(input.heat()))
            return false;
        Deque<Runnable> commit = new ArrayDeque<>();
        List<ItemStack> outputs = BasinRecipe.prepareCraft(input, ingredients(), commit);
        if (outputs == null || !BasinRecipe.prepareFluidCraft(input, fluidIngredients(), commit))
            return false;
        ProcessingOutput.rollOutput(input.random(), getRollableResults(), outputs::add);
        if (!hasRoom(input, outputs))
            return false;
        commit.forEach(Runnable::run);
        return input.acceptOutputs(outputs, getFluidResults(), false);
    }

    private boolean hasRoom(BasinInput input, List<ItemStack> outputs) {
        return input.acceptOutputs(outputs, getFluidResults(), true) && CDGInv.hasRoomInBasin(input.blockEntity(), outputs);
    }
}
