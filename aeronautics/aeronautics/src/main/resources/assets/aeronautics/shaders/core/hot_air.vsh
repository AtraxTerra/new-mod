#version 330

#moj_import <minecraft:projection.glsl>
#moj_import <aeronautics:hot_air.glsl>

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;

out vec2 texCoord0;
out vec4 vertexColor;
flat out float horizontal;

void main() {
    gl_Position = ProjMat * RegionMat * vec4(Position, 1.0);

    // The faces above and below show the first of the 20 frames of a texture, and scroll slower
    horizontal = step(0.5, abs(Normal.y));
    vec2 uv = UV0 + vec2(0.0, floor(RegionParams.x * (1.0 - horizontal * 0.4) * 16.0) / 16.0);
    texCoord0 = horizontal > 0.5 ? uv / vec2(1.0, 20.0) : uv;
    vertexColor = Color * vec4(vec3(RegionParams.z), clamp(Position.y - RegionParams.y, 0.0, 1.0));
}
