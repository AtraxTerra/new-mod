package dev.simulated_team.simulated.client.render;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * The render types of block models which aren't part of a chunk
 */
public final class SimSheets {

    public static RenderType solid() {
        return Sheets.cutoutBlockItemSheet();
    }

    public static RenderType cutout() {
        return Sheets.cutoutBlockItemSheet();
    }

    public static RenderType translucent() {
        return Sheets.translucentBlockItemSheet();
    }
}
