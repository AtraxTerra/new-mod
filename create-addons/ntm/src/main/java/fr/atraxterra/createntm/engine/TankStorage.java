package fr.atraxterra.createntm.engine;

import com.hbm.blockentity.machine.storage.FluidBarrelBlockEntity;
import com.hbm.blockentity.machine.storage.FluidTankBlockEntity;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zurrtum.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.zurrtum.create.api.contraption.storage.fluid.WrapperMountedFluidStorage;
import com.zurrtum.create.foundation.fluid.FluidTank;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import fr.atraxterra.createntm.NtmRegistry;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

/** A barrel or a tank of NTM on a contraption: it can be filled and emptied on the way, and a train makes a tank wagon of it. */
public final class TankStorage extends WrapperMountedFluidStorage<TankStorage.Content> {
    /** Create counts 81 units in a mB. */
    private static final int UNITS = 81;

    public static final MapCodec<TankStorage> CODEC = RecordCodecBuilder.mapCodec(fields -> fields.group(
        ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity").forGetter(TankStorage::getMaxAmountPerStack),
        FluidStack.OPTIONAL_CODEC.fieldOf("fluid").forGetter(storage -> storage.wrapped.getFluid()),
        BuiltInRegistries.FLUID.byNameCodec().optionalFieldOf("only").forGetter(storage -> Optional.ofNullable(storage.wrapped.only))
    ).apply(fields, (capacity, fluid, only) -> new TankStorage(new Content(capacity, fluid, only.orElse(null)))));

    private TankStorage(Content content) {
        super(NtmRegistry.MOUNTED_TANK.get(), content);
    }

    private static @Nullable FluidTankNTM tankOf(@Nullable BlockEntity be) {
        FluidTankNTM tank = be instanceof FluidBarrelBlockEntity barrel ? barrel.tank
            : be instanceof FluidTankBlockEntity large && !large.isDamaged() ? large.tank : null;
        return tank == null || tank.getPressure() != 0 || tank.getMaxFill() > Integer.MAX_VALUE / UNITS ? null : tank;
    }

    @Override
    public boolean isValid(int slot, FluidStack stack) {
        return this.wrapped.isValid(slot, stack);
    }

    @Override
    public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        FluidTankNTM tank = tankOf(be);
        if (tank == null) {
            return;
        }
        FluidStack held = this.wrapped.onExtract(this.wrapped.getFluid().copy());
        tank.setFill(0);
        if (!held.isEmpty()) {
            tank.receive(held.getFluid(), held.getComponentChanges(), held.getAmount() / UNITS);
        }
        be.setChanged();
    }

    public static final class Type extends MountedFluidStorageType<TankStorage> {
        public Type() {
            super(TankStorage.CODEC);
        }

        @Override
        public @Nullable TankStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
            FluidTankNTM tank = tankOf(be);
            if (tank == null) {
                return null;
            }
            Fluid fluid = tank.getFluid();
            FluidStack held = tank.getFill() == 0 || fluid == null ? FluidStack.EMPTY
                : new FluidStack(fluid, tank.getFill() * UNITS, tank.getComponents());
            Fluid declared = tank.getDeclaredFluid();
            return new TankStorage(new Content(tank.getMaxFill() * UNITS, held, declared == Fluids.EMPTY ? null : declared));
        }
    }

    /** The content on the way. A tank of NTM only takes the fluid it was set to, and a tank which was not set takes none. */
    public static final class Content extends FluidTank {
        private final @Nullable Fluid only;

        private Content(int capacity, FluidStack fluid, @Nullable Fluid only) {
            super(capacity);
            this.only = only;
            this.setFluid(fluid);
        }

        @Override
        public boolean isValid(int slot, FluidStack stack) {
            return stack.getFluid() == this.only || !this.fluid.isEmpty() && stack.getFluid() == this.fluid.getFluid();
        }
    }
}
