package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import fr.atraxterra.createntm.NtmRegistry;
import fr.atraxterra.createntm.display.ReadingsDisplaySource;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A display link finds its sources by the kind of the block. The blocks around the core of a machine of NTM are the same for all of them,
 * and only the machine knows whether it has something to tell.
 */
@Mixin(DisplaySource.class)
public abstract class DisplaySourceMixin {
    @ModifyReturnValue(method = "getAll", at = @At("RETURN"))
    private static List<DisplaySource> createntm$readings(List<DisplaySource> sources, LevelAccessor level, BlockPos pos) {
        if (ReadingsDisplaySource.at(level, pos) == null) {
            return sources;
        }
        List<DisplaySource> all = new ArrayList<>(sources);
        all.add(NtmRegistry.READINGS.get());
        return all;
    }
}
