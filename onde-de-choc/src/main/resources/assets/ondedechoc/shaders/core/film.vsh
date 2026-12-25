#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <ondedechoc:onde.glsl>

in vec4 Place;  // le pied de l'explosion par rapport a la camera, et la demi-largeur du cadre en blocs
in vec4 Reel;   // l'image et sa fraction, le miroir (son signe) et la pose : 1 au sol, 2 en plein ciel, 3 une boule,
                // ce que le vent penche en haut du cadre
in vec4 Crop;   // agrandissement des deux images melangees, images par cote de la planche, bas du cadre
in float Flow;  // ce que vaut un vecteur de mouvement plein, en largeurs de cadre
in vec4 Smoke;  // couleur de la fumee, opacite
in vec4 Dust;   // couleur de la terre, force du feu
in vec4 Look;   // palette du feu, lumiere du ciel, des blocs, derniere image

uniform sampler2D Lightmap;

out vec4 place;        // place dans le cadre, derniere image, mouvement
out vec4 world;        // place dans le monde, demi-largeur
flat out vec4 reel;    // image, miroir, pose, palette
flat out vec4 crop;
flat out vec4 smoke;
flat out vec4 dust;
// ce que la fumee recoit de chacun des six cotes du cadre, en lumiere lineaire
flat out vec3 fromRight;
flat out vec3 fromLeft;
flat out vec3 fromTop;
flat out vec3 fromBelow;
flat out vec3 fromFront;
flat out vec3 fromBehind;

// le cadre descend un peu sous le sol : dans une pente, la fumee va jusqu'au terrain
const float UNDER = 0.24;
const vec2 CORNERS[6] = vec2[](
    vec2(-1.0, -UNDER), vec2(1.0, -UNDER), vec2(1.0, 1.0),
    vec2(-1.0, -UNDER), vec2(1.0, 1.0), vec2(-1.0, 1.0)
);

// une lumiere venue de cette direction, repartie sur les faces qu'elle voit
void shine(vec3 way, vec3 light) {
    vec3 share = way * way;
    fromRight += light * (way.x > 0.0 ? share.x : 0.0);
    fromLeft += light * (way.x > 0.0 ? 0.0 : share.x);
    fromTop += light * (way.y > 0.0 ? share.y : 0.0);
    fromBelow += light * (way.y > 0.0 ? 0.0 : share.y);
    fromFront += light * (way.z > 0.0 ? share.z : 0.0);
    fromBehind += light * (way.z > 0.0 ? 0.0 : share.z);
}

void around(vec3 top, vec3 sides) {
    fromTop += top;
    fromRight += sides;
    fromLeft += sides;
    fromFront += sides;
    fromBehind += sides;
}

void main() {
    vec2 c = CORNERS[gl_VertexID % 6];
    float wide = Place.w;
    int pose = int(abs(Reel.y) + 0.5);
    float ball = pose == 3 ? 1.0 : 0.0;
    vec3 middle = Place.xyz + vec3(0.0, wide * (1.0 + 2.0 * Crop.w), 0.0);
    vec3 way = normalize(middle);
    // debout, face au joueur ; vu de haut, le cadre se penche vers lui pour ne pas s'aplatir
    vec3 side = cross(way, vec3(0.0, 1.0, 0.0));
    float level = length(side);
    vec3 axisX = level > 0.02 ? side / level : normalize(cross(CamForward.xyz, CamUp.xyz));
    vec3 facing = cross(axisX, way);
    vec3 axisY = normalize(mix(vec3(0.0, 1.0, 0.0), facing, max(ball, 0.85 * smoothstep(0.20, 0.90, -way.y))));
    vec3 axisZ = cross(axisX, axisY);

    float up = c.y + Crop.w;
    vec3 at = Place.xyz + axisX * (c.x * wide) + axisY * (up * 2.0 * wide);
    at += vec3(Reel.z, 0.0, Reel.w) * pow(max(up, 0.0), 1.4);
    gl_Position = ProjMat * ModelViewMat * vec4(at, 1.0);
    // ni plan proche ni plan lointain : la scene est comparee dans le fragment
    gl_Position.z = 0.5 * gl_Position.w;
    if (dot(middle, CamForward.xyz) < -wide * 1.5) {
        gl_Position = vec4(2.0, 2.0, 0.0, 1.0);
    }

    fromRight = fromLeft = fromTop = fromBelow = fromFront = fromBehind = vec3(0.0);
    float mirror = sign(Reel.y);
    axisX *= mirror;
    // le jour et la nuit : la table de lumiere du jeu, celle du terrain autour
    vec3 day = sample_lightmap(Lightmap, ivec2(0, int(Look.y * 240.0 + 0.5))).rgb;
    day *= day;
    // la nuit du jeu est tres bleue ; une fumee grise l'est moins
    day = mix(day, vec3(dot(day, vec3(0.30, 0.55, 0.15))), 0.55);
    vec3 sky = SkyLight.rgb * SkyLight.rgb * day;
    shine(vec3(dot(SunDir.xyz, axisX), dot(SunDir.xyz, axisY), dot(SunDir.xyz, axisZ)), SunColor.rgb * SunColor.rgb * day * 2.1);
    around(sky * 0.42, sky * 0.115);
    fromBelow += GroundLight.rgb * GroundLight.rgb * day * 0.6;
    vec3 lamp = sample_lightmap(Lightmap, ivec2(int(Look.z * 240.0 + 0.5), 0)).rgb;
    lamp *= lamp;
    around(lamp * 0.2, lamp * 0.06);
    fromFront += lamp * 0.4;
    if (Dust.a <= 0.0 && ball < 0.5) {
        // la terre et la poussiere recoivent la lueur du feu
        for (int i = 0; i < Counts.x; i++) {
            vec4 fire = Lights[i * 2];
            vec4 tone = Lights[i * 2 + 1];
            vec3 ray = fire.xyz - middle;
            float far = length(ray);
            float fade = clamp(1.0 - far / fire.w, 0.0, 1.0);
            vec3 light = tone.rgb * (0.30 * fade * fade * tone.a * tone.a / (far * far + tone.a * tone.a));
            ray /= max(far, 0.01);
            shine(vec3(dot(ray, axisX), dot(ray, axisY), dot(ray, axisZ)), light * 0.8);
            around(light * 0.1, light * 0.1);
        }
    }

    place = vec4(c, floor(Look.w * 255.0 + 0.5), Flow);
    world = vec4(at, wide);
    reel = vec4(Reel.x, mirror, float(pose), floor(Look.x * 255.0 + 0.5));
    crop = Crop;
    smoke = Smoke;
    dust = Dust;
}
