#version 330

#moj_import <ondedechoc:onde.glsl>

// Pose la fumee calculee a part sur l'image du jeu. Elle est plus lumineuse que l'ecran ne peut
// montrer : le trop-plein passe vers le blanc, comme sur une pellicule surexposee.

uniform sampler2D Smoke;

in vec2 uv;
in vec3 ray;

out vec4 fragColor;

void main() {
    vec4 c = texture(Smoke, uv);
    if (Soak.a < 0.004 && c.a <= 0.0 && max(c.r, max(c.g, c.b)) <= 0.0) discard;
    vec3 hot = c.rgb * Clock.y;
    float peak = max(hot.r, max(hot.g, hot.b));
    vec3 held = hot / (1.0 + max(peak - 0.75, 0.0));
    float over = clamp((peak - 1.1) * 0.22, 0.0, 0.85);
    held = mix(held, vec3(max(held.r, max(held.g, held.b))), over);
    // pris dans la fumee, on n'en voit que la couleur
    fragColor = vec4(mix(held, Soak.rgb, Soak.a), mix(clamp(c.a, 0.0, 1.0), 1.0, Soak.a));
}
