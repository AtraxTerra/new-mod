#version 330

#moj_import <ondedechoc:onde.glsl>

uniform sampler2D Noise;   // relief, detail fin, pente du relief
uniform sampler2D Palette; // une ligne par feu, du froid au blanc
uniform sampler2D SceneDepth;
uniform sampler2D FarDepth;

in vec2 corner;
in vec3 world;
flat in vec4 shape;
flat in vec4 tint;
flat in vec4 macro;
flat in vec4 glow;
flat in vec4 misc;
flat in vec3 ambient;
flat in vec3 axisX;
flat in vec3 axisY;
flat in vec3 axisZ;
flat in float radius;
flat in float veil;

out vec4 fragColor;

vec3 fire(float heat, float row) {
    return texture(Palette, vec2(clamp(heat, 0.004, 0.996), (row + 0.5) / 16.0)).rgb;
}

// Le decor sous ce pixel (voir onde_decor).
vec3 decor() {
#ifdef SHARP
    vec2 at = gl_FragCoord.xy / vec2(textureSize(SceneDepth, 0));
#else
    vec2 at = gl_FragCoord.xy * Screen.zw;
#endif
    return onde_decor(texture(SceneDepth, at).r, texture(FarDepth, at).r, world / dot(world, CamForward.xyz));
}

// Ce qui reste visible devant le decor, adouci la ou la bouffee y entre.
float clear(float softness) {
    vec3 scene = decor();
    float here = dot(world, CamForward.xyz);
    vec2 open = clamp((scene.xy - here) / max(softness, 0.02), 0.0, 1.0);
    return mix(open.x, open.y, scene.z);
}

// Une sphere de plasma : la surface est retrouvee sous chaque pixel, avec ses filaments, son
// bord plus vif, et un lisere la ou elle coupe le decor.
void orb(float row) {
    float size = radius / 1.35;
    float d = length(corner) * 1.35;
    vec3 tone = mix(vec3(1.0), glow.rgb, 0.85);
    float power = shape.w;
    vec3 under = decor();
    float scene = under.z > 0.5 ? under.y : under.x;
    if (d >= 1.0) {
        float halo = pow(clamp((1.35 - d) / 0.35, 0.0, 1.0), 2.5) * 0.55 * clear(size * 0.3);
        fragColor = vec4(glow.rgb * halo * power * veil, 0.0);
        return;
    }
    float h = sqrt(1.0 - d * d);
    vec2 c = corner * 1.35;
    vec3 n = axisX * c.x + axisY * c.y + axisZ * h;
    vec3 center = world - (axisX * corner.x + axisY * corner.y) * radius;
    float front = dot(center + n * size, CamForward.xyz);
    float back = dot(center + (n - axisZ * 2.0 * h) * size, CamForward.xyz);
    if (front < 0.0) front = 0.0;
    float open = clamp((scene - front) / (size * 0.06 + 0.05), 0.0, 1.0);
    float inside = clamp((min(scene, back) - front) / max(size, 0.1), 0.0, 2.0) * 0.5;
    if (open <= 0.0) discard;

    // la surface tourne ; deux reliefs croises dessinent les filaments
    float s = sin(shape.x);
    float k = cos(shape.x);
    vec3 m = vec3(n.x * k - n.z * s, n.y, n.x * s + n.z * k);
    vec2 a = vec2(atan(m.z, m.x) / 6.2831853, m.y * 0.32);
    vec2 slide = vec2(Clock.x * 0.021, -Clock.x * 0.034);
    float one = texture(Noise, a * vec2(2.0, 1.6) + slide + shape.y).r;
    float two = texture(Noise, a.yx * vec2(1.9, 3.0) - slide * 1.7 + 0.37).r;
    float vein = pow(1.0 - clamp(abs(one - two) * 3.4, 0.0, 1.0), 5.0);
    float cloud = texture(Noise, a * vec2(1.0, 0.8) - slide * 0.6).r;
    float rim = pow(1.0 - h, 2.2);
    float cut = 1.0 - clamp(abs(scene - front) / (size * 0.09 + 0.25), 0.0, 1.0);

    float hot = clamp(0.30 + 0.45 * rim + 0.35 * cloud, 0.0, 1.0);
    vec3 plasma = misc.z > 0.5 ? glow.rgb * (0.35 + hot) : fire(hot, row);
    vec3 light = plasma * (0.55 + 1.1 * rim + 0.35 * cloud) + tone * vein * 1.6 + tone * cut * 1.8;
    float body = clamp((0.42 + 0.45 * rim + 0.18 * cloud) * (0.35 + 0.65 * inside) + vein * 0.3, 0.0, 0.94) * open;
    // la bulle electromagnetique n'est que lumiere : on voit au travers
    fragColor = vec4(light * power * open * (0.45 + 0.55 * inside + cut), misc.y > 0.5 ? body : 0.0) * veil;
}

void main() {
    float r2 = dot(corner, corner);
    int kind = int(misc.w * 255.0 + 0.5);
    float row = floor(glow.a * 255.0 + 0.5);

    if (kind == 1) {
        // un halo : tout en lumiere, sans rien cacher
        if (r2 > 1.0) discard;
        float fall = (1.0 - r2) * (1.0 - r2);
        float core = exp(-r2 * 9.0) * fall * 0.75 + fall * fall * 0.25;
        float a = core * tint.a * clear(radius * 0.35);
        fragColor = vec4(tint.rgb * shape.w * a * 4.0, 0.0);
        return;
    }
    if (kind == 2) {
        // un trait de feu, la tete plus vive que la queue
        float across = 1.0 - abs(corner.x);
        float along = smoothstep(-1.0, 0.7, corner.y) * smoothstep(1.0, 0.8, corner.y);
        float a = across * across * along * tint.a * clear(0.2);
        fragColor = vec4(fire(shape.w, row) * tint.rgb * a * (1.2 + 3.0 * shape.w), 0.0);
        return;
    }
    if (kind == 3) {
        // un flocon de cendre, ou une braise qui rougeoie
        vec2 p = abs(corner);
        if (max(p.x, p.y) > 0.82) discard;
        float a = tint.a * clear(0.05);
        vec3 lit = tint.rgb * ambient;
        fragColor = vec4(lit * a + fire(shape.w, row) * shape.w * 2.5 * a, a);
        return;
    }

    if (r2 > 1.0) discard;
    if (kind == 4) {
        orb(row);
        return;
    }
    float turn = shape.x;
    mat2 spin = mat2(cos(turn), sin(turn), -sin(turn), cos(turn));
    vec2 q = spin * corner;
    vec2 seed = vec2(fract(shape.y * 7.13), fract(shape.y * 13.71));
    float drift = Clock.x * 0.011;

    // deux echelles de relief qui glissent l'une sur l'autre : la bouffee bouillonne
    vec4 broad = texture(Noise, q * 0.19 + seed + vec2(drift, -drift * 0.7));
    vec4 fine = texture(Noise, q * 0.47 - seed.yx + vec2(-drift * 1.6, drift));
    float relief = broad.r * 0.64 + fine.r * 0.36;
    float bump = misc.z;

    // le contour suit le relief : sans cela, chaque bouffee se verrait comme une boule
    vec2 warp = ((broad.ba - 0.5) * 1.5 + (fine.ba - 0.5) * 0.8) * (0.34 + bump * 0.50);
    vec2 ball = corner * 1.16 + warp * spin;
    float b2 = dot(ball, ball);
    if (b2 > 1.0) discard;
    float h = sqrt(1.0 - b2);

    // la matiere : une boule que le relief creuse, et que l'usure ronge par les creux
    float body = h * 0.90 + (relief - 0.5) * (0.60 + bump * 0.85);
    float worn = shape.z * 1.25 + 0.13;
    // vue de tout pres, une bouffee n'a plus de bord net
    float close = clamp(radius / max(length(world), 1.0) - 0.15, 0.0, 1.0);
    float soft = mix(0.55, 0.20, bump) + shape.z * 0.25 + close * 0.45;
    float a = smoothstep(worn, worn + soft, body) * smoothstep(1.0, 0.84, b2) * smoothstep(1.0, 0.85, r2);
    a *= tint.a * veil * clear(radius * 0.45);
    if (a < 0.004) discard;

    // la forme : la boule, son relief, et la masse a laquelle elle appartient
    vec2 slope = ((broad.ba - 0.5) * 1.7 + (fine.ba - 0.5) * 1.3) * (0.35 + bump * 0.9);
    slope = slope * spin;
    vec3 n = normalize(vec3(ball * 0.90 - slope, h * 0.75 + 0.22));
    vec3 normal = axisX * n.x + axisY * n.y + axisZ * n.z;
    normal = normalize(mix(normal, macro.xyz, macro.w));

    // la lumiere : le soleil enveloppe un peu la fumee, et la traverse sur ses bords
    float facing = dot(normal, SunDir.xyz);
    float sun = clamp((facing + 0.45) / 1.45, 0.0, 1.0);
    float through = pow(clamp(dot(axisZ, -SunDir.xyz), 0.0, 1.0), 4.0) * (1.0 - h) * 0.6;
    float up = normal.y * 0.5 + 0.5;
    float hollow = mix(1.0, 0.45 + 0.85 * relief, bump);
    vec3 light = ambient * (SunColor.rgb * (sun * sun * 0.75 + sun * 0.25 + through) + mix(GroundLight.rgb, SkyLight.rgb, up));
    vec3 lit = tint.rgb * light * hollow;

    // le foyer eclaire les faces tournees vers lui (macro pointe vers l'exterieur)
    lit += tint.rgb * glow.rgb * 3.0 * hollow * clamp(0.55 - 0.45 * dot(normal, macro.xyz), 0.05, 1.0);

    // le feu : il se refroidit par la surface, les creux restent rouges plus longtemps
    float heat = shape.w;
    if (heat > 0.004) {
        float inner = heat * (1.12 + 0.55 * h) - (relief - 0.36) * mix(1.15, 0.25, heat * heat) - (1.0 - h) * 0.24 * (1.0 - 0.6 * heat);
        float t = clamp(inner, 0.0, 1.0);
        vec3 ember = fire(t, row) * (0.35 + 3.4 * t * t);
        lit = lit * (1.0 - 0.75 * t) + ember;
    }

    // le lointain
    float dist = length(world);
    lit = mix(lit, Haze.rgb, max(0.62 * (1.0 - exp(-dist / Haze.a)), onde_murk(dist)));

    fragColor = vec4(lit * a, a);
}
