package dev.ryanhcode.sable.neoforge.mixin.compatibility.crankshaft;

import dev.engine_room.flywheel.impl.visualization.VisualManagerImpl;
import dev.engine_room.flywheel.impl.visualization.VisualizationManagerImpl;
import dev.ryanhcode.sable.neoforge.mixinterface.compatibility.crankshaft.ShaderLightVisualStorageExtension;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sub-levels can be there before the chunks around them, whose light was then read as none. Sections without blocks
 * get no light update afterwards, so ask for one.
 */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    @Shadow
    private ClientLevel level;

    @Inject(method = "enableChunkLight", at = @At("TAIL"))
    private void sable$updateSubLevelLight(final LevelChunk chunk, final int chunkX, final int chunkZ, final CallbackInfo ci) {
        final VisualizationManagerImpl manager = VisualizationManagerImpl.get(this.level);

        if (manager == null) {
            return;
        }

        ((ShaderLightVisualStorageExtension) ((VisualManagerImpl<?, ?>) manager.blockEntities()).getStorage().shaderLightVisuals())
                .sable$getSubLevelSections().forEach(section -> {
                    // the light of a section is read together with the borders of its neighbours
                    if (Math.abs(SectionPos.x(section) - chunkX) <= 1 && Math.abs(SectionPos.z(section) - chunkZ) <= 1) {
                        manager.onLightUpdate(SectionPos.of(section), LightLayer.SKY);
                    }
                });
    }
}
