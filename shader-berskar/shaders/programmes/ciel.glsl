// La voute : un degrade, la lueur du soleil, les etoiles du jeu.
#include "/lib/reglages.glsl"
#include "/lib/bruit.glsl"

#ifdef SOMMET
uniform mat4 gbufferModelViewInverse;
out vec3 dir;
out vec4 teinte;

void main() {
    vec4 vue = gl_ModelViewMatrix * gl_Vertex;
    dir = mat3(gbufferModelViewInverse) * vue.xyz;
    teinte = gl_Color;
    gl_Position = gl_ProjectionMatrix * vue;
}
#endif

#ifdef FRAGMENT
uniform int renderStage;
uniform float rainStrength;
#ifdef AIR
#include "/lib/ciel.glsl"
uniform float dehors;
uniform int isEyeInWater;
#endif
in vec3 dir;
in vec4 teinte;

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
#ifdef AIR
#if MONDE == PLANETE
    if (renderStage != MC_RENDER_STAGE_SKY) {
        sortie = teinte;
        return;
    }
#endif
    if (renderStage == MC_RENDER_STAGE_STARS) {
        sortie = vec4(teinte.rgb * 0.75, teinte.a);
        return;
    }
    if (renderStage == MC_RENDER_STAGE_SUNSET) {
        // le degrade du jeu a l'aube : le notre l'a deja
        discard;
    }
    vec3 c = ciel(normalize(dir));
    if (isEyeInWater == 1) {
        c = vec3(0.010, 0.060, 0.105) * (0.10 + dehors * 0.90);
    }
#if MONDE == PLANETE
    // le mod dessine ses astres par-dessus, aux couleurs de l'ecran : voute.glsl rend tout a la lumiere d'un coup
    c = sqrt(c);
#endif
    sortie = vec4(c + (grain(gl_FragCoord.xy) - 0.5) * 0.0015, 1.0);
#elif MONDE == FIN
    // voute.glsl le fait, d'un coup
    discard;
#elif MONDE == ESPACE
    sortie = teinte;
#else
    sortie = vec4(teinte.rgb * teinte.rgb, teinte.a);
#endif
}
#endif
