package com.hlysine.create_connected.compat;

import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;

import java.util.function.Supplier;

/**
 * The mods this one adapts to when they are present.
 */
public enum Mods {
    JEI("jei"),
    STEAM_N_RAILS("railways"),
    SIMULATED("simulated"),
    SABLE("sable");

    private final String id;

    Mods(String id) {
        this.id = id;
    }

    /**
     * @return the mod id
     */
    public String id() {
        return id;
    }

    public Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(id, path);
    }

    /**
     * @return a boolean of whether the mod is loaded or not based on mod id
     */
    public boolean isLoaded() {
        return ModList.get().isLoaded(id);
    }

    /**
     * Simple hook to execute code if a mod is installed
     *
     * @param toExecute will be executed only if the mod is loaded
     */
    public void executeIfInstalled(Supplier<Runnable> toExecute) {
        if (isLoaded())
            toExecute.get().run();
    }
}
