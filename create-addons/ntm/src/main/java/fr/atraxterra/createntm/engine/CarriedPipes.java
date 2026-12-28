package fr.atraxterra.createntm.engine;

import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.inventory.fluid.FluidStackNTM;
import com.hbm.items.ModDataComponents;
import com.zurrtum.create.content.contraptions.StructureTransform;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * The fluid that a pipe of NTM was set to is not in its block but in the network of the level: a contraption has to take it along.
 */
public final class CarriedPipes {
    private static final String FLUID = "CreateNtmFluid";

    private CarriedPipes() {
    }

    /** Writes the fluid of each pipe next to its block, before the network forgets it. */
    public static void note(Level level, Map<BlockPos, StructureBlockInfo> blocks, BlockPos origin) {
        blocks.replaceAll((pos, info) -> {
            if (!(info.state().getBlock() instanceof FluidPipeBlock) || info.nbt() != null) {
                return info;
            }
            Fluid fluid = FluidPipeBlock.pipeFluidAt(level, info.pos().offset(origin));
            if (fluid == Fluids.EMPTY) {
                return info;
            }
            CompoundTag tag = new CompoundTag();
            tag.store(FLUID, BuiltInRegistries.FLUID.byNameCodec(), fluid);
            return new StructureBlockInfo(info.pos(), info.state(), tag);
        });
    }

    /** Sets the pipes again, as if they were placed with their fluid. */
    public static void restore(Level level, Map<BlockPos, StructureBlockInfo> blocks, StructureTransform transform) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        for (StructureBlockInfo info : blocks.values()) {
            if (info.nbt() == null || !(info.state().getBlock() instanceof FluidPipeBlock pipe)) {
                continue;
            }
            BlockPos at = transform.apply(info.pos());
            BlockState state = server.getBlockState(at);
            if (state.is(pipe)) {
                info.nbt().read(FLUID, BuiltInRegistries.FLUID.byNameCodec()).ifPresent(fluid -> {
                    ItemStack set = new ItemStack(pipe);
                    set.set(ModDataComponents.FLUID_CONTENT.get(), new FluidStackNTM(fluid, 0L, 0));
                    pipe.setPlacedBy(server, at, state, null, set);
                });
            }
        }
    }
}
