package fr.atraxterra.copycats.registry;

import fr.atraxterra.copycats.Copycats;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CopycatTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Copycats.ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.copycats"))
            .icon(() -> new ItemStack(CopycatBlocks.STAIRS.get()))
            .displayItems((parameters, output) -> CopycatBlocks.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
            .build());
}
