package foundry.veil.forge.platform;

import foundry.veil.platform.VeilPlatform;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class NeoForgeVeilPlatform implements VeilPlatform {

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.NEOFORGE;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.getCurrent().isProduction();
    }

    @Override
    public boolean canAttachRenderdoc() {
        return false;
    }

    @Override
    public boolean hasErrors() {
        return ModLoader.hasErrors();
    }

    @Override
    public boolean hasChannel(PacketListener listener, CustomPacketPayload.Type<?> type) {
        return listener instanceof ICommonPacketListener impl && impl.hasChannel(type);
    }
}
