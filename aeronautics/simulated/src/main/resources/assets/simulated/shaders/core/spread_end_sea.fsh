#version 330

uniform sampler2D StrengthSampler;
uniform sampler2D DepthSampler;

out vec4 fragColor;

const ivec2 NEIGHBORS[4] = ivec2[](ivec2(-1, 0), ivec2(1, 0), ivec2(0, 1), ivec2(0, -1));
const float WEAKENING = 0.85;
const float DEPTH_STEP = 0.0005;

// Depths are reversed: 0 is where nothing is
void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    float depth = texelFetch(DepthSampler, pixel, 0).r;

    if (depth > 0.0) {
        gl_FragDepth = depth;
        fragColor = vec4(vec3(1.0), texelFetch(StrengthSampler, pixel, 0).a);
        return;
    }

    ivec2 last = textureSize(DepthSampler, 0) - 1;
    vec2 sum = vec2(0.0);
    float count = 0.0;
    for (int i = 0; i < 4; i++) {
        ivec2 neighbor = clamp(pixel + NEIGHBORS[i], ivec2(0), last);
        float neighborDepth = texelFetch(DepthSampler, neighbor, 0).r;
        if (neighborDepth > 0.0) {
            sum += vec2(neighborDepth, texelFetch(StrengthSampler, neighbor, 0).a);
            count += 1.0;
        }
    }

    vec2 average = count > 0.0 ? sum / count : vec2(0.0);
    gl_FragDepth = clamp(average.x - DEPTH_STEP, 0.0, 1.0);
    fragColor = vec4(average.y * WEAKENING);
}
