// La lumiere que les vagues rassemblent au fond de l'eau : deux nappes de bruit qui se croisent, leurs cretes brillent.
#ifndef BRUIT_LU
#define BRUIT_LU
uniform sampler2D noisetex;
#endif
uniform vec3 cameraPosition;
#ifndef HEURE_LUE
#define HEURE_LUE
uniform float frameTimeCounter;
#endif

// La ou le rayon qui passe par ce point a traverse la surface : les motifs et les faisceaux suivent le soleil.
vec2 surface(vec3 pos, vec3 vers) {
    return pos.xz + cameraPosition.xz - vers.xz / max(vers.y, 0.30) * (pos.y + cameraPosition.y - 62.0);
}

// Les faisceaux qui descendent dans l'eau : une seule nappe, large.
float faisceau(vec3 pos, vec3 vers) {
    float n = textureLod(noisetex, surface(pos, vers) * 0.0052 + vec2(0.0021, -0.0017) * frameTimeCounter, 0.0).r;
    n = clamp((n - 0.42) * 4.0, 0.0, 1.0);
    return 0.12 + 1.7 * n * n;
}

float caustique(vec3 pos, vec3 vers) {
    vec2 p = surface(pos, vers);
    // en pixels, comme le reste
    p = (floor(p * 16.0) + 0.5) * 0.0625;
    float t = frameTimeCounter;
    float a = textureLod(noisetex, p * 0.0150 + vec2(0.0070, 0.0046) * t, 0.0).r;
    float b = textureLod(noisetex, p.yx * 0.0185 + vec2(-0.0058, 0.0081) * t, 0.0).g;
    float c = 1.0 - abs(a + b - 1.0) * 2.6;
    c = max(c, 0.0);
    return 0.62 + 1.15 * c * c * c;
}
