package dev.simulated_team.simulated.registrate.core;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

public class SimpleBuilder<R, T extends R, P> extends Builder<R, T, P, SimpleBuilder<R, T, P>> {

    private final Supplier<? extends T> factory;

    public SimpleBuilder(final Registrate owner, final P parent, final String name, final ResourceKey<? extends Registry<R>> registry, final Supplier<? extends T> factory) {
        super(owner, parent, name, registry, RegistryEntry::new);
        this.factory = factory;
    }

    @Override
    protected T create() {
        return this.factory.get();
    }
}
