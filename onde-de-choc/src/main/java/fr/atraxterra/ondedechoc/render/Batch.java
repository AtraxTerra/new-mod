package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.MappableRingBuffer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/** Des elements a dessiner, ranges du plus lointain au plus proche puis envoyes a la carte. */
final class Batch {

    private final String name;
    private final int floats;
    private final int ints;
    /** La taille d'un element, en octets. */
    private final int bytes;
    private MappableRingBuffer ring;
    private long[] order = new long[256];

    /** @param floats le nombre de reels d'un element, dont sa place d'abord ; {@code ints} celui de ses entiers */
    Batch(String name, int floats, int ints) {
        this.name = name;
        this.floats = floats;
        this.ints = ints;
        this.bytes = (floats + ints) * 4;
    }

    void write(float[] reals, int[] whole, int count) {
        if (order.length < count) {
            order = new long[Math.max(count, order.length * 2)];
        }
        for (int i = 0; i < count; i++) {
            int at = i * floats;
            float x = reals[at];
            float y = reals[at + 1];
            float z = reals[at + 2];
            // les bits d'un nombre positif se rangent comme lui ; retournes, le plus loin passe devant
            order[i] = 0x7FFFFFFFL - Float.floatToRawIntBits(x * x + y * y + z * z) << 32 | i;
        }
        Arrays.sort(order, 0, count);
        int size = count * bytes;
        if (ring == null || ring.size() < size) {
            if (ring != null) {
                ring.close();
            }
            ring = new MappableRingBuffer(() -> "Onde de Choc / " + name, GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE,
                    Math.max(size * 2, 256 * bytes));
        }
        try (GpuBufferSlice.MappedView mapped = ring.currentBuffer().map(false, true)) {
            ByteBuffer out = mapped.data().order(ByteOrder.nativeOrder());
            for (int i = 0; i < count; i++) {
                int index = index(i);
                for (int k = 0; k < floats; k++) {
                    out.putFloat(reals[index * floats + k]);
                }
                for (int k = 0; k < ints; k++) {
                    out.putInt(whole[index * ints + k]);
                }
            }
        }
    }

    /** L'element qui passe a ce rang. */
    int index(int rank) {
        return (int) order[rank];
    }

    GpuBufferSlice slice(int from, int count) {
        return ring.currentBuffer().slice((long) from * bytes, (long) count * bytes);
    }

    /** A appeler une fois l'image dessinee : la carte lit encore ce tampon, le suivant servira a la prochaine. */
    void rotate() {
        ring.rotate();
    }
}
