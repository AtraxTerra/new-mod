package dev.ryanhcode.sable.mixin.sublevel_render;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.ryanhcode.sable.mixinterface.sublevel_render.FlatLightingExtension;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.world.level.CardinalLighting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderSectionRegion.class)
public class RenderSectionRegionMixin implements FlatLightingExtension {

    @Unique
    private static final CardinalLighting SABLE$FLAT = new CardinalLighting(1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f);

    @Unique
    private boolean sable$flatLighting;

    @ModifyReturnValue(method = "cardinalLighting", at = @At("RETURN"))
    private CardinalLighting sable$flatLighting(final CardinalLighting original) {
        return this.sable$flatLighting ? SABLE$FLAT : original;
    }

    @Override
    public void sable$setFlatLighting(final boolean flat) {
        this.sable$flatLighting = flat;
    }
}
