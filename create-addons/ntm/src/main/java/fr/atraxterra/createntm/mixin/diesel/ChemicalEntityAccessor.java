package fr.atraxterra.createntm.mixin.diesel;

import com.hbm.entity.projectile.ChemicalEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = ChemicalEntity.class, remap = false)
public interface ChemicalEntityAccessor {
    @Invoker("affect")
    void createntm$affect(Entity target, double strength);

    @Invoker("onImpact")
    void createntm$impact(HitResult hit);
}
