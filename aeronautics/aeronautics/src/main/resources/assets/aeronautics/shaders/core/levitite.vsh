#version 330

// Levitite, over the plain blocks of the terrain: a noise that runs through the blocks, and in moving sub-levels two
// ghosts of the blocks that are ahead of and behind them. The faces have to be subdivided.

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <aeronautics:levitite.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;

uniform sampler2D Sampler2;
uniform sampler2D NoiseSampler;

out float sphericalVertexDistance;
out float cylindricalVertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;
out float ghostStrength;
out float shimmer;
out float viewDistance;

// The high byte of the block light holds (direction + 1), or 0 for a quad without face shading
const vec3 FACE_NORMALS[6] = vec3[](
    vec3(0.0, -1.0, 0.0), vec3(0.0, 1.0, 0.0),
    vec3(0.0, 0.0, -1.0), vec3(0.0, 0.0, 1.0),
    vec3(-1.0, 0.0, 0.0), vec3(1.0, 0.0, 0.0)
);

float face_brightness(int face) {
    if (face < 1 || face > 6) {
        return 1.0;
    }

    vec3 normal = normalize(mat3(LevelMat) * FACE_NORMALS[face - 1]);
    vec3 weight = vec3(normal.x * normal.x, abs(normal.y * normal.y * normal.y), normal.z * normal.z);
    return dot(weight, mix(NegativeFaces.xyz, PositiveFaces.xyz, step(0.0, normal)));
}

vec3 noise_slice(vec2 coord) {
    return textureLod(NoiseSampler, coord, 0.0).xyz;
}

// All coefficients are multiples of a tenth, so that the noise still tiles where positions wrap at 10000
const mat2 PLANE_A = mat2(2.5, 0.3, 0.2, 1.5);
const mat2 PLANE_B = mat2(1.5, 0.1, 0.2, -2.5);
const mat3 SKEW = mat3(1.0, 0.2, -0.1, 0.4, 1.0, -0.5, -0.3, -0.2, 1.0);

// A smooth offset; the scale is that of the three frequencies of the noise
vec3 noise_offset(vec3 position, float time, vec3 scale) {
    vec3 a = SKEW * position;
    vec3 b = position * SKEW;

    return vec3(
        dot(noise_slice(PLANE_A * vec2(a.z, time)) - noise_slice(PLANE_B * vec2(b.y, time)), scale),
        dot(noise_slice(PLANE_A * vec2(a.x, time)) - noise_slice(PLANE_B * vec2(b.z, time)), scale),
        dot(noise_slice(PLANE_A * vec2(a.y, time)) - noise_slice(PLANE_B * vec2(b.x, time)), scale)
    );
}

vec3 velocity_at(vec3 local) {
    return LinearVelocity.xyz + cross(AngularVelocity.xyz, local);
}

// x: how much of the slow friction applies, y: the rest, z: how steep the friction is at this speed, from 0 to 1
vec3 friction_state(vec3 velocity) {
    float squared = dot(velocity, velocity) / (TRANSITION_SPEED * TRANSITION_SPEED);
    float slow = exp(-1.5 * squared);
    float fastDrag = dot(velocity, mat3(FastFriction) * velocity);
    float extraDrag = dot(velocity, mat3(SlowFriction) * velocity) - fastDrag;
    float peak = fastDrag - 2.0 * exp(-1.5) * extraDrag;
    float slope = peak > 0.0 ? ((1.0 - 3.0 * squared) * slow * extraDrag + fastDrag) / peak : 0.0;

    return vec3(slow, 1.0 - slow, max(slope, 0.0));
}

void main() {
    float layer = LayerParams.y;
    float time = LocalOffset.w;
    vec3 local = Position + LocalOffset.xyz;
    vec3 position = Position + SectionOffset.xyz;

    vec3 velocity = IN_SUB_LEVEL ? velocity_at(local) : vec3(0.0);
    float speed = length(velocity);
    float falloff = exp(-speed / TRANSITION_SPEED);
    float gravity = 1.0 - exp(-AngularVelocity.w / 3.0);

    ghostStrength = (1.0 - falloff * falloff) * gravity;
    shimmer = 0.0;

    if (layer != 0.0) {
        vec3 trail = velocity * (1.0 - falloff) / (speed + 0.001) * layer * 0.15;
        position += trail;
        local += trail;
        velocity = velocity_at(local);
        speed = length(velocity);
        falloff = exp(-speed / TRANSITION_SPEED);

        // Restless at low speeds, frantic at the transition and calm above it
        vec3 nudge = noise_offset(local / 50.0, time / 200.0, friction_state(velocity).yxz * vec3(0.4, 0.3, 0.2));
        if (speed > 0.0001) {
            // Rather along the direction of motion as it gets faster
            float across = mix(1.0, 0.1, (1.0 - falloff) * (1.0 - falloff));
            nudge = mix(velocity * dot(nudge, velocity) / dot(velocity, velocity), nudge, across);
        }
        position += nudge * ghostStrength;
    } else {
        vec3 state = IN_SUB_LEVEL ? friction_state(velocity) : vec3(1.0, 0.0, 0.0);
        vec3 global = mat3(LevelMat) * local + GlobalPosition.xyz;
        vec3 offset = mix(
            noise_offset(local / 10.0, time / 500.0, vec3(0.7, 0.0, 0.0)),
            noise_offset(global / 10.0, time / 500.0, state.yxz * vec3(0.7, 1.0, 1.0)),
            gravity
        );
        shimmer = abs(offset.x + offset.y + offset.z) * max(0.3, ghostStrength);
    }

    vec4 levelPosition = LevelMat * vec4(position, 1.0);
    gl_Position = ProjMat * ViewMat * levelPosition;
    viewDistance = gl_Position.w - 0.1;

    bool fog = GlobalPosition.w < 0.5;
    sphericalVertexDistance = fog ? fog_spherical_distance(levelPosition.xyz) : -1.0e6;
    cylindricalVertexDistance = fog ? fog_cylindrical_distance(levelPosition.xyz) : -1.0e6;

    ivec2 light = ivec2(UV2.x & 0xFF, int(float(UV2.y & 0xFF) * SectionOffset.w));
    vertexColor = Color * sample_lightmap(Sampler2, light);
    vertexColor.rgb *= face_brightness(UV2.x >> 8);
    texCoord0 = UV0;
}
