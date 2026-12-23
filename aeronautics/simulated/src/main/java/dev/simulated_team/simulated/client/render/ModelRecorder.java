package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;

import java.lang.reflect.Proxy;

/**
 * Writes the models of Create to a {@link VertexRecorder}. {@code SuperByteBuffer#renderInto} of Create Fly can't: it
 * applies the given pose twice in place of the one of the model, and returns the parts of a model to their pool twice.
 * What a model submits is right, this takes it from there. Only for the render thread.
 */
public final class ModelRecorder {

    private static VertexConsumer target;

    private static final OrderedSubmitNodeCollector COLLECTOR = (OrderedSubmitNodeCollector) Proxy.newProxyInstance(
            ModelRecorder.class.getClassLoader(),
            new Class<?>[]{OrderedSubmitNodeCollector.class},
            (proxy, method, args) -> {
                if (args != null && args.length == 3 && args[0] instanceof final PoseStack ms && args[2] instanceof final SubmitNodeCollector.CustomGeometryRenderer geometry) {
                    geometry.render(ms.last(), target);
                    return null;
                }

                throw new UnsupportedOperationException(method.toString());
            });

    private ModelRecorder() {
    }

    public static void record(final SuperByteBufferRenderState model, final PoseStack.Pose pose, final VertexRecorder recorder) {
        final PoseStack ms = new PoseStack();
        ms.last().set(pose);
        target = recorder;

        try {
            model.submit(ms, COLLECTOR);
        } finally {
            target = null;
        }
    }
}
