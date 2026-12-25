#version 330

#moj_import <ondedechoc:onde.glsl>

// Une image d'une explosion simulee. La planche dit combien la fumee cache, combien elle chauffe,
// et ce qu'elle renvoie d'une lumiere venue de chacun des six cotes : film.vsh a dose ces lumieres.

uniform sampler2D Main;    // opacite, temperature, eclairee d'en haut, eclairee de face
uniform sampler2D Sides;   // de droite, de gauche, d'en bas, de dos
uniform sampler2D Motion;  // deplacement jusqu'a l'image suivante, part de terre dans la fumee
uniform sampler2D Decor;
uniform sampler2D Palette;

in vec4 place;
in vec4 world;
flat in vec4 reel;
flat in vec4 crop;
flat in vec4 smoke;
flat in vec4 dust;
flat in vec3 fromRight;
flat in vec3 fromLeft;
flat in vec3 fromTop;
flat in vec3 fromBelow;
flat in vec3 fromFront;
flat in vec3 fromBehind;

out vec4 fragColor;

const float BALL = 1.3; // le cadre d'une boule fait 1,3 fois son rayon

// une place dans une image de la planche ; la hauteur monte, les lignes de l'image descendent
vec2 cell(vec2 at, float n) {
    vec2 c = vec2(mod(n, crop.z), floor(n / crop.z));
    at = clamp(at, 0.004, 0.996);
    return (c + vec2(at.x, 1.0 - at.y)) / crop.z;
}

// rien ne s'arrete net au bord du cadre ; la poussiere, plus diffuse, s'y efface de plus loin
float within(vec2 at) {
    float edge = dust.a > 0.0 ? 0.04 : 0.28;
    float foot = reel.z > 1.5 ? smoothstep(0.0, edge, at.y) : 1.0;
    return smoothstep(0.0, edge, min(at.x, 1.0 - at.x)) * smoothstep(0.0, min(edge, 0.12), 1.0 - at.y) * foot;
}

// le corps noir : le rouge, puis le vert, puis le bleu, chacun a son rythme
vec3 glow(float heat, float row) {
    float t = 0.30 + 0.80 * heat;
    vec3 hot = exp(10.06 * vec3(1.0, 1.150, 1.383) * (1.0 - 1.0 / t)) * vec3(1.0, 0.50, 0.16) * 24.0;
    if (row > 0.5) {
        // les feux de NTM qui n'existent pas dans la nature : une autre couleur, et pas d'eblouissement qui la noierait
        vec3 tone = texture(Palette, vec2(clamp(0.28 + 0.56 * heat, 0.0, 0.99), (row + 0.5) / 16.0)).rgb;
        hot = tone * tone * 3.4 * (1.0 - exp(-hot.r * 0.6));
    }
    return hot;
}

void main() {
    float half_ = world.w;
    bool aloft = reel.z > 1.5;
    bool ball = reel.z > 2.5;
    float a = min(floor(reel.x), place.z);
    float b = min(a + 1.0, place.z);
    float k = clamp(reel.x - a, 0.0, 1.0);
    vec2 p = vec2(place.x * 0.5 * reel.y, place.y + crop.w);
    // sous le niveau du sol, le reflet de ce qui est dessus, qui s'efface en descendant ;
    // la derniere rangee avant le sol est a moitie vide : on passe par-dessus
    float up = aloft ? p.y : abs(p.y) + 0.007;
    float bowl = -p.y / sqrt(max(1.0 - place.x * place.x, 0.04));
    float sunk = aloft ? 1.0 : 1.0 - max(smoothstep(0.0, 0.18, bowl), smoothstep(0.0, 5.0, bowl * 2.0 * half_));
    vec2 ua = vec2(p.x * crop.x + 0.5, up * crop.x - crop.w);
    vec2 ub = vec2(p.x * crop.y + 0.5, up * crop.y - crop.w);
    // chaque image glisse vers l'autre le long de son mouvement, au lieu de se fondre sur place
    vec3 ma = texture(Motion, cell(ua, a)).rgb;
    vec3 mb = texture(Motion, cell(ub, b)).rgb;
    ua -= (ma.rg * 2.0 - 1.0) * place.w * k;
    ub += (mb.rg * 2.0 - 1.0) * place.w * (1.0 - k);
    float ia = within(ua) * (1.0 - k) * sunk;
    float ib = within(ub) * k * sunk;
    vec4 body = texture(Main, cell(ua, a)) * ia + texture(Main, cell(ub, b)) * ib;
    float alpha = body.r;
    if (alpha < 0.003 && body.g < 0.05) discard;
    vec4 sides = texture(Sides, cell(ua, a)) * ia + texture(Sides, cell(ub, b)) * ib;
    float earth = mix(ma.b, mb.b, k);

    // les six eclairages sont ranges en racine carree
    vec2 lit = body.ba * body.ba;
    sides *= sides;
    vec3 light = fromRight * sides.r + fromLeft * sides.g + fromTop * lit.x + fromBelow * sides.b + fromFront * lit.y + fromBehind * sides.a;
    vec3 color = mix(smoke.rgb * smoke.rgb, dust.rgb * dust.rgb, earth) * light;
    if (dust.a > 0.0) {
        color += glow(body.g, reel.w) * dust.a * 4.0;
    }

    // l'image est plate, l'explosion ne l'est pas : elle bombe vers nous, et le terrain y entre sans arete
    float along = dot(world.xyz, CamForward.xyz);
    float deep = half_ * 0.45 * sqrt(max(1.0 - place.x * place.x, 0.0)) * (1.0 - 0.45 * clamp(p.y, 0.0, 1.0));
    float soft = max(half_ * 0.16, min(half_ * 0.6, 1.6));
    if (ball) {
        vec2 c = vec2(place.x, p.y * 2.0) * BALL;
        deep = half_ / BALL * sqrt(max(1.0 - dot(c, c), 0.0));
        soft = half_ * 0.05;
    }
    vec3 decor = texture(Decor, gl_FragCoord.xy * Screen.zw).rgb;
    vec2 open = clamp((decor.xy - along + deep) / soft, 0.0, 1.0);
    float seen = smoothstep(0.0, 1.0, mix(open.x, open.y, decor.z)) * clamp((along - 0.4) / (half_ * 0.2 + 0.6), 0.0, 1.0) * smoke.a;

    if (dust.a <= 0.0 && FarInfo.w < 0.5) {
        // la poussiere s'efface avec le terrain au bord du monde charge, sinon elle flotterait dans le ciel
        seen *= 1.0 - smoothstep(Fade.x - half_, Fade.y - half_, max(length(world.xz), abs(world.y)));
    }

    float dist = length(world.xyz);
    float far = max(0.60 * (1.0 - exp(-dist / Haze.a)), onde_murk(dist));
    color = mix(color, Haze.rgb * Haze.rgb * alpha, far);
    fragColor = vec4(color * seen, alpha * seen);
}
