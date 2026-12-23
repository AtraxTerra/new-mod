package dev.simulated_team.simulated.neoforge.events;

import net.minecraft.world.InteractionHand;
import org.joml.Matrix4f;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.model.HumanoidModel;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import dev.simulated_team.simulated.content.items.plunger_launcher.PlungerLauncherItemRenderer;
import dev.simulated_team.simulated.content.physics_staff.PhysicsStaffItemRenderer;
import dev.simulated_team.simulated.client.render.HeldItemModel;
import dev.simulated_team.simulated.client.render.GuiGeometryRenderer;
import dev.simulated_team.simulated.client.render.GuiGeometryRenderState;
import dev.simulated_team.simulated.index.SimRenderTypes;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import dev.simulated_team.simulated.SimulatedClient;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterItemBindHandler;
import dev.simulated_team.simulated.events.SimulatedCommonClientEvents;
import dev.simulated_team.simulated.index.SimClickInteractions;
import dev.simulated_team.simulated.index.SimItems;
import dev.simulated_team.simulated.index.SimKeys;
import dev.simulated_team.simulated.neoforge.service.SimpleResourceManagerRegistryService;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = Simulated.MOD_ID, value = Dist.CLIENT)
public class SimNeoForgeClientEvents {

	@SubscribeEvent
	public static void preClientTick(final ClientTickEvent.Pre event) {
		SimulatedCommonClientEvents.preClientTick(Minecraft.getInstance());
	}

	@SubscribeEvent
	public static void postClientTick(final ClientTickEvent.Post event) {
		SimulatedCommonClientEvents.postClientTick(Minecraft.getInstance());
	}

	@SubscribeEvent
	public static void postRenderGui(final RenderGuiEvent.Post event) {
		SimulatedCommonClientEvents.renderOverlays(event.getGuiGraphics(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
	}

	@SubscribeEvent
	public static void submitLevelGeometry(final SubmitCustomGeometryEvent event) {
		SimulatedCommonClientEvents.onSubmitLevelGeometry(event.getPoseStack(), event.getSubmitNodeCollector(), event.getLevelRenderState().cameraRenderState.pos);
	}

	@SubscribeEvent
	public static void afterLevel(final RenderLevelStageEvent.AfterLevel event) {
		SimulatedCommonClientEvents.afterLevelRendered(event.getLevelRenderState().cameraRenderState.pos, new Matrix4f(event.getModelViewMatrix()));
	}

	@SubscribeEvent
	public static void renderHand(final RenderHandEvent event) {
		final Minecraft minecraft = Minecraft.getInstance();
		final boolean drawn = SimulatedClient.PLUNGER_LAUNCHER_RENDER_HANDLER.onRenderPlayerHand(event.getItemStack(), minecraft, minecraft.getEntityRenderDispatcher(),
				minecraft.gameRenderer.itemInHandRenderer, event.getPoseStack(), event.getSubmitNodeCollector(), event.getPackedLight(), event.getPartialTick(), event.getHand(), event.getEquipProgress(), event.getSwingProgress());

		if (drawn) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void keyInput(final InputEvent.Key event) {
		SimulatedCommonClientEvents.onAfterKeyPress(event.getKey(), event.getScanCode(), event.getAction(), event.getModifiers());
	}

	@SubscribeEvent
	public static void postMouseButtonInput(final InputEvent.MouseButton.Post event) {
		SimulatedCommonClientEvents.onAfterMouseInput(event.getButton(), event.getModifiers(), event.getAction());
	}

	@SubscribeEvent
	public static void playerInteractRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
		if (event.getEntity().isLocalPlayer()) {
			final InteractionResult res = SimulatedCommonClientEvents.onRightClickBlock(event.getEntity(), event.getHand(), event.getPos(), event.getHitVec());

			if (res != null) {
				event.setCancellationResult(res);
				event.setCanceled(true);
				return;
			}
		}

		if (event.getItemStack().is(SimItems.HONEY_GLUE.get())) {
			event.setUseBlock(TriState.FALSE);
			if (event.getLevel().isClientSide()) {
				SimClickInteractions.HONEY_GLUE_MANAGER.selectPos(event.getPos(), event.getEntity(), event.getItemStack());
			}
			event.setCancellationResult(InteractionResult.SUCCESS);
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void itemTooltip(final ItemTooltipEvent event) {
		SimulatedCommonClientEvents.appendTooltip(event.getItemStack(), event.getFlags(), event.getEntity(), event.getToolTip());
	}

	@EventBusSubscriber(modid = Simulated.MOD_ID, value = Dist.CLIENT)
	public static class ModBusEvents {

		@SubscribeEvent
		public static void setup(final FMLClientSetupEvent event) {
			event.enqueueWork(SimulatedClient::setup);
		}

		@SubscribeEvent
		public static void registerPipelines(final RegisterRenderPipelinesEvent event) {
			SimRenderTypes.registerPipelines(event);
		}

		@SubscribeEvent
		public static void registerPictureRenderers(final RegisterPictureInPictureRenderersEvent event) {
			event.register(GuiGeometryRenderState.class, GuiGeometryRenderer::new);
		}

		@SubscribeEvent
		public static void registerItemModels(final RegisterItemModelsEvent event) {
			event.register(Simulated.path("physics_staff"), HeldItemModel.codec(Simulated.path("item/creative_physics_staff/item"), PhysicsStaffItemRenderer::render));
			event.register(Simulated.path("plunger_launcher"), HeldItemModel.codec(Simulated.path("item/plunger_launcher/item"), PlungerLauncherItemRenderer::render));
		}

		@SubscribeEvent
		public static void registerExtensions(final RegisterClientExtensionsEvent event) {
			event.registerItem(new IClientItemExtensions() {
				@Override
				public HumanoidModel.ArmPose getArmPose(final LivingEntity entity, final InteractionHand hand, final ItemStack stack) {
					return HumanoidModel.ArmPose.CROSSBOW_HOLD;
				}
			}, SimItems.PLUNGER_LAUNCHER.get());
		}

		@SubscribeEvent
		public static void registerKeyMappings(final RegisterKeyMappingsEvent event) {
			SimKeys.registerTo(event::register);
		}

		@SubscribeEvent
		public static void registerGuiLayers(final RegisterGuiLayersEvent event) {
			event.registerAbove(VanillaGuiLayers.HOTBAR, Simulated.path("linked_typewriter_binding"), LinkedTypewriterItemBindHandler.OVERLAY);
		}

		@SubscribeEvent
		public static void addReloadListener(final AddClientReloadListenersEvent event) {
			SimpleResourceManagerRegistryService.LISTENERS.forEach(event::addListener);
		}
	}
}
