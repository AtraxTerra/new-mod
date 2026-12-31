#version 330

// Terrain of a sub-level: the vanilla terrain vertex shader with a model matrix, light that follows
// the sub-level in the world, and face shading computed from the rotated normals.
// The fragment shader is the vanilla one (minecraft:core/terrain).

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:chunksection.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
#ifdef EXTENDED_VERTICES
in vec3 Normal; // the vertex format of the shader packs has the normals, and no direction in the light
#endif

uniform sampler2D Sampler2;

layout(std140) uniform SubLevel {
    mat4 SubLevelMat;    // sub-level -> camera-relative world
    vec4 NegativeFaces;  // brightness of the west, down and north faces
    vec4 PositiveFaces;  // brightness of the east, up and south faces
    vec4 SubLevelParams; // x: sky light scale, y: 1 to disable fog, z: height of the tint, camera-relative
    vec4 DepthTint;      // rgb: color, a: 1 / distance, or 0 for no tint
};

out float sphericalVertexDistance;
out float cylindricalVertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;

// The high byte of the block light holds (direction + 1), or 0 for a quad without face shading.
const vec3 FACE_NORMALS[6] = vec3[](
    vec3(0.0, -1.0, 0.0), vec3(0.0, 1.0, 0.0),
    vec3(0.0, 0.0, -1.0), vec3(0.0, 0.0, 1.0),
    vec3(-1.0, 0.0, 0.0), vec3(1.0, 0.0, 0.0)
);

float normal_brightness(vec3 face) {
    vec3 normal = normalize(mat3(SubLevelMat) * face);
    vec3 weight = vec3(normal.x * normal.x, abs(normal.y * normal.y * normal.y), normal.z * normal.z);
    vec3 brightness = mix(NegativeFaces.xyz, PositiveFaces.xyz, step(0.0, normal));
    return dot(weight, brightness);
}

float face_brightness(int face) {
    return face < 1 || face > 6 ? 1.0 : normal_brightness(FACE_NORMALS[face - 1]);
}

void main() {
    vec4 pos = SubLevelMat * vec4(Position + ChunkPosition, 1.0);
    gl_Position = ProjMat * ModelViewMat * pos;

    if (SubLevelParams.y > 0.5) {
        sphericalVertexDistance = -1.0e6;
        cylindricalVertexDistance = -1.0e6;
    } else {
        sphericalVertexDistance = fog_spherical_distance(pos.xyz);
        cylindricalVertexDistance = fog_cylindrical_distance(pos.xyz);
    }

    ivec2 light = ivec2(UV2.x & 0xFF, int(float(UV2.y & 0xFF) * SubLevelParams.x));
    vertexColor = Color * sample_lightmap(Sampler2, light);
#ifdef EXTENDED_VERTICES
    vertexColor.rgb *= normal_brightness(Normal);
#else
    vertexColor.rgb *= face_brightness(UV2.x >> 8);
#endif
    vertexColor.rgb = mix(vertexColor.rgb, DepthTint.rgb, clamp((SubLevelParams.z - pos.y) * DepthTint.a, 0.0, 1.0));
    texCoord0 = UV0;
}
