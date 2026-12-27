package com.hlysine.create_connected.config;

import com.hlysine.create_connected.CreateConnected;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = CreateConnected.MODID)
public class CCommon extends SyncConfigBase {

    @Override
    public @NotNull String getName() {
        return "common";
    }

    public final CFeatures toggle = nested(0, CFeatures::new, Comments.toggle);

    public final CFeatureCategories categories = nested(0, CFeatureCategories::new, Comments.categories);

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        CCConfigs.common().registerAsSyncRoot(event, "2.0.0");
    }

    @SubscribeEvent
    public static void register(final RegisterConfigurationTasksEvent event) {
        event.register(new CommonSyncConfigTask(event.getListener()));
    }

    private static class Comments {
        static String toggle = "Enable/disable features. Values on server override clients";
        static String categories = "Enable/disable categories of features. Disabling a category hides all related features. Values on server override clients";
    }

    public static class CommonSyncConfigTask extends SyncConfigTask {
        public CommonSyncConfigTask(ServerConfigurationPacketListener listener) {
            super(listener);
        }

        @Override
        protected SyncConfigBase getSyncConfig() {
            return CCConfigs.common();
        }
    }
}
