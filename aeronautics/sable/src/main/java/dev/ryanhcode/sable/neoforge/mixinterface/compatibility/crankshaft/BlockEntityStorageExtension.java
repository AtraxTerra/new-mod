package dev.ryanhcode.sable.neoforge.mixinterface.compatibility.crankshaft;

import net.minecraft.core.Vec3i;

public interface BlockEntityStorageExtension {
    /**
     * Moves the embeddings to the render poses of their sub-levels and drops those of removed sub-levels
     */
    void sable$updateEmbeddings(Vec3i renderOrigin);
}
