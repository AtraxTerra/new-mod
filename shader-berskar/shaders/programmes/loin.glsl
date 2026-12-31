// Le relief lointain de Distant Horizons (LOINTAIN_EAU : ses mers et ses lacs).
#include "/lib/reglages.glsl"
#include "/lib/bruit.glsl"

#ifdef SOMMET
uniform mat4 gbufferModelViewInverse;
uniform mat4 gbufferModelView;
uniform vec3 shadowLightPosition;
uniform vec3 cameraPosition;
out vec3 lieu;
out vec4 teinte;
out vec2 lum;
out vec3 pos;
flat out vec3 normale;
flat out vec2 recoit;

void main() {
    teinte = gl_Color;
    lum = clamp((gl_TextureMatrix[1] * gl_MultiTexCoord1).xy * 1.0666667 - 0.0333333, 0.0, 1.0);
    vec4 vue = gl_ModelViewMatrix * gl_Vertex;
    pos = mat3(gbufferModelViewInverse) * vue.xyz + gbufferModelViewInverse[3].xyz;
    normale = normalize(mat3(gbufferModelViewInverse) * (gl_NormalMatrix * gl_Normal));
    // la place dans le monde, un rien sous la surface : elle choisit le grain de la texture
    lieu = pos + cameraPosition - normale * 0.05;
    recoit.x = max(dot(mat3(gbufferModelView) * normale, shadowLightPosition) * 0.01, 0.0);
    recoit.y = float(dhMaterialId == DH_BLOCK_ILLUMINATED) + 2.0 * float(dhMaterialId == DH_BLOCK_WATER)
            + 4.0 * float(dhMaterialId == DH_BLOCK_LEAVES);
    gl_Position = gl_ProjectionMatrix * vue;
}
#endif

#ifdef FRAGMENT
uniform float far;
#ifdef LOINTAIN_EAU
uniform sampler2D depthtex0;
uniform sampler2D dhDepthTex1;
uniform float dhNearPlane;
uniform float dhFarPlane;
uniform vec3 dirLumiere;
#include "/lib/eau.glsl"

float profond(float z) {
    return dhNearPlane * dhFarPlane / (dhFarPlane - z * (dhFarPlane - dhNearPlane));
}
#endif
#ifdef SOLEIL
#include "/lib/ciel.glsl"
#endif
#include "/lib/lumiere.glsl"
#include "/lib/brume.glsl"
in vec3 lieu;
in vec4 teinte;
in vec2 lum;
in vec3 pos;
flat in vec3 normale;
flat in vec2 recoit;

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
    // le vrai terrain prend le relais avant le bord des chunks charges, en fondu
    float d = length(pos.xz);
    if (d < far - 26.0 + 14.0 * grain(gl_FragCoord.xy)) {
        discard;
    }
#ifdef LOINTAIN_EAU
    if (texelFetch(depthtex0, ivec2(gl_FragCoord.xy), 0).r < 1.0) {
        discard;
    }
#endif
    vec3 c = teinte.rgb * teinte.rgb;
    float direct = 0.0;
#ifdef SOLEIL
    // une feuille lointaine laisse passer la lumiere comme une proche
    float face = recoit.y > 3.5 ? recoit.x * 0.45 + 0.42 : recoit.x;
    direct = face * smoothstep(0.02, 0.22, lum.y);
#endif
    vec3 l = eclaire(lum, normale, 0.92, direct, pos);
#ifdef LOINTAIN_EAU
    if (recoit.y > 1.5 && recoit.y < 2.5) {
        vec3 v = normalize(pos);
        float f = 1.0 - abs(v.y);
        f *= f * f * f * f;
        f = 0.025 + 0.80 * f;
        // l'image de l'eau, moyennee par Distant Horizons, a deja assombri la teinte du biome
        vec3 corps = couleurEau(min(teinte.rgb * 1.35, 1.0)) * l;
        float ici = profond(gl_FragCoord.z);
        float opaque = opaciteEau(max(profond(texelFetch(dhDepthTex1, ivec2(gl_FragCoord.xy), 0).r) - ici, 0.0) * length(pos) / ici * 1.6 + 1.2);
#if MONDE == TERRE && REFLETS > 0
        vec3 r = vec3(v.x, abs(v.y) + 0.02, v.z);
        float e = max(dot(normalize(r), dirLumiere), 0.0);
        e *= e;
        e *= e;
        e *= e;
        e *= e;
        e *= e;
        float a = 1.0 - (1.0 - opaque) * (1.0 - f);
        corps = (corps * opaque * (1.0 - f) + (ciel(r) * lum.y * lum.y + lumDirecte * e * 0.35) * f) / a;
        opaque = a;
#endif
        sortie = vec4(brume(corps, pos), opaque);
        return;
    }
#endif
    if (recoit.y > 0.5 && recoit.y < 1.5) {
        l += 1.2;
    }
    // la-bas une couleur par bloc, ici une texture : un grain qui s'efface avec la distance fait le raccord
    vec3 q = floor(lieu * 5.0);
    float g = fract(sin(dot(mod(q, 289.0), vec3(12.9898, 78.233, 37.719))) * 43758.547) - 0.5;
    c *= 1.0 + g * 0.55 * clamp(1.0 - d * 0.0028, 0.0, 1.0);
    sortie = vec4(brume(c * l, pos), teinte.a);
}
#endif
