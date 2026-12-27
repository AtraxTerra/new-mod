package com.hlysine.create_connected.mixin.featuretoggle;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CreativeModeTabs.class)
public interface CreativeModeTabsAccessor {
    @Invoker("buildAllTabContents")
    static void callBuildAllTabContents(CreativeModeTab.ItemDisplayParameters parameters) {
        throw new AssertionError();
    }

    @Accessor("CACHED_PARAMETERS")
    static CreativeModeTab.@Nullable ItemDisplayParameters getCACHED_PARAMETERS() {
        throw new AssertionError();
    }
}
