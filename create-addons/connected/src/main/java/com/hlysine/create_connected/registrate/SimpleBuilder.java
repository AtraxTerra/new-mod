package com.hlysine.create_connected.registrate;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

public class SimpleBuilder<R, T extends R, P> extends Builder<R, T, P, SimpleBuilder<R, T, P>> {

    private final Supplier<? extends T> factory;

    public SimpleBuilder(Registrate owner, P parent, String name, ResourceKey<? extends Registry<R>> registry, Supplier<? extends T> factory) {
        super(owner, parent, name, registry, RegistryEntry::new);
        this.factory = factory;
    }

    @Override
    protected T create() {
        return factory.get();
    }
}
