package fr.atraxterra.createntm.mixin;

import com.hbm.api.conveyor.ConveyorInputHandler;
import com.hbm.entity.item.MovingItemEntity;
import fr.atraxterra.createntm.conveyor.BeltDoor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NTM lets an item fall when its destination has no room; in front of a belt of Create it waits. */
@Mixin(MovingItemEntity.class)
public abstract class MovingItemEntityMixin {
    @Inject(method = "enterBlock", at = @At("HEAD"), cancellable = true)
    private void createntm$waitForTheBelt(ConveyorInputHandler enterable, BlockPos pos, @Nullable Direction side, CallbackInfo info) {
        MovingItemEntity self = (MovingItemEntity) (Object) this;
        if (enterable instanceof BeltDoor door) {
            if (!self.isRemoved()) {
                door.bring(self, side);
            }
            info.cancel();
        }
    }
}
