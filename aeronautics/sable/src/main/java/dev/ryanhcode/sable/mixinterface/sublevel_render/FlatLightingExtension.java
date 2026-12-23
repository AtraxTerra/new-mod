package dev.ryanhcode.sable.mixinterface.sublevel_render;

/**
 * Lets the sub-level section compiler read a region without face shading.
 */
public interface FlatLightingExtension {
    void sable$setFlatLighting(boolean flat);
}
