package dev.ryanhcode.sable.neoforge;

import org.spongepowered.asm.mixin.MixinEnvironment;
import java.util.List;
import java.util.ArrayList;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RegisterDebugRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.Level;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderPipelines;
import dev.ryanhcode.sable.compatibility.iris.SableIris;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderDispatcher;
import dev.ryanhcode.sable.debug.SubLevelDebugRenderer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.ClientSubLevelContainer;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.SableClient;
import dev.ryanhcode.sable.SableClientConfig;
import dev.ryanhcode.sable.physics.config.FloatingBlockMaterialDataHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Sable.MOD_ID, dist = Dist.CLIENT)
public final class SableNeoForgeClient {

    public SableNeoForgeClient(final ModContainer modContainer, final IEventBus modBus) {
        if (Boolean.getBoolean("sable.mixinAudit")) {
            // applies every mixin now, to find all the broken ones in one run
            MixinEnvironment.getCurrentEnvironment().audit();
        }

        final IEventBus neoBus = NeoForge.EVENT_BUS;

        SableClient.init();
        SableIris.init();

        modContainer.registerConfig(ModConfig.Type.CLIENT, SableClientConfig.SPEC);
        modBus.<ModConfigEvent.Loading>addListener(event -> SableClientConfig.onUpdate(false));
        modBus.<ModConfigEvent.Reloading>addListener(event -> SableClientConfig.onUpdate(true));
        neoBus.<ClientPlayerNetworkEvent.LoggingOut>addListener(event -> {
            if (event.getPlayer() != null) { // LoggingOut may fire when logging in
                FloatingBlockMaterialDataHandler.clearMaterials();
            }
            SubLevelRenderDispatcher.get().clear();
        });
        modBus.addListener(SubLevelRenderPipelines::register);
        modBus.<RegisterDebugRenderersEvent>addListener(event -> {
            event.register(new SubLevelDebugRenderer());
            event.register(SableClient.GIZMO_HANDLER);
        });
        modBus.<RegisterDebugEntriesEvent>addListener(event -> event.register(Sable.sablePath("sub_levels"), SableNeoForgeClient::displayDebugInfo));

        neoBus.<ExtractLevelRenderStateEvent>addListener(event -> SubLevelRenderDispatcher.get().extract(
                event.getLevel(), event.getCamera(), event.getFrustum(), event.getRenderState(), event.getDeltaTracker().getGameTimeDeltaPartialTick(false)));
        neoBus.<RenderLevelStageEvent.AfterOpaqueBlocks>addListener(event -> SubLevelRenderDispatcher.get().renderLevel(ChunkSectionLayerGroup.OPAQUE, event.getModelViewMatrix()));
        neoBus.<RenderLevelStageEvent.AfterTranslucentBlocks>addListener(event -> SubLevelRenderDispatcher.get().renderLevel(ChunkSectionLayerGroup.TRANSLUCENT, event.getModelViewMatrix()));
    }

    private static void displayDebugInfo(final DebugScreenDisplayer displayer, final @Nullable Level level, final @Nullable LevelChunk clientChunk, final @Nullable LevelChunk serverChunk) {
        final ClientLevel clientLevel = Minecraft.getInstance().level;

        if (clientLevel == null) {
            return;
        }

        final List<String> lines = new ArrayList<>();
        lines.add(ChatFormatting.UNDERLINE + "Sable");

        if (SubLevelContainer.getContainer(clientLevel) instanceof final ClientSubLevelContainer container) {
            container.addDebugInfo(lines::add);
        }
        SubLevelRenderDispatcher.get().addDebugInfo(lines::add);
        displayer.addToGroup(Sable.sablePath("sub_levels"), lines);
    }
}
