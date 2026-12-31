// L'image avant l'eau, deux fois plus petite : le decor que l'eau reflete.
#include "/lib/reglages.glsl"
#ifdef SOMMET
#include "/programmes/plein_ecran.glsl"
#endif
#ifdef FRAGMENT
uniform sampler2D colortex0;
in vec2 uv;
/* RENDERTARGETS: 4 */
layout(location = 0) out vec4 sortie;
void main() {
    sortie = vec4(textureLod(colortex0, uv, 0.0).rgb, 1.0);
}
#endif
