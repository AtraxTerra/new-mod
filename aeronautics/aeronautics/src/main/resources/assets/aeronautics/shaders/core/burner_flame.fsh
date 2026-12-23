#version 330

// A pixelated flame: a column of rising discs that get wider and brighter, with smaller discs cut out of both sides

#moj_import <minecraft:fog.glsl>

uniform sampler2D Sampler0;

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec2 texCoord0;
flat in vec2 flameStyle;
flat in float flameProgress;

out vec4 fragColor;

const float PIXELS = 32.0;
const int DISCS = 6;
const int CUTS = 3;

// Where the discs of a side are: they rise twice their height during the animation. Returns the distance to the nearest one
float cut_distance(vec2 point, float progress, float intensity) {
    float nearest = 5.0;

    for (int i = 0; i < CUTS; i++) {
        float height = mod(float(i) * 2.0 / float(CUTS) + progress, 2.0);
        vec2 center = vec2((i & 1) == 1 ? 0.05 : -0.05, height);
        float radius = mix(0.08, 0.23 + (1.0 - intensity) * 0.2, height);
        nearest = min(nearest, distance(point, center) - radius);
    }

    return nearest;
}

void main() {
    float intensity = flameStyle.x;
    vec2 point = vec2(texCoord0.x + 0.5 / PIXELS, 1.0 - texCoord0.y);
    point = (floor(point * PIXELS) / PIXELS - vec2(0.5, 0.12)) * 1.8;

    float heat = 0.0;
    bool covered = false;

    // From the highest disc to the lowest, which is in front
    for (int slot = 0; slot < DISCS; slot++) {
        for (int i = 0; i < DISCS; i++) {
            float height = fract(float(i) / float(DISCS) + flameProgress);
            if (clamp(int((1.0 - height) * float(DISCS)), 0, DISCS - 1) != slot) {
                continue;
            }

            vec2 offset = point - vec2((i & 1) == 1 ? 0.025 : -0.025, height);
            if (length(offset) <= mix(0.15, 0.4, height)) {
                heat = mix(height * 0.8, 1.0, abs(offset.x));
                covered = true;
            }
        }
    }

    if (length(point) <= 0.15) {
        heat = 0.01;
        covered = true;
    }

    // Both sides are the same, but not at the same time
    float right = cut_distance(point - vec2(0.3, -0.3), flameProgress * 4.0, intensity);
    float left = cut_distance(vec2(-point.x - 0.3, point.y + 0.3), flameProgress * 4.0 + 0.42, intensity);
    float edge = min(left, right);

    if (!covered || edge <= 0.0) {
        discard;
    }

    // Hotter at the edges
    heat = mix(heat, 1.0, clamp((0.05 - edge) * 100.0, 0.0, 1.0) * 0.3);

    vec4 color = vec4(texture(Sampler0, vec2(1.0 - heat - mix(0.9, 0.2, intensity), flameStyle.y)).rgb, 1.0);
    fragColor = apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
