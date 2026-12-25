#version 330

#moj_import <ondedechoc:onde.glsl>

uniform sampler2D Palette; // une ligne par feu, du froid au blanc
uniform sampler2D Decor;   // mesure par decor.fsh
#ifdef SHARP
uniform sampler2D Smoke;   // les films de cette image
#endif

in vec2 corner;
in vec3 world;
flat in vec4 tint;
flat in vec4 look;
flat in vec3 ambient;

out vec4 fragColor;

// les halos s'ajoutent en lumiere lineaire a l'image a part ; le reste, trop fin pour elle, va sur l'ecran
void put(vec3 light, float cover) {
#ifdef SHARP
    fragColor = vec4(light, cover);
#else
    fragColor = vec4(light * light, cover);
#endif
}

vec3 fire(float heat) {
    return texture(Palette, vec2(clamp(heat, 0.004, 0.996), (look.y + 0.5) / 16.0)).rgb;
}

// ce qui reste visible devant le decor, adouci la ou le halo y entre
float clear(float softness) {
#ifdef SHARP
    vec2 at = gl_FragCoord.xy / vec2(textureSize(Decor, 0));
#else
    vec2 at = gl_FragCoord.xy * Screen.zw;
#endif
    vec3 scene = texture(Decor, at).rgb;
    float here = dot(world, CamForward.xyz);
    vec2 open = clamp((scene.xy - here) / max(softness, 0.02), 0.0, 1.0);
    return mix(open.x, open.y, scene.z);
}

void main() {
    float heat = look.x;
    if (look.z < 0.5) {
        float r2 = dot(corner, corner);
        if (r2 > 1.0) discard;
        float fall = (1.0 - r2) * (1.0 - r2);
        float core = exp(-r2 * 9.0) * fall * 0.75 + fall * fall * 0.25;
        put(tint.rgb * heat * core * clear(look.w * 0.35) * 4.0, 0.0);
    } else if (look.z < 1.5) {
        // la tete plus vive que la queue
        float across = 1.0 - abs(corner.x);
        float along = smoothstep(-1.0, 0.7, corner.y) * smoothstep(1.0, 0.8, corner.y);
        float a = across * across * along * tint.a * clear(0.2);
#ifdef SHARP
        // on ne sait pas laquelle est devant : une fumee epaisse cache presque toute l'etincelle
        a *= 1.0 - 0.88 * clamp(texture(Smoke, gl_FragCoord.xy / vec2(textureSize(Decor, 0))).a, 0.0, 1.0);
#endif
        put(fire(heat) * a * (1.2 + 3.0 * heat), 0.0);
    } else {
        vec2 p = abs(corner);
        if (max(p.x, p.y) > 0.82) discard;
        float a = tint.a * clear(0.05);
        put(tint.rgb * ambient * a + fire(heat) * heat * 2.5 * a, a);
    }
}
