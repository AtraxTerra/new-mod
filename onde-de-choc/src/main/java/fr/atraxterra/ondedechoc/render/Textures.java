package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.concurrent.CompletableFuture;

/**
 * Les deux images dont la fumee a besoin, calculees au lancement plutot que livrees : un
 * relief en chou-fleur qui se repete sans couture, et les couleurs de chaque feu.
 */
public final class Textures {

    private static final int SIDE = 512;
    private static final int USAGE = GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING;

    private static CompletableFuture<byte[]> relief;
    private static GpuTexture noise;
    private static GpuTextureView noiseView;
    private static GpuTexture palette;
    private static GpuTextureView paletteView;

    private Textures() {
    }

    /** Lance le calcul du relief a cote, pour ne pas retenir le chargement. */
    public static void prepare() {
        if (relief == null) {
            relief = CompletableFuture.supplyAsync(Textures::relief);
        }
    }

    public static GpuTextureView noise() {
        if (noiseView == null) {
            prepare();
            byte[] base = relief.join();
            int levels = Integer.numberOfTrailingZeros(SIDE) + 1;
            GpuDevice device = RenderSystem.getDevice();
            noise = device.createTexture("Onde de Choc / relief", USAGE, GpuFormat.RGBA8_UNORM, SIDE, SIDE, 1, levels);
            int side = SIDE;
            for (int level = 0; level < levels; level++) {
                write(noise, base, level, side, side);
                if (side > 1) {
                    base = half(base, side);
                    side /= 2;
                }
            }
            noiseView = device.createTextureView(noise);
            relief = null;
        }
        return noiseView;
    }

    public static GpuTextureView palette() {
        if (paletteView == null) {
            GpuDevice device = RenderSystem.getDevice();
            palette = device.createTexture("Onde de Choc / feux", USAGE, GpuFormat.RGBA8_UNORM, Fire.WIDTH, Fire.ROWS, 1, 1);
            write(palette, Fire.pixels(), 0, Fire.WIDTH, Fire.ROWS);
            paletteView = device.createTextureView(palette);
        }
        return paletteView;
    }

    private static void write(GpuTexture texture, byte[] pixels, int level, int width, int height) {
        ByteBuffer data = MemoryUtil.memAlloc(width * height * 4);
        try {
            data.put(pixels, 0, width * height * 4).flip();
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.writeToTexture(texture, data, level, 0, 0, 0, width, height);
        } finally {
            MemoryUtil.memFree(data);
        }
    }

    private static byte[] half(byte[] from, int side) {
        int to = side / 2;
        byte[] out = new byte[to * to * 4];
        for (int y = 0; y < to; y++) {
            for (int x = 0; x < to; x++) {
                for (int c = 0; c < 4; c++) {
                    int sum = 0;
                    for (int k = 0; k < 4; k++) {
                        sum += from[((y * 2 + (k >> 1)) * side + x * 2 + (k & 1)) * 4 + c] & 0xFF;
                    }
                    out[(y * to + x) * 4 + c] = (byte) (sum + 2 >> 2);
                }
            }
        }
        return out;
    }

    /** Rouge : le relief ; vert : un detail plus fin ; bleu et alpha : la pente du relief. */
    private static byte[] relief() {
        float[] height = new float[SIDE * SIDE];
        float[] detail = new float[SIDE * SIDE];
        cells(height, 5, 0.50f, 11);
        cells(height, 11, 0.27f, 23);
        cells(height, 23, 0.15f, 37);
        cells(height, 47, 0.08f, 41);
        cells(detail, 19, 0.6f, 53);
        cells(detail, 41, 0.4f, 67);
        stretch(height);
        stretch(detail);
        byte[] out = new byte[SIDE * SIDE * 4];
        for (int y = 0; y < SIDE; y++) {
            for (int x = 0; x < SIDE; x++) {
                int at = y * SIDE + x;
                float dx = height[y * SIDE + (x + 2 & SIDE - 1)] - height[y * SIDE + (x - 2 & SIDE - 1)];
                float dy = height[(y + 2 & SIDE - 1) * SIDE + x] - height[(y - 2 & SIDE - 1) * SIDE + x];
                out[at * 4] = octet(height[at]);
                out[at * 4 + 1] = octet(detail[at]);
                out[at * 4 + 2] = octet(0.5f + dx * 3.2f);
                out[at * 4 + 3] = octet(0.5f + dy * 3.2f);
            }
        }
        return out;
    }

    /** Des bosses rondes serrees les unes contre les autres, comme un cumulus vu de pres. */
    private static void cells(float[] into, int count, float weight, int seed) {
        float[] px = new float[count * count];
        float[] py = new float[count * count];
        for (int i = 0; i < px.length; i++) {
            px[i] = hash(i * 2 + seed * 7919);
            py[i] = hash(i * 2 + 1 + seed * 7919);
        }
        float scale = count / (float) SIDE;
        for (int y = 0; y < SIDE; y++) {
            float fy = y * scale;
            int cy = (int) fy;
            for (int x = 0; x < SIDE; x++) {
                float fx = x * scale;
                int cx = (int) fx;
                float best = 4f;
                for (int oy = -1; oy <= 1; oy++) {
                    int gy = Math.floorMod(cy + oy, count);
                    for (int ox = -1; ox <= 1; ox++) {
                        int gx = Math.floorMod(cx + ox, count);
                        float dx = cx + ox + px[gy * count + gx] - fx;
                        float dy = cy + oy + py[gy * count + gx] - fy;
                        best = Math.min(best, dx * dx + dy * dy);
                    }
                }
                into[y * SIDE + x] += weight * (float) Math.sqrt(Math.max(0f, 1f - best));
            }
        }
    }

    private static void stretch(float[] values) {
        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        for (float v : values) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        // les creux sont rares et etroits : on les descend pour qu'ils gardent le feu
        for (int i = 0; i < values.length; i++) {
            float v = (values[i] - min) / (max - min);
            values[i] = v * v * (3f - 2f * v);
        }
    }

    private static float hash(int n) {
        long z = n * 0x9E3779B97F4A7C15L;
        z = (z ^ z >>> 30) * 0xBF58476D1CE4E5B9L;
        z = (z ^ z >>> 27) * 0x94D049BB133111EBL;
        return ((z ^ z >>> 31) >>> 40) * 0x1.0p-24f;
    }

    private static byte octet(float v) {
        return (byte) Math.round(Math.clamp(v, 0f, 1f) * 255f);
    }
}
