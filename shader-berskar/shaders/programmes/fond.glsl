// Avant tout le reste : le fond de l'image, a la couleur du brouillard. Le jeu l'y met telle quelle ; la lumiere, ici, se
// compte au carre : sans cette passe, le bord du monde charge serait plus clair que le brouillard qui y mene.
#include "/lib/reglages.glsl"
#ifdef SOMMET
#include "/programmes/plein_ecran.glsl"
#endif
#ifdef FRAGMENT
uniform vec3 fogColor;
/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;
void main() {
    sortie = vec4(fogColor * fogColor, 1.0);
}
#endif
