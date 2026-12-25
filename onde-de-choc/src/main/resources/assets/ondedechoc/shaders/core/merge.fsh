#version 330

#moj_import <ondedechoc:onde.glsl>

// Pose les explosions sur l'image du jeu. Elles sont calculees en lumiere lineaire, sans plafond ;
// ici, le trop-plein sature doucement vers le blanc, comme sur une pellicule surexposee.

uniform sampler2D SceneColor;
uniform sampler2D Smoke;

in vec2 uv;
in vec3 ray;

out vec4 fragColor;

vec3 shoulder(vec3 x) {
    return mix(x, 0.65 + 0.35 * (1.0 - exp((0.65 - x) / 0.35)), step(0.65, x));
}

void main() {
    vec4 c = texture(Smoke, uv);
    float force = max(c.a, max(c.r, max(c.g, c.b)));
    if (force < 0.002) discard;
    vec3 scene = texture(SceneColor, uv).rgb;
    vec3 sum = scene * scene * (1.0 - clamp(c.a, 0.0, 1.0)) + max(c.rgb, 0.0);
    // un feu tres vif deborde sur les autres couleurs avant de blanchir
    float peak = max(sum.r, max(sum.g, sum.b));
    sum += vec3(0.0, 0.06, 0.03) * max(peak - 1.0, 0.0);
    fragColor = vec4(sqrt(mix(sum, shoulder(sum), clamp(force * 12.0, 0.0, 1.0))), 1.0);
}
