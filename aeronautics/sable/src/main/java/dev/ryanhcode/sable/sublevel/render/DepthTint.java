package dev.ryanhcode.sable.sublevel.render;

import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;

/**
 * Tints the terrain of sub-levels below a height, more with the depth.
 *
 * @param startY   the height in the world where the tint starts
 * @param distance how far below the tint is complete
 */
public record DepthTint(double startY, float distance, float red, float green, float blue) {

    @FunctionalInterface
    public interface Provider {
        /**
         * @return the tint in a level, or null for none
         */
        @Nullable DepthTint get(ClientLevel level);
    }
}
