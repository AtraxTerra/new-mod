package com.jesz.createdieselgenerators.content.tools;

import com.jesz.createdieselgenerators.CDGDataComponents;
import com.jesz.createdieselgenerators.CDGFluids;
import com.jesz.createdieselgenerators.content.fluids.SimpleFluidContent;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * What a canister, a lighter or a sprayer holds, for the machines of the other mods. They count in mB where Create Fly
 * counts in {@value CDGFluids#MB}ths of one: a part of a mB is not shown to them and stays in the item.
 */
public final class FueledToolFluidHandler extends ItemAccessResourceHandler<FluidResource> {
    public FueledToolFluidHandler(ItemAccess access) {
        super(access, 1);
    }

    private static FluidStack contents(ItemResource item) {
        SimpleFluidContent content = item.get(CDGDataComponents.FLUID_CONTENTS);
        return content == null ? FluidStack.EMPTY : content.copy();
    }

    private static FluidResource resource(FluidStack fluid) {
        return fluid.getAmount() < CDGFluids.MB ? FluidResource.EMPTY : FluidResource.of(fluid.getFluid(), fluid.getComponentChanges());
    }

    @Override
    protected FluidResource getResourceFrom(ItemResource item, int index) {
        return resource(contents(item));
    }

    @Override
    protected int getAmountFrom(ItemResource item, int index) {
        return contents(item).getAmount() / CDGFluids.MB;
    }

    @Override
    protected ItemResource update(ItemResource item, int index, FluidResource fluid, int millibuckets) {
        FluidStack before = contents(item);
        int part = resource(before).equals(fluid) ? before.getAmount() % CDGFluids.MB : 0;
        int amount = millibuckets * CDGFluids.MB + part;
        return amount == 0 ? item.without(CDGDataComponents.FLUID_CONTENTS)
            : item.with(CDGDataComponents.FLUID_CONTENTS, SimpleFluidContent.copyOf(new FluidStack(fluid.typeHolder(), amount, fluid.getComponentsPatch())));
    }

    @Override
    protected int getCapacity(int index, FluidResource fluid) {
        ItemStack stack = itemAccess.getResource().toStack();
        return stack.getItem() instanceof FueledToolItem tool ? tool.getCapacity(stack) / CDGFluids.MB : 0;
    }
}
