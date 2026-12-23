package dev.ryanhcode.sable.neoforge.mixinterface.compatibility.crankshaft;

import it.unimi.dsi.fastutil.longs.LongSet;

public interface ShaderLightVisualStorageExtension {
    /**
     * Sets the sections of the level sub-levels are in, whose light is needed on top of that around the visuals
     */
    void sable$setSubLevelSections(LongSet sections);

    LongSet sable$getSubLevelSections();
}
