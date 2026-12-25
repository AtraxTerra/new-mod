#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <ondedechoc:onde.glsl>

in vec4 Place;  // centre par rapport a la camera, rayon
in vec4 Shape;  // rotation (ou longueur d'un trait), graine, usure, chaleur
in vec4 Tint;   // couleur, opacite
in vec4 Macro;  // normale d'ensemble et son poids (ou direction d'un trait)
in vec4 Glow;   // lumiere recue du foyer, palette
in vec4 Misc;   // lumiere du ciel, des blocs, relief, genre

uniform sampler2D Lightmap;

out vec2 corner;
out vec3 world;
flat out vec4 shape;
flat out vec4 tint;
flat out vec4 macro;
flat out vec4 glow;
flat out vec4 misc;
flat out vec3 ambient;
flat out vec3 axisX;
flat out vec3 axisY;
flat out vec3 axisZ;
flat out float radius;
flat out float veil;

const vec2 CORNERS[6] = vec2[](
    vec2(-1.0, -1.0), vec2(1.0, -1.0), vec2(1.0, 1.0),
    vec2(-1.0, -1.0), vec2(1.0, 1.0), vec2(-1.0, 1.0)
);

void main() {
    vec2 c = CORNERS[gl_VertexID % 6];
    int kind = int(Misc.w * 255.0 + 0.5);
    float dist = max(length(Place.xyz), 0.001);
    axisZ = -Place.xyz / dist;

    vec3 at;
    if (kind == 2) {
        // un trait : allonge le long de sa vitesse, face a la camera
        axisY = normalize(Macro.xyz + vec3(0.0, 1.0e-4, 0.0));
        axisX = normalize(cross(axisY, axisZ) + vec3(1.0e-5, 0.0, 0.0));
        // jamais plus fin qu'un pixel, sinon il clignote au loin
        float thin = max(Place.w, dist * 0.0014);
        at = Place.xyz + axisX * c.x * thin + axisY * c.y * thin * Shape.x;
    } else {
        // une bouffee : face a la camera elle-meme, pour rester ronde sur les bords de l'ecran
        axisX = normalize(cross(CamUp.xyz, axisZ));
        axisY = cross(axisZ, axisX);
        at = Place.xyz + (axisX * c.x + axisY * c.y) * Place.w;
    }

    gl_Position = ProjMat * ModelViewMat * vec4(at, 1.0);
    // ni plan proche ni plan lointain : la scene est comparee dans le fragment
    gl_Position.z = 0.5 * gl_Position.w;

    corner = c;
    world = at;
    shape = Shape;
    tint = Tint;
    macro = Macro;
    glow = Glow;
    misc = Misc;
    radius = Place.w;
    ambient = sample_lightmap(Lightmap, ivec2(Misc.y * 240.0, Misc.x * 240.0)).rgb;

    // la camera dedans, la bouffee s'efface : merge.fsh la remplace par un brouillard
    float away = dist / max(Place.w, 0.01);
    veil = kind == 0 ? smoothstep(0.45, 1.25, away) : kind == 4 ? smoothstep(0.70, 0.86, away) : 1.0;
    // une bouffee entierement transparente ne couvre aucun pixel
    if (kind == 0 && Tint.a * (1.0 - Shape.z) * veil <= 0.002) {
        gl_Position = vec4(2.0, 2.0, 0.0, 1.0);
    }
}
