package dev.simulated_team.simulated.registrate.core;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class MenuBuilder<T extends AbstractContainerMenu, S extends Screen & MenuAccess<T>, P> extends Builder<MenuType<?>, MenuType<T>, P, MenuBuilder<T, S, P>> {

    @FunctionalInterface
    public interface ForgeMenuFactory<T extends AbstractContainerMenu> {
        T create(MenuType<T> type, int windowId, Inventory inventory, @Nullable RegistryFriendlyByteBuf buffer);
    }

    @FunctionalInterface
    public interface ScreenFactory<M extends AbstractContainerMenu, T extends Screen & MenuAccess<M>> {
        T create(M menu, Inventory inventory, Component title);
    }

    private final ForgeMenuFactory<T> factory;
    final Supplier<ScreenFactory<T, S>> screen;

    public MenuBuilder(final Registrate owner, final P parent, final String name, final ForgeMenuFactory<T> factory, final Supplier<ScreenFactory<T, S>> screen) {
        super(owner, parent, name, Registries.MENU, MenuEntry::new);
        this.factory = factory;
        this.screen = screen;
    }

    @Override
    protected MenuType<T> create() {
        return IMenuTypeExtension.create((windowId, inventory, buffer) -> this.factory.create(this.getEntry(), windowId, inventory, buffer));
    }

    @Override
    public MenuEntry<T> register() {
        this.owner.menus.add(this);
        return (MenuEntry<T>) super.register();
    }
}
