// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.client.gui.render;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

/** A hammer or wire cutters working on an item, twice as large as an icon, in a recipe. */
public record ToolAtWorkRenderState(Matrix3x2f pose, ItemStack tool, int x0, int y0, ScreenRectangle bounds) implements PictureInPictureRenderState {
    private static final int WIDTH = 48;
    private static final int HEIGHT = 40;

    /** @param x the left of the 32 pixels of the tool: it swings a little out of them */
    public static ToolAtWorkRenderState at(Matrix3x2f pose, ItemStack tool, int x, int y) {
        int left = x + 16 - WIDTH / 2;
        int top = y + 32 - HEIGHT;
        return new ToolAtWorkRenderState(pose, tool, left, top, new ScreenRectangle(left, top, WIDTH, HEIGHT).transformMaxBounds(pose));
    }

    @Override
    public int x1() {
        return x0 + WIDTH;
    }

    @Override
    public int y1() {
        return y0 + HEIGHT;
    }

    @Override
    public float scale() {
        return 32;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return null;
    }
}
