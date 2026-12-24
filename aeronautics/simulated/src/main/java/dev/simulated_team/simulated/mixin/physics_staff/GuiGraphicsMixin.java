package dev.simulated_team.simulated.mixin.physics_staff;

import dev.simulated_team.simulated.index.SimItems;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin {

    @Unique
    private static final String ITEM = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V";

    @Shadow
    public abstract void enableScissor(int x0, int y0, int x1, int y1);

    @Shadow
    public abstract void disableScissor();

    // Not a @WrapMethod: the method it adds has no computed frame sizes, and Foxified ClassTweaker (MaFgLib,
    // Forgematica) re-reads this class before they are, then leaves it half empty.
    @Inject(method = ITEM, at = @At("HEAD"))
    private void simulated$clipPhysicsStaff(@Nullable final LivingEntity owner, @Nullable final Level level, final ItemStack stack, final int x, final int y, final int seed, final CallbackInfo ci) {
        if (stack.is(SimItems.PHYSICS_STAFF.get())) {
            this.enableScissor(x, y, x + 16, y + 16);
        }
    }

    @Inject(method = ITEM, at = @At("RETURN"))
    private void simulated$unclipPhysicsStaff(@Nullable final LivingEntity owner, @Nullable final Level level, final ItemStack stack, final int x, final int y, final int seed, final CallbackInfo ci) {
        if (stack.is(SimItems.PHYSICS_STAFF.get())) {
            this.disableScissor();
        }
    }
}
