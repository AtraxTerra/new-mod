#version 330

#moj_import <ondedechoc:onde.glsl>

// Le decor, mesure une seule fois pour toutes les bouffees qui passeront devant (voir onde_decor).

uniform sampler2D SceneDepth;
uniform sampler2D FarDepth;
uniform sampler2D FarColor;

in vec2 uv;
in vec3 ray;

out vec4 fragColor;

void main() {
    vec3 decor = onde_decor(texture(SceneDepth, uv).r, texture(FarDepth, uv).r, texture(FarColor, uv).a, ray);
    // l'image est en demi-precision : elle s'arrete a 65504
    fragColor = vec4(min(decor.xy, vec2(6.0e4)), decor.z, 1.0);
}
