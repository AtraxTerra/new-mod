package com.hlysine.create_connected.registrate;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The vanilla blocks which Create copies the properties of.
 */
public final class SharedProperties {

    private SharedProperties() {
    }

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
}
