package dev.simulated_team.simulated.mixin.fixes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import dev.simulated_team.simulated.client.render.ModelRecorder;
import dev.simulated_team.simulated.client.render.VertexRecorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SuperByteBuffer.class)
public abstract class SuperByteBufferMixin {
    @Shadow
    public abstract SuperByteBufferRenderState extractRenderState();

    @Inject(method = "renderInto", at = @At("HEAD"), cancellable = true)
    private void simulated$record(final PoseStack.Pose pose, final VertexConsumer consumer, final CallbackInfo ci) {
        if (consumer instanceof final VertexRecorder recorder) {
            ModelRecorder.record(this.extractRenderState(), pose, recorder);
            ci.cancel();
        }
    }
}
