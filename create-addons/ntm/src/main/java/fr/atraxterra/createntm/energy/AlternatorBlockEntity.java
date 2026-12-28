package fr.atraxterra.createntm.energy;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.redstoneoverradio.RadioValueProvider;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import fr.atraxterra.createntm.CreateNtm;
import fr.atraxterra.createntm.NtmConfig;
import fr.atraxterra.createntm.NtmRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/** Rotation in, HE out, in proportion to the speed. */
public class AlternatorBlockEntity extends KineticBlockEntity implements EnergyHandler, RadioValueProvider {
    private static final String[] RADIO = {"VAL:speed", "VAL:output", "VAL:power"};
    private static final int STORE_TICKS = 100;
    /** Their cables and machines take what they need by themselves, in HE. */
    private static final Set<String> SELF_SERVICE = Set.of("hbm", "hbmspace", "leafia", CreateNtm.ID);

    private long power;
    private double carry;
    private long shownPower;
    public final HeStore fe = new HeStore(this, false, true);
    @SuppressWarnings("unchecked")
    private final BlockCapabilityCache<net.neoforged.neoforge.transfer.energy.EnergyHandler, @Nullable Direction>[] neighbors = new BlockCapabilityCache[6];

    public AlternatorBlockEntity(BlockPos pos, BlockState state) {
        super(NtmRegistry.ALTERNATOR_ENTITY.get(), pos, state);
        this.setLazyTickRate(10);
    }

    @Override
    public float calculateStressApplied() {
        return this.lastStressApplied = (float) NtmConfig.get(NtmConfig.STRESS_PER_RPM);
    }

    /** HE a tick at the speed of now: none when the network is overstressed. */
    public float getOutput() {
        return NtmConfig.get(NtmConfig.ALTERNATOR_HE) * Math.abs(this.getSpeed()) / ElectricMotorBlockEntity.MAX_SPEED;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide()) {
            return;
        }
        this.carry += this.getOutput();
        long made = (long) this.carry;
        if (made > 0) {
            this.carry -= made;
            this.transferPower(made);
        }
        this.feedNeighbors();
        boolean turning = this.getSpeed() != 0;
        if (this.getBlockState().getValue(ElectricBlock.LIT) != turning) {
            this.level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(ElectricBlock.LIT, turning));
        }
    }

    /** Another mod's machine right against this one, like the energy acceptor of AE2, waits to be fed. The cables of NTM help themselves. */
    private void feedNeighbors() {
        ServerLevel server = (ServerLevel) this.level;
        for (Direction side : Direction.values()) {
            if (this.power <= 0) {
                return;
            }
            if (!this.plugs(side)) {
                continue;
            }
            BlockPos next = this.worldPosition.relative(side);
            if (SELF_SERVICE.contains(BuiltInRegistries.BLOCK.getKey(server.getBlockState(next).getBlock()).getNamespace())) {
                continue;
            }
            int index = side.ordinal();
            if (this.neighbors[index] == null) {
                this.neighbors[index] = BlockCapabilityCache.create(Capabilities.Energy.BLOCK, server, next, side.getOpposite(), () -> !this.isRemoved(), () -> { });
            }
            net.neoforged.neoforge.transfer.energy.EnergyHandler store = this.neighbors[index].getCapability();
            if (store != null) {
                EnergyHandlerUtil.move(this.fe, store, Integer.MAX_VALUE, null);
            }
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (!this.level.isClientSide() && this.shownPower != this.power) {
            this.shownPower = this.power;
            this.sendData();
        }
    }

    public boolean plugs(@Nullable Direction side) {
        return side != this.getBlockState().getValue(ElectricBlock.FACING);
    }

    @Override
    public String[] getFunctionInfo() {
        return RADIO;
    }

    @Override
    public @Nullable String getRadioValue(String name) {
        return switch (name) {
            case "VAL:speed" -> String.valueOf(Math.round(this.getSpeed()));
            case "VAL:output" -> String.valueOf(Math.round(this.getOutput()));
            case "VAL:power" -> String.valueOf(this.power);
            default -> null;
        };
    }

    @Override
    public long getPower() {
        return this.power;
    }

    @Override
    public void setPower(long power) {
        this.power = Math.clamp(power, 0, this.getMaxPower());
    }

    @Override
    public long getMaxPower() {
        return (long) NtmConfig.get(NtmConfig.ALTERNATOR_HE) * STORE_TICKS;
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putLong("Power", this.power);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        this.power = view.getLongOr("Power", 0);
        super.read(view, clientPacket);
    }
}
