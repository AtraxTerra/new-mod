package dev.eriksonn.aeronautics.neoforge.events;

import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.AeronauticsClient;
import dev.eriksonn.aeronautics.client.render.AeroRenderPipelines;
import dev.eriksonn.aeronautics.events.AeronauticsClientEvents;
import dev.eriksonn.aeronautics.neoforge.client.LevititeBlendClientExtensions;
import dev.eriksonn.aeronautics.neoforge.index.AeroFluidsNeoForge;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;

@EventBusSubscriber(modid = Aeronautics.MOD_ID, value = Dist.CLIENT)
public class AeroNeoForgeClientEvents {

    @SubscribeEvent
    public static void preClientTick(final ClientTickEvent.Pre event) {
        AeronauticsClientEvents.clientLevelTick(false);
    }

    @SubscribeEvent
    public static void postClientTick(final ClientTickEvent.Post event) {
        AeronauticsClientEvents.clientLevelTick(true);
    }

    @SubscribeEvent
    public static void afterOpaqueBlocks(final RenderLevelStageEvent.AfterOpaqueBlocks event) {
        AeronauticsClientEvents.afterOpaqueBlocks(event.getRenderableSections(), event.getLevelRenderState().cameraRenderState.pos, event.getModelViewMatrix());
    }

    @SubscribeEvent
    public static void afterWeather(final RenderLevelStageEvent.AfterWeather event) {
        AeronauticsClientEvents.afterWeather();
    }

    @EventBusSubscriber(modid = Aeronautics.MOD_ID, value = Dist.CLIENT)
    public static class ModBusEvents {

        @SubscribeEvent
        public static void clientSetup(final FMLClientSetupEvent event) {
            event.enqueueWork(AeronauticsClient::setup);
        }

        @SubscribeEvent
        public static void registerPipelines(final RegisterRenderPipelinesEvent event) {
            AeroRenderPipelines.register(event);
        }

        @SubscribeEvent
        public static void registerClientExtensions(final RegisterClientExtensionsEvent event) {
            event.registerFluidType(new LevititeBlendClientExtensions(), AeroFluidsNeoForge.LEVITITE_BLEND_TYPE.get());
        }

        @SubscribeEvent
        public static void registerFluidModels(final RegisterFluidModelsEvent event) {
            event.register(new FluidModel.Unbaked(
                    new Material(Aeronautics.path("fluid/levitite_blend_still")),
                    new Material(Aeronautics.path("fluid/levitite_blend_flow")),
                    null, (FluidTintSource) null), AeroFluidsNeoForge.LEVITITE_BLEND, AeroFluidsNeoForge.FLOWING_LEVITITE_BLEND);
        }
    }
}
