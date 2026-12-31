// L'air d'une autre planete, tel que son mod le colore : sa teinte seule, sans sa clarte.
uniform vec3 fogColor;
uniform vec3 skyColor;

vec3 air() {
    vec3 a = fogColor * fogColor + skyColor * skyColor + 0.03;
    return a / dot(a, vec3(0.2126, 0.7152, 0.0722));
}
