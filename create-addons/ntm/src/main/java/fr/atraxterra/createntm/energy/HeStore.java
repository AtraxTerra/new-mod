package fr.atraxterra.createntm.energy;

import com.hbm.api.energymk2.EnergyConversion;
import com.hbm.api.energymk2.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** The energy of a machine of this mod, for the mods which count in FE. NTM plugs into the machine itself, in HE. */
final class HeStore extends SnapshotJournal<Long> implements net.neoforged.neoforge.transfer.energy.EnergyHandler {
    private final EnergyHandler machine;
    private final boolean in;
    private final boolean out;

    HeStore(EnergyHandler machine, boolean in, boolean out) {
        this.machine = machine;
        this.in = in;
        this.out = out;
    }

    @Override
    public long getAmountAsLong() {
        return EnergyConversion.feFromHe(this.machine.getPower());
    }

    @Override
    public long getCapacityAsLong() {
        return EnergyConversion.feFromHe(this.machine.getMaxPower());
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        long room = this.machine.getMaxPower() - this.machine.getPower();
        return this.in ? this.move(Math.min(amount, EnergyConversion.feFromHe(room)), 1, transaction) : 0;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        return this.out ? this.move(Math.min(amount, this.getAmountAsLong()), -1, transaction) : 0;
    }

    private int move(long fe, int sign, TransactionContext transaction) {
        if (fe <= 0) {
            return 0;
        }
        this.updateSnapshots(transaction);
        this.machine.setPower(this.machine.getPower() + sign * EnergyConversion.heFromFe(fe));
        return (int) fe;
    }

    @Override
    protected Long createSnapshot() {
        return this.machine.getPower();
    }

    @Override
    protected void revertToSnapshot(Long power) {
        this.machine.setPower(power);
    }

    @Override
    protected void onRootCommit(Long before) {
        this.machine.onEnergyChanged();
    }
}
