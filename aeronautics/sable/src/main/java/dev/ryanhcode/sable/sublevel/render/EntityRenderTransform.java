package dev.ryanhcode.sable.sublevel.render;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinhelpers.entity.entity_rendering.shadows.SubLevelEntityShadowRenderer;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.List;

/**
 * The data that sub-levels add to the render state of an entity.
 */
public final class EntityRenderTransform {

    /**
     * The orientation of the sub-level that contains the entity.
     */
    public static final ContextKey<Quaternionf> SUB_LEVEL_ORIENTATION = new ContextKey<>(Sable.sablePath("sub_level_orientation"));
    /**
     * The orientation an entity takes over, for example from its seat.
     */
    public static final ContextKey<Rotation> ROTATION = new ContextKey<>(Sable.sablePath("entity_rotation"));
    /**
     * The shadows on the blocks of sub-levels.
     */
    public static final ContextKey<List<SubLevelEntityShadowRenderer.ShadowQuad>> SHADOWS = new ContextKey<>(Sable.sablePath("sub_level_shadows"));

    private EntityRenderTransform() {
    }

    /**
     * @param eye       the interpolated position of the eyes, relative to the position of the entity
     * @param eyeOffset the position of the eyes in the space of the entity
     */
    public record Rotation(Quaternionf orientation, Vec3 eye, Vec3 eyeOffset) {
    }
}
