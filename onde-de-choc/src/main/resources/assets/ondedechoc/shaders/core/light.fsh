#version 330

#moj_import <ondedechoc:onde.glsl>

// La lueur des explosions sur le decor : chaque pixel de terrain est replace dans le monde
// par sa profondeur, et recoit la lumiere selon sa distance et son orientation.

uniform sampler2D SceneColor;
uniform sampler2D SceneDepth;
uniform sampler2D FarDepth;
uniform sampler2D FarColor;

in vec2 uv;
in vec3 ray;

out vec4 fragColor;

void main() {
    vec3 decor = onde_decor(texture(SceneDepth, uv).r, texture(FarDepth, uv).r, texture(FarColor, uv).a, ray);
    bool beyond = decor.y < 1.0e8;
    float depth = beyond && decor.z > 0.5 ? decor.y : decor.x;
    if (depth > 1.0e8) discard;
    vec3 at = ray * depth;
    vec3 side = cross(dFdx(at), dFdy(at));
    vec3 normal = side / max(length(side), 1.0e-6);
    if (dot(normal, at) > 0.0) normal = -normal;

    vec3 sum = vec3(0.0);
    for (int i = 0; i < Counts.x; i++) {
        vec4 place = Lights[i * 2];
        vec3 way = place.xyz - at;
        float dist = length(way);
        float reach = clamp(1.0 - dist / place.w, 0.0, 1.0);
        if (reach <= 0.0) continue;
        float near = dist / place.w;
        float fall = reach * reach / (1.0 + near * near * 14.0);
        float face = clamp(dot(normal, way / max(dist, 1.0e-4)) * 0.8 + 0.2, 0.0, 1.0);
        sum += Lights[i * 2 + 1].rgb * fall * face;
    }
    // un relief qui s'efface dans le ciel ou le brouillard emporte sa lueur
    sum *= (beyond ? 1.0 : 1.0 - decor.z) * (1.0 - onde_murk(length(at)));
    if (max(sum.r, max(sum.g, sum.b)) < 0.002) discard;

    // la matiere du decor, retrouvee en otant sa lumiere : la nuit aussi, le sable reste blond
    vec3 seen = texture(SceneColor, uv).rgb;
    float bright = max(seen.r, max(seen.g, seen.b));
    vec3 matter = mix(vec3(0.35), seen / max(bright, 0.004), smoothstep(0.0, 0.06, bright)) * (0.30 + 0.45 * bright);
    vec3 add = matter * sum;
    fragColor = vec4(add / (1.0 + add * 0.35), 0.0);
}
