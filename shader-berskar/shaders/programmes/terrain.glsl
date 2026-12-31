// Le terrain : plein ou decoupe (DECOUPE), herbes et feuilles qui bougent.
#include "/lib/reglages.glsl"
#include "/lib/bruit.glsl"

#ifdef SOMMET
#include "/lib/sommet.glsl"
in vec4 mc_Entity;
in vec4 at_midBlock;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;
uniform float vent;

out vec2 uv;
out vec4 teinte;
out vec2 lum;
out vec3 pos;
flat out vec3 normale;
// x : la part du soleil que recoit la face ; y : la lumiere que le bloc emet ; z : sa matiere (1 metal, 2 poli, 3 feuillage)
flat out vec3 recoit;
#if defined(OMBRES_PORTEES) && !defined(OMBRES_PIXELS)
#include "/lib/ombre.glsl"
out vec3 ombreEn;
#endif

void main() {
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    teinte = gl_Color;
    lum = lumieres();
    normale = normaleMonde();
    vec3 vue = (gl_ModelViewMatrix * gl_Vertex).xyz;
    pos = monde(vue);
    recoit = vec3(face(normale), at_midBlock.w * 8.4667, 0.0);
    float quoi = mc_Entity.x;
#ifdef MATIERES
    recoit.z = quoi == METAL ? 1.0 : (quoi == POLI ? 2.0 : 0.0);
#endif
#ifdef DECOUPE
    if (quoi >= FEUILLES && quoi <= HERBE_HAUTE) {
#ifdef FEUILLAGE
        // le vent : le haut des herbes plus que le pied, les feuilles un peu, rien sous un toit
        vec3 m = pos + cameraPosition;
        float tige = quoi == HERBE ? step(at_midBlock.y, 0.0) : 1.0;
        float phase = m.x * 0.62 + m.z * 0.81 + frameTimeCounter * 1.7;
        vec2 souffle = vec2(sin(phase) + 0.45 * sin(phase * 2.3 + m.y), cos(phase * 0.8 + 1.0) + 0.45 * sin(phase * 1.9 - m.y));
        souffle *= (quoi == FEUILLES ? 0.022 : 0.058) * vent * tige * lum.y;
        pos.xz += souffle;
        vue = mat3(gbufferModelView) * (pos - gbufferModelViewInverse[3].xyz);
#endif
        // une feuille laisse passer la lumiere : elle n'a pas de face a l'ombre
        recoit.x = quoi == FEUILLES ? recoit.x * 0.45 + 0.42 : 0.72;
        recoit.z = 3.0;
    }
#endif
#if defined(OMBRES_PORTEES) && !defined(OMBRES_PIXELS)
    ombreEn = dansOmbre(pos, normale);
#endif
    gl_Position = gl_ProjectionMatrix * vec4(vue, 1.0);
}
#endif

#ifdef FRAGMENT
uniform sampler2D gtexture;
#ifdef SOLEIL
uniform vec3 dirLumiere;
#include "/lib/ciel.glsl"
#endif
#include "/lib/lumiere.glsl"
#include "/lib/brume.glsl"

in vec2 uv;
in vec4 teinte;
in vec2 lum;
in vec3 pos;
flat in vec3 normale;
flat in vec3 recoit;
#ifdef OMBRES_PIXELS
#include "/lib/pixel.glsl"
#endif
#ifdef OMBRES_PORTEES
#include "/lib/ombre.glsl"
#ifndef OMBRES_PIXELS
in vec3 ombreEn;
#endif
#endif
#ifdef MATIERES
#include "/lib/matiere.glsl"
#endif
#ifdef CAUSTIQUES
#include "/lib/caustiques.glsl"
#endif

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
    vec4 t = texture(gtexture, uv);
#ifdef DECOUPE
    if (t.a < 0.1) {
        discard;
    }
#endif
    vec3 c = t.rgb * teinte.rgb;
    c *= c;
    float direct = 0.0;
#ifdef OMBRES_PIXELS
    vec3 ici = auPixel(pos, uv);
#else
#define ici pos
#endif
#ifdef SOLEIL
    // sans ciel au-dessus, pas de soleil : une grotte ne lit jamais la carte d'ombres
    direct = recoit.x * smoothstep(0.02, 0.22, lum.y);
#ifdef OMBRES_PORTEES
    if (direct > 0.004) {
#ifdef OMBRES_PIXELS
        direct *= ombre(dansOmbre(ici, normale));
#else
        direct *= ombre(ombreEn);
#endif
    }
#endif
#ifdef CAUSTIQUES
    if (isEyeInWater == 1) {
        direct *= caustique(ici, dirLumiere) * 1.5;
    }
#endif
#endif
    vec3 l = eclaire(lum, normale, teinte.a, direct, ici);
#ifdef EMISSION
    // un bloc qui eclaire brille lui-meme, par ses pixels clairs, et garde sa couleur : il ne se recoit pas sa propre lumiere
    if (recoit.y > 0.02) {
        float fort = max(t.r, max(t.g, t.b));
        l = mix(l, vec3(1.55), min(recoit.y * 1.4, 1.0) * fort * fort);
    }
#endif
    vec3 rendu = c * l;
#if defined(DECOUPE) && defined(SOLEIL)
    if (recoit.z > 2.5) {
        // a contre-jour, le soleil traverse les feuilles
        float s = max(dot(normalize(ici), dirLumiere), 0.0);
        s *= s;
        rendu += c * vec3(1.05, 1.15, 0.45) * lumDirecte * (direct * s * s * 1.15);
    }
#endif
#ifdef MATIERES
    if (recoit.z > 0.5 && recoit.z < 2.5) {
        rendu = brille(rendu, c, lum, normale, ici, uv, direct, recoit.z < 1.5);
    }
#endif
    sortie = vec4(brume(rendu, pos), t.a);
}
#endif
