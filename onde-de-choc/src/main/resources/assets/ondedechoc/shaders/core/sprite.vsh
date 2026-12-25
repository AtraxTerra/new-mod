#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <ondedechoc:onde.glsl>

in vec4 Place;  // centre par rapport a la camera, rayon
in vec4 Shape;  // dessin (plus 16 : retourne), usure, chaleur, lueur venue du foyer
in vec4 Tint;   // couleur de la poussiere ; a : 0 si la fumee prend sa palette
in vec4 Macro;  // orientation de la masse a laquelle la bouffee appartient, et son poids
in vec4 Look;   // palette du feu, palette de la fumee, ton de depart, nombre de pointes
in vec4 Misc;   // lumiere du ciel, des blocs, taille du pixel, genre

uniform sampler2D Lightmap;

out vec2 corner;
flat out vec4 shape;
flat out vec4 tint;
flat out vec4 macro;
flat out ivec4 look;
flat out int kind;
flat out float cells;  // pixels par cote
flat out float radius;
flat out float along;
flat out float haze;
flat out vec3 ambient;
flat out vec3 axisX;

const vec2 CORNERS[6] = vec2[](
    vec2(-1.0, -1.0), vec2(1.0, -1.0), vec2(1.0, 1.0),
    vec2(-1.0, -1.0), vec2(1.0, 1.0), vec2(-1.0, 1.0)
);

void main() {
    vec2 c = CORNERS[gl_VertexID % 6];
    kind = int(Misc.w * 255.0 + 0.5);
    look = ivec4(Look * 255.0 + 0.5);
    // un nombre entier de pixels, tous de la meme taille dans une explosion
    float pixel = exp2(floor(Misc.z * 255.0 + 0.5) - 8.0);
    cells = max(floor(2.0 * Place.w / pixel + 0.5), 1.0);
    radius = cells * pixel * 0.5;

    axisX = normalize(cross(CamForward.xyz, CamUp.xyz));
    vec3 at = Place.xyz + (axisX * c.x + CamUp.xyz * c.y) * radius;
    gl_Position = ProjMat * ModelViewMat * vec4(at, 1.0);
    // la vraie profondeur est ecrite par le fragment
    gl_Position.z = 0.5 * gl_Position.w;

    corner = c;
    shape = Shape;
    tint = Tint;
    macro = Macro;
    along = dot(Place.xyz, CamForward.xyz);
    ambient = sample_lightmap(Lightmap, ivec2(Misc.y * 240.0, Misc.x * 240.0)).rgb;
    float dist = length(Place.xyz);
    haze = max(0.55 * (1.0 - exp(-dist / Haze.a)), onde_murk(dist));

    // tout contre l'oeil, une bouffee se troue au lieu de boucher la vue
    if (kind == 0) {
        shape.y = max(shape.y, 1.0 - clamp((dist / radius - 0.6) / 0.9, 0.0, 1.0));
    }
    if (along < 0.15 || shape.y >= 1.0) {
        gl_Position = vec4(2.0, 2.0, 0.0, 1.0);
    }
}
