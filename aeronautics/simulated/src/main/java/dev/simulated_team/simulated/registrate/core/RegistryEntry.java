package dev.simulated_team.simulated.registrate.core;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * Something that is, or will be, registered
 */
public class RegistryEntry<R, T extends R> implements Supplier<T> {

    private final ResourceKey<R> key;
    private T value;

    public RegistryEntry(final ResourceKey<R> key) {
        this.key = key;
    }

    void bind(final T value) {
        this.value = value;
    }

    @Override
    public T get() {
        if (this.value == null) {
            throw new IllegalStateException(this.key + " is not registered yet");
        }

        return this.value;
    }

    public boolean isBound() {
        return this.value != null;
    }

    public ResourceKey<R> getKey() {
        return this.key;
    }

    public Identifier getId() {
        return this.key.identifier();
    }

    public boolean is(final Object other) {
        return this.value == other;
    }

    @SuppressWarnings("unchecked")
    static <R> ResourceKey<R> key(final ResourceKey<? extends Registry<R>> registry, final Identifier id) {
        return ResourceKey.create((ResourceKey<Registry<R>>) registry, id);
    }
}
