// L'eau, la meme de pres et dans le relief lointain.

// L'eau du jeu est tres bleue : on garde sa teinte (elle change avec le biome), pas toute sa force.
vec3 couleurEau(vec3 teinte) {
    return mix(teinte * teinte, vec3(0.03, 0.27, 0.30), 0.55) * 0.24;
}

// Ce que l'eau cache du fond, selon l'epaisseur traversee.
float opaciteEau(float epaisseur) {
    return 1.0 - 0.86 * exp(-epaisseur * 0.17);
}
