package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import fr.atraxterra.ondedechoc.engine.Sprites;
import net.minecraft.client.renderer.MappableRingBuffer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/** Les sprites, ranges du plus lointain au plus proche, puis envoyes a la carte graphique. */
final class Heap {

    private static final int BYTES = Sprites.FLOATS * 4 + Sprites.INTS * 4;

    private MappableRingBuffer ring;
    private long[] order = new long[1024];

    GpuBufferSlice write(Sprites sprites) {
        int count = sprites.count();
        if (order.length < count) {
            order = new long[Math.max(count, order.length * 2)];
        }
        float[] floats = sprites.floats;
        int[] ints = sprites.ints;
        for (int i = 0; i < count; i++) {
            int at = i * Sprites.FLOATS;
            float x = floats[at];
            float y = floats[at + 1];
            float z = floats[at + 2];
            // les bits d'un nombre positif se rangent comme lui ; retournes, le plus loin passe devant
            long key = 0x7FFFFFFFL - Float.floatToRawIntBits(x * x + y * y + z * z);
            order[i] = key << 32 | i;
        }
        Arrays.sort(order, 0, count);

        int size = count * BYTES;
        if (ring == null || ring.size() < size) {
            if (ring != null) {
                ring.close();
            }
            ring = new MappableRingBuffer(() -> "Onde de Choc / sprites", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE,
                    Math.max(size + size / 2, 1024 * BYTES));
        }
        GpuBuffer buffer = ring.currentBuffer();
        try (GpuBufferSlice.MappedView mapped = buffer.map(false, true)) {
            ByteBuffer out = mapped.data().order(ByteOrder.nativeOrder());
            for (int i = 0; i < count; i++) {
                int index = (int) order[i];
                int at = index * Sprites.FLOATS;
                for (int k = 0; k < Sprites.FLOATS; k++) {
                    out.putFloat(floats[at + k]);
                }
                int to = index * Sprites.INTS;
                for (int k = 0; k < Sprites.INTS; k++) {
                    out.putInt(ints[to + k]);
                }
            }
        }
        return buffer.slice(0, size);
    }

    void rotate() {
        ring.rotate();
    }
}
