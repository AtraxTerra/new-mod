package dev.ryanhcode.sable.neoforge.mixin.compatibility.crankshaft;

import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import dev.ryanhcode.sable.sublevel.render.SubLevelSectionCompiler;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Does for sub-level sections what Crankshaft does in the vanilla section compiler: hands the block entities over to it,
 * and leaves those it draws completely out of the vanilla rendering.
 */
@Mixin(value = SubLevelSectionCompiler.class, remap = false)
public class SubLevelSectionCompilerMixin {

    @Inject(method = "addBlockEntity", at = @At("HEAD"), cancellable = true)
    private void sable$addCrankshaftVisual(final SubLevelSectionCompiler.Result result, final BlockEntity blockEntity, final CallbackInfo ci) {
        if (VisualizationHelper.tryAddBlockEntity(blockEntity)) {
            ci.cancel();
        }
    }
}
