package com.hlysine.create_connected.registrate;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @param <R> type of the registry
 * @param <T> type of the entry
 * @param <P> the parent, which {@link #build()} returns to
 * @param <S> this type
 */
public abstract class Builder<R, T extends R, P, S extends Builder<R, T, P, S>> {

    protected final Registrate owner;
    protected final P parent;
    protected final String name;
    protected final ResourceKey<? extends Registry<R>> registry;
    private final RegistryEntry<R, T> entry;
    private boolean registered;

    protected Builder(Registrate owner, P parent, String name, ResourceKey<? extends Registry<R>> registry,
                      Function<ResourceKey<R>, ? extends RegistryEntry<R, T>> entry) {
        this.owner = owner;
        this.parent = parent;
        this.name = name;
        this.registry = registry;
        this.entry = entry.apply(RegistryEntry.key(registry, owner.id(name)));
    }

    protected abstract T create();

    @SuppressWarnings("unchecked")
    protected S self() {
        return (S) this;
    }

    public String getName() {
        return name;
    }

    public Registrate getOwner() {
        return owner;
    }

    protected RegistryEntry<R, T> entry() {
        return entry;
    }

    public T getEntry() {
        return entry.get();
    }

    /**
     * Runs once all entries of this registry are registered.
     */
    public S onRegister(Consumer<? super T> callback) {
        owner.afterRegister(registry, () -> callback.accept(entry.get()));
        return self();
    }

    /**
     * Runs once the entries of another registry are registered as well.
     */
    public S onRegisterAfter(ResourceKey<? extends Registry<?>> other, Consumer<? super T> callback) {
        owner.afterRegister(other, () -> callback.accept(entry.get()));
        return self();
    }

    public <S2> S2 transform(Function<? super S, S2> function) {
        return function.apply(self());
    }

    public RegistryEntry<R, T> register() {
        if (!registered) {
            registered = true;
            owner.accept(registry, entry, this::create);
        }
        return entry;
    }

    public P build() {
        register();
        return parent;
    }
}
