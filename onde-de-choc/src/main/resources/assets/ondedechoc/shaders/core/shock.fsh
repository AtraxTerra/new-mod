#version 330

#moj_import <ondedechoc:onde.glsl>

// L'onde de choc : l'air comprime devie la lumiere sur le bord de la bulle, et blanchit par temps humide.

uniform sampler2D SceneColor;
uniform sampler2D SceneDepth;
uniform sampler2D FarDepth;
uniform sampler2D FarColor;

in vec2 uv;
in vec3 ray;

out vec4 fragColor;

void main() {
    vec3 way = normalize(ray);
    vec3 decor = onde_decor(texture(SceneDepth, uv).r, texture(FarDepth, uv).r, texture(FarColor, uv).a, ray);
    float scene = (decor.z > 0.5 ? decor.y : decor.x) * length(ray);
    vec2 bend = vec2(0.0);
    float mist = 0.0;
    float edge = 0.0;

    for (int i = 0; i < Counts.y; i++) {
        vec4 place = Shocks[i * 2];
        vec4 kind = Shocks[i * 2 + 1];
        float along = dot(place.xyz, way);
        vec3 aside = way * along - place.xyz;
        float off = length(aside);
        float inner = place.w - kind.x;
        if (off >= place.w) continue;
        // la longueur de coque traversee, devant le decor seulement
        float outHalf = sqrt(place.w * place.w - off * off);
        float inHalf = off < inner ? sqrt(inner * inner - off * off) : 0.0;
        float a0 = max(along - outHalf, 0.0);
        float a1 = max(along - inHalf, 0.0);
        float b0 = max(along + inHalf, 0.0);
        float b1 = max(along + outHalf, 0.0);
        float first = max(min(a1, scene) - a0, 0.0);
        float second = max(min(b1, scene) - b0, 0.0);
        float full = 2.0 * sqrt(max(place.w * place.w - inner * inner, 0.0001));
        float shell = clamp((first + second) / full, 0.0, 1.0);
        if (shell <= 0.0) continue;
        float rim = smoothstep(0.55, 1.0, off / place.w);
        vec3 up = CamUp.xyz;
        vec3 right = normalize(cross(CamForward.xyz, up));
        vec3 outward = aside / max(off, 1.0e-4);
        bend += vec2(dot(outward, right), dot(outward, up)) * shell * rim * kind.y;
        mist += shell * kind.z;
        edge += shell * rim * kind.y;
    }

    float strength = length(bend);
    if (strength < 0.0004 && mist < 0.003) discard;
    vec3 seen = texture(SceneColor, clamp(uv - bend, vec2(0.001), vec2(0.999))).rgb;
    seen *= 1.0 + edge * 2.2;
    vec3 fog = (SunColor.rgb + SkyLight.rgb) * SunDir.a;
    seen = mix(seen, max(seen, fog * 0.85), clamp(mist, 0.0, 0.8));
    fragColor = vec4(seen, 1.0);
}
