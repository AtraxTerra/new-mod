package dev.simulated_team.simulated.neoforge.service;

import net.minecraft.resources.Identifier;
import java.util.LinkedHashMap;
import java.util.Map;
import dev.simulated_team.simulated.api.SimpleResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;


public class SimpleResourceManagerRegistryService implements SimpleResourceManager.Registry {
	public static final Map<Identifier, PreparableReloadListener> LISTENERS = new LinkedHashMap<>();

	@Override
	public void registerListener(final Identifier id, final PreparableReloadListener listener) {
		LISTENERS.put(id, listener);
	}
}
