package dev.simulated_team.simulated.data.advancements;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.LinkedList;
import java.util.List;

public class SimAdvancementTriggers {
    private static final List<SimpleSimulatedTrigger> TRIGGERS = new LinkedList<>();

    public static SimpleSimulatedTrigger addSimple(final String modid, final String id) {
        final SimpleSimulatedTrigger trigger = new SimpleSimulatedTrigger(Identifier.fromNamespaceAndPath(modid, id));
        TRIGGERS.add(trigger);
        return trigger;
    }

    /**
     * Registers the triggers which were added for the mod
     */
    public static void register(final String modid) {
        TRIGGERS.stream()
                .filter(trigger -> trigger.id().getNamespace().equals(modid))
                .forEach(trigger -> Registry.register(BuiltInRegistries.TRIGGER_TYPES, trigger.id(), trigger));
    }
}
