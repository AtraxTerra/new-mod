package dev.eriksonn.aeronautics.neoforge.client;

import com.zurrtum.create.client.infrastructure.config.AllConfigs;
import dev.eriksonn.aeronautics.util.AeroColors;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

/**
 * The fog in levitite blend
 */
public class LevititeBlendClientExtensions implements IClientFluidTypeExtensions {

    /**
     * In blocks, before the setting for thick fluids of Create
     */
    private static final float FOG_DISTANCE = 96.0f / 32.0f;

    @Override
    public void modifyFogColor(final Camera camera, final float partialTick, final ClientLevel level, final int renderDistance, final float darkenWorldAmount, final Vector4f fluidFogColor) {
        final int color = AeroColors.LEVIBLEND_THE_FOG_IS_COMING;
        fluidFogColor.set(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), 1.0f);
    }

    @Override
    public void modifyFogRender(final Camera camera, @Nullable final FogEnvironment environment, final float renderDistance, final float partialTick, final FogData fogData) {
        fogData.environmentalStart = -8.0f;
        fogData.environmentalEnd = FOG_DISTANCE * AllConfigs.client().chocolateTransparencyMultiplier.getF();
        fogData.skyEnd = fogData.environmentalEnd;
        fogData.cloudEnd = fogData.environmentalEnd;
    }
}
