package com.hlysine.create_connected.registrate;

import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.behaviour.display.DisplayTarget;
import com.zurrtum.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.zurrtum.create.api.contraption.storage.item.MountedItemStorageType;
import com.zurrtum.create.api.registry.CreateRegistryKeys;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Collects the entries of this mod and registers them when their registry opens. It stands in for the Registrate library,
 * which Create Fly does not use, and only does what this mod needs: resources are shipped, not generated.
 */
public class Registrate {

    private record Pending<R, T extends R>(RegistryEntry<R, T> entry, Supplier<T> factory) {
        private T create() {
            T value = factory.get();
            entry.bind(value);
            return value;
        }
    }

    private final String modId;
    private final Map<ResourceKey<?>, Map<Identifier, Pending<?, ?>>> entries = new HashMap<>();
    private final Map<ResourceKey<?>, List<Runnable>> callbacks = new HashMap<>();

    public Registrate(String modId) {
        this.modId = modId;
    }

    public String getModid() {
        return modId;
    }

    public Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(modId, path);
    }

    public void registerEventListeners(IEventBus modBus) {
        modBus.addListener(RegisterEvent.class, this::onRegister);
    }

    private void onRegister(RegisterEvent event) {
        this.<Object>registerAll(event, event.getRegistryKey());
        List<Runnable> after = callbacks.remove(event.getRegistryKey());
        if (after != null)
            after.forEach(Runnable::run);
    }

    @SuppressWarnings("unchecked")
    private <R> void registerAll(RegisterEvent event, ResourceKey<? extends Registry<?>> registry) {
        entries.getOrDefault(registry, Map.of()).forEach((id, pending) ->
                event.register((ResourceKey<? extends Registry<R>>) registry, id, () -> ((Pending<R, ? extends R>) pending).create()));
    }

    void afterRegister(ResourceKey<? extends Registry<?>> registry, Runnable callback) {
        callbacks.computeIfAbsent(registry, key -> new ArrayList<>()).add(callback);
    }

    <R, T extends R> void accept(ResourceKey<? extends Registry<R>> registry, RegistryEntry<R, T> entry, Supplier<T> factory) {
        if (entries.computeIfAbsent(registry, key -> new LinkedHashMap<>()).put(entry.getId(), new Pending<>(entry, factory)) != null)
            throw new IllegalStateException("Registered twice: " + entry.getKey());
    }

    @SuppressWarnings("unchecked")
    public <R> Collection<RegistryEntry<R, R>> getAll(ResourceKey<? extends Registry<R>> registry) {
        return entries.getOrDefault(registry, Map.of()).values().stream().map(pending -> (RegistryEntry<R, R>) pending.entry()).toList();
    }

    public <T extends Block> BlockBuilder<T, Registrate> block(String name, Function<BlockBehaviour.Properties, T> factory) {
        return new BlockBuilder<>(this, this, name, factory);
    }

    public <T extends Item> ItemBuilder<T, Registrate> item(String name, Function<Item.Properties, T> factory) {
        return new ItemBuilder<>(this, this, name, factory);
    }

    public <T extends BlockEntity> BlockEntityBuilder<T, Registrate> blockEntity(String name, BlockEntityBuilder.BlockEntityFactory<T> factory) {
        return new BlockEntityBuilder<>(this, this, name, factory);
    }

    public <R, T extends R> RegistryEntry<R, T> simple(String name, ResourceKey<? extends Registry<R>> registry, Supplier<T> factory) {
        return new SimpleBuilder<R, T, Registrate>(this, this, name, registry, factory).register();
    }

    /**
     * Lets display links read a source from the block.
     */
    public static <B extends Block, P> Function<BlockBuilder<B, P>, BlockBuilder<B, P>> displaySource(Supplier<? extends RegistryEntry<DisplaySource, ? extends DisplaySource>> source) {
        return builder -> builder.onRegisterAfter(CreateRegistryKeys.DISPLAY_SOURCE, block -> DisplaySource.BY_BLOCK.add(block, source.get().get()));
    }

    /**
     * Lets display links write to the block.
     */
    public static <B extends Block, P> Function<BlockBuilder<B, P>, BlockBuilder<B, P>> displayTarget(Supplier<? extends RegistryEntry<DisplayTarget, ? extends DisplayTarget>> target) {
        return builder -> builder.onRegisterAfter(CreateRegistryKeys.DISPLAY_TARGET, block -> DisplayTarget.BY_BLOCK.register(block, target.get().get()));
    }

    public static <B extends Block, P> Function<BlockBuilder<B, P>, BlockBuilder<B, P>> mountedItemStorage(Supplier<? extends RegistryEntry<MountedItemStorageType<?>, ? extends MountedItemStorageType<?>>> type) {
        return builder -> builder.onRegisterAfter(CreateRegistryKeys.MOUNTED_ITEM_STORAGE_TYPE, block -> MountedItemStorageType.REGISTRY.register(block, type.get().get()));
    }

    public static <B extends Block, P> Function<BlockBuilder<B, P>, BlockBuilder<B, P>> mountedFluidStorage(Supplier<? extends RegistryEntry<MountedFluidStorageType<?>, ? extends MountedFluidStorageType<?>>> type) {
        return builder -> builder.onRegisterAfter(CreateRegistryKeys.MOUNTED_FLUID_STORAGE_TYPE, block -> MountedFluidStorageType.REGISTRY.register(block, type.get().get()));
    }
}
