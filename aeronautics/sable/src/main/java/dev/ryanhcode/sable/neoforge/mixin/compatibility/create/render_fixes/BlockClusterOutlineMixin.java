package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.render_fixes;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.util.SublevelRenderOffsetHelper;
import com.zurrtum.create.client.catnip.outliner.BlockClusterOutline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockClusterOutline.class)
public class BlockClusterOutlineMixin {

    @Unique
    private Iterable<BlockPos> sable$collection = null;

    @Unique
    private Vec3 sable$center = Vec3.ZERO;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void sable$gatherSublevel(final Iterable<BlockPos> selection, final CallbackInfo ci) {
        this.sable$collection = selection;
    }

    @Inject(method = "submit", at = @At("HEAD"), remap = false)
    private void sable$projectFromSublevel(final Minecraft mc, final PoseStack ms, final SubmitNodeCollector queue, final Vec3 camera, final float pt, final CallbackInfo ci) {
        ms.pushPose();
        for (final BlockPos pos : this.sable$collection) {
            final SubLevel sublevel = Sable.HELPER.getContainingClient(pos.getX() + 0.5, pos.getZ() + 0.5);
            if (sublevel != null) {
                this.sable$center = Vec3.atCenterOf(pos);
                SublevelRenderOffsetHelper.posePlotToProjected(sublevel, ms);
                break;
            }
        }
    }

    @ModifyVariable(method = "submit", at = @At("HEAD"), remap = false, argsOnly = true)
    private Vec3 sable$modifyCamera(final Vec3 camera) {
        if (this.sable$center == null) {
            for (final BlockPos pos : this.sable$collection) {
                final SubLevel sublevel = Sable.HELPER.getContainingClient(pos.getX() + 0.5, pos.getZ() + 0.5);
                if (sublevel != null) {
                    this.sable$center = Vec3.atCenterOf(pos);
                    break;
                }
            }
        }
        return camera.add(SublevelRenderOffsetHelper.translation(this.sable$center));
    }

    @Inject(method = "submit", at = @At("RETURN"), remap = false)
    private void sable$popPose(final Minecraft mc, final PoseStack ms, final SubmitNodeCollector queue, final Vec3 camera, final float pt, final CallbackInfo ci) {
        ms.popPose();
        this.sable$center = Vec3.ZERO;
    }
}
