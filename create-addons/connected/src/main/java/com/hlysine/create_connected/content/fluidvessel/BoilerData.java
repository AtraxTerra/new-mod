package com.hlysine.create_connected.content.fluidvessel;

import com.hlysine.create_connected.config.CServer;
import com.zurrtum.create.AllAdvancements;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.boiler.BoilerHeater;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlock;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlockEntity;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.zurrtum.create.foundation.advancement.AdvancementBehaviour;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.AABB;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * The boiler of a horizontal tank. Its size follows the axis of the vessel, and the config weakens it.
 */
public class BoilerData extends com.zurrtum.create.content.fluids.tank.BoilerData {

    private static final int SAMPLE_RATE = 5;
    private static final float PASSIVE_ENGINE_EFFICIENCY = 1 / 8f;

    // pooled water supply, the one of the parent class can't be reached
    private int gatheredSupply;
    private final float[] supplyOverTime = new float[10];
    private int ticksUntilNextSample;
    private int currentIndex;
    private int configLevelCap = 18;

    public int getConfigLevelCap() {
        return configLevelCap;
    }

    @Override
    public void tick(FluidTankBlockEntity controller) {
        if (!isActive())
            return;

        configLevelCap = CServer.VesselMaxLevel.get();

        if (controller.getLevel().isClientSide()) {
            // sounds and gauge
            super.tick(controller);
            return;
        }
        if (needsHeatLevelUpdate && updateTemperature(controller))
            controller.notifyUpdate();
        ticksUntilNextSample--;
        if (ticksUntilNextSample > 0)
            return;
        if (controller.getTankInventory().getMaxAmountPerStack() == 0)
            return;

        ticksUntilNextSample = SAMPLE_RATE;
        supplyOverTime[currentIndex] = gatheredSupply / (float) SAMPLE_RATE;
        waterSupply = Math.max(waterSupply, supplyOverTime[currentIndex]);
        currentIndex = (currentIndex + 1) % supplyOverTime.length;
        gatheredSupply = 0;

        if (currentIndex == 0) {
            waterSupply = 0;
            for (float i : supplyOverTime)
                waterSupply = Math.max(i, waterSupply);
        }

        if (controller instanceof CreativeFluidVesselBlockEntity)
            waterSupply = waterSupplyPerLevel * 20;

        if (getActualHeat(controller.getTotalTankSize()) == 18)
            controller.award(AllAdvancements.STEAM_ENGINE_MAXED);

        controller.notifyUpdate();
    }

    @Override
    public void updateOcclusion(FluidTankBlockEntity base) {
        if (!(base instanceof FluidVesselBlockEntity controller)) {
            super.updateOcclusion(base);
            return;
        }
        if (!controller.getLevel().isClientSide())
            return;
        if (attachedEngines + attachedWhistles == 0)
            return;
        for (Direction d : Iterate.horizontalDirections) {
            boolean alongLength = d.getAxis() == controller.getAxis();
            int size = alongLength ? controller.getHeight() : controller.getWidth();
            AABB aabb = new AABB(controller.getBlockPos())
                    .move(size / 2f - .5f, 0, size / 2f - .5f)
                    .deflate(5f / 8);
            aabb = aabb.move(d.getStepX() * (size / 2f + 1 / 4f), 0,
                    d.getStepZ() * (size / 2f + 1 / 4f));
            aabb = aabb.inflate(Math.abs(d.getStepZ()) / 2f, 0.25f, Math.abs(d.getStepX()) / 2f);
            occludedDirections[d.get2DDataValue()] = !controller.getLevel()
                    .noCollision(aabb);
        }
    }

    @Override
    public float getEngineEfficiency(int boilerSize) {
        float multiplier = CServer.VesselBoilerStressMultiplier.get().floatValue();
        if (isPassive(boilerSize))
            return PASSIVE_ENGINE_EFFICIENCY / attachedEngines * multiplier;
        if (activeHeat == 0)
            return 0;
        int actualHeat = getActualHeat(boilerSize);
        return (attachedEngines <= actualHeat ? 1 : (float) actualHeat / attachedEngines) * multiplier;
    }

    private int getActualHeat(int boilerSize) {
        int forBoilerSize = getMaxHeatLevelForBoilerSize(boilerSize);
        int forWaterSupply = getMaxHeatLevelForWaterSupply();
        return Math.min(Math.min(activeHeat, Math.min(forWaterSupply, forBoilerSize)), configLevelCap);
    }

    @Override
    public void calcMinMaxForSize(int boilerSize) {
        super.calcMinMaxForSize(boilerSize);
        minValue = Math.min(configLevelCap, minValue);
    }

    @Override
    public MutableComponent getHeatLevelTextComponent() {
        int boilerLevel = Math.min(Math.min(activeHeat, Math.min(maxHeatForWater, maxHeatForSize)), configLevelCap);

        return isPassive() ? Component.translatable("create.boiler.passive")
                : boilerLevel == 0 ? Component.translatable("create.boiler.idle")
                : boilerLevel == 18 ? Component.translatable("create.boiler.max_lvl")
                : Component.translatable("create.boiler.lvl", String.valueOf(boilerLevel));
    }

    @Override
    public boolean evaluate(FluidTankBlockEntity base) {
        if (!(base instanceof FluidVesselBlockEntity controller))
            return super.evaluate(base);

        Level level = controller.getLevel();
        configLevelCap = CServer.VesselMaxLevel.get();
        int prevEngines = attachedEngines;
        int prevWhistles = attachedWhistles;
        attachedEngines = 0;
        attachedWhistles = 0;

        controller.forEachPart(pos -> {
            if (!FluidVesselBlock.isVessel(level.getBlockState(pos)))
                return;
            for (Direction d : Iterate.directions) {
                BlockState attachedState = level.getBlockState(pos.relative(d));
                if (attachedState.is(AllBlocks.STEAM_ENGINE) && SteamEngineBlock.getFacing(attachedState) == d)
                    attachedEngines++;
                if (attachedState.is(AllBlocks.STEAM_WHISTLE)
                        && WhistleBlock.getAttachedDirection(attachedState).getOpposite() == d)
                    attachedWhistles++;
            }
        });

        needsHeatLevelUpdate = true;
        return prevEngines != attachedEngines || prevWhistles != attachedWhistles;
    }

    @Override
    public void checkPipeOrganAdvancement(FluidTankBlockEntity base) {
        if (!(base instanceof FluidVesselBlockEntity controller)) {
            super.checkPipeOrganAdvancement(base);
            return;
        }

        AdvancementBehaviour behaviour = controller.getBehaviour(AdvancementBehaviour.TYPE);
        if (behaviour == null || !behaviour.isOwnerPresent())
            return;

        Level level = controller.getLevel();
        Set<Integer> whistlePitches = new HashSet<>();

        controller.forEachPart(pos -> {
            if (!FluidVesselBlock.isVessel(level.getBlockState(pos)))
                return;
            for (Direction d : Iterate.directions) {
                BlockPos attachedPos = pos.relative(d);
                BlockState attachedState = level.getBlockState(attachedPos);
                if (attachedState.is(AllBlocks.STEAM_WHISTLE)
                        && WhistleBlock.getAttachedDirection(attachedState).getOpposite() == d
                        && level.getBlockEntity(attachedPos) instanceof WhistleBlockEntity wbe)
                    whistlePitches.add(wbe.getPitchId());
            }
        });

        if (whistlePitches.size() >= 12)
            controller.award(AllAdvancements.PIPE_ORGAN);
    }

    @Override
    public boolean updateTemperature(FluidTankBlockEntity base) {
        if (!(base instanceof FluidVesselBlockEntity controller))
            return super.updateTemperature(base);

        BlockPos controllerPos = controller.getBlockPos();
        Level level = controller.getLevel();
        needsHeatLevelUpdate = false;

        boolean prevPassive = passiveHeat;
        int prevActive = activeHeat;
        passiveHeat = false;
        activeHeat = 0;

        Axis axis = controller.getAxis();
        for (int lengthOffset = 0; lengthOffset < controller.getHeight(); lengthOffset++) {
            for (int widthOffset = 0; widthOffset < controller.getWidth(); widthOffset++) {
                BlockPos pos = controllerPos.offset(
                        axis == Axis.X ? lengthOffset : widthOffset,
                        -1,
                        axis == Axis.Z ? lengthOffset : widthOffset
                );
                BlockState blockState = level.getBlockState(pos);
                float heat = BoilerHeater.findHeat(level, pos, blockState);
                if (heat == 0) {
                    passiveHeat = true;
                } else if (heat > 0) {
                    activeHeat += heat;
                }
            }
        }

        activeHeat = Math.max(0, Math.min(18, (int) Math.floor(activeHeat * CServer.VesselHeatMultiplier.get().floatValue())));
        passiveHeat &= activeHeat == 0;

        return prevActive != activeHeat || prevPassive != passiveHeat;
    }

    @Override
    public void clear() {
        super.clear();
        Arrays.fill(supplyOverTime, 0);
    }

    @Override
    public void read(ValueInput view, int boilerSize) {
        super.read(view, boilerSize);
        Arrays.fill(supplyOverTime, (int) waterSupply);

        int forBoilerSize = getMaxHeatLevelForBoilerSize(boilerSize);
        int actualHeat = Math.min(activeHeat, Math.min(getMaxHeatLevelForWaterSupply(), forBoilerSize));
        float target = isPassive(boilerSize) ? 1 / 8f : forBoilerSize == 0 ? 0 : actualHeat / (forBoilerSize * 1f);
        gauge.chase(target, 0.125f, LerpedFloat.Chaser.EXP);
    }

    @Override
    public BoilerFluidHandler createHandler() {
        return new VesselFluidHandler();
    }

    public class VesselFluidHandler extends BoilerFluidHandler {
        private int fill;

        @Override
        public void setStack(int slot, FluidStack stack) {
            fill += stack.getAmount();
        }

        @Override
        public void markDirty() {
            gatheredSupply += fill;
            fill = 0;
        }
    }
}
