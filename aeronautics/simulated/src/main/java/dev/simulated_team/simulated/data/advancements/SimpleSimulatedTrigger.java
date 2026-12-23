package dev.simulated_team.simulated.data.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.ValidationContextSource;

import java.util.List;
import java.util.Map;

/**
 * A criterion without conditions, which the code triggers
 */
public record SimpleSimulatedTrigger(Identifier id) implements CriterionTrigger<SimpleSimulatedTrigger.Instance> {

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(final ServerPlayer player) {
        final PlayerAdvancements advancements = player.getAdvancements();
        final var listeners = advancements.getTriggerMapForType(this);

        if (listeners != null) {
            /* awarding removes the listener from the map */
            List.copyOf(listeners.keySet()).forEach(key -> advancements.award(key.advancement(), key.criterion()));
        }
    }

    public static final class Instance implements CriterionTriggerInstance {
        public static final Codec<Instance> CODEC = MapCodec.unitCodec(new Instance());

        @Override
        public void validate(final ValidationContextSource validator) {
        }
    }
}
