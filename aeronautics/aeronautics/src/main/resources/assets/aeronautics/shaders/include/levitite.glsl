// What a section of levitite needs to be drawn, see LevititeUniforms
layout(std140) uniform Levitite {
    mat4 ViewMat;
    mat4 LevelMat;        // section (relative to the origin of the sub-level) -> camera-relative world
    mat4 SlowFriction;
    mat4 FastFriction;
    vec4 NegativeFaces;   // brightness of the west, down and north faces
    vec4 PositiveFaces;   // brightness of the east, up and south faces
    vec4 SectionOffset;   // w: sky light scale
    vec4 LocalOffset;     // section -> space of the noise; w: time in ticks
    vec4 GlobalPosition;  // w: 1 to disable fog
    vec4 LinearVelocity;  // w: transition speed of the material
    vec4 AngularVelocity; // w: strength of gravity
    vec4 LayerParams;     // x: 1 in a sub-level, y: layer (0 on the blocks, 1 and -1 for the ghosts), z: 1 if the depth of the device goes from 0
};

#define IN_SUB_LEVEL (LayerParams.x > 0.5)
#define TRANSITION_SPEED (LinearVelocity.w)
