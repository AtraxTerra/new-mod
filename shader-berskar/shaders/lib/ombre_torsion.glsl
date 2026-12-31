// Le centre de la carte d'ombres prend cinq fois plus de texels que son bord.
vec3 tord(vec3 p) {
    return vec3(p.xy / (length(p.xy) * 0.80 + 0.20), p.z * 0.25);
}
