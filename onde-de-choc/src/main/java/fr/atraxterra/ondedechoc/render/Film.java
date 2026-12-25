package fr.atraxterra.ondedechoc.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import fr.atraxterra.ondedechoc.OndeDeChoc;
import fr.atraxterra.ondedechoc.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Une explosion simulee puis filmee (voir tools/simulation). Chaque film est une planche
 * d'images : l'opacite, la temperature, et la fumee eclairee tour a tour de six cotes. Le
 * shader les melange selon le soleil du moment ; rien n'y est peint d'avance.
 */
public enum Film {
    /** Une boule de feu large, qui roule dans sa suie. */
    FIRE("feu"),
    /** Un eclatement en doigts, plus sec, plus de fumee. */
    BURST("eclat"),
    /** Une explosion en plein ciel, dans toutes les directions. */
    AIR("ciel"),
    /** La terre qui jaillit du cratere. */
    DIRT("terre"),
    /** Une bouffee de poussiere qui roule au sol. */
    DUST("poussiere"),
    /** Le champignon entier, du premier instant a la dispersion. */
    MUSHROOM("champignon"),
    /** Une boule de plasma qui bouillonne sur place ; elle peut se rejouer a l'envers. */
    PLASMA("plasma");

    private static final int USAGE = GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING;
    /** Ce qu'on envoie au plus a la carte par image, pour ne pas faire sauter le jeu. */
    private static final int SHARE = 12 << 20;

    private final String folder;
    /** Images par cote de la planche, et nombre d'images. */
    public int side = 1;
    public int frames = 1;
    /** La largeur du cadre et la hauteur de son bas, en rayons de l'explosion. */
    public float wide = 1f;
    public float low;
    /** Le deplacement que vaut un vecteur plein, en largeurs de cadre. */
    public float flow;
    private float[] times = {0f};
    private float[] scales = {1f};
    private final Sheet[] sheets = {new Sheet(), new Sheet(), new Sheet()};
    private @Nullable CompletableFuture<Boolean> decoding;
    private boolean decoded;

    Film(String folder) {
        this.folder = folder;
    }

    /** Une texture et les octets qui attendent d'y aller. */
    private static final class Sheet {
        private final List<ByteBuffer> levels = new ArrayList<>();
        private int width;
        private GpuFormat format = GpuFormat.RGBA8_UNORM;
        private @Nullable GpuTexture texture;
        private @Nullable GpuTextureView view;
        private int level;
        private int row;

        private boolean done() {
            return view != null && level >= levels.size();
        }

        private int send(int budget) {
            if (texture == null) {
                texture = RenderSystem.getDevice().createTexture("Onde de Choc / film", USAGE, format, width, width, 1, levels.size());
                view = RenderSystem.getDevice().createTextureView(texture);
            }
            int bytes = format == GpuFormat.RGBA8_UNORM ? 4 : 2;
            while (level < levels.size() && budget > 0) {
                int across = width >> level;
                int rows = Math.clamp(budget / (across * bytes), 1, across - row);
                ByteBuffer part = levels.get(level).slice(row * across * bytes, rows * across * bytes);
                RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture, part, level, 0, 0, row, across, rows);
                budget -= rows * across * bytes;
                row += rows;
                if (row >= across) {
                    row = 0;
                    MemoryUtil.memFree(levels.get(level));
                    level++;
                }
            }
            return budget;
        }

        private void close() {
            for (int i = level; i < levels.size(); i++) {
                MemoryUtil.memFree(levels.get(i));
            }
            levels.clear();
            level = 0;
            row = 0;
            if (view != null) {
                view.close();
                texture.close();
                view = null;
                texture = null;
            }
        }
    }

    /** Lance la lecture de tous les films, a cote du jeu. */
    public static void openAll() {
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        for (Film film : values()) {
            if (film.decoding == null) {
                film.decoding = CompletableFuture.supplyAsync(() -> film.decode(resources));
            }
        }
    }

    /** Envoie a la carte ce qui est lu, un peu a chaque image. */
    public static void send() {
        int budget = SHARE;
        for (Film film : values()) {
            if (budget <= 0) {
                return;
            }
            if (film.decoding != null && film.decoding.isDone() && film.decoding.join()) {
                film.decoded = true;
                for (Sheet sheet : film.sheets) {
                    if (budget > 0 && !sheet.done()) {
                        budget = sheet.send(budget);
                    }
                }
            }
        }
    }

    /** Rend la memoire en quittant un monde. Un film encore en lecture sera rendu une fois lu : on ne l'attend pas. */
    public static void closeAll() {
        for (Film film : values()) {
            if (film.decoding != null && film.decoding.isDone()) {
                film.decoding = null;
                film.decoded = false;
                for (Sheet sheet : film.sheets) {
                    sheet.close();
                }
            }
        }
    }

    public static boolean allReady() {
        for (Film film : values()) {
            if (!film.ready()) {
                return false;
            }
        }
        return true;
    }

    public boolean ready() {
        return decoded && sheets[0].done() && sheets[1].done() && sheets[2].done();
    }

    GpuTextureView main() {
        return sheets[0].view;
    }

    GpuTextureView sides() {
        return sheets[1].view;
    }

    GpuTextureView motion() {
        return sheets[2].view;
    }

    /** La duree du film, dans le temps de la simulation (en secondes, pour une boule de feu de 5 m). */
    public float length() {
        return times[times.length - 1];
    }

    /** L'image, et la fraction vers la suivante, a cet instant du film. */
    public float at(float t) {
        int low = 0;
        int high = times.length - 1;
        if (t >= times[high]) {
            return high;
        }
        while (high - low > 1) {
            int middle = (low + high) >>> 1;
            if (times[middle] <= t) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return low + Math.clamp((t - times[low]) / Math.max(times[high] - times[low], 1.0e-5f), 0f, 1f);
    }

    /** Le cadre s'elargit avec l'explosion, pour la garder grande dans l'image : son echelle a cette image. */
    public float scale(float frame) {
        int i = Math.min((int) frame, scales.length - 1);
        float next = scales[Math.min(i + 1, scales.length - 1)];
        return scales[i] + (next - scales[i]) * (frame - i);
    }

    private boolean decode(ResourceManager resources) {
        try {
            JsonObject json;
            try (InputStream in = open(resources, "film.json")) {
                json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            }
            side = json.get("cote").getAsInt();
            wide = json.get("large").getAsFloat();
            low = json.get("bas").getAsFloat();
            flow = json.get("mouvement").getAsFloat();
            times = floats(json, "temps");
            scales = floats(json, "echelles");
            frames = times.length;
            boolean small = Settings.on(Settings.SMALL);
            fill(sheets[0], resources, small, "opacite", "chaleur", "haut", "face");
            fill(sheets[1], resources, small, "droite", "gauche", "bas", "dos");
            fill(sheets[2], resources, false, "vers_x", "vers_y", "sol", null);
            return true;
        } catch (IOException | RuntimeException | OutOfMemoryError error) {
            OndeDeChoc.LOG.error("Le film {} est illisible : NTM garde ses effets", folder, error);
            return false;
        }
    }

    private static float[] floats(JsonObject json, String name) {
        return toFloats(json.getAsJsonArray(name).asList().stream().mapToDouble(e -> e.getAsDouble()).toArray());
    }

    private static float[] toFloats(double[] from) {
        float[] out = new float[from.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = (float) from[i];
        }
        return out;
    }

    private InputStream open(ResourceManager resources, String name) throws IOException {
        return resources.open(OndeDeChoc.id("films/" + folder + "/" + name));
    }

    /** Quatre images grises dans une texture, avec ses reductions. */
    private void fill(Sheet sheet, ResourceManager resources, boolean small, @Nullable String... names) throws IOException {
        int width = 0;
        ByteBuffer packed = null;
        for (int c = 0; c < 4; c++) {
            if (names[c] == null) {
                continue;
            }
            byte[] bytes;
            try (InputStream in = open(resources, names[c] + ".jpg")) {
                bytes = in.readAllBytes();
            }
            ByteBuffer file = MemoryUtil.memAlloc(bytes.length);
            try (MemoryStack stack = MemoryStack.stackPush()) {
                file.put(bytes).flip();
                IntBuffer w = stack.mallocInt(1);
                IntBuffer h = stack.mallocInt(1);
                IntBuffer n = stack.mallocInt(1);
                ByteBuffer gray = STBImage.stbi_load_from_memory(file, w, h, n, 1);
                if (gray == null) {
                    throw new IOException(names[c] + " : " + STBImage.stbi_failure_reason());
                }
                if (packed == null) {
                    width = w.get(0);
                    packed = MemoryUtil.memAlloc(width * width * 4);
                }
                long from = MemoryUtil.memAddress(gray);
                long to = MemoryUtil.memAddress(packed) + c;
                for (int i = 0; i < width * width; i++) {
                    MemoryUtil.memPutByte(to + i * 4L, MemoryUtil.memGetByte(from + i));
                }
                STBImage.stbi_image_free(gray);
            } finally {
                MemoryUtil.memFree(file);
            }
        }
        List<ByteBuffer> levels = new ArrayList<>();
        levels.add(packed);
        // assez de reductions pour une explosion lointaine, pas assez pour que les images voisines se melangent
        for (int side = width, count = small ? 5 : 4; levels.size() < count; side /= 2) {
            levels.add(half(levels.getLast(), side));
        }
        if (small) {
            MemoryUtil.memFree(levels.removeFirst());
            width /= 2;
        }
        sheet.levels.addAll(levels);
        sheet.width = width;
    }

    private static ByteBuffer half(ByteBuffer from, int side) {
        int to = side / 2;
        ByteBuffer out = MemoryUtil.memAlloc(to * to * 4);
        long a = MemoryUtil.memAddress(from);
        long b = MemoryUtil.memAddress(out);
        for (int y = 0; y < to; y++) {
            for (int x = 0; x < to; x++) {
                long at = a + ((long) y * 2 * side + x * 2L) * 4;
                for (int c = 0; c < 4; c++) {
                    int sum = (MemoryUtil.memGetByte(at + c) & 0xFF) + (MemoryUtil.memGetByte(at + 4 + c) & 0xFF)
                            + (MemoryUtil.memGetByte(at + side * 4L + c) & 0xFF) + (MemoryUtil.memGetByte(at + side * 4L + 4 + c) & 0xFF);
                    MemoryUtil.memPutByte(b + ((long) y * to + x) * 4 + c, (byte) (sum + 2 >> 2));
                }
            }
        }
        return out;
    }
}
