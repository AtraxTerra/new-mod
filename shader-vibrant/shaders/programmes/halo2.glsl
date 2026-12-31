// Au quart de l'image, deuxieme passe : le halo, quatre largeurs d'un coup, prises dans les reductions de l'image ; et les
// rayons du soleil, dans l'air ou en trainee.
#include "/lib/reglages.glsl"
#include "/lib/bruit.glsl"
#ifdef SOMMET
#ifdef RAYONS_IMAGE
uniform mat4 gbufferProjection;
uniform vec3 sunPosition;
uniform float rainStrength;
flat out vec3 soleil;
#endif
#ifdef RAYONS_AIR
uniform mat4 gbufferProjectionInverse;
uniform mat4 gbufferModelViewInverse;
out vec3 regardVers;
#endif
out vec2 uv;
void main() {
    uv = gl_MultiTexCoord0.xy;
    gl_Position = ftransform();
#ifdef RAYONS_IMAGE
    vec4 s = gbufferProjection * vec4(sunPosition, 1.0);
    vec2 p = s.xy / s.w;
    // x, y : le soleil a l'ecran ; z : la force des rayons, nulle s'il est derriere ou loin du cadre
    float hors = max(abs(p.x), abs(p.y));
    soleil = vec3(p * 0.5 + 0.5, s.w > 0.0 ? (1.0 - smoothstep(0.9, 1.6, hors)) * (1.0 - rainStrength) : 0.0);
#endif
#ifdef RAYONS_AIR
    vec4 e = gbufferProjectionInverse * vec4(uv * 2.0 - 1.0, 1.0, 1.0);
    regardVers = mat3(gbufferModelViewInverse) * (e.xyz / e.w);
#endif
}
#endif
#ifdef FRAGMENT
#ifdef HALO
const bool colortex2MipmapEnabled = true;
uniform sampler2D colortex2;
#endif
uniform float viewWidth;
uniform float viewHeight;
in vec2 uv;
#ifdef RAYONS_IMAGE
flat in vec3 soleil;
#endif
#ifdef RAYONS_AIR
uniform sampler2D colortex5;
uniform vec3 dirLumiere;
uniform vec3 lumDirecte;
uniform float rayonAir;
uniform int isEyeInWater;
in vec3 regardVers;
#endif
/* RENDERTARGETS: 3 */
layout(location = 0) out vec4 sortie;

#ifdef HALO
vec3 large(float niveau) {
    vec2 r = exp2(niveau) * 4.0 / vec2(viewWidth, viewHeight);
    return textureLod(colortex2, uv + r * vec2(0.85, 0.35), niveau).rgb + textureLod(colortex2, uv + r * vec2(-0.35, 0.85), niveau).rgb
            + textureLod(colortex2, uv + r * vec2(-0.85, -0.35), niveau).rgb + textureLod(colortex2, uv + r * vec2(0.35, -0.85), niveau).rgb;
}
#endif

void main() {
    vec3 c = vec3(0.0);
#ifdef HALO
    c = (large(0.0) * 0.105 + large(1.0) * 0.075 + large(2.0) * 0.045 + large(3.5) * 0.025) * HALO_FORCE;
#ifdef RAYONS_IMAGE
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
#endif
#ifdef RAYONS_AIR
    // quatre prises, chacune a cheval sur quatre pixels : les seize du quadrille de la premiere passe, en moyenne exacte
    vec2 q = 4.0 / vec2(viewWidth, viewHeight);
    float v = textureLod(colortex5, uv + q * vec2(-1.5, -1.5), 0.0).r + textureLod(colortex5, uv + q * vec2(0.5, -1.5), 0.0).r
            + textureLod(colortex5, uv + q * vec2(-1.5, 0.5), 0.0).r + textureLod(colortex5, uv + q * vec2(0.5, 0.5), 0.0).r;
    // l'air renvoie la lumiere vers l'avant : les rayons se voient surtout du cote du soleil
    float s = dot(normalize(regardVers), dirLumiere);
    float avant = 1.36 - 1.20 * s;
    float phase = 0.09 + 0.30 / (avant * sqrt(avant));
    c += lumDirecte * (isEyeInWater == 1 ? vec3(0.020, 0.150, 0.185) : vec3(rayonAir)) * (v * 0.25 * phase);
#endif
    sortie = vec4(fondu(c, gl_FragCoord.xy), 1.0);
}
#endif
