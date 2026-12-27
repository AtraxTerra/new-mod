package com.hlysine.create_connected.mixin.deployer;

import com.zurrtum.create.content.kinetics.deployer.DeployerBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/**
 * Deployers saved by Create before 26.2 have an owner, but not its name, which Create Fly 6.0.9 cannot write back:
 * a schematic, a world or a ponder scene with one of them stopped the game. They get the name Create Fly gives to
 * the deployers without an owner.
 */
@Mixin(DeployerBlockEntity.class)
public class DeployerBlockEntityMixin {
    @Shadow
    protected @Nullable UUID owner;

    @Shadow
    protected @Nullable String ownerName;

    @Inject(
            method = "read",
            at = @At("RETURN")
    )
    private void nameTheOwner(ValueInput view, boolean clientPacket, CallbackInfo ci) {
        if (owner != null && ownerName == null)
            ownerName = "Deployer";
    }
}
