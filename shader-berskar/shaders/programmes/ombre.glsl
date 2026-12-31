// La carte d'ombres. Le terrain plein n'y lit aucune texture.
#include "/lib/reglages.glsl"

#ifdef SOMMET
#include "/lib/ombre_torsion.glsl"
#ifndef PLEIN
out vec2 uv;
out float transparence;
#endif
#if defined(DECOUPE) && defined(FEUILLAGE)
in vec4 mc_Entity;
in vec4 at_midBlock;
uniform mat4 shadowModelView;
uniform mat4 shadowModelViewInverse;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;
uniform float vent;
#endif

void main() {
#ifndef PLEIN
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    transparence = gl_Color.a;
#endif
    vec4 p = gl_ModelViewMatrix * gl_Vertex;
#if defined(DECOUPE) && defined(FEUILLAGE)
    float quoi = mc_Entity.x;
    if (quoi >= FEUILLES && quoi <= HERBE_HAUTE) {
        // la meme brise que le terrain, sinon l'ombre glisserait sous l'herbe
        vec3 pos = (shadowModelViewInverse * p).xyz;
        vec3 m = pos + cameraPosition;
        float ciel = clamp(gl_MultiTexCoord1.y / 240.0, 0.0, 1.0);
        float tige = quoi == HERBE ? step(at_midBlock.y, 0.0) : 1.0;
        float phase = m.x * 0.62 + m.z * 0.81 + frameTimeCounter * 1.7;
        vec2 souffle = vec2(sin(phase) + 0.45 * sin(phase * 2.3 + m.y), cos(phase * 0.8 + 1.0) + 0.45 * sin(phase * 1.9 - m.y));
        pos.xz += souffle * (quoi == FEUILLES ? 0.022 : 0.058) * vent * tige * ciel;
        p = shadowModelView * vec4(pos, 1.0);
    }
#endif
    vec4 s = gl_ProjectionMatrix * p;
    gl_Position = vec4(tord(s.xyz), 1.0);
}
#endif

#ifdef FRAGMENT
#ifndef PLEIN
uniform sampler2D gtexture;
in vec2 uv;
in float transparence;
#endif
/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
#ifndef PLEIN
    if (texture(gtexture, uv).a * transparence < 0.35) {
        discard;
    }
#endif
    sortie = vec4(1.0);
}
#endif
