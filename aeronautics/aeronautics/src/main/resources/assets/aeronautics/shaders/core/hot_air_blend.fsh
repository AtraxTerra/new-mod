#version 330

// Lights what is right behind the hot air, with a soft light blend

uniform sampler2D SceneSampler;
uniform sampler2D SceneDepthSampler;
uniform sampler2D HotAirSampler;
uniform sampler2D HotAirDepthSampler;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 light = texture(HotAirSampler, texCoord);

    // Depth is reversed: nothing is 0
    if (light.a <= 0.0 || texture(HotAirDepthSampler, texCoord).r < texture(SceneDepthSampler, texCoord).r) {
        discard;
    }

    vec4 scene = texture(SceneSampler, texCoord);
    vec3 dark = scene.rgb * (2.0 * light.rgb + scene.rgb * (1.0 - 2.0 * light.rgb));
    vec3 bright = sqrt(scene.rgb) * (2.0 * light.rgb - 1.0) + 2.0 * scene.rgb * (1.0 - light.rgb);
    vec3 lit = mix(bright, dark, step(scene.rgb, vec3(0.5)));
    fragColor = vec4(mix(scene.rgb, lit, light.a), scene.a);
}
