// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.content.diesel_engine;

import com.jesz.createdieselgenerators.foundation.CDGInv;
import com.zurrtum.create.foundation.fluid.FluidHelper;
import com.zurrtum.create.infrastructure.fluids.FluidInventory;
import com.zurrtum.create.infrastructure.fluids.FluidItemInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import com.jesz.createdieselgenerators.CDGConfig;
import com.jesz.createdieselgenerators.CDGRegistries;
import com.jesz.createdieselgenerators.content.diesel_engine.normal.DieselEngineBlock;
import com.jesz.createdieselgenerators.fuel_type.FuelType;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.infrastructure.fluids.FluidStack;

public interface IEngine {

    default boolean enabled() {
        if (!validFS())
            return false;
        if (CDGConfig.ANALOG_SPEED_CONTROL.get())
            return true;
        return !(CDGConfig.ENGINES_DISABLED_WITH_REDSTONE.get()
                && self().getBlockState().getValue(DieselEngineBlock.POWERED));
    }

    FuelType getCachedFuelType();
    void setCachedFuelType(FuelType type);
    FluidStack getLastCachedFluid();
    void setLastCachedFluid(FluidStack fluid);
    float getCachedFuelSpeed();
    void setCachedFuelSpeed(float speed);
    float getCachedFuelCapacity();
    void setCachedFuelCapacity(float capacity);
    float getCachedBurnRate();
    void setCachedBurnRate(float rate);

    default void invalidateFuelCache() {
        setLastCachedFluid(FluidStack.EMPTY);
    }

    default FuelType getFuelType() {
        FluidStack current = getTank().getStack(0);
        if (!FluidStack.areFluidsAndComponentsEqualIgnoreCapacity(current, getLastCachedFluid())) {
            setLastCachedFluid(current.copy());
            FuelType type = FuelType.getTypeFor(
                    self().getLevel().registryAccess().lookupOrThrow(CDGRegistries.FUEL_TYPE),
                    current.getFluid());
            setCachedFuelType(type);
            float speed = type.getGenerated(self()).speed();
            setCachedFuelSpeed(speed);
            setCachedFuelCapacity(speed == 0 ? 0 :
                    type.getGenerated(self()).strength() / speed);
            setCachedBurnRate(type.getGenerated(self()).burn());
        }
        return getCachedFuelType();
    }

    default boolean validFS() {
        if (fs().isEmpty()) return false;
        // A fuel which only burns in a burner has no speed
        return getFuelType() != FuelType.EMPTY && getCachedFuelSpeed() != 0;
    }

    default FluidStack fs() {
        return getTank().getStack(0);
    }

    default float getFuelSpeed() { getFuelType(); return getCachedFuelSpeed(); }
    default float getFuelCapacity() { getFuelType(); return getCachedFuelCapacity(); }
    default float getFuelBurnRate() { getFuelType(); return getCachedBurnRate(); }
    default float getFuelSoundPitch() { return getFuelType().soundPitch(); }

    int getAnalogSignal();

    default float getThrottle() {
        return CDGConfig.ANALOG_SPEED_CONTROL.get() ? (15 - getAnalogSignal()) / 15f : 1f;
    }

    default float getFuelThrottle() {
        float throttle = getThrottle();
        if (throttle == 0f) return 0f;
        return 0.25f + (throttle * 0.75f);
    }

    /** Fills an engine from a bucket, a canister or whatever holds a fluid, when the config allows it. */
    static InteractionResult fillByHand(ItemStack stack, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!CDGConfig.ENGINES_FILLED_WITH_ITEMS.get() || stack.isEmpty() || !FluidHelper.hasFluidInventory(stack))
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        FluidInventory tank = CDGInv.fluidsAt(level, pos);
        if (tank == null)
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        try (FluidItemInventory itemTank = FluidHelper.getFluidInventory(stack)) {
            FluidStack contained = itemTank.getStack(0);
            if (contained.isEmpty())
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            // A bucket is emptied at once or not at all
            if ((stack.getItem() instanceof BucketItem || stack.is(Items.MILK_BUCKET)) && !tank.getStack(0).isEmpty())
                return InteractionResult.FAIL;
            int filled = CDGInv.fill(tank, contained, false);
            if (filled <= 0)
                return InteractionResult.FAIL;
            CDGInv.drain(itemTank, filled, false);
            if (!player.isCreative())
                player.setItemInHand(hand, itemTank.getContainer());
        }
        return InteractionResult.SUCCESS;
    }

    SmartBlockEntity self();

    FluidInventory getTank();

    EngineUpgrades getUpgrade();
    void setUpgrade(EngineUpgrades upgrade);
}
