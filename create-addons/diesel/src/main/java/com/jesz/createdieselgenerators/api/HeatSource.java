package com.jesz.createdieselgenerators.api;

import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The heater of another mod under a distillation tower or a bulk fermenter. The burners of Create are already known, by their
 * block state. Given to {@link HeatSources#register}; asked on the server.
 */
public interface HeatSource {
    /** The heat which comes up from this block, NONE if it is not one of this source. Asked twice a second. */
    HeatLevel heatAt(Level level, BlockPos pos);

    /** How many burners of this heat the block is worth: a tower makes as many recipes at once. */
    default int burnersAt(Level level, BlockPos pos, HeatLevel heat) {
        return 1;
    }

    /** One recipe was made with the heat of this block. */
    default void spend(Level level, BlockPos pos, HeatCondition needed) {
    }
}
