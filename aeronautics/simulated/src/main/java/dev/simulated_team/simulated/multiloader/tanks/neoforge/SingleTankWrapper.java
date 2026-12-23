package dev.simulated_team.simulated.multiloader.tanks.neoforge;

import dev.simulated_team.simulated.multiloader.tanks.CFluidType;
import dev.simulated_team.simulated.multiloader.tanks.SingleTank;
import dev.ryanhcode.sable.compat.Tuple;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;


public class SingleTankWrapper extends SnapshotJournal<Tuple<CFluidType, Long>> implements ResourceHandler<FluidResource> {
    private final SingleTank tank;

    public SingleTankWrapper(final SingleTank tank) {
        this.tank = tank;
    }

    public static FluidResource fromCType(final CFluidType type) {
        return type.isBlank() ? FluidResource.EMPTY : FluidResource.of(type.fluid().builtInRegistryHolder(), type.data());
    }

    public static CFluidType toCType(final FluidResource resource) {
        return new CFluidType(resource.getFluid(), resource.getComponentsPatch());
    }

    @Override
    protected Tuple<CFluidType, Long> createSnapshot() {
        return this.tank.createSnapshot();
    }

    @Override
    protected void revertToSnapshot(final Tuple<CFluidType, Long> snapshot) {
        this.tank.readSnapshot(snapshot.getA(), snapshot.getB());
    }

    @Override
    public int insert(final int index, final FluidResource resource, final int amount, final TransactionContext transaction) {
        return (int) this.tank.insert(toCType(resource), amount, false, () -> this.updateSnapshots(transaction));
    }

    @Override
    public int extract(final int index, final FluidResource resource, final int amount, final TransactionContext transaction) {
        return (int) this.tank.extract(toCType(resource), amount, false, () -> this.updateSnapshots(transaction));
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(final int index) {
        return fromCType(this.tank.type);
    }

    @Override
    public long getAmountAsLong(final int index) {
        return this.tank.amount;
    }

    @Override
    public long getCapacityAsLong(final int index, final FluidResource resource) {
        return this.tank.capacity;
    }

    @Override
    public boolean isValid(final int index, final FluidResource resource) {
        return true;
    }
}
