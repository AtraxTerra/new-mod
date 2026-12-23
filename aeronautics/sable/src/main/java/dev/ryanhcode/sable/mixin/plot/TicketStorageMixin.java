package dev.ryanhcode.sable.mixin.plot;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.mixinterface.plot.TicketStorageExtension;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.Ticket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Plot chunks are loaded with their sub-level. A ticket on one, which mods can also add without going through the chunk
 * cache, would generate vanilla chunks around it that never unload and keep the server from stopping.
 */
@Mixin(TicketStorage.class)
public class TicketStorageMixin implements TicketStorageExtension {

    @Unique
    private ServerLevel sable$level;

    @Override
    public void sable$setLevel(final ServerLevel level) {
        this.sable$level = level;
    }

    @Inject(method = "addTicket(JLnet/minecraft/server/level/Ticket;)Z", at = @At("HEAD"), cancellable = true)
    private void sable$ignorePlotTicket(final long key, final Ticket ticket, final CallbackInfoReturnable<Boolean> cir) {
        final SubLevelContainer container = this.sable$level == null ? null : SubLevelContainer.getContainer(this.sable$level);

        if (container != null && container.inBounds(ChunkPos.getX(key), ChunkPos.getZ(key))) {
            cir.setReturnValue(false);
        }
    }
}
