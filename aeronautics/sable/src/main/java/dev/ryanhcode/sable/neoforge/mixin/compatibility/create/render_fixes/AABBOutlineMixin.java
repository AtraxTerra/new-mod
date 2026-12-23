package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.render_fixes;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.create.renderers.AABBOutlineRenderingOptions;
import dev.ryanhcode.sable.util.SublevelRenderOffsetHelper;
import com.zurrtum.create.client.catnip.outliner.AABBOutline;
import com.zurrtum.create.client.catnip.outliner.Outline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AABBOutline.class, remap = false)
public abstract class AABBOutlineMixin extends Outline implements AABBOutlineRenderingOptions {

    @Unique
    private boolean sable$renderWithTransform;

    @Shadow
    protected AABB bb;

    @Override
    public void sable$shouldTransform(final boolean newValue) {
        this.sable$renderWithTransform = newValue;
    }

    @Inject(method = "submit", at = @At(value = "HEAD"), remap = false)
    private void sable$pushPose(final Minecraft mc, final PoseStack ms, final SubmitNodeCollector queue, final Vec3 camera, final float pt, final CallbackInfo ci) {
        ms.pushPose();

        if (this.sable$renderWithTransform) {
            SublevelRenderOffsetHelper.posePlotToProjected(Sable.HELPER.getContainingClient(this.bb.getCenter()), ms);
        }
    }

    @ModifyArg(method = "submit", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/client/catnip/outliner/AABBOutline;submitBox(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;IIZ)V"))
    private AABB sable$moveBB(final AABB box) {
        return box.move(SublevelRenderOffsetHelper.translation(box.getCenter()).scale(-1.0));
    }

    @Inject(method = "submit", at = @At(value = "RETURN"), remap = false)
    private void sable$popPose(final Minecraft mc, final PoseStack ms, final SubmitNodeCollector queue, final Vec3 camera, final float pt, final CallbackInfo ci) {
        ms.popPose();
    }
}
