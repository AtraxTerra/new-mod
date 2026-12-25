#version 330

#moj_import <ondedechoc:onde.glsl>

// Des pixels francs : chacun a une seule couleur, prise dans la palette, et rien n'est transparent.

uniform sampler2D Shapes;   // textures/effect/puffs.png
uniform sampler2D Palette;  // textures/effect/palette.png

in vec2 corner;
flat in vec4 shape;
flat in vec4 tint;
flat in vec4 macro;
flat in ivec4 look;
flat in int kind;
flat in float cells;
flat in float radius;
flat in float along;
flat in float haze;
flat in vec3 ambient;
flat in vec3 axisX;

out vec4 fragColor;

const float TURN = 6.2831853;
// les quatre tons d'une poussiere : l'ombre un peu plus froide, la lumiere un peu plus chaude
const vec3 DUST[4] = vec3[](vec3(0.52, 0.49, 0.52), vec3(0.72, 0.70, 0.71), vec3(0.90), vec3(1.10, 1.08, 1.02));

vec3 tone(int row, int index) {
    return texelFetch(Palette, ivec2(clamp(index, 0, 7), row), 0).rgb;
}

void put(vec3 color, float front) {
    fragColor = vec4(mix(color, Haze.rgb, haze), 1.0);
    gl_FragDepth = onde_depth(max(front, 0.06));
}

float hash(float n) {
    return fract(sin(n * 127.1) * 43758.5453);
}

// L'ecart entre les deux cellules les plus proches, nul sur leur frontiere, et le numero de cette
// frontiere : on n'en allume que quelques-unes, elles dessinent des arcs.
vec2 cracks(vec3 p) {
    vec3 cell = floor(p);
    float a = 9.0;
    float b = 9.0;
    float first = 0.0;
    float second = 0.0;
    for (int i = 0; i < 27; i++) {
        vec3 o = cell + vec3(i % 3, i / 3 % 3, i / 9) - 1.0;
        float n = dot(o, vec3(1.0, 57.0, 113.0));
        float d = distance(p, o + 0.15 + 0.7 * vec3(hash(n), hash(n + 31.0), hash(n + 71.0)));
        if (d < a) {
            b = a;
            second = first;
            a = d;
            first = n;
        } else if (d < b) {
            b = d;
            second = n;
        }
    }
    return vec2(b - a, first + second);
}

void star(vec2 c) {
    float points = float(look.w);
    float r = length(c);
    float way = atan(c.y, c.x) / TURN * points + points + 0.5;
    float spike = mod(floor(way), points);
    float off = abs(fract(way) - 0.5) * 2.0;
    float tip = 0.62 + 0.38 * hash(spike + shape.x);
    float edge = shape.y + (tip - shape.y) * pow(1.0 - off, 1.6);
    if (r > edge) discard;
    put(tone(look.x, r < edge * 0.70 ? 7 : 6), along - radius * 0.6);
}

void orb(vec2 c) {
    float d2 = dot(c, c);
    if (d2 > 1.0) discard;
    float h = sqrt(1.0 - d2);
    vec3 n = axisX * c.x + CamUp.xyz * c.y - CamForward.xyz * h;
    // la surface tourne et bouillonne par a-coups
    float s = sin(shape.x);
    float k = cos(shape.x);
    vec3 m = vec3(n.x * k - n.z * s, n.y, n.x * s + n.z * k);
    vec2 arc = cracks(m * 3.1);
    float pixel = 2.0 / cells;
    // quatre bandes, du centre sombre au bord vif
    int index = h > 0.86 ? 1 : h > 0.62 ? 2 : h > 0.36 ? 3 : h > 0.20 ? 5 : 7;
    // un arc vit quelques images, puis un autre prend sa place
    float alive = hash(arc.y * 0.013 + floor(shape.z * 1.3) * 7.7);
    if (alive > 0.62 && arc.x < 0.05 + pixel) index = 7;
    else if (alive > 0.62 && arc.x < 0.13 + pixel * 1.5) index = 5;
    // la bulle electromagnetique ne montre que ses eclairs et son bord
    if (shape.w > 0.5 && index < 5) discard;
    put(tint.a > 0.0 ? mix(tint.rgb, vec3(1.0), float(index) / 7.0 * 0.85) : tone(look.x, index), along - h * radius);
}

void main() {
    // tout ce qui suit est calcule au centre du pixel dessine
    vec2 c = (floor((corner * 0.5 + 0.5) * cells) + 0.5) / cells * 2.0 - 1.0;
    if (kind == 1) {
        star(c);
        return;
    }
    if (kind == 2) {
        // une braise ou une cendre : un carre d'une seule couleur
        put(shape.z > 0.0 ? tone(look.x, int(shape.z * 8.0)) : tone(look.y, look.z) * ambient, along);
        return;
    }
    if (kind == 3) {
        orb(c);
        return;
    }

    float drawing = floor(shape.x + 0.5);
    float flip = drawing > 15.5 ? -1.0 : 1.0;
    drawing = mod(drawing, 16.0);
    vec2 cell = vec2(mod(drawing, 4.0), floor(drawing / 4.0));
    vec4 s = textureLod(Shapes, (cell + vec2(c.x * flip, -c.y) * 0.5 + 0.5) * 0.25, 0.0);
    if (s.a < 0.03 || s.a < shape.y) discard;

    vec3 n = vec3((s.r * 2.0 - 1.0) * flip, s.g * 2.0 - 1.0, 0.0);
    n.z = sqrt(max(1.0 - dot(n.xy, n.xy), 0.0));
    vec3 normal = axisX * n.x + CamUp.xyz * n.y - CamForward.xyz * n.z;
    normal = normalize(mix(normal, macro.xyz, macro.w));
    float lit = dot(normal, Sun.xyz);
    int light = lit > 0.74 ? 3 : lit > 0.36 ? 2 : lit > -0.08 ? 1 : 0;

    // le feu : le coeur plus chaud que les bords, et la face tournee vers nous plus que les cotes
    float heat = shape.z;
    float facing = -dot(normal, CamForward.xyz);
    float fire = heat * 1.18 + (s.b - 0.55) * 0.75 * min(heat * 1.6, 1.0) - 0.10 * (1.0 - heat) + (facing - 0.6) * 0.30 * min(heat * 1.5, 1.0);
    if (shape.w > 0.0) {
        // les faces a l'ombre du soleil sont celles que le foyer eclaire
        fire = max(fire, shape.w - 0.35 - lit * 0.45 + (0.5 - s.b) * 0.25);
    }
    int index = int(floor(fire * 8.0));
    vec3 color = index >= 1 ? tone(look.x, index)
            : (tint.a > 0.0 ? tint.rgb * DUST[light] : tone(look.y, look.z - 1 + light)) * ambient;
    put(color, along - s.b * radius * 0.75);
}
