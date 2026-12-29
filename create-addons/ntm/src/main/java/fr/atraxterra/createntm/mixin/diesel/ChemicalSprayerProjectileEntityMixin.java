package fr.atraxterra.createntm.mixin.diesel;

import com.jesz.createdieselgenerators.content.tools.ChemicalSprayerProjectileEntity;
import fr.atraxterra.createntm.diesel.Sprays;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The jet of the chemical sprayer and of the chemical turret, with a fluid of NTM. */
@Mixin(ChemicalSprayerProjectileEntity.class)
public abstract class ChemicalSprayerProjectileEntityMixin {
    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void createntm$touch(EntityHitResult hit, CallbackInfo ci) {
        Sprays.touch((ChemicalSprayerProjectileEntity) (Object) this, hit.getEntity());
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void createntm$land(BlockHitResult hit, CallbackInfo ci) {
        Sprays.land((ChemicalSprayerProjectileEntity) (Object) this, hit);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void createntm$drift(CallbackInfo ci) {
        ChemicalSprayerProjectileEntity jet = (ChemicalSprayerProjectileEntity) (Object) this;
        if (!jet.level().isClientSide()) {
            Sprays.drift(jet);
        }
    }
}
