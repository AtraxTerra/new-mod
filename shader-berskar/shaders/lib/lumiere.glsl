// La lumiere sur une surface : le ciel, le soleil ou la lune, les torches.
uniform float nightVision;
uniform vec3 torche;
#ifdef TORCHE_MAIN
uniform int heldBlockLightValue;
uniform int heldBlockLightValue2;
#endif
#ifdef SOLEIL
#if MONDE == PLANETE
uniform float lumCielAir;
#define lumCiel (lumCielAir * (0.30 + 0.70 * air()))
#else
uniform vec3 lumCiel;
#endif
uniform vec3 lumDirecte;
#endif
#if MONDE == AILLEURS
uniform sampler2D lightmap;
#endif

// l : lumiere des blocs et du ciel, de 0 a 1 ; n : la normale dans le monde ; direct : part du soleil recue, ombre comprise
vec3 eclaire(vec2 l, vec3 n, float ao, float direct, vec3 pos) {
#ifdef TORCHE_MAIN
    float tenue = float(max(heldBlockLightValue, heldBlockLightValue2));
    if (tenue > 0.0) {
        l.x = max(l.x, clamp((tenue - length(pos) * 1.35) * 0.0667, 0.0, 1.0));
    }
#endif
    float b = l.x * l.x;
    b *= 0.30 + 0.95 * b;
    vec3 bloc = torche * b;
#ifdef SOLEIL
    float c = l.y * l.y;
    vec3 total = lumCiel * (c * (0.80 + 0.20 * n.y)) * ao + lumDirecte * direct;
#if STYLE == 1
    // a l'interieur, le jour a rebondi sur les murs : il y perd son bleu
    total *= mix(vec3(1.30, 1.04, 0.80), vec3(1.0), min(c + direct, 1.0));
#endif
#if MONDE == PLANETE
    total *= 0.70 + 0.30 * air();
#endif
    // en plein jour, une torche se voit a peine
    total += bloc * ao / (1.0 + dot(total, vec3(0.9)));
    total += vec3(0.0065, 0.0070, 0.0085) * ao;
#elif MONDE == NETHER
    vec3 total = vec3(0.44, 0.285, 0.215) * (0.75 + 0.25 * n.y) * ao + bloc * ao;
#elif MONDE == FIN
    vec3 total = vec3(0.225, 0.175, 0.30) * (0.70 + 0.30 * n.y) * ao + vec3(0.36, 0.30, 0.46) * max(dot(n, vec3(0.35, 0.80, 0.48)), 0.0)
            + bloc * ao;
#else
    // ailleurs, chaque monde garde la lumiere que son mod lui a donnee
    vec3 total = texture(lightmap, l * 0.9375 + 0.03125).rgb;
    total *= total * ao * 1.35;
    vec3 k = n * n;
    total *= k.x * 0.62 + k.y * (n.y > 0.0 ? 1.0 : 0.52) + k.z * 0.82;
    total += bloc * ao * 0.35;
#endif
    return total + vec3(0.30, 0.34, 0.36) * nightVision * ao;
}
