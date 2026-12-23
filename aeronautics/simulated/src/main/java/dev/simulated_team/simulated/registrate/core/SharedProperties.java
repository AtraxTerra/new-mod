package dev.simulated_team.simulated.registrate.core;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The blocks of vanilla which properties are copied from
 */
public final class SharedProperties {

    public static Block wooden() {
        return Blocks.STRIPPED_SPRUCE_WOOD;
    }

    public static Block stone() {
        return Blocks.ANDESITE;
    }

    public static Block softMetal() {
        return Blocks.GOLD_BLOCK;
    }

    public static Block copperMetal() {
        return Blocks.COPPER_BLOCK.weathering().unaffected();
    }

    public static Block netheriteMetal() {
        return Blocks.NETHERITE_BLOCK;
    }
}
