package fr.atraxterra.ondedechoc.render;

/** Les feux de NTM. Leur rang est leur ligne dans palette.png ; ils portent aussi la lumiere qu'ils jettent sur le terrain. */
public enum Fire {
    PLAIN(1f, 0.62f, 0.28f),
    BALE(0.50f, 1f, 0.34f),
    AMAT(1f, 0.46f, 0.86f),
    COLD(0.46f, 0.76f, 1f),
    DIGAMMA(1f, 0.22f, 0.18f),
    SCHRAB(0.32f, 1f, 0.88f),
    SPARK(0.50f, 0.74f, 1f);

    public final float red;
    public final float green;
    public final float blue;

    Fire(float red, float green, float blue) {
        this.red = red;
        this.green = green;
        this.blue = blue;
    }
}
