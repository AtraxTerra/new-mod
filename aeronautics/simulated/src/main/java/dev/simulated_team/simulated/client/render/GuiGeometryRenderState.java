package dev.simulated_team.simulated.client.render;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fc;

/**
 * Geometry recorded in the coordinates of the screen, relative to the top left corner of the area it is drawn in
 */
public record GuiGeometryRenderState(RecordedGeometry geometry, Matrix3x2fc pose, int x0, int y0, int x1, int y1,
                                     @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
    @Override
    public float scale() {
        return 1.0F;
    }
}
