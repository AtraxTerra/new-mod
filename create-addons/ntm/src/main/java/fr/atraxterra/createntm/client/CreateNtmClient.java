package fr.atraxterra.createntm.client;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.AllBlockEntityRenders;
import com.zurrtum.create.client.AllDisplaySourceRenders;
import com.zurrtum.create.client.AllItemTooltips;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.kinetics.base.OrientedRotatingVisual;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.KineticScrollValueBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import fr.atraxterra.createntm.CreateNtm;
import fr.atraxterra.createntm.NtmRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CreateNtm.ID, dist = Dist.CLIENT)
public final class CreateNtmClient {
    public CreateNtmClient(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        // the game is being built, Create is ready and no resource is loaded yet
        bus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            AllBlockEntityRenders.visual(NtmRegistry.ELECTRIC_MOTOR_ENTITY.get(), FrontShaftRenderer::new, OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF));
            AllBlockEntityRenders.visual(NtmRegistry.ALTERNATOR_ENTITY.get(), FrontShaftRenderer::new, OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF));
            BlockEntityBehaviour.addClient(NtmRegistry.ELECTRIC_MOTOR_ENTITY.get(), MotorTooltip::new);
            BlockEntityBehaviour.addClient(NtmRegistry.ELECTRIC_MOTOR_ENTITY.get(), motor -> new KineticScrollValueBehaviour(
                CreateLang.translateDirect("kinetics.creative_motor.rotation_speed"), motor, new MotorValueBox()));
            BlockEntityBehaviour.addClient(NtmRegistry.ALTERNATOR_ENTITY.get(), AlternatorTooltip::new);
        });
        bus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() -> {
            AllItemTooltips.register(NtmRegistry.ELECTRIC_MOTOR_ITEM.get());
            AllItemTooltips.register(NtmRegistry.ALTERNATOR_ITEM.get());
            AllDisplaySourceRenders.register(NtmRegistry.READINGS.get(), ReadingsDisplaySourceRender::new);
        }));
        if (ModList.get().isLoaded("crankshaft")) {
            // once NTM has registered its own visuals
            bus.addListener(FMLLoadCompleteEvent.class, event -> event.enqueueWork(() -> AddonBombers.register()));
        }
    }
}
