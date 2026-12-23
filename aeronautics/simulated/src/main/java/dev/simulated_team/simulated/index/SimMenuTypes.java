package dev.simulated_team.simulated.index;

import java.util.function.Supplier;
import dev.simulated_team.simulated.registrate.core.MenuBuilder.ForgeMenuFactory;
import dev.simulated_team.simulated.registrate.core.MenuBuilder.ScreenFactory;
import dev.simulated_team.simulated.registrate.core.MenuEntry;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.screen.LinkedTypewriterMenuCommon;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.screen.LinkedTypewriterScreen;
import dev.simulated_team.simulated.service.SimMenuService;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class SimMenuTypes {

    public static final MenuEntry<LinkedTypewriterMenuCommon> LINKED_TYPEWRITER =
            register("linked_typewriter", SimMenuService.INSTANCE::getLoaderLinkedTypewriter, () -> LinkedTypewriterScreen::new);

    private static <C extends AbstractContainerMenu, S extends Screen & MenuAccess<C>> MenuEntry<C> register(
            final String name, final ForgeMenuFactory<C> factory, final Supplier<ScreenFactory<C, S>> screenFactory) {

        return Simulated.getRegistrate()
                .menu(name, factory, screenFactory)
                .register();
    }
    
    public static void register() {}
}
