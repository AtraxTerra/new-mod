// Le soleil, la lune, et les ciels dessines par les mods.
#include "/lib/reglages.glsl"

#ifdef SOMMET
out vec2 uv;
out vec4 teinte;

void main() {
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

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
#if MONDE == FIN
    // voute.glsl s'en charge
    discard;
#endif
    vec4 c = texture(gtexture, uv) * teinte;
#if MONDE != ESPACE && MONDE != PLANETE
    c.rgb *= c.rgb;
#endif
#if MONDE == TERRE
    if (renderStage == MC_RENDER_STAGE_SUN) {
        c.rgb *= vec3(9.0, 7.6, 5.4);
    } else if (renderStage == MC_RENDER_STAGE_MOON) {
        c.rgb *= 1.6;
    }
#endif
    sortie = c;
}
#endif
