#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec4 Color;  // r: intensity, g: row of the palette
in vec2 UV0;
in ivec2 UV2;   // x: progress of the animation, from 0 to 32000

out float sphericalVertexDistance;
out float cylindricalVertexDistance;
out vec2 texCoord0;
flat out vec2 flameStyle;
flat out float flameProgress;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    sphericalVertexDistance = fog_spherical_distance(Position);
    cylindricalVertexDistance = fog_cylindrical_distance(Position);
    texCoord0 = UV0;
    flameStyle = Color.rg;
    flameProgress = float(UV2.x) / 32000.0;
}
