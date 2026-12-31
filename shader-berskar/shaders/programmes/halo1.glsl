// Au quart de l'image, premiere passe : ce qui eblouit, pour le halo ; et la lumiere que porte l'air, coupee par les ombres.
#include "/lib/reglages.glsl"
#ifdef SOMMET
#include "/programmes/plein_ecran.glsl"
#endif
#ifdef FRAGMENT
#include "/lib/bruit.glsl"
uniform float viewWidth;
uniform float viewHeight;
in vec2 uv;
#ifdef HALO
uniform sampler2D colortex0;
#endif

#ifdef RAYONS_AIR
/* RENDERTARGETS: 2,5 */
layout(location = 0) out vec4 sortie;
layout(location = 1) out vec4 clartes;

uniform sampler2D depthtex0;
uniform sampler2DShadow shadowtex0;
uniform mat4 gbufferProjectionInverse;
uniform mat4 gbufferModelViewInverse;
uniform mat4 shadowModelView;
uniform mat4 shadowProjection;
uniform int isEyeInWater;
uniform vec3 dirLumiere;
uniform float rayonLoin;
uniform float rayonPres;
#include "/lib/ombre_torsion.glsl"
#ifdef CAUSTIQUES
#include "/lib/caustiques.glsl"
#endif

vec3 enOmbre(vec3 pos) {
    vec3 s = mat3(shadowModelView) * pos + shadowModelView[3].xyz;
    return vec3(shadowProjection[0].x * s.x, shadowProjection[1].y * s.y, shadowProjection[2].z * s.z) + shadowProjection[3].xyz;
}

// La part du soleil que l'air recoit entre l'oeil et ce qu'il voit, de 0 a 1.
float dansLAir() {
    float z = texelFetch(depthtex0, ivec2(uv * vec2(viewWidth, viewHeight)), 0).r;
    vec4 p = gbufferProjectionInverse * (vec4(uv, z, 1.0) * 2.0 - 1.0);
    vec3 fin = mat3(gbufferModelViewInverse) * (p.xyz / p.w);
    float loin = length(fin);
    float portee = isEyeInWater == 1 ? 26.0 : shadowDistance * 0.85 * rayonLoin;
    float d = min(loin, portee);
    fin *= d / loin;
    // droit dans le monde, droit dans la carte d'ombres : seuls les deux bouts se calculent
    vec3 a = enOmbre(gbufferModelViewInverse[3].xyz);
    vec3 pas = enOmbre(gbufferModelViewInverse[3].xyz + fin) - a;
    float g = quadrille(gl_FragCoord.xy);
    float somme = 0.0;
    float avant = 0.0;
    for (int k = 0; k < RAYONS_PAS; k++) {
        float t = (float(k) + g) / float(RAYONS_PAS);
        // des pas serres pres de l'oeil, la ou les rayons se decoupent
        float u = t * (0.35 + 0.65 * t);
        float apres = (float(k) + 1.0) / float(RAYONS_PAS);
        apres *= 0.35 + 0.65 * apres;
        float v = texture(shadowtex0, tord(a + pas * u) * 0.5 + 0.5);
#ifdef CAUSTIQUES
        if (isEyeInWater == 1) {
            v *= faisceau(fin * u, dirLumiere);
        }
#endif
        // depuis une piece, ce qui est dehors compte peu : la fenetre ne delave pas le paysage
        somme += v * (apres - avant) * exp(-u * d * rayonPres);
        avant = apres;
    }
    // les premiers metres comptent plus : un rayon se voit aussi dans une piece
    return somme * (1.0 - exp(-d * (isEyeInWater == 1 ? 0.12 : 0.034 / rayonLoin)));
}
#else
/* RENDERTARGETS: 2 */
layout(location = 0) out vec4 sortie;
#endif

void main() {
#ifdef HALO
    vec2 px = 1.0 / vec2(viewWidth, viewHeight);
    // quatre prises lissees : les seize pixels sous celui-ci, sans en sauter un
    vec3 c = textureLod(colortex0, uv + vec2(-px.x, -px.y), 0.0).rgb + textureLod(colortex0, uv + vec2(px.x, -px.y), 0.0).rgb
            + textureLod(colortex0, uv + vec2(-px.x, px.y), 0.0).rgb + textureLod(colortex0, uv + px, 0.0).rgb;
    c = min(c * 0.25, vec3(24.0));
    float l = dot(c, vec3(0.25, 0.60, 0.15));
    sortie = vec4(c * (max(l - 0.85, 0.0) / (l + 0.35)), 1.0);
#else
    sortie = vec4(0.0);
#endif
#ifdef RAYONS_AIR
    clartes = vec4(dansLAir(), 0.0, 0.0, 1.0);
#endif
}
#endif
