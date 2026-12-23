package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.render_fixes;

import com.zurrtum.create.client.catnip.outliner.LineOutline;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Moves both ends of a line out of their sub-levels
 */
@Mixin(LineOutline.class)
public abstract class LineOutlineMixin {

    @ModifyVariable(method = "submitInner", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Vector3d sable$projectStart(final Vector3d start) {
        return sable$project(start);
    }

    @ModifyVariable(method = "submitInner", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private Vector3d sable$projectEnd(final Vector3d end) {
        return sable$project(end);
    }

    @Unique
    private static Vector3d sable$project(final Vector3d pos) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(pos);
        return subLevel != null ? subLevel.renderPose().transformPosition(pos, new Vector3d()) : pos;
    }
}
