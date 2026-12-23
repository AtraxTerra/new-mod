#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

const vec3 SHADE = vec3(0.24, 0.184, 0.29);
const vec3 GLARE = vec3(0.96, 0.91, 1.0);

void main() {
    vec4 texel = texture(Sampler0, texCoord0);
    if (texel.a == 0.0) {
        discard;
    }

    // the red of the texture goes from the dark rim (0) over the plain color of the lens (0.5) to the glare (1)
    vec3 lens = vertexColor.rgb * 0.9 + 0.05;
    lens = texel.r < 0.5 ? mix(SHADE * vertexColor.rgb, lens, texel.r * 2.0) : mix(lens, GLARE, texel.r * 2.0 - 1.0);

    fragColor = apply_fog(vec4(lens, 1.0) * ColorModulator, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
