// L'air entre l'oeil et les choses.
uniform int isEyeInWater;
uniform float blindness;
uniform float darknessFactor;
uniform float dehors;
#ifdef AIR
uniform float brumeAir;
uniform float brumeBord;
#endif
#if MONDE != TERRE && MONDE != ESPACE
#if MONDE != PLANETE
uniform vec3 fogColor;
#endif
uniform float fogStart;
uniform float fogEnd;
#endif

vec3 brume(vec3 c, vec3 pos) {
    float d = length(pos);
    if (isEyeInWater == 1) {
        float f = 1.0 - exp(-d * 0.055);
        c = mix(c * vec3(0.62, 0.88, 0.95), vec3(0.010, 0.060, 0.105) * (0.10 + dehors * 0.90), f);
    } else if (isEyeInWater == 2) {
        c = mix(c, vec3(0.90, 0.22, 0.02), clamp(d * 0.45, 0.0, 1.0));
    } else if (isEyeInWater == 3) {
        c = mix(c, vec3(0.62, 0.74, 0.85), clamp(d * 0.35, 0.0, 1.0));
    } else {
#ifdef AIR
        // un voile leger partout, et le bord du monde charge qui se fond dans le ciel derriere lui
        float b = d * brumeBord;
        b *= b;
        b *= b;
        float f = 1.0 - exp(-d * brumeAir - b * b * 3.0);
#if MONDE == PLANETE
        // les tempetes de sable et les brouillards du mod
        float g = clamp((d - fogStart) / max(fogEnd - fogStart, 0.01), 0.0, 1.0);
        f = max(f, g * g);
#endif
        vec3 v = pos / max(d, 0.001);
        c = mix(c, ciel(vec3(v.x, max(v.y, 0.0), v.z)) * dehors, f);
#elif MONDE != ESPACE
        float f = clamp((d - fogStart) / max(fogEnd - fogStart, 0.01), 0.0, 1.0);
        c = mix(c, fogColor * fogColor, f * f);
#endif
    }
    float noir = max(blindness, darknessFactor);
    if (noir > 0.0) {
        c *= mix(1.0, exp(-d * 0.45), noir);
    }
    return c;
}
