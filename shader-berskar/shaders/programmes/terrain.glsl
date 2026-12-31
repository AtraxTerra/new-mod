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
flat out vec2 recoit;
#ifdef OMBRES_PORTEES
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
    recoit = vec2(face(normale), at_midBlock.w * 8.4667);
#ifdef DECOUPE
    float quoi = mc_Entity.x;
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
    }
#endif
#ifdef OMBRES_PORTEES
    ombreEn = dansOmbre(pos, normale);
#endif
    gl_Position = gl_ProjectionMatrix * vec4(vue, 1.0);
}
#endif

#ifdef FRAGMENT
uniform sampler2D gtexture;
uniform float alphaTestRef;
#ifdef SOLEIL
#include "/lib/ciel.glsl"
#endif
#include "/lib/lumiere.glsl"
#include "/lib/brume.glsl"

in vec2 uv;
in vec4 teinte;
in vec2 lum;
in vec3 pos;
flat in vec3 normale;
flat in vec2 recoit;
#ifdef OMBRES_PORTEES
#include "/lib/ombre.glsl"
in vec3 ombreEn;
#endif

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
    vec4 t = texture(gtexture, uv);
#ifdef DECOUPE
    if (t.a < alphaTestRef) {
        discard;
    }
#endif
    vec3 c = t.rgb * teinte.rgb;
    c *= c;
    float direct = 0.0;
#ifdef SOLEIL
    // sans ciel au-dessus, pas de soleil : une grotte ne lit jamais la carte d'ombres
    direct = recoit.x * smoothstep(0.02, 0.22, lum.y);
#ifdef OMBRES_PORTEES
    if (direct > 0.004) {
        direct *= ombre(ombreEn);
    }
#endif
#endif
    vec3 l = eclaire(lum, normale, teinte.a, direct, pos);
#ifdef EMISSION
    // un bloc qui eclaire brille lui-meme, par ses pixels clairs, et garde sa couleur : il ne se recoit pas sa propre lumiere
    if (recoit.y > 0.02) {
        float fort = max(t.r, max(t.g, t.b));
        l = mix(l, vec3(1.55), min(recoit.y * 1.4, 1.0) * fort * fort);
    }
#endif
    sortie = vec4(brume(c * l, pos), t.a);
}
#endif
