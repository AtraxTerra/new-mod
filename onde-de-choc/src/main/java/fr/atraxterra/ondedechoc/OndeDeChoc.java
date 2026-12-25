package fr.atraxterra.ondedechoc;

import com.mojang.logging.LogUtils;
import fr.atraxterra.ondedechoc.client.PreviewCommand;
import fr.atraxterra.ondedechoc.client.Shake;
import fr.atraxterra.ondedechoc.client.Glare;
import fr.atraxterra.ondedechoc.compat.Flywheel;
import fr.atraxterra.ondedechoc.compat.Horizons;
import fr.atraxterra.ondedechoc.compat.Ntm;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.render.Film;
import fr.atraxterra.ondedechoc.render.Pipelines;
import fr.atraxterra.ondedechoc.render.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.slf4j.Logger;

/**
 * Onde de Choc : un addon de NTM NEXT qui refait les effets de ses explosions. Tout se
 * passe chez le joueur ; les degats, le terrain et les messages du serveur restent ceux de NTM.
 */
@Mod(value = OndeDeChoc.ID, dist = Dist.CLIENT)
public final class OndeDeChoc {

    public static final String ID = "ondedechoc";
    public static final Logger LOG = LogUtils.getLogger();

    public OndeDeChoc(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, Settings.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        bus.addListener(Pipelines::register);
        bus.addListener(Glare::register);

        NeoForge.EVENT_BUS.addListener(OndeDeChoc::tick);
        // en dernier : Distant Horizons estompe le bord du monde a ce meme moment, et effacerait la fumee
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Renderer::draw);
        NeoForge.EVENT_BUS.addListener(Shake::camera);
        NeoForge.EVENT_BUS.addListener(PreviewCommand::register);
        NeoForge.EVENT_BUS.addListener(OndeDeChoc::entity);
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(Ntm::register));
        if (ModList.get().isLoaded("distanthorizons")) {
            Horizons.register();
        }
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    private static void entity(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            if (ModList.get().isLoaded("crankshaft")) {
                Flywheel.wrap();
            }
            Ntm.arrives(event.getEntity());
        }
    }

    private static void tick(ClientTickEvent.Pre event) {
        Minecraft game = Minecraft.getInstance();
        if (game.level == null || Renderer.broken()) {
            Engine.clear();
            Film.closeAll();
            return;
        }
        Film.openAll();
        if (!game.isPaused() && game.level.tickRateManager().runsNormally()) {
            Ntm.tick(game.level);
            Engine.tick(game.level);
            Shake.tick();
        }
    }
}
