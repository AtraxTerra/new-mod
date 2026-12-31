// Le vide de l'End : un violet profond, plus clair vers l'horizon, des voiles, et des etoiles rondes.
vec3 cielFin(vec3 d) {
    float e = 1.0 - abs(d.y);
    e *= e;
    e *= e;
    float voile = 0.5 + 0.5 * sin(dot(d, vec3(3.1, 4.7, 2.3)) + 1.8 * sin(dot(d, vec3(-2.2, 3.4, 5.1))));
    vec3 c = vec3(0.0075, 0.0050, 0.0125) + vec3(0.0230, 0.0105, 0.0380) * e + vec3(0.0065, 0.0025, 0.0115) * voile * voile;
    // une etoile par case, sur les faces d'un cube : une sur trois se voit
    vec3 a = abs(d);
    float m = max(a.x, max(a.y, a.z));
    vec3 p = d / m;
    vec2 f = m == a.x ? p.yz : (m == a.y ? p.xz : p.xy);
    float face = m == a.x ? 1.0 : (m == a.y ? 2.0 : 3.0);
    face *= p.x + p.y * 1.7 + p.z * 2.3 > 0.0 ? 1.0 : -1.0;
    vec2 g = f * 38.0;
    vec2 i = floor(g);
    vec3 h = fract(sin(vec3(dot(i, vec2(12.9898, 78.233)), dot(i, vec2(39.346, 11.135)), dot(i, vec2(73.156, 52.235))) + face * 7.31) * 43758.547);
    float r = length(g - i - 0.12 - 0.76 * h.xy);
    float vive = max(h.z * 3.0 - 2.0, 0.0);
    return c + mix(vec3(0.62, 0.45, 0.95), vec3(0.95, 0.85, 0.80), h.x) * (vive * vive * smoothstep(0.075, 0.0, r) * 1.6);
}
