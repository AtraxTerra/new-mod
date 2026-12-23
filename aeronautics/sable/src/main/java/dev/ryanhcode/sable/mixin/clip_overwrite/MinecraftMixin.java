package dev.ryanhcode.sable.mixin.clip_overwrite;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.LevelPoseProviderExtension;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Picks blocks where the sub-levels are drawn
 */
@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Shadow
    public @Nullable ClientLevel level;

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;pick(F)V"))
    private void sable$pickWithRenderPose(final Minecraft instance, final float partialTicks, final Operation<Void> original) {
        if (this.level == null) {
            original.call(instance, partialTicks);
            return;
        }

        final LevelPoseProviderExtension extension = ((LevelPoseProviderExtension) this.level);
        extension.sable$pushPoseSupplier((subLevel) -> ((ClientSubLevel) subLevel).renderPose(partialTicks));
        original.call(instance, partialTicks);
        extension.sable$popPoseSupplier();
    }
}
