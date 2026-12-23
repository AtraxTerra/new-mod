package dev.simulated_team.simulated.registrate.core;

import com.google.common.base.Suppliers;
import com.zurrtum.create.client.flywheel.lib.visualization.SimpleEntityVisualizer;
import com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import dev.simulated_team.simulated.client.behaviour.BlockEntityAudioBehaviour;
import dev.simulated_team.simulated.client.behaviour.BlockEntityTooltipBehaviour;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import java.util.function.Supplier;

final class RegistrateClient {

    static void init(final Registrate registrate, final IEventBus modBus) {
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            registrate.blockEntities.forEach(builder -> registerRenderer(event, builder));
            registrate.entities.forEach(builder -> registerRenderer(event, builder));
        });
        modBus.addListener(RegisterMenuScreensEvent.class, event -> registrate.menus.forEach(builder -> registerScreen(event, builder)));
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() -> {
            registrate.blockEntities.forEach(RegistrateClient::registerVisual);
            registrate.entities.forEach(RegistrateClient::registerVisual);
            registrate.blockEntities.forEach(RegistrateClient::registerBehaviours);

            if (registrate.tooltipModifierFactory != null) {
                /* the factories read the components of the item, which are only known once in a world */
                registrate.getAll(Registries.ITEM).forEach(item -> {
                    final Supplier<TooltipModifier> modifier = Suppliers.memoize(() -> registrate.tooltipModifierFactory.apply(item.get()));
                    TooltipModifier.REGISTRY.register(item.get(), (tooltip, player) -> modifier.get().modify(tooltip, player));
                });
            }
        }));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends BlockEntity> void registerRenderer(final EntityRenderersEvent.RegisterRenderers event, final BlockEntityBuilder<T, ?> builder) {
        if (builder.renderer != null) {
            final BlockEntityBuilder.RendererFactory factory = (BlockEntityBuilder.RendererFactory) builder.renderer.get();
            event.registerBlockEntityRenderer(builder.getEntry(), (BlockEntityRendererProvider) factory::create);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> void registerRenderer(final EntityRenderersEvent.RegisterRenderers event, final EntityBuilder<T, ?> builder) {
        if (builder.renderer != null) {
            final EntityBuilder.RendererFactory<T> factory = (EntityBuilder.RendererFactory<T>) builder.renderer.get();
            event.registerEntityRenderer(builder.getEntry(), factory::create);
        }
    }

    private static <T extends AbstractContainerMenu, S extends Screen & MenuAccess<T>> void registerScreen(final RegisterMenuScreensEvent event, final MenuBuilder<T, S, ?> builder) {
        final MenuBuilder.ScreenFactory<T, S> factory = builder.screen.get();
        event.register(builder.getEntry(), factory::create);
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void registerVisual(final BlockEntityBuilder<T, ?> builder) {
        if (builder.visual != null) {
            SimpleBlockEntityVisualizer.builder(builder.getEntry())
                    .factory((SimpleBlockEntityVisualizer.Factory<T>) builder.visual.get())
                    .skipVanillaRender(blockEntity -> !builder.renderNormally.test(blockEntity))
                    .apply();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> void registerVisual(final EntityBuilder<T, ?> builder) {
        if (builder.visual != null) {
            SimpleEntityVisualizer.builder(builder.getEntry())
                    .factory((SimpleEntityVisualizer.Factory<T>) builder.visual.get())
                    .skipVanillaRender(entity -> false)
                    .apply();
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerBehaviours(final BlockEntityBuilder<?, ?> builder) {
        final BlockEntityType<SmartBlockEntity> type = (BlockEntityType<SmartBlockEntity>) builder.getEntry();
        BlockEntityBehaviour.addClient(type, BlockEntityTooltipBehaviour::new);
        BlockEntityBehaviour.addClient(type, BlockEntityAudioBehaviour::new);
    }
}
