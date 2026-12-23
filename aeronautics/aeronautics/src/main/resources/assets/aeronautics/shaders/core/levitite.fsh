#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <aeronautics:levitite.glsl>

uniform sampler2D Sampler0;
#ifdef GHOST
uniform sampler2D SceneDepthSampler;
#endif

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;
in float ghostStrength;
in float shimmer;
in float viewDistance;

out vec4 fragColor;

vec3 to_hsv(vec3 color) {
    float value = max(color.r, max(color.g, color.b));
    float chroma = value - min(color.r, min(color.g, color.b));
    float hue = 0.0;

    if (chroma > 1.0e-5) {
        if (value == color.r) {
            hue = (color.g - color.b) / chroma;
        } else if (value == color.g) {
            hue = (color.b - color.r) / chroma + 2.0;
        } else {
            hue = (color.r - color.g) / chroma + 4.0;
        }
    }

    return vec3(fract(hue / 6.0), value > 0.0 ? chroma / value : 0.0, value);
}

vec3 to_rgb(vec3 hsv) {
    vec3 ramp = clamp(abs(mod(hsv.x * 6.0 + vec3(0.0, 4.0, 2.0), 6.0) - 3.0) - 1.0, 0.0, 1.0);
    return hsv.z * mix(vec3(1.0), ramp, hsv.y);
}

vec3 ghost_color(vec3 hsv, bool behind) {
    return to_rgb(vec3(fract(hsv.x + (behind ? 0.55 : 0.25)), hsv.y, pow(hsv.z, 0.8)));
}

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor;
    vec3 hsv = to_hsv(color.rgb);
    float ghostAlpha = IN_SUB_LEVEL ? ghostStrength * 0.3 : 0.0;

#ifdef GHOST
    // The ghosts fade out inside of other blocks
    float depth = texelFetch(SceneDepthSampler, ivec2(gl_FragCoord.xy), 0).r;
    if (LayerParams.z < 0.5) {
        depth = depth * 2.0 - 1.0;
    }
    float sceneDistance = ProjMat[3].z / max(depth + ProjMat[2].z, 1.0e-7);
    float fade = smoothstep(-2.0, 4.0, (sceneDistance - viewDistance) * 16.0);
    if (fade < 0.001) {
        discard;
    }

    color.rgb = ghost_color(hsv, LayerParams.y < 0.0);
    color.a *= ghostAlpha * fade;
#else
    float glow = exp(-shimmer);
    hsv.yz = pow(hsv.yz, vec2(glow));
    color.rgb = to_rgb(hsv);
    color.rgb -= (ghost_color(hsv, false) + ghost_color(hsv, true)) * ghostAlpha * 0.2;
#endif

    fragColor = apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
