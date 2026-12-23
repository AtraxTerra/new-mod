package dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision;

import org.joml.Vector3d;

public interface LivingEntityMovementExtension {
    Vector3d sable$getInheritedVelocity();

    /**
     * Moves the entity with the sub-level it touched during its movement, at the end of {@code travel}
     */
    void sable$finishTravel();
}
