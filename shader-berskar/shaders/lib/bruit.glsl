// Un grain regulier d'un pixel a l'autre : pour casser les aplats et tourner les prises d'ombre.
float grain(vec2 p) {
    return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
}
