// L'eau, et les autres blocs translucides (verre teinte, glace, miel, fluides des mods).
#include "/lib/reglages.glsl"
#include "/lib/bruit.glsl"

#ifdef SOMMET
#include "/lib/sommet.glsl"
in vec4 mc_Entity;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;

out vec2 uv;
out vec4 teinte;
out vec2 lum;
out vec3 pos;
out vec2 onde;
flat out vec3 normale;
flat out float estEau;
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
    estEau = float(mc_Entity.x == EAU);
    vec3 m = pos + cameraPosition;
    onde = m.xz + m.y * 0.7;
#ifdef VAGUES
    if (estEau > 0.5 && normale.y > 0.5) {
        pos.y += (sin(m.x * 0.55 + frameTimeCounter * 1.25) + sin(m.z * 0.71 - frameTimeCounter * 1.05)) * 0.022 * lum.y;
        vue = mat3(gbufferModelView) * (pos - gbufferModelViewInverse[3].xyz);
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
uniform sampler2D depthtex1;
uniform float alphaTestRef;
uniform float frameTimeCounter;
uniform float near;
uniform float far;
uniform vec3 dirLumiere;
#ifdef SOLEIL
#include "/lib/ciel.glsl"
#endif
#include "/lib/lumiere.glsl"
#include "/lib/brume.glsl"
#include "/lib/vagues.glsl"
#include "/lib/eau.glsl"
#if REFLETS == 2
#include "/lib/reflets.glsl"
#endif

in vec2 uv;
in vec4 teinte;
in vec2 lum;
in vec3 pos;
in vec2 onde;
flat in vec3 normale;
flat in float estEau;
#ifdef OMBRES_PORTEES
#include "/lib/ombre.glsl"
in vec3 ombreEn;
#endif

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

float profond(float z) {
    return near * far / (far - z * (far - near));
}

void main() {
    vec4 t = texture(gtexture, uv);
    float direct = 0.0;
#ifdef SOLEIL
    direct = max(dot(normale, dirLumiere), 0.0) * smoothstep(0.02, 0.22, lum.y);
#ifdef OMBRES_PORTEES
    if (direct > 0.004) {
        direct *= ombre(ombreEn);
    }
#endif
#endif
    if (estEau < 0.5) {
        t *= teinte;
        if (t.a < alphaTestRef) {
            discard;
        }
        vec3 c = t.rgb * t.rgb;
        sortie = vec4(brume(c * eclaire(lum, normale, 1.0, direct, pos), pos), t.a);
        return;
    }
    float d = length(pos);
    vec3 v = pos / d;
    vec3 n = normale;
#ifdef VAGUES
    if (abs(n.y) > 0.5) {
        n = vagues(onde, d) * sign(n.y);
    }
#endif
    // l'epaisseur d'eau que le regard traverse, du dessus jusqu'au fond
    float fond = profond(texelFetch(depthtex1, ivec2(gl_FragCoord.xy), 0).r);
    float ici = profond(gl_FragCoord.z);
    float eau = max(fond - ici, 0.0) * d / ici;
    float opaque = opaciteEau(eau);
    vec3 l = eclaire(lum, vec3(0.0, 1.0, 0.0), 1.0, direct, pos);
    vec3 corps = couleurEau(teinte.rgb) * l;
    float mat = max(-dot(v, n), 0.0);
    float f = 1.0 - mat;
    f *= f * f * f * f;
    f = 0.025 + 0.975 * f;
    if (isEyeInWater == 1) {
        // vue d'en dessous : une surface claire, a peine teintee
        sortie = vec4(brume(corps * 2.5, pos), 0.45);
        return;
    }
    vec3 r = reflect(v, n);
    r.y = abs(r.y);
#if defined(SOLEIL) && REFLETS > 0
#if MONDE == TERRE
    vec3 miroir = ciel(r) * lum.y * lum.y;
#else
    vec3 miroir = lumCiel * 0.35 * lum.y;
#endif
#if REFLETS == 2
    vec4 proche = refletEcran(pos, r);
    miroir = mix(miroir, proche.rgb, proche.a);
#endif
    float eclat = max(dot(r, dirLumiere), 0.0);
    eclat *= eclat;
    eclat *= eclat;
    eclat *= eclat;
    eclat *= eclat;
    eclat *= eclat;
    eclat *= eclat;
    miroir += lumDirecte * eclat * eclat * 2.4 * smoothstep(0.0, 0.05, direct);
#else
    vec3 miroir = l * 0.10;
    f *= 0.6;
#endif
    // un lisere d'ecume au bord
    float ecume = (1.0 - smoothstep(0.0, 0.22, eau)) * 0.20 * float(fond < far * 0.98);
    corps = mix(corps, l * 0.55, ecume);
    opaque = max(opaque, ecume);
    float a = 1.0 - (1.0 - opaque) * (1.0 - f);
    vec3 c = (corps * opaque * (1.0 - f) + miroir * f) / max(a, 0.001);
    sortie = vec4(brume(c, pos), a);
}
#endif
