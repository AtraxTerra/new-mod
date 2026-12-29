// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.client;

import com.google.common.reflect.TypeToken;
import com.jesz.createdieselgenerators.CDGItems;
import com.jesz.createdieselgenerators.CDGPartialModels;
import com.jesz.createdieselgenerators.CreateDieselGenerators;
import com.jesz.createdieselgenerators.mixin_interfaces.IEntity;
import com.zurrtum.create.client.content.equipment.hats.HatState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** What the client side takes from NeoForge itself: the settings screen, and two looks of the one who sprays. */
@Mod(value = CreateDieselGenerators.ID, dist = Dist.CLIENT)
public final class CreateDieselGeneratorsNeoForgeClient {
    /** A sprayer is held like a loaded crossbow, except while the arm swings. */
    private static final IClientItemExtensions SPRAYER = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity holder, InteractionHand hand, ItemStack stack) {
            return holder.swinging ? null : HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }
    };

    public CreateDieselGeneratorsNeoForgeClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(CreateDieselGeneratorsNeoForgeClient::registerItemExtensions);
        modBus.addListener(CreateDieselGeneratorsNeoForgeClient::registerRenderStates);
    }

    private static void registerItemExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(SPRAYER, CDGItems.CHEMICAL_SPRAYER.get(), CDGItems.CHEMICAL_SPRAYER_LIGHTER.get());
    }

    /** Create puts its hats on the conductors and on the stock keepers: the same layer draws the one of whoever works a turret. */
    private static void registerRenderStates(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {
        }, (entity, state) -> {
            if (((IEntity) entity).getTurretPos() == null || !(state instanceof HatState hat))
                return;
            hat.create$updateHatInfo(entity);
            hat.create$setHat(CDGPartialModels.TURRET_OPERATOR_HAT);
        });
    }
}
