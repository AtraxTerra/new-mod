package fr.atraxterra.ondedechoc.mixin;

import com.hbm.entity.effect.NukeTorexEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/** Les mods qui conduisent deja le champignon de NTM. */
@Mixin(value = NukeTorexEntity.class, remap = false)
public interface TorexSimulations {

    @Accessor("SIMULATIONS")
    static List<NukeTorexEntity.Simulation> simulations() {
        throw new AssertionError();
    }
}
