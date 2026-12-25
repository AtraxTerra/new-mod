package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import fr.atraxterra.ondedechoc.engine.Puffs;
import net.minecraft.client.renderer.MappableRingBuffer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/** Les bouffees d'une passe, rangees de la plus lointaine a la plus proche, puis envoyees a la carte. */
final class Heap {

    private static final int BYTES = Puffs.FLOATS * 4 + Puffs.INTS * 4;

    private final String name;
    private MappableRingBuffer ring;
    private long[] order = new long[1024];

    Heap(String name) {
        this.name = name;
    }

    GpuBufferSlice write(Puffs puffs) {
        int count = puffs.count();
        if (order.length < count) {
            order = new long[Math.max(count, order.length * 2)];
        }
        float[] floats = puffs.floats;
        int[] ints = puffs.ints;
        for (int i = 0; i < count; i++) {
            int at = i * Puffs.FLOATS;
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
            ring = new MappableRingBuffer(() -> "Onde de Choc / " + name, GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE,
                    Math.max(size + size / 2, 1024 * BYTES));
        }
        GpuBuffer buffer = ring.currentBuffer();
        try (GpuBufferSlice.MappedView mapped = buffer.map(false, true)) {
            ByteBuffer out = mapped.data().order(ByteOrder.nativeOrder());
            for (int i = 0; i < count; i++) {
                int index = (int) order[i];
                int at = index * Puffs.FLOATS;
                for (int k = 0; k < Puffs.FLOATS; k++) {
                    out.putFloat(floats[at + k]);
                }
                int to = index * Puffs.INTS;
                for (int k = 0; k < Puffs.INTS; k++) {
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
