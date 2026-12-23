package dev.simulated_team.simulated.neoforge.service;

import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import dev.simulated_team.simulated.service.SimFluidService;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public class NeoForgeSimFluidService implements SimFluidService {
    public long mbToLoaderUnits(final long mb) {
        return mb;
    }

    @Override
    public Fluid getFluidInItem(final ItemStack stack) {
        final FluidStack fluid = FluidUtil.getFirstStackContained(stack);
        return fluid.isEmpty() ? null : fluid.getFluid();
    }
}
