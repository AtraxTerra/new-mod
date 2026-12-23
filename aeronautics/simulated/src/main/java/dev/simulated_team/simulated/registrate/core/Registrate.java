package dev.simulated_team.simulated.registrate.core;

import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.behaviour.display.DisplayTarget;
import com.zurrtum.create.api.registry.CreateRegistryKeys;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Collects the entries of a mod and registers them when their registry opens.
 * It only does what this project needs: resources are not generated, they ship with the mods.
 */
public class Registrate {

    private record Pending<R, T extends R>(RegistryEntry<R, T> entry, Supplier<T> factory) {
        private T create() {
            final T value = this.factory.get();
            this.entry.bind(value);
            return value;
        }
    }

    private final String modId;
    private final Map<ResourceKey<?>, Map<Identifier, Pending<?, ?>>> entries = new HashMap<>();
    private final Map<ResourceKey<?>, List<Runnable>> callbacks = new HashMap<>();

    final List<BlockEntityBuilder<?, ?>> blockEntities = new ArrayList<>();
    final List<EntityBuilder<?, ?>> entities = new ArrayList<>();
    final List<MenuBuilder<?, ?, ?>> menus = new ArrayList<>();
    @Nullable Function<Item, TooltipModifier> tooltipModifierFactory;

    public Registrate(final String modId) {
        this.modId = modId;
    }

    public String getModid() {
        return this.modId;
    }

    public Identifier id(final String path) {
        return Identifier.fromNamespaceAndPath(this.modId, path);
    }

    public void registerEventListeners(final IEventBus modBus) {
        modBus.addListener(RegisterEvent.class, this::onRegister);

        if (FMLEnvironment.getDist().isClient()) {
            RegistrateClient.init(this, modBus);
        }
    }

    private void onRegister(final RegisterEvent event) {
        this.registerAll(event, event.getRegistryKey());
        final List<Runnable> callbacks = this.callbacks.remove(event.getRegistryKey());

        if (callbacks != null) {
            callbacks.forEach(Runnable::run);
        }
    }

    @SuppressWarnings("unchecked")
    private <R> void registerAll(final RegisterEvent event, final ResourceKey<? extends Registry<R>> registry) {
        this.entries.getOrDefault(registry, Map.of()).forEach((id, pending) -> event.register(registry, id, () -> ((Pending<R, ? extends R>) pending).create()));
    }

    void afterRegister(final ResourceKey<? extends Registry<?>> registry, final Runnable callback) {
        this.callbacks.computeIfAbsent(registry, key -> new ArrayList<>()).add(callback);
    }

    protected <R, T extends R> void accept(final ResourceKey<? extends Registry<R>> registry, final RegistryEntry<R, T> entry, final Supplier<T> factory) {
        if (this.entries.computeIfAbsent(registry, key -> new LinkedHashMap<>()).put(entry.getId(), new Pending<>(entry, factory)) != null) {
            throw new IllegalStateException("Registered twice: " + entry.getKey());
        }
    }

    @SuppressWarnings("unchecked")
    public <R> Collection<RegistryEntry<R, R>> getAll(final ResourceKey<? extends Registry<R>> registry) {
        return this.entries.getOrDefault(registry, Map.of()).values().stream().map(pending -> (RegistryEntry<R, R>) pending.entry()).toList();
    }

    public <T extends Block> BlockBuilder<T, Registrate> block(final String name, final Function<BlockBehaviour.Properties, T> factory) {
        return new BlockBuilder<>(this, this, name, factory);
    }

    public <T extends Item> ItemBuilder<T, Registrate> item(final String name, final Function<Item.Properties, T> factory) {
        return new ItemBuilder<>(this, this, name, factory);
    }

    public <T extends BlockEntity> BlockEntityBuilder<T, Registrate> blockEntity(final String name, final BlockEntityBuilder.BlockEntityFactory<T> factory) {
        return new BlockEntityBuilder<>(this, this, name, factory);
    }

    public <T extends Entity> EntityBuilder<T, Registrate> entity(final String name, final EntityType.EntityFactory<T> factory, final MobCategory category) {
        return new EntityBuilder<>(this, this, name, factory, category);
    }

    public <T extends AbstractContainerMenu, S extends Screen & MenuAccess<T>> MenuBuilder<T, S, Registrate> menu(final String name, final MenuBuilder.ForgeMenuFactory<T> factory, final Supplier<MenuBuilder.ScreenFactory<T, S>> screen) {
        return new MenuBuilder<>(this, this, name, factory, screen);
    }

    public <R, T extends R> RegistryEntry<R, T> simple(final String name, final ResourceKey<? extends Registry<R>> registry, final Supplier<T> factory) {
        return new SimpleBuilder<R, T, Registrate>(this, this, name, registry, factory).register();
    }

    public <T extends DisplaySource> SimpleBuilder<DisplaySource, T, Registrate> displaySource(final String name, final Supplier<T> factory) {
        return new SimpleBuilder<>(this, this, name, CreateRegistryKeys.DISPLAY_SOURCE, factory);
    }

    public <T extends DisplayTarget> SimpleBuilder<DisplayTarget, T, Registrate> displayTarget(final String name, final Supplier<T> factory) {
        return new SimpleBuilder<>(this, this, name, CreateRegistryKeys.DISPLAY_TARGET, factory);
    }

    /**
     * Makes display links show a source on the block
     */
    public static <B extends Block, P> Function<BlockBuilder<B, P>, BlockBuilder<B, P>> displaySource(final RegistryEntry<DisplaySource, ? extends DisplaySource> source) {
        return builder -> builder.onRegisterAfter(CreateRegistryKeys.DISPLAY_SOURCE, block -> DisplaySource.BY_BLOCK.add(block, source.get()));
    }

    public static <B extends Block, P> Function<BlockBuilder<B, P>, BlockBuilder<B, P>> displayTarget(final RegistryEntry<DisplayTarget, ? extends DisplayTarget> target) {
        return builder -> builder.onRegisterAfter(CreateRegistryKeys.DISPLAY_TARGET, block -> DisplayTarget.BY_BLOCK.register(block, target.get()));
    }

    /**
     * Only used on the client
     */
    public void setTooltipModifierFactory(final Function<Item, TooltipModifier> factory) {
        this.tooltipModifierFactory = factory;
    }
}
