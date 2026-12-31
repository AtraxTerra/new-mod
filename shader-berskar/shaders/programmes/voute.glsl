// Le ciel, une fois le monde pose. Celui des planetes est dessine par leur mod, aux couleurs de l'ecran : ici elles redeviennent
// de la lumiere, et ce qui est presque blanc (le soleil, les etoiles) eblouit. Celui de l'End, des mods l'effacent : il se fait ici.
#include "/lib/reglages.glsl"
#ifdef SOMMET
#include "/programmes/plein_ecran.glsl"
#endif
#ifdef FRAGMENT
uniform sampler2D colortex0;
uniform sampler2D depthtex0;
#ifdef DISTANT_HORIZONS
uniform sampler2D dhDepthTex0;
#endif
#if MONDE == FIN
#include "/lib/ciel_fin.glsl"
uniform mat4 gbufferProjectionInverse;
uniform mat4 gbufferModelViewInverse;
in vec2 uv;
#endif
/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
    ivec2 p = ivec2(gl_FragCoord.xy);
    vec3 c = texelFetch(colortex0, p, 0).rgb;
    bool vide = texelFetch(depthtex0, p, 0).r == 1.0;
#ifdef DISTANT_HORIZONS
    vide = vide && texelFetch(dhDepthTex0, p, 0).r == 1.0;
#endif
    if (vide) {
#if MONDE == FIN
        vec4 v = gbufferProjectionInverse * vec4(uv * 2.0 - 1.0, 1.0, 1.0);
        c = cielFin(normalize(mat3(gbufferModelViewInverse) * (v.xyz / v.w)));
#else
        float l = min(c.r, min(c.g, c.b));
        c *= c * (1.0 + 7.0 * smoothstep(0.86, 1.0, l));
#endif
    }
    sortie = vec4(c, 1.0);
}
#endif
