// Ce qui se dessine sans lumiere : contours, eclairs, faisceaux, yeux, reflets d'enchantement, fissures.
#include "/lib/reglages.glsl"

#ifdef SOMMET
uniform mat4 gbufferModelViewInverse;
out vec2 uv;
out vec4 teinte;
out vec3 pos;

void main() {
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    teinte = gl_Color;
    vec4 vue = gl_ModelViewMatrix * gl_Vertex;
    pos = mat3(gbufferModelViewInverse) * vue.xyz + gbufferModelViewInverse[3].xyz;
    gl_Position = gl_ProjectionMatrix * vue;
}
#endif

#ifdef FRAGMENT
uniform sampler2D gtexture;
uniform float alphaTestRef;
#ifdef SOLEIL
#include "/lib/ciel.glsl"
#endif
#include "/lib/brume.glsl"
in vec2 uv;
in vec4 teinte;
in vec3 pos;

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
#ifdef SANS_TEXTURE
    vec4 c = teinte;
#else
    vec4 c = texture(gtexture, uv) * teinte;
#endif
    if (c.a < alphaTestRef) {
        discard;
    }
#ifdef MULTIPLIE
    // les fissures multiplient ce qu'elles couvrent : ni lumiere ni brume
    sortie = c;
#else
    c.rgb *= c.rgb * ECLAT;
#ifdef AJOUTE
    c.rgb *= exp(-length(pos) * 0.006);
    sortie = c;
#else
    sortie = vec4(brume(c.rgb, pos), c.a);
#endif
#endif
}
#endif
