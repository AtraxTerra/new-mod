package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.function.UnaryOperator;

public class CCDataComponents {

    public static final DataComponentType<Double> KINETIC_BATTERY_CHARGE = register(
            "kinetic_battery_charge",
            builder -> builder.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE)
    );

    private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        DataComponentType<T> type = builder.apply(DataComponentType.builder()).build();
        CreateConnected.getRegistrate().simple(name, Registries.DATA_COMPONENT_TYPE, () -> type);
        return type;
    }

    public static void register() {
    }
}
