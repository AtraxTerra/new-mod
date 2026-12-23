package dev.simulated_team.simulated.index.neoforge;

import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.data.neoforge.PortableEngineDyeingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SimNeoForgeRecipeTypes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Simulated.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PortableEngineDyeingRecipe>> PORTABLE_ENGINE_DYEING =
            SERIALIZERS.register("portable_engine_dyeing", () -> PortableEngineDyeingRecipe.SERIALIZER);

    public static void register(final IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }
}
