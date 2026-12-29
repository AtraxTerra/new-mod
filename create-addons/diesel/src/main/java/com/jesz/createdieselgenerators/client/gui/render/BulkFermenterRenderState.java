// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.client.gui.render;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

/** A bulk fermenter three blocks high, in a recipe. */
public record BulkFermenterRenderState(Matrix3x2f pose, int x0, int y0, ScreenRectangle bounds) implements PictureInPictureRenderState {
    public static final int WIDTH = 36;
    public static final int SCALE = 23;
    public static final int HEIGHT = 3 * SCALE + 16;

    public BulkFermenterRenderState(Matrix3x2f pose, int x, int y) {
        this(pose, x, y, new ScreenRectangle(x, y, WIDTH, HEIGHT).transformMaxBounds(pose));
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
        return SCALE;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return null;
    }
}
