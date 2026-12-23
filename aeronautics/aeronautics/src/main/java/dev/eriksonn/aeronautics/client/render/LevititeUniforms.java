package dev.eriksonn.aeronautics.client.render;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.world.level.CardinalLighting;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.nio.ByteBuffer;

/**
 * The uniforms of one layer of a section, see {@code include/levitite.glsl}
 *
 * @param view          rotates to the view
 * @param section       the pose of the section
 * @param motion        how it moves, or null outside of sub-levels
 * @param sectionOffset from the origin of the pose to the section
 * @param localOffset   from the origin of the noise to the section
 * @param layer         0 on the blocks, 1 and -1 for the ghosts
 */
record LevititeUniforms(
        Matrix4fc view,
        Pose pose,
        LevititeMotion.Frame motion,
        Vector3fc sectionOffset,
        Vector3fc localOffset,
        float time,
        int layer,
        boolean zeroToOneDepth
) implements DynamicUniformStorage.DynamicUniform {

    static final int SIZE = new Std140SizeCalculator()
            .putMat4f().putMat4f().putMat4f().putMat4f()
            .putVec4().putVec4().putVec4().putVec4().putVec4().putVec4().putVec4().putVec4()
            .get();

    /**
     * @param transform relative to the camera
     * @param position  in the level
     */
    record Pose(Matrix4f transform, Vector3f position, CardinalLighting faces, float skyLightScale, boolean disableFog) {
    }

    LevititeUniforms withLayer(final int layer) {
        return new LevititeUniforms(this.view, this.pose, this.motion, this.sectionOffset, this.localOffset, this.time, layer, this.zeroToOneDepth);
    }

    @Override
    public void write(final ByteBuffer buffer) {
        final CardinalLighting faces = this.pose.faces;
        final Vector3fc position = this.pose.position;

        Std140Builder.intoBuffer(buffer)
                .putMat4f(this.view)
                .putMat4f(this.pose.transform)
                .putMat4f(this.motion.slowFriction())
                .putMat4f(this.motion.fastFriction())
                .putVec4(faces.west(), faces.down(), faces.north(), 0.0f)
                .putVec4(faces.east(), faces.up(), faces.south(), 0.0f)
                .putVec4(this.sectionOffset.x(), this.sectionOffset.y(), this.sectionOffset.z(), this.pose.skyLightScale)
                .putVec4(this.localOffset.x(), this.localOffset.y(), this.localOffset.z(), this.time)
                .putVec4(position.x(), position.y(), position.z(), this.pose.disableFog ? 1.0f : 0.0f)
                .putVec4(this.motion.linearVelocity().x(), this.motion.linearVelocity().y(), this.motion.linearVelocity().z(), this.motion.transitionSpeed())
                .putVec4(this.motion.angularVelocity().x(), this.motion.angularVelocity().y(), this.motion.angularVelocity().z(), this.motion.gravityStrength())
                .putVec4(this.motion.subLevel() ? 1.0f : 0.0f, this.layer, this.zeroToOneDepth ? 1.0f : 0.0f, 0.0f);
    }
}
