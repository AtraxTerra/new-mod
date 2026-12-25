#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <ondedechoc:onde.glsl>

out vec2 uv;
out vec3 ray; // le regard par ce pixel, long de 1 le long de l'axe de vue

void main() {
    vec2 at = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    vec2 ndc = at * 2.0 - 1.0;
    gl_Position = vec4(ndc, 0.0, 1.0);
    uv = at;

    mat4 back = inverse(ProjMat * ModelViewMat);
    vec4 near = back * vec4(ndc, 1.0, 1.0);
    vec4 deep = back * vec4(ndc, 0.5, 1.0);
    vec3 way = deep.xyz / deep.w - near.xyz / near.w;
    ray = way / dot(way, CamForward.xyz);
}
