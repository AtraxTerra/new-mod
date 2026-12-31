// Les vagues : une houle longue, puis trois rides prises dans l'image de bruit, chacune a son echelle et a son pas. Trois
// lectures, aucune derivee : le bruit donne la pente directement.
#ifndef BRUIT_LU
#define BRUIT_LU
uniform sampler2D noisetex;
#endif

vec3 vagues(vec2 p, float loin) {
    float t = frameTimeCounter;
    vec2 g = vec2(0.80, 0.60) * cos(dot(p, vec2(0.80, 0.60)) * 0.47 + t * 0.90) * 0.020
            + vec2(-0.52, 0.85) * cos(dot(p, vec2(-0.52, 0.85)) * 0.71 - t * 1.10) * 0.016;
    mat2 r = mat2(0.80, 0.60, -0.60, 0.80);
    // au loin, les rides fines ne feraient que scintiller
    float fin = 1.0 / (1.0 + loin * loin * 0.0006);
    vec2 a = p * 0.00310 + vec2(0.0021, 0.0013) * t;
    vec2 b = (r * p) * 0.00790 + vec2(-0.0046, 0.0031) * t;
    vec2 c = (r * r * p) * 0.01900 + vec2(0.0079, -0.0102) * t;
    g += (textureLod(noisetex, a, 0.0).rg - 0.5) * 0.105 * (0.35 + 0.65 * fin);
    g += (textureLod(noisetex, b, 0.0).gb - 0.5) * 0.115 * fin;
    g += (textureLod(noisetex, c, 0.0).br - 0.5) * 0.090 * fin * fin;
    return normalize(vec3(-g.x, 1.0, -g.y));
}
