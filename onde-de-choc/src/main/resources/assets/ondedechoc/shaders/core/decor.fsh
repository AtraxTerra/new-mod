#version 330

#moj_import <ondedechoc:onde.glsl>

// La profondeur du decor tel qu'on le voit : le relief du jeu, celui de Distant Horizons derriere,
// et plus rien la ou le bord du monde charge s'est efface. Les sprites se cachent derriere elle.

uniform sampler2D SceneDepth;
uniform sampler2D FarDepth;
uniform sampler2D FarColor;

in vec2 uv;
in vec3 ray;

out vec4 fragColor;

void main() {
    vec3 decor = onde_decor(texture(SceneDepth, uv).r, texture(FarDepth, uv).r, texture(FarColor, uv).a, ray);
    gl_FragDepth = onde_depth(decor.z > 0.5 ? decor.y : decor.x);
    fragColor = vec4(0.0);
}
