layout(std140) uniform HotAir {
    mat4 RegionMat;    // balloon -> view
    vec4 RegionParams; // x: scroll in blocks, y: height the hot air starts at, z: brightness
};
