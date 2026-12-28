package fr.atraxterra.createntm.energy;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.redstoneoverradio.RadioCommandParser;
import com.hbm.api.redstoneoverradio.RadioControlHandler;
import com.hbm.api.redstoneoverradio.RadioValueProvider;
import com.zurrtum.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerKineticScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import fr.atraxterra.createntm.NtmConfig;
import fr.atraxterra.createntm.NtmRegistry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** HE in, rotation out. What it draws follows the load of its network: a motor which turns nothing costs a tenth. */
public class ElectricMotorBlockEntity extends GeneratingKineticBlockEntity implements EnergyHandler, RadioValueProvider, RadioControlHandler {
    private static final String[] RADIO = {"VAL:speed", "VAL:draw", "VAL:load", "VAL:power", "FUN:setspeed!rpm (-256 to 256)"};
    public static final int MAX_SPEED = 256;
    private static final int DEFAULT_SPEED = 64;
    private static final float IDLE = 0.1F;
    /** The tank of energy lasts five seconds at full power, and the motor waits for one second of it to start. */
    private static final int STORE_TICKS = 100;
    private static final int START_TICKS = 20;

    private ServerScrollValueBehaviour target;
    private long power;
    private double owed;
    private boolean running;
    private float draw;
    private long shownPower;
    private float shownDraw;
    public final HeStore fe = new HeStore(this, true, false);

    public ElectricMotorBlockEntity(BlockPos pos, BlockState state) {
        super(NtmRegistry.ELECTRIC_MOTOR_ENTITY.get(), pos, state);
        this.setLazyTickRate(10);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        super.addBehaviours(behaviours);
        this.target = new ServerKineticScrollValueBehaviour(this);
        this.target.between(-MAX_SPEED, MAX_SPEED);
        this.target.setValue(DEFAULT_SPEED);
        this.target.withCallback(speed -> this.updateGeneratedRotation());
        behaviours.add(this.target);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!this.hasSource() || this.getGeneratedSpeed() > this.getTheoreticalSpeed()) {
            this.updateGeneratedRotation();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        return this.running ? convertToDirection(this.target.getValue(), this.getBlockState().getValue(ElectricBlock.FACING)) : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        return this.lastCapacityProvided = this.running ? (float) NtmConfig.get(NtmConfig.STRESS_PER_RPM) : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide()) {
            return;
        }
        double full = NtmConfig.get(NtmConfig.MOTOR_HE) * Math.abs(this.target.getValue()) / (double) MAX_SPEED;
        boolean stopped = full == 0 || this.level.hasNeighborSignal(this.worldPosition);
        if (!this.running) {
            this.draw = 0;
            if (!stopped && this.power >= Math.min(full * START_TICKS, this.getMaxPower())) {
                this.turn(true);
            }
            return;
        }
        this.draw = (float) (full * (IDLE + (1 - IDLE) * this.load()));
        this.owed += this.draw;
        long due = (long) this.owed;
        if (stopped || this.power < due) {
            this.owed = 0;
            this.turn(false);
            return;
        }
        this.owed -= due;
        this.usePower(due);
    }

    /** The part of what its network can bear that is in use, from 0 to 1. */
    private float load() {
        return this.capacity <= 0 ? 0 : Math.min(1, this.stress / this.capacity);
    }

    private void turn(boolean on) {
        this.running = on;
        if (!on) {
            this.draw = 0;
        }
        this.updateGeneratedRotation();
        if (this.getBlockState().getValue(ElectricBlock.LIT) != on) {
            this.level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(ElectricBlock.LIT, on));
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (!this.level.isClientSide() && (this.shownPower != this.power || this.shownDraw != this.draw)) {
            this.shownPower = this.power;
            this.shownDraw = this.draw;
            this.sendData();
        }
    }

    /** Where a cable can be plugged: everywhere but on the shaft. */
    public boolean plugs(@Nullable Direction side) {
        return side != this.getBlockState().getValue(ElectricBlock.FACING);
    }

    public float getDraw() {
        return this.draw;
    }

    public boolean isRunning() {
        return this.running;
    }

    @Override
    public String[] getFunctionInfo() {
        return RADIO;
    }

    @Override
    public @Nullable String getRadioValue(String name) {
        return switch (name) {
            case "VAL:speed" -> String.valueOf(Math.round(this.getSpeed()));
            case "VAL:draw" -> String.valueOf(Math.round(this.draw));
            case "VAL:load" -> String.valueOf(Math.round(this.load() * 100));
            case "VAL:power" -> String.valueOf(this.power);
            default -> null;
        };
    }

    @Override
    public void runRadioFunction(String name, String[] params) {
        if ("FUN:setspeed".equals(name) && params.length > 0) {
            this.target.setValue(RadioCommandParser.intParam(params[0], -MAX_SPEED, MAX_SPEED));
        }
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
        return (long) NtmConfig.get(NtmConfig.MOTOR_HE) * STORE_TICKS;
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putLong("Power", this.power);
        view.putBoolean("Running", this.running);
        if (clientPacket) {
            view.putFloat("Draw", this.draw);
        }
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        this.power = view.getLongOr("Power", 0);
        this.running = view.getBooleanOr("Running", false);
        if (clientPacket) {
            this.draw = view.getFloatOr("Draw", 0);
        }
        super.read(view, clientPacket);
    }
}
