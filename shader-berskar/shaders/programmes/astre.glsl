// Le soleil, la lune, et les ciels dessines par les mods.
#include "/lib/reglages.glsl"

#ifdef SOMMET
out vec2 uv;
out vec4 teinte;
#if MONDE == FIN
uniform mat4 gbufferModelViewInverse;
out vec3 dir;
#endif

void main() {
#if MONDE == FIN
    dir = mat3(gbufferModelViewInverse) * (gl_ModelViewMatrix * gl_Vertex).xyz;
#endif
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    teinte = gl_Color;
    gl_Position = gl_ProjectionMatrix * (gl_ModelViewMatrix * gl_Vertex);
}
#endif

#ifdef FRAGMENT
uniform sampler2D gtexture;
uniform int renderStage;
in vec2 uv;
in vec4 teinte;
#if MONDE == FIN
#include "/lib/ciel_fin.glsl"
in vec3 dir;
#endif

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
#if MONDE == FIN
    sortie = vec4(cielFin(normalize(dir)), 1.0);
    return;
#endif
    vec4 c = texture(gtexture, uv) * teinte;
    c.rgb *= c.rgb;
#if MONDE == TERRE || MONDE == ESPACE
    if (renderStage == MC_RENDER_STAGE_SUN) {
        c.rgb *= vec3(9.0, 7.6, 5.4);
    } else if (renderStage == MC_RENDER_STAGE_MOON) {
        c.rgb *= 1.6;
    }
#endif
    sortie = c;
}
#endif
