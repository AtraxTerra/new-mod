package dev.simulated_team.simulated.registrate.core;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Consumer;

public class MenuEntry<T extends AbstractContainerMenu> extends RegistryEntry<MenuType<?>, MenuType<T>> {

    public MenuEntry(final ResourceKey<MenuType<?>> key) {
        super(key);
    }

    public T create(final int windowId, final net.minecraft.world.entity.player.Inventory inventory) {
        return this.get().create(windowId, inventory);
    }

    public void open(final ServerPlayer player, final MenuProvider provider, final Consumer<RegistryFriendlyByteBuf> data) {
        player.openMenu(provider, data);
    }
}
