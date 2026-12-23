package dev.simulated_team.simulated.content.blocks.altitude_sensor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderBehaviour;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderState;
import com.zurrtum.create.client.foundation.virtualWorld.VirtualRenderWorld;
import com.zurrtum.create.content.contraptions.behaviour.MovementContext;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.compat.Tuple;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.simulated_team.simulated.client.render.RecordedGeometry;
import net.minecraft.client.gui.Font;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class AltitudeSensorMovementRender implements MovementRenderBehaviour {

    @Override
    public MovementRenderState getRenderState(final Vec3 camera, final Font font, final MovementContext context, final VirtualRenderWorld renderWorld, final PoseStack.Pose transform, final Matrix4f worldMatrix) {
        final float lowSignal = context.blockEntityData.getFloatOr("low_signal", 0.0f);
        final float highSignal = context.blockEntityData.getFloatOr("high_signal", 0.0f);

        final float visualHeight;
        if (context.temporaryData instanceof final Tuple<?, ?> heights) {
            visualHeight = Mth.lerp(AnimationTickHolder.getPartialTicks(), (float) heights.getA(), (float) heights.getB());
        } else {
            final Vector3d pos = context.position != null ? JOMLConversion.toJOML(context.position) : new Vector3d();
            visualHeight = (float) Sable.HELPER.projectOutOfSubLevel(context.world, pos).y;
        }

        final Level level = context.contraption.entity.level();
        final float y = (float) Mth.map(context.position.y, level.getMinY(), level.getMaxY() + 1, 0.0f, 1.0f);
        final float value = Mth.clampedMap(y, 0.0f, 1.0f, lowSignal, highSignal);

        final PoseStack model = new PoseStack();
        model.last().set(transform);
        model.translate(context.localPos.getX(), context.localPos.getY(), context.localPos.getZ());

        final RecordedGeometry geometry = new RecordedGeometry();
        AltitudeSensorRenderer.render(context.state, 1000, value, visualHeight, new PoseStack(), model, worldMatrix, geometry, LightCoordsUtil.getLightCoords(renderWorld, context.localPos));
        return geometry::submit;
    }
}
