package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zurrtum.create.content.contraptions.Contraption;
import com.zurrtum.create.content.contraptions.StructureTransform;
import fr.atraxterra.createntm.engine.CarriedPipes;
import fr.atraxterra.createntm.engine.RigidMachines;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While a contraption takes blocks or puts them back, the machines of NTM are moving: not broken, not placed. */
@Mixin(Contraption.class)
public abstract class ContraptionMixin {
    @Shadow
    protected Map<BlockPos, StructureBlockInfo> blocks;
    @Shadow
    public BlockPos anchor;

    @Inject(method = "capture", at = @At("HEAD"))
    private void createntm$takeApart(Level world, BlockPos pos, CallbackInfoReturnable<?> cir) {
        RigidMachines.takeApart(world, pos);
    }

    @WrapMethod(method = "removeBlocksFromWorld")
    private void createntm$takeWhole(Level world, BlockPos offset, Operation<Void> original) {
        CarriedPipes.note(world, this.blocks, this.anchor.offset(offset));
        RigidMachines.whileMoving(() -> original.call(world, offset));
    }

    @WrapMethod(method = "addBlocksToWorld")
    private void createntm$putWhole(Level world, StructureTransform transform, Operation<Void> original) {
        RigidMachines.dropTipped(world, this.blocks, transform);
        RigidMachines.whileMoving(() -> {
            original.call(world, transform);
            RigidMachines.landed(world, this.blocks, transform);
        });
        CarriedPipes.restore(world, this.blocks, transform);
    }
}
