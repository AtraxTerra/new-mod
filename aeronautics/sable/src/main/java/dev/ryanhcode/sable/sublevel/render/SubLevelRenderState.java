package dev.ryanhcode.sable.sublevel.render;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.world.level.CardinalLighting;
import org.joml.Matrix4f;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * What the renderer needs to draw a sub-level for one frame.
 *
 * @param transform     transforms coordinates relative to the origin to camera-relative coordinates
 * @param originX       a block near the rotation point, to keep the coordinates small
 * @param faces         the brightness of the faces of a block, by direction in the world
 * @param skyLightScale how much of its own sky light the sub-level gets, from 0 to 1
 * @param disableFog    if the sub-level is drawn without fog
 * @param sections      the visible sections, from near to far
 */
public record SubLevelRenderState(
        Matrix4f transform,
        int originX, int originY, int originZ,
        CardinalLighting faces,
        float skyLightScale,
        boolean disableFog,
        List<SubLevelSection> sections
) implements DynamicUniformStorage.DynamicUniform {

    static final int UBO_SIZE = new Std140SizeCalculator().putMat4f().putVec4().putVec4().putVec4().get();

    @Override
    public void write(final ByteBuffer buffer) {
        Std140Builder.intoBuffer(buffer)
                .putMat4f(this.transform)
                .putVec4(this.faces.west(), this.faces.down(), this.faces.north(), 0.0f)
                .putVec4(this.faces.east(), this.faces.up(), this.faces.south(), 0.0f)
                .putVec4(this.skyLightScale, this.disableFog ? 1.0f : 0.0f, 0.0f, 0.0f);
    }
}
