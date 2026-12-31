// Le ciel : ses couleurs se calculent une fois par image, sur le processeur (shaders.properties).
#if MONDE == PLANETE
#include "/lib/air.glsl"
uniform float haute;
uniform float lueurAir;
#define cielZenith (skyColor * skyColor * (0.95 * haute))
#define cielHorizon (fogColor * fogColor * (1.25 * haute))
#define cielLueur (air() * lueurAir)
#else
uniform vec3 cielZenith;
uniform vec3 cielHorizon;
uniform vec3 cielLueur;
#endif
uniform vec3 dirSoleil;

vec3 ciel(vec3 d) {
    float e = 1.0 - clamp(d.y, 0.0, 1.0);
    e *= e;
    e *= e * e;
    vec3 c = mix(cielZenith, cielHorizon, e);
    // la lueur autour du soleil, plus large pres de l'horizon
    float s = max(dot(d, dirSoleil), 0.0);
    s *= s;
    float s4 = s * s;
    float s16 = s4 * s4;
    s16 *= s16;
    return c + cielLueur * (s4 * 0.30 * e + s16 * s4 * 0.55);
}
