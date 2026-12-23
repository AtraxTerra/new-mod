package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.wand_of_symmetry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.equipment.symmetryWand.SymmetryHandlerClient;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SymmetryHandlerClient.class)
public class SymmetryHandlerClientMixin {

    @WrapOperation(method = "onRenderWorld", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V", ordinal = 0))
    private static void sable$accountForSubLevels(final PoseStack instance, final double x, final double y, final double z, final Operation<Void> original, @Local final BlockPos pos, @Local(argsOnly = true) final Vec3 camera) {
        if (!(Sable.HELPER.getContainingClient(pos) instanceof final ClientSubLevel subLevel)) {
            original.call(instance, x, y, z);
            return;
        }

        final Vec3 renderPos = subLevel.renderPose().transformPosition(Vec3.atLowerCornerOf(pos));
        original.call(instance, renderPos.x - camera.x, renderPos.y - camera.y, renderPos.z - camera.z);
        instance.mulPose(new Quaternionf(subLevel.renderPose().orientation()));
    }
}
