package com.hlysine.create_connected.client;

import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlockEntity;
import com.hlysine.create_connected.registries.CCDataComponents;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The charge of a battery item, from 0 to 5 like the one shown by the block.
 */
public record KineticBatteryLevel() implements RangeSelectItemModelProperty {
    public static final MapCodec<KineticBatteryLevel> CODEC = MapCodec.unit(new KineticBatteryLevel());

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        double charge = stack.getOrDefault(CCDataComponents.KINETIC_BATTERY_CHARGE, 0.0);
        return KineticBatteryBlockEntity.getCrudeBatteryLevel(charge, 5);
    }

    @Override
    public MapCodec<KineticBatteryLevel> type() {
        return CODEC;
    }
}
