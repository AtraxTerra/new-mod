#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
// x: progress along the beam, 1 at the point it hits. y: the progress at which the beam ends
in vec2 along;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float beyond = max((along.x - 1.0) / (along.y - 1.0), 0.0);
    float fog = total_fog_value(sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd);
    vec4 color = vertexColor * ColorModulator;
    color.a *= (1.0 - beyond) * (1.0 - fog);
    if (color.a <= 0.0) {
        discard;
    }
    fragColor = color;
}
