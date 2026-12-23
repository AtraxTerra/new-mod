package dev.simulated_team.simulated.multiloader.energy;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class SingleBatteryWrapper extends SnapshotJournal<Integer> implements EnergyHandler {
    private final SingleBattery battery;

    public SingleBatteryWrapper(final SingleBattery battery) {
        this.battery = battery;
    }

    @Override
    protected Integer createSnapshot() {
        return this.battery.getEnergy();
    }

    @Override
    protected void revertToSnapshot(final Integer snapshot) {
        this.battery.setEnergy(snapshot);
    }

    @Override
    public long getAmountAsLong() {
        return this.battery.getEnergy();
    }

    @Override
    public long getCapacityAsLong() {
        return this.battery.maxEnergy;
    }

    @Override
    public int insert(final int amount, final TransactionContext transaction) {
        if (!this.battery.canReceive() || this.battery.receiveEnergy(amount, true) <= 0) {
            return 0;
        }

        this.updateSnapshots(transaction);
        return this.battery.receiveEnergy(amount, false);
    }

    @Override
    public int extract(final int amount, final TransactionContext transaction) {
        if (!this.battery.canExtract() || this.battery.extractEnergy(amount, true) <= 0) {
            return 0;
        }

        this.updateSnapshots(transaction);
        return this.battery.extractEnergy(amount, false);
    }
}
