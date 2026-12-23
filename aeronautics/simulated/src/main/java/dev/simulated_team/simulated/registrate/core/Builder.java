package dev.simulated_team.simulated.registrate.core;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @param <R> the type of the registry
 * @param <T> the type of the entry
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

    protected Builder(final Registrate owner, final P parent, final String name, final ResourceKey<? extends Registry<R>> registry, final Function<ResourceKey<R>, ? extends RegistryEntry<R, T>> entry) {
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
        return this.name;
    }

    public Registrate getOwner() {
        return this.owner;
    }

    public P getParent() {
        return this.parent;
    }

    protected RegistryEntry<R, T> entry() {
        return this.entry;
    }

    public T getEntry() {
        return this.entry.get();
    }

    /**
     * Runs right after this entry was registered
     */
    public S onRegister(final Consumer<? super T> callback) {
        this.owner.afterRegister(this.registry, () -> callback.accept(this.entry.get()));
        return this.self();
    }

    /**
     * Runs once the entries of another registry are registered as well
     */
    public S onRegisterAfter(final ResourceKey<? extends Registry<?>> other, final Consumer<? super T> callback) {
        this.owner.afterRegister(other, () -> callback.accept(this.entry.get()));
        return this.self();
    }

    public <S2> S2 transform(final Function<? super S, S2> function) {
        return function.apply(this.self());
    }

    public RegistryEntry<R, T> register() {
        if (!this.registered) {
            this.registered = true;
            this.owner.accept(this.registry, this.entry, this::create);
        }

        return this.entry;
    }

    public P build() {
        this.register();
        return this.parent;
    }
}
