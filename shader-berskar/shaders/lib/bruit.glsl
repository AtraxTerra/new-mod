// Un grain regulier d'un pixel a l'autre : pour casser les aplats et tourner les prises d'ombre.
float grain(vec2 p) {
    return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
}

// Les images de travail tiennent sur 32 bits par pixel : un degrade y ferait des marches. Ce grain, d'une marche, les efface.
vec3 fondu(vec3 c, vec2 p) {
    return c * (1.0 + (grain(p) - 0.5) * vec3(0.016, 0.016, 0.032));
}

// Seize valeurs reparties sur quatre pixels par quatre, chacune une fois : la moyenne des seize est exacte, sans motif restant.
float quadrille(vec2 p) {
    ivec2 i = ivec2(p) & 3;
    int j = i.x ^ i.y;
    return (float((j & 1) * 8 + (i.y & 1) * 4 + (j & 2) + (i.y >> 1)) + 0.5) * 0.0625;
}
