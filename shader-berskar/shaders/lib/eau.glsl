// L'eau, la meme de pres et dans le relief lointain.

// La lumiere que l'eau renvoie d'elle-meme. Celle du jeu est tres bleue : on garde sa teinte (elle change avec le biome), pas
// toute sa force.
vec3 couleurEau(vec3 teinte) {
#if STYLE == 1
    return mix(teinte * teinte, vec3(0.02, 0.30, 0.38), 0.50) * 0.155;
#else
    return mix(teinte * teinte, vec3(0.03, 0.27, 0.30), 0.55) * 0.24;
#endif
}

// Ce qu'un bloc d'eau mange de chaque couleur : le rouge d'abord, d'ou le turquoise des hauts-fonds. La teinte du biome compte.
vec3 mangeEau(vec3 teinte) {
    vec3 t = teinte / max(max(teinte.r, max(teinte.g, teinte.b)), 0.01);
    return vec3(0.40, 0.085, 0.105) + (1.0 - t) * vec3(0.10, 0.10, 0.14);
}

// Ce que l'eau cache du fond, selon l'epaisseur traversee.
float opaciteEau(float epaisseur) {
    return 1.0 - 0.86 * exp(-epaisseur * 0.17);
}
