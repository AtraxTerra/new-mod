package fr.atraxterra.createntm.mixin;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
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

/** While a contraption takes blocks or puts them back, the machines of NTM are moving: not broken, not placed. */
@Mixin(Contraption.class)
public abstract class ContraptionMixin {
    @Shadow
    protected Map<BlockPos, StructureBlockInfo> blocks;
    @Shadow
    public BlockPos anchor;

    @WrapMethod(method = "removeBlocksFromWorld")
    private void createntm$takeWhole(Level world, BlockPos offset, Operation<Void> original) {
        CarriedPipes.note(world, this.blocks, this.anchor.offset(offset));
        MultiblockCoreBlock.withoutTeardown(() -> original.call(world, offset));
    }

    @WrapMethod(method = "addBlocksToWorld")
    private void createntm$putWhole(Level world, StructureTransform transform, Operation<Void> original) {
        RigidMachines.dropTipped(world, this.blocks, transform);
        MultiblockCoreBlock.withoutTeardown(() -> {
            original.call(world, transform);
            RigidMachines.landed(world, this.blocks, transform);
        });
        CarriedPipes.restore(world, this.blocks, transform);
    }
}
