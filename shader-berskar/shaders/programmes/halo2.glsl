// Le halo, deuxieme passe : quatre largeurs d'un coup, prises dans les reductions de l'image ; et les rayons du soleil.
#include "/lib/reglages.glsl"
#ifdef SOMMET
uniform mat4 gbufferProjection;
uniform vec3 sunPosition;
uniform float rainStrength;
flat out vec3 soleil;
out vec2 uv;
void main() {
    uv = gl_MultiTexCoord0.xy;
    gl_Position = ftransform();
    vec4 s = gbufferProjection * vec4(sunPosition, 1.0);
    vec2 p = s.xy / s.w;
    // x, y : le soleil a l'ecran ; z : la force des rayons, nulle s'il est derriere ou loin du cadre
    float hors = max(abs(p.x), abs(p.y));
    soleil = vec3(p * 0.5 + 0.5, s.w > 0.0 ? (1.0 - smoothstep(0.9, 1.6, hors)) * (1.0 - rainStrength) : 0.0);
}
#endif
#ifdef FRAGMENT
const bool colortex2MipmapEnabled = true;
uniform sampler2D colortex2;
uniform float viewWidth;
uniform float viewHeight;
flat in vec3 soleil;
in vec2 uv;
/* RENDERTARGETS: 3 */
layout(location = 0) out vec4 sortie;

vec3 large(float niveau) {
    vec2 r = exp2(niveau) * 4.0 / vec2(viewWidth, viewHeight);
    return textureLod(colortex2, uv + r * vec2(0.85, 0.35), niveau).rgb + textureLod(colortex2, uv + r * vec2(-0.35, 0.85), niveau).rgb
            + textureLod(colortex2, uv + r * vec2(-0.85, -0.35), niveau).rgb + textureLod(colortex2, uv + r * vec2(0.35, -0.85), niveau).rgb;
}

void main() {
    vec3 c = large(0.0) * 0.105 + large(1.0) * 0.075 + large(2.0) * 0.045 + large(3.5) * 0.025;
#ifdef RAYONS
    if (soleil.z > 0.01) {
        // vers le soleil : ce qui eblouit autour de lui, coupe par ce qui passe devant
        vec2 pas = (soleil.xy - uv) * 0.105;
        vec2 p = uv + pas * 0.5;
        // des prises aussi larges que le pas : elles se touchent, sans grain ni marches
        float niveau = clamp(log2(length(pas * vec2(viewWidth, viewHeight)) * 0.25), 0.0, 5.0);
        vec3 r = vec3(0.0);
        float poids = 1.0;
        for (int k = 0; k < 8; k++) {
            r += textureLod(colortex2, p, niveau).rgb * poids;
            poids *= 0.88;
            p += pas;
        }
        c += min(r, vec3(8.0)) * 0.026 * soleil.z;
    }
#endif
    sortie = vec4(c, 1.0);
}
#endif
