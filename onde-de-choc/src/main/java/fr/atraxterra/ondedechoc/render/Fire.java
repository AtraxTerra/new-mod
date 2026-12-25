package fr.atraxterra.ondedechoc.render;

/** Les feux de NTM : chacun a sa suite de couleurs, du plus froid au plus chaud. */
public enum Fire {
    /** Le feu ordinaire : rouge sombre, orange, jaune, blanc. */
    PLAIN(0f, 0, 0, 0, .10f, 38, 5, 1, .28f, 140, 24, 4, .48f, 246, 84, 12, .68f, 255, 158, 40, .86f, 255, 222, 128, 1f, 255, 249, 228),
    /** Le balefire : un vert malade. */
    BALE(0f, 0, 0, 0, .10f, 4, 28, 6, .28f, 16, 96, 18, .48f, 62, 196, 40, .68f, 142, 246, 74, .86f, 214, 255, 142, 1f, 248, 255, 226),
    /** L'antimatiere : violet, mauve, blanc. */
    AMAT(0f, 0, 0, 0, .10f, 22, 4, 46, .28f, 78, 14, 140, .48f, 160, 48, 236, .68f, 210, 122, 255, .86f, 238, 200, 255, 1f, 255, 246, 255),
    /** Le froid : bleu profond a blanc glacier. */
    COLD(0f, 0, 0, 0, .10f, 2, 12, 40, .28f, 8, 52, 132, .48f, 28, 132, 232, .68f, 98, 202, 255, .86f, 190, 238, 255, 1f, 244, 253, 255),
    /** Le digamma : un rouge qui ne tire jamais vers le jaune. */
    DIGAMMA(0f, 0, 0, 0, .10f, 34, 0, 4, .28f, 112, 2, 12, .48f, 214, 14, 24, .68f, 255, 62, 58, .86f, 255, 150, 140, 1f, 255, 232, 226),
    /** Le schrabidium : bleu-vert, comme son metal. */
    SCHRAB(0f, 0, 0, 0, .10f, 0, 26, 30, .28f, 4, 92, 98, .48f, 22, 186, 184, .68f, 96, 240, 226, .86f, 186, 255, 244, 1f, 240, 255, 252),
    /** La decharge electrique : bleu pale. */
    SPARK(0f, 0, 0, 0, .10f, 8, 14, 44, .28f, 38, 68, 150, .48f, 98, 146, 240, .68f, 160, 200, 255, .86f, 214, 232, 255, 1f, 248, 252, 255);

    public static final int WIDTH = 256;
    public static final int ROWS = 16;

    private final float[] stops;

    Fire(float... stops) {
        this.stops = stops;
    }

    /** Le numero de palette, tel que la bouffee le porte. */
    public float row() {
        return ordinal() / 255f;
    }

    static byte[] pixels() {
        byte[] out = new byte[WIDTH * ROWS * 4];
        for (Fire fire : values()) {
            for (int x = 0; x < WIDTH; x++) {
                float at = x / (WIDTH - 1f);
                int stop = 0;
                while (stop < fire.stops.length - 8 && fire.stops[stop + 4] < at) {
                    stop += 4;
                }
                float share = Math.clamp((at - fire.stops[stop]) / (fire.stops[stop + 4] - fire.stops[stop]), 0f, 1f);
                int to = (fire.ordinal() * WIDTH + x) * 4;
                for (int c = 0; c < 3; c++) {
                    float a = fire.stops[stop + 1 + c];
                    out[to + c] = (byte) Math.round(a + (fire.stops[stop + 5 + c] - a) * share);
                }
                out[to + 3] = (byte) 255;
            }
        }
        return out;
    }
}
