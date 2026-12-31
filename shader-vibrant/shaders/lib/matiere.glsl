// Les metaux et les pierres polies : le ciel, le soleil et les torches s'y refletent, pixel de texture par pixel de texture.
// mat : la surface deja eclairee ; c : sa couleur ; ici : le centre du pixel de texture ; direct : le soleil recu, ombre comprise
vec3 brille(vec3 mat, vec3 c, vec2 lum, vec3 n, vec3 ici, vec2 uv, float direct, bool metal) {
    // chaque pixel de la texture est poli un peu autrement que son voisin
    vec2 q = mod(floor(uv * vec2(textureSize(gtexture, 0))), 289.0);
    vec3 h = fract(sin(vec3(dot(q, vec2(12.9898, 78.233)), dot(q, vec2(39.346, 11.135)), dot(q, vec2(73.156, 52.235)))) * 43758.547);
    vec3 v = normalize(ici);
    vec3 m = normalize(n + (h - 0.5) * (metal ? 0.13 : 0.05));
    vec3 r = reflect(v, m);
    float f = 1.0 - max(-dot(v, m), 0.0);
    f *= f * f * f * f;
    float dehors2 = lum.y * lum.y;
#ifdef AIR
    vec3 autour = mix(lumCiel * 0.30, ciel(r), smoothstep(-0.25, 0.10, r.y)) * dehors2;
#elif defined(SOLEIL)
    vec3 autour = lumCiel * 0.6 * dehors2;
#else
    vec3 autour = mat * 0.5;
#endif
    autour += torche * (lum.x * lum.x * lum.x * 0.22);
#ifdef SOLEIL
    float s = max(dot(r, dirLumiere), 0.0);
    s *= s;
    s *= s;
    s *= s;
    s *= s;
    if (!metal) {
        s *= s * s;
    }
    autour += lumDirecte * (direct * s * (metal ? 0.9 : 2.0));
#endif
    if (metal) {
        vec3 k = c + (1.0 - c) * f * 0.7;
        return mat * 0.45 + autour * k * (0.45 + 0.40 * h.x);
    }
    float k = 0.045 + 0.45 * f;
    return mat * (1.0 - k) + autour * k * (0.6 + 0.8 * h.x);
}
