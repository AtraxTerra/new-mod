#version 330

uniform sampler2D SkySampler;
uniform sampler2D ShadowDepthSampler;
uniform sampler2D ShadowStrengthSampler;

in vec2 skyCoord;
in vec2 shadowCoord;
in vec4 vertexColor;
in float layerDepth;

out vec4 fragColor;

const float FADE_DISTANCE = 10.0;

void main() {
    float nearness = texture(ShadowDepthSampler, shadowCoord).r;
    if (nearness <= 0.0) {
        discard;
    }

    // The shadow map looks up from the end of the volume, and starts half a block above it
    float objectDepth = nearness * (SHADOW_VOLUME_SIZE - 0.5);
    float distanceBelow = layerDepth - objectDepth;
    if (distanceBelow < 0.0) {
        discard;
    }

    float strength = clamp(1.0 - distanceBelow / FADE_DISTANCE, 0.0, 1.0);
    vec4 color = vertexColor * (texture(SkySampler, skyCoord) + 0.025);
    color.a *= strength * strength * strength * texture(ShadowStrengthSampler, shadowCoord).a;
    fragColor = color;
}
