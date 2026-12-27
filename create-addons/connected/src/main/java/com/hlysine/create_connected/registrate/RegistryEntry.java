package com.hlysine.create_connected.registrate;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * An object that is, or will be, registered.
 */
public class RegistryEntry<R, T extends R> implements Supplier<T> {

    private final ResourceKey<R> key;
    private T value;

    public RegistryEntry(ResourceKey<R> key) {
        this.key = key;
    }

    void bind(T value) {
        this.value = value;
    }

    @Override
    public T get() {
        if (value == null)
            throw new IllegalStateException(key + " is not registered yet");
        return value;
    }

    public boolean isBound() {
        return value != null;
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    public Identifier getId() {
        return key.identifier();
    }

    public boolean is(Object other) {
        return value != null && value == other;
    }

    @SuppressWarnings("unchecked")
    static <R> ResourceKey<R> key(ResourceKey<? extends Registry<R>> registry, Identifier id) {
        return ResourceKey.create((ResourceKey<Registry<R>>) registry, id);
    }
}
