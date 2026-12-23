package dev.simulated_team.simulated.registrate;

import java.util.function.Function;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.simulated_team.simulated.registrate.core.Registrate;
import dev.simulated_team.simulated.registrate.core.RegistryEntry;
import dev.simulated_team.simulated.client.BlockPropertiesTooltip;
import dev.simulated_team.simulated.content.blocks.nav_table.navigation_target.NavigationTarget;
import dev.simulated_team.simulated.index.SimDataComponents;
import dev.simulated_team.simulated.index.SimRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class SimulatedRegistrate extends Registrate {

    public static final Set<String> MODS = new HashSet<>();
    public static final List<Supplier<Item>> TAB_ITEMS = Collections.synchronizedList(new ArrayList<>());
    public static final Map<Identifier, Identifier> ITEM_TO_SECTION = new ConcurrentHashMap<>();

    private static final Map<Identifier, Supplier<ItemLike>> NAVIGATION_TARGET_ITEMS = new ConcurrentHashMap<>();

    private Identifier currentSection;

    public SimulatedRegistrate(final Identifier initialSection, final String modId) {
        super(modId);
        this.currentSection = initialSection;
        MODS.add(modId);
    }

    public SimulatedRegistrate inSection(final Identifier section) {
        this.currentSection = section;
        return this;
    }

    public <T> Codec<T> byNameCodecExpanded(final ResourceKey<? extends Registry<T>> key) {
        return Identifier.CODEC.flatXmap((resourceLoc) -> {
            T gatheredEntry = null;
            for (final RegistryEntry<T, T> entry : this.getAll(key)) {
                if (entry.getId().equals(resourceLoc)) {
                    gatheredEntry = entry.get();
                    break;
                }
            }

            if (gatheredEntry != null) {
                return DataResult.success(gatheredEntry);
            } else {
                return DataResult.error(() -> "Unknown registry element in " + key + ":" + resourceLoc);
            }
        }, (T) -> {
            Identifier id = null;
            for (final RegistryEntry<T, T> entry : this.getAll(key)) {
                if (entry.is(T)) {
                    id = entry.getId();
                    break;
                }
            }

            if (id != null) {
                return DataResult.success(id);
            } else {
                return DataResult.error(() -> "Unknown registry element in " + key + ":" + T);
            }
        });
    }

    public static Identifier sectionOf(final Item item) {
        return ITEM_TO_SECTION.get(BuiltInRegistries.ITEM.getKey(item));
    }

    @Override
    protected <R, T extends R> void accept(final ResourceKey<? extends Registry<R>> registry, final RegistryEntry<R, T> entry, final Supplier<T> factory) {
        super.accept(registry, entry, factory);

        if (registry.equals(Registries.ITEM)) {
            TAB_ITEMS.add(() -> (Item) entry.get());
            ITEM_TO_SECTION.put(entry.getId(), this.currentSection);
        }
    }

    public void addExtraItem(final Identifier item) {
        TAB_ITEMS.add(() -> BuiltInRegistries.ITEM.getValue(item));
        ITEM_TO_SECTION.put(item, this.currentSection);
    }

    public <T extends NavigationTarget> RegistryEntry<NavigationTarget, T> navTarget(final String name, final Supplier<T> navTableItem, Supplier<ItemLike> itemSupplier) {
        RegistryEntry<NavigationTarget, T> entry = this.simple(name, SimRegistries.Keys.NAVIGATION_TARGET, navTableItem);
        NAVIGATION_TARGET_ITEMS.put(entry.getId(), itemSupplier);
        return entry;
    }

    public <T extends NavigationTarget> RegistryEntry<NavigationTarget, T> navTarget(final String name, final Supplier<T> navTableItem, ItemLike item) {
        return navTarget(name, navTableItem, () -> item);
    }

    public <T extends BlockPropertiesTooltip.Entry> RegistryEntry<BlockPropertiesTooltip.Entry, T>
            propertyTooltip(final String name, final Supplier<T> tooltipFunction) {
        return this.simple(name, SimRegistries.Keys.PROPERTY_TOOLTIP, tooltipFunction);
    }

    public static void onAddDefaultComponents(BiConsumer<ItemLike, Consumer<DataComponentPatch.Builder>> modify) {
        for (Map.Entry<Identifier, Supplier<ItemLike>> entry : NAVIGATION_TARGET_ITEMS.entrySet()) {
            NavigationTarget target = SimRegistries.NAVIGATION_TARGET.getValue(entry.getKey());
            ItemLike item = entry.getValue().get();
            modify.accept(item, builder -> builder
                    .set(SimDataComponents.TARGET, target));
        }
    }
}
