package com.hlysine.create_connected.content.fluidvessel;

import com.hlysine.create_connected.content.fluidvessel.FluidVesselBlock.Shape;
import com.hlysine.create_connected.content.fluidvessel.FluidVesselBlock.WindowType;
import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.zurrtum.create.infrastructure.fluids.BucketFluidInventory;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

import static com.hlysine.create_connected.content.fluidvessel.FluidVesselBlock.*;

/**
 * A tank which lies down: "height" is its length along the axis of the block, "width" its two other dimensions.
 */
public class FluidVesselBlockEntity extends FluidTankBlockEntity implements IMultiBlockEntityContainer.Fluid {

    protected WindowType windowType;

    public FluidVesselBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        windowType = WindowType.SIDE_WIDE;
        boiler = new BoilerData();
        refreshCapability();
    }

    @Override
    protected void updateConnectivity() {
        // called by the block, which is in this package
        super.updateConnectivity();
    }

    public Axis getAxis() {
        return getBlockState().getValue(AXIS);
    }

    private BlockPos partPos(int lengthOffset, int yOffset, int widthOffset) {
        Axis axis = getAxis();
        return worldPosition.offset(
                axis == Axis.X ? lengthOffset : widthOffset,
                yOffset,
                axis == Axis.Z ? lengthOffset : widthOffset
        );
    }

    /**
     * Visits the positions of the whole vessel, from its controller.
     */
    void forEachPart(Consumer<BlockPos> visitor) {
        for (int yOffset = 0; yOffset < width; yOffset++)
            for (int lengthOffset = 0; lengthOffset < height; lengthOffset++)
                for (int widthOffset = 0; widthOffset < width; widthOffset++)
                    visitor.accept(partPos(lengthOffset, yOffset, widthOffset));
    }

    @Override
    protected void onFluidStackChanged(FluidStack newFluidStack) {
        if (!hasLevel())
            return;

        int luminosity = (int) (newFluidStack.getFluid().defaultFluidState().createLegacyBlock().getLightEmission() / 1.2f);
        FluidType attributes = newFluidStack.getFluid().getFluidType();
        boolean reversed = attributes.isLighterThanAir();
        int maxY = (int) ((getFillState() * width) + 1);

        for (int yOffset = 0; yOffset < width; yOffset++) {
            boolean isBright = reversed ? (width - yOffset <= maxY) : (yOffset < maxY);
            int actualLuminosity = isBright ? luminosity : luminosity > 0 ? 1 : 0;

            for (int lengthOffset = 0; lengthOffset < height; lengthOffset++) {
                for (int widthOffset = 0; widthOffset < width; widthOffset++) {
                    BlockPos pos = partPos(lengthOffset, yOffset, widthOffset);
                    FluidVesselBlockEntity vesselAt = ConnectivityHandler.partAt(getType(), level, pos);
                    if (vesselAt == null)
                        continue;
                    level.updateNeighbourForOutputSignal(pos, vesselAt.getBlockState().getBlock());
                    if (vesselAt.luminosity == actualLuminosity)
                        continue;
                    vesselAt.setLuminosity(actualLuminosity);
                }
            }
        }

        if (!level.isClientSide()) {
            setChanged();
            sendData();
        }

        if (isVirtual()) {
            if (getFluidLevel() == null)
                setFluidLevel(LerpedFloat.linear().startWithValue(getFillState()));
            getFluidLevel().chase(getFillState(), .5f, LerpedFloat.Chaser.EXP);
        }
    }

    /**
     * The light isn't in the block state, unlike the one of tanks: see {@link FluidVesselBlock#getLightEmission}.
     */
    @Override
    protected void updateStateLuminosity() {
        level.getChunkSource().getLightEngine().checkBlock(worldPosition);
    }

    @SuppressWarnings("unchecked")
    @Override
    @Nullable
    public FluidVesselBlockEntity getControllerBE() {
        if (isController() || !hasLevel())
            return this;
        return level.getBlockEntity(controller) instanceof FluidVesselBlockEntity vessel ? vessel : null;
    }

    @Override
    public void removeController(boolean keepFluids) {
        if (level.isClientSide())
            return;
        updateConnectivity = true;
        if (!keepFluids)
            applyFluidTankSize(1);
        controller = null;
        width = 1;
        height = 1;
        boiler.clear();
        onFluidStackChanged(tankInventory.getFluid());

        BlockState state = getBlockState();
        if (isVessel(state)) {
            state = state.setValue(POSITIVE, true);
            state = state.setValue(NEGATIVE, true);
            state = state.setValue(SHAPE, window ? Shape.WINDOW : Shape.PLAIN);
            level.setBlock(worldPosition, state,
                    Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        }

        refreshCapability();
        setChanged();
        sendData();
    }

    public boolean isWindowTypeAllowed(WindowType type) {
        return switch (type) {
            case SIDE_WIDE -> true;
            case SIDE_NARROW_ENDS -> height >= 2;
            case SIDE_NARROW_THIRDS -> height >= 3;
            case SIDE_HORIZONTAL -> width > 2 && width % 2 == 1;
        };
    }

    @Override
    public void toggleWindows() {
        FluidVesselBlockEntity be = getControllerBE();
        if (be == null)
            return;
        if (be.boiler.isActive())
            return;
        if (!be.window) {
            be.setWindowType(WindowType.SIDE_WIDE);
            be.setWindows(true);
        } else {
            WindowType[] types = WindowType.values();
            if (be.windowType.ordinal() >= types.length - 1) {
                be.setWindows(false);
                return;
            }
            WindowType nextType = types[be.windowType.ordinal() + 1];
            while (!be.isWindowTypeAllowed(nextType)) {
                if (nextType.ordinal() >= types.length - 1) {
                    be.setWindows(false);
                    return;
                }
                nextType = types[nextType.ordinal() + 1];
            }
            be.setWindowType(nextType);
            be.setWindows(true);
        }
    }

    public WindowType getWindowType() {
        return windowType;
    }

    public void setWindowType(WindowType windowType) {
        this.windowType = windowType;
    }

    @Override
    public void setWindows(boolean window) {
        this.window = window;
        for (int yOffset = 0; yOffset < width; yOffset++) {
            for (int lengthOffset = 0; lengthOffset < height; lengthOffset++) {
                for (int widthOffset = 0; widthOffset < width; widthOffset++) {
                    BlockPos pos = partPos(lengthOffset, yOffset, widthOffset);
                    BlockState blockState = level.getBlockState(pos);
                    if (!isVessel(blockState))
                        continue;

                    Shape shape = window ? getWindowShape(lengthOffset, yOffset, widthOffset) : Shape.PLAIN;
                    level.setBlock(pos, blockState.setValue(SHAPE, shape),
                            Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
                    level.getChunkSource().getLightEngine().checkBlock(pos);
                }
            }
        }
    }

    private Shape getWindowShape(int lengthOffset, int yOffset, int widthOffset) {
        boolean side = widthOffset == 0 || widthOffset == width - 1;
        if (windowType == WindowType.SIDE_HORIZONTAL)
            return yOffset == width / 2 ? Shape.WINDOW : Shape.PLAIN;

        if (windowType == WindowType.SIDE_WIDE || height <= 1) {
            if (!side)
                return Shape.PLAIN;
            if (width == 1)
                return Shape.WINDOW;
            if (yOffset == 0)
                return Shape.WINDOW_TOP;
            return yOffset == width - 1 ? Shape.WINDOW_BOTTOM : Shape.WINDOW_MIDDLE;
        }

        int windowOffset = windowType == WindowType.SIDE_NARROW_ENDS ? 0 : Math.max(1, height / 3 - 1);
        if (!side || lengthOffset != windowOffset && lengthOffset != height - 1 - windowOffset)
            return Shape.PLAIN;
        if (width == 1)
            return Shape.WINDOW_SINGLE;
        if (yOffset == 0)
            return Shape.WINDOW_TOP_SINGLE;
        return yOffset == width - 1 ? Shape.WINDOW_BOTTOM_SINGLE : Shape.WINDOW_MIDDLE_SINGLE;
    }

    @Override
    public void updateBoilerState() {
        if (!isController())
            return;

        boolean wasBoiler = boiler.isActive();
        boolean changed = boiler.evaluate(this);

        if (wasBoiler != boiler.isActive()) {
            if (boiler.isActive())
                setWindows(false);
            forEachPart(pos -> {
                if (level.getBlockEntity(pos) instanceof FluidVesselBlockEntity vessel)
                    vessel.refreshCapability();
            });
        }

        if (changed) {
            notifyUpdate();
            boiler.checkPipeOrganAdvancement(this);
        }
    }

    @Override
    public void refreshCapability() {
        super.refreshCapability();
        VesselFluidCapability.invalidate(this);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        AABB bounds = new AABB(worldPosition);
        if (!isController())
            return bounds;
        Axis axis = getAxis();
        return bounds.expandTowards(
                axis == Axis.X ? (height - 1) : (width - 1),
                width - 1,
                axis == Axis.Z ? (height - 1) : (width - 1)
        );
    }

    @Override
    @Nullable
    public FluidVesselBlockEntity getOtherFluidTankBlockEntity(Direction direction) {
        BlockEntity otherBE = level.getBlockEntity(worldPosition.relative(direction));
        return otherBE instanceof FluidVesselBlockEntity vessel ? vessel : null;
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);

        if (isController()) {
            windowType = view.getString("WindowType").map(WindowType::byName).orElse(WindowType.SIDE_WIDE);
            // Create for 1.21 has the fluid in a tag of its own, and counts in millibuckets
            view.child("TankContent").flatMap(tank -> tank.read("Fluid", FluidStack.CODEC)).ifPresent(fluid -> {
                long amount = fluid.getAmount() * (BucketFluidInventory.CAPACITY / 1000L);
                fluid.setAmount((int) Math.min(amount, tankInventory.getMaxAmountPerStack()));
                tankInventory.setFluid(fluid);
                setFluidLevel(LerpedFloat.linear().startWithValue(getFillState()));
            });
        }
    }

    @Override
    public void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        if (isController())
            view.putString("WindowType", windowType.name());
    }

    @Override
    public void writeSafe(ValueOutput view) {
        super.writeSafe(view);
        if (isController())
            view.putString("WindowType", windowType.name());
    }

    @Override
    public void notifyMultiUpdated() {
        BlockState state = this.getBlockState();
        if (isVessel(state)) { // safety
            Axis axis = getAxis();
            int start = getController().get(axis);
            int here = worldPosition.get(axis);
            state = state.setValue(NEGATIVE, start == here);
            state = state.setValue(POSITIVE, start + height - 1 == here);
            level.setBlock(worldPosition, state, Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }
        if (isController())
            setWindows(window);
        onFluidStackChanged(tankInventory.getFluid());
        updateBoilerState();
        setChanged();
    }

    @Override
    public void setExtraData(@Nullable Object data) {
        if (data == null) {
            window = false;
            windowType = WindowType.SIDE_WIDE;
        } else if (data instanceof WindowType type) {
            window = true;
            windowType = type;
        }
    }

    @Override
    @Nullable
    public Object getExtraData() {
        return window ? windowType : null;
    }

    @Override
    @Nullable
    public Object modifyExtraData(@Nullable Object data) {
        if (data == null || data instanceof WindowType)
            return window ? windowType : data;
        return data;
    }

    @Override
    public Axis getMainConnectionAxis() {
        return getAxis();
    }

    @Override
    public int getMaxLength(Axis longAxis, int width) {
        if (longAxis == Axis.Y) return getMaxWidth();
        return getMaxHeight();
    }

    public boolean hasWindow() {
        return window;
    }

    public int getLuminosity() {
        return luminosity;
    }
}
