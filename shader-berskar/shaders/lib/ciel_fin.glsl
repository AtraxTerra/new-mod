// Le vide de l'End : un violet profond, plus clair vers l'horizon, et de la poussiere d'etoiles.
vec3 cielFin(vec3 d) {
    float e = 1.0 - abs(d.y);
    e *= e;
    vec3 q = floor(d * 190.0);
    float h = fract(sin(dot(q, vec3(12.9898, 78.233, 37.719))) * 43758.547);
    return vec3(0.0075, 0.0050, 0.0125) + vec3(0.0260, 0.0120, 0.0420) * e * e + smoothstep(0.9965, 1.0, h) * vec3(0.55, 0.42, 0.75);
}
