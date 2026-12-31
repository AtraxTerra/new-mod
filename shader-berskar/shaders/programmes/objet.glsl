// Tout ce qui n'est pas le terrain : creatures, machines, objets, main, particules.
#include "/lib/reglages.glsl"
#include "/lib/bruit.glsl"

#ifdef SOMMET
#include "/lib/sommet.glsl"
out vec2 uv;
out vec4 teinte;
out vec2 lum;
out vec3 pos;
out vec3 normale;
#if defined(OMBRES_PORTEES) && !defined(OMBRES_PIXELS)
#include "/lib/ombre.glsl"
out vec3 ombreEn;
#endif

void main() {
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    teinte = gl_Color;
    lum = lumieres();
#ifdef SANS_NORMALE
    normale = vec3(0.0, 1.0, 0.0);
#else
    normale = normaleMonde();
#endif
    vec4 vue = gl_ModelViewMatrix * gl_Vertex;
    pos = monde(vue.xyz);
#if defined(OMBRES_PORTEES) && !defined(OMBRES_PIXELS)
    ombreEn = dansOmbre(pos, normale);
#endif
    gl_Position = gl_ProjectionMatrix * vue;
}
#endif

#ifdef FRAGMENT
uniform sampler2D gtexture;
uniform vec4 entityColor;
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
in vec3 normale;
#ifdef OMBRES_PORTEES
#include "/lib/ombre.glsl"
#ifdef OMBRES_PIXELS
#include "/lib/pixel.glsl"
#else
in vec3 ombreEn;
#endif
#endif

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
    vec4 t = texture(gtexture, uv) * teinte;
    if (t.a < 0.1) {
        discard;
    }
#ifdef ENTITE
    t.rgb = mix(t.rgb, entityColor.rgb, entityColor.a);
#endif
    vec3 c = t.rgb * t.rgb;
    vec3 n = normalize(normale);
    float direct = 0.0;
#ifdef SOLEIL
#ifdef SANS_NORMALE
    direct = 0.55;
#else
    direct = max(dot(n, dirLumiere), 0.0);
#endif
    direct *= smoothstep(0.02, 0.22, lum.y);
#ifdef OMBRES_PORTEES
#ifdef OMBRES_PIXELS
    vec3 ici = auPixel(pos, uv);
    if (direct > 0.004) {
        direct *= ombre(dansOmbre(ici, n));
    }
#else
    if (direct > 0.004) {
        direct *= ombre(ombreEn);
    }
#endif
#endif
#endif
    vec3 l = eclaire(lum, n, 1.0, direct, pos);
#ifdef EMISSION
    // pleine lumiere partout : ce modele brille de lui-meme (ecrans, lampes, energie), sans virer a l'orange des torches
    l = mix(l, vec3(1.25), smoothstep(0.985, 1.0, lum.x) * 0.85);
#endif
    sortie = vec4(brume(c * l, pos), t.a);
}
#endif
