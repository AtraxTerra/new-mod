// L'image finale : le lissage des bords, le halo, puis l'exposition et les couleurs. Tout en une passe.
#include "/lib/reglages.glsl"
#ifdef SOMMET
#include "/programmes/plein_ecran.glsl"
#endif
#ifdef FRAGMENT
#include "/lib/bruit.glsl"
uniform sampler2D colortex0;
#if defined(HALO) || defined(RAYONS_AIR)
#define QUART
uniform sampler2D colortex3;
#endif
uniform float viewWidth;
uniform float viewHeight;
uniform float regard;
in vec2 uv;
layout(location = 0) out vec4 sortie;

// Une clarte bornee, pour comparer deux pixels comme l'oeil les verra.
float clarte(vec3 c) {
    float l = dot(c, vec3(0.25, 0.60, 0.15));
    return sqrt(l / (l + 0.6));
}

vec3 lisse(ivec2 p) {
    vec3 m = texelFetch(colortex0, p, 0).rgb;
#ifdef LISSAGE
    vec2 px = 1.0 / vec2(viewWidth, viewHeight);
    float lm = clarte(m);
    float ln = clarte(texelFetchOffset(colortex0, p, 0, ivec2(0, 1)).rgb);
    float ls = clarte(texelFetchOffset(colortex0, p, 0, ivec2(0, -1)).rgb);
    float le = clarte(texelFetchOffset(colortex0, p, 0, ivec2(1, 0)).rgb);
    float lo = clarte(texelFetchOffset(colortex0, p, 0, ivec2(-1, 0)).rgb);
    float bas = min(lm, min(min(ln, ls), min(le, lo)));
    float haut = max(lm, max(max(ln, ls), max(le, lo)));
    float ecart = haut - bas;
    // la plupart des pixels s'arretent ici
    if (ecart < max(0.055, haut * 0.14)) {
        return m;
    }
    // le bord est-il couche ou debout ? de quel cote saute-t-il ?
    bool couche = abs(ln + ls - 2.0 * lm) >= abs(le + lo - 2.0 * lm);
    float a = couche ? ls : lo;
    float b = couche ? ln : le;
    float cote = abs(b - lm) >= abs(a - lm) ? 1.0 : -1.0;
    float voisin = cote > 0.0 ? b : a;
    float seuil = 0.25 * abs(voisin - lm);
    float milieu = 0.5 * (voisin + lm);
    vec2 travers = couche ? vec2(0.0, px.y) : vec2(px.x, 0.0);
    vec2 suivant = couche ? vec2(px.x, 0.0) : vec2(0.0, px.y);
    vec2 base = (vec2(p) + 0.5) * px;
    vec2 ligne = base + travers * 0.5 * cote;
    // ou finit la marche d'escalier, de chaque cote
    float d1 = 0.0;
    float d2 = 0.0;
    float e1 = 0.0;
    float e2 = 0.0;
    float pas = 1.5;
    for (int k = 0; k < 4; k++) {
        if (abs(e1) < seuil) {
            d1 += pas;
            e1 = clarte(textureLod(colortex0, ligne - suivant * d1, 0.0).rgb) - milieu;
        }
        if (abs(e2) < seuil) {
            d2 += pas;
            e2 = clarte(textureLod(colortex0, ligne + suivant * d2, 0.0).rgb) - milieu;
        }
        pas = 2.0;
    }
    float d = min(d1, d2);
    float e = d1 < d2 ? e1 : e2;
    float glisse = (e < 0.0) != (lm - milieu < 0.0) ? 0.5 - d / (d1 + d2) : 0.0;
    float fin = clamp(abs((ln + ls + le + lo) * 0.25 - lm) / ecart, 0.0, 1.0);
    glisse = max(glisse, fin * fin * 0.55);
    return textureLod(colortex0, base + travers * glisse * cote, 0.0).rgb;
#else
    return m;
#endif
}

void main() {
    vec3 c = lisse(ivec2(gl_FragCoord.xy));
#ifdef QUART
    // quatre prises a cheval sur les pixels du quart d'image : son grain se fond, ses marches aussi
    vec2 q = 4.0 / vec2(viewWidth, viewHeight);
    c += (textureLod(colortex3, uv + q * vec2(-0.5, -1.0), 0.0).rgb + textureLod(colortex3, uv + q * vec2(1.0, -0.5), 0.0).rgb
            + textureLod(colortex3, uv + q * vec2(0.5, 1.0), 0.0).rgb + textureLod(colortex3, uv + q * vec2(-1.0, 0.5), 0.0).rgb)
            * 0.25;
#endif
    c *= regard * EXPOSITION;
    // une courbe de film : les ombres gardent leur couleur, les hautes lumieres se tassent sans bruler
#if STYLE == 1
    c = c * (c * 1.62 + 0.078) / (c * (c * 1.46 + 0.74) + 0.118);
#else
    c = c * (c * 1.55 + 0.075) / (c * (c * 1.42 + 0.72) + 0.115);
#endif
    c = sqrt(clamp(c, 0.0, 1.0));
    float g = dot(c, vec3(0.25, 0.60, 0.15));
#if STYLE == 1
    // des couleurs vives : les plus ternes gagnent le plus, les plus vives ne debordent pas
    float vif = max(c.r, max(c.g, c.b)) - min(c.r, min(c.g, c.b));
    c = mix(vec3(g), c, SATURATION + 0.20 * (1.0 - vif));
#else
    c = mix(vec3(g), c, SATURATION);
#endif
#ifdef CONTRASTE
    c = (c - 0.45) * CONTRASTE + 0.45;
#endif
    sortie = vec4(c + (grain(gl_FragCoord.xy) - 0.5) / 255.0, 1.0);
}
#endif
