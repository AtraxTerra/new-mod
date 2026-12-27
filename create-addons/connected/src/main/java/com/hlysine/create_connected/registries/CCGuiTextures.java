package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import net.minecraft.resources.Identifier;

/**
 * Parts of the images of the screens. The server knows them as well, so nothing here draws.
 */
public enum CCGuiTextures {

    SEQUENCER("sequencer", 0, 0, 256, 205),
    SEQUENCER_INSTRUCTION("sequencer", 0, 16, 237, 22),
    SEQUENCER_DELAY("sequencer", 0, 104, 237, 22),
    SEQUENCER_END("sequencer", 0, 126, 237, 22),
    SEQUENCER_EMPTY("sequencer", 0, 148, 237, 22),
    SEQUENCER_AWAIT("sequencer", 0, 206, 237, 22);

    public final Identifier location;
    public final int width;
    public final int height;
    public final int startX;
    public final int startY;

    CCGuiTextures(String location, int startX, int startY, int width, int height) {
        this.location = CreateConnected.asResource("textures/gui/" + location + ".png");
        this.width = width;
        this.height = height;
        this.startX = startX;
        this.startY = startY;
    }
}
