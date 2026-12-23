package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.blaze_burner;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.zurrtum.create.client.content.processing.burner.BlazeBurnerRenderer;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlockEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes blaze burners on sub-levels look at the player
 */
@Mixin(BlazeBurnerRenderer.class)
public class BlazeBurnerRendererMixin {

    @Inject(method = "tickAnimation", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/client/player/LocalPlayer;getZ()D", shift = At.Shift.AFTER))
    private static void sable$projectPlayerPosition(final BlazeBurnerBlockEntity be, final CallbackInfo ci, @Local(ordinal = 0) final LocalDoubleRef x, @Local(ordinal = 1) final LocalDoubleRef z) {
        final SubLevel subLevel = Sable.HELPER.getContaining(be);

        if (subLevel != null) {
            final Vector3d playerPos = subLevel.logicalPose().transformPositionInverse(new Vector3d(x.get(), Minecraft.getInstance().player.getEyeY(), z.get()));
            x.set(playerPos.x);
            z.set(playerPos.z);
        }
    }
}
