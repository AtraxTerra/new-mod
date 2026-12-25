#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <ondedechoc:onde.glsl>

in vec4 Place;  // centre par rapport a la camera, rayon
in vec2 Shape;  // longueur d'un trait, chaleur
in vec4 Tint;   // couleur, opacite
in vec4 Way;    // direction d'un trait
in vec4 Look;   // palette, lumiere du ciel, des blocs, genre : 0 halo, 1 trait, 2 flocon

uniform sampler2D Lightmap;

out vec2 corner;
out vec3 world;
flat out vec4 tint;
flat out vec4 look;   // chaleur, palette, genre, rayon
flat out vec3 ambient;

const vec2 CORNERS[6] = vec2[](
    vec2(-1.0, -1.0), vec2(1.0, -1.0), vec2(1.0, 1.0),
    vec2(-1.0, -1.0), vec2(1.0, 1.0), vec2(-1.0, 1.0)
);

void main() {
    vec2 c = CORNERS[gl_VertexID % 6];
    float kind = floor(Look.w * 255.0 + 0.5);
    float dist = max(length(Place.xyz), 0.001);
    vec3 facing = -Place.xyz / dist;

    vec3 at;
    if (kind == 1.0) {
        vec3 along = normalize(Way.xyz + vec3(0.0, 1.0e-4, 0.0));
        vec3 across = normalize(cross(along, facing) + vec3(1.0e-5, 0.0, 0.0));
        // jamais plus fin qu'un pixel, sinon il clignote au loin
        float thin = max(Place.w, dist * 0.0014);
        at = Place.xyz + across * c.x * thin + along * c.y * thin * Shape.x;
    } else {
        vec3 right = normalize(cross(CamUp.xyz, facing));
        at = Place.xyz + (right * c.x + cross(facing, right) * c.y) * Place.w;
    }

    gl_Position = ProjMat * ModelViewMat * vec4(at, 1.0);
    // ni plan proche ni plan lointain : la scene est comparee dans le fragment
    gl_Position.z = 0.5 * gl_Position.w;

    corner = c;
    world = at;
    tint = Tint;
    look = vec4(Shape.y, floor(Look.x * 255.0 + 0.5), kind, Place.w);
    ambient = sample_lightmap(Lightmap, ivec2(Look.z * 240.0, Look.y * 240.0)).rgb;
}
