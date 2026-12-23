#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

out vec2 skyCoord;
out vec2 shadowCoord;
out vec4 vertexColor;
out float layerDepth;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vertexColor = Color;
    skyCoord = UV0;
    shadowCoord = vec2(UV1);
    // The layers are half a block apart
    layerDepth = float(UV2.x) * 0.5;
}
