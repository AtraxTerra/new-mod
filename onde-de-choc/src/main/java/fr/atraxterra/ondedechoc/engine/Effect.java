package fr.atraxterra.ondedechoc.engine;

import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Une explosion en cours. Son dessin est une fonction de son age : on peut la prendre en
 * route (un champignon vu en arrivant de loin), et elle ne coute rien entre deux images.
 */
public abstract class Effect {

    public final ClientLevel level;
    public final double x;
    public final double y;
    public final double z;
    protected int age;

    protected Effect(ClientLevel level, double x, double y, double z) {
        this.level = level;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /** Un vingtieme de seconde de plus ; les sons et les secousses partent d'ici. */
    public void tick() {
        age++;
    }

    public abstract boolean done();

    /** @param t l'age en secondes */
    public abstract void draw(Frame frame, float t);

    public final float seconds(float partial) {
        return (age + partial) / 20f;
    }
}
