#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
// alpha: 1 when unpowered, 0 when fully powered
in vec4 vertexColor;
in vec4 lightMapColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    // the powered diode is drawn 16 pixels to the right, and it glows
    vec4 unpowered = texture(Sampler0, texCoord0) * lightMapColor;
    vec4 powered = texture(Sampler0, texCoord0 + vec2(16.0, 0.0) / vec2(textureSize(Sampler0, 0)));
    vec4 color = mix(powered, unpowered, vertexColor.a) * vec4(vertexColor.rgb, 1.0) * ColorModulator;
    fragColor = apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
