// Les nuages, a la couleur du soleil et du ciel : ceux du jeu, et ceux de Distant Horizons (LOINTAIN), qui passe aussi par
// ici pour les faisceaux des balises lointaines.
#include "/lib/reglages.glsl"

#ifdef SOMMET
uniform mat4 gbufferModelViewInverse;
out vec4 teinte;
out vec3 pos;
flat out float faisceau;

void main() {
    teinte = gl_Color;
    vec4 vue = gl_ModelViewMatrix * gl_Vertex;
    pos = mat3(gbufferModelViewInverse) * vue.xyz;
    faisceau = 0.0;
#ifdef LOINTAIN
    if (dhMaterialId == DH_BLOCK_ILLUMINATED) {
        faisceau = 1.0;
    } else {
        // les faces, comme le jeu les donne aux siens : dessus clair, dessous sombre
        vec3 n = mat3(gbufferModelViewInverse) * (gl_NormalMatrix * gl_Normal);
        teinte.rgb = vec3(max(teinte.r, max(teinte.g, teinte.b)) * (0.85 + 0.15 * n.y - 0.05 * abs(n.z)));
    }
#endif
    gl_Position = gl_ProjectionMatrix * vue;
}
#endif

#ifdef FRAGMENT
#ifdef SOLEIL
#include "/lib/ciel.glsl"
#if MONDE == PLANETE
uniform float lumCielAir;
#define lumCiel vec3(lumCielAir)
#else
uniform vec3 lumCiel;
#endif
uniform vec3 lumDirecte;
uniform vec3 dirLumiere;
#endif
#ifdef LOINTAIN
uniform float far;
#endif
in vec4 teinte;
in vec3 pos;
flat in float faisceau;

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
    vec3 c = teinte.rgb * teinte.rgb;
    float a = teinte.a;
#ifdef SOLEIL
#ifdef LOINTAIN
    // une balise proche a deja son vrai faisceau
    if (faisceau > 0.5 && dot(pos.xz, pos.xz) < far * far) {
        discard;
    }
#endif
    if (faisceau < 0.5) {
        float d = length(pos);
        vec3 v = pos / d;
        float s = max(dot(v, dirLumiere), 0.0);
        s *= s;
        s *= s;
        // la teinte du jeu ne donne que les faces : la couleur vient du soleil et du ciel
#if MONDE != PLANETE
        c = vec3(max(c.r, max(c.g, c.b)));
#endif
#if STYLE == 1
        // plus blancs que le ciel qui les eclaire
        c *= mix(lumCiel, vec3(dot(lumCiel, vec3(0.3, 0.5, 0.2))), 0.55) * 1.45 + lumDirecte * (0.30 + 0.60 * s * s);
#else
        c *= lumCiel * 1.05 + lumDirecte * (0.28 + 0.60 * s * s);
#endif
#ifdef AIR
        c = mix(c, ciel(vec3(v.x, max(v.y, 0.0), v.z)), 1.0 - exp(-d * d * 0.0000012));
#endif
        a = min(a * 1.08, 0.90);
    } else {
        c *= 2.2;
    }
#endif
    sortie = vec4(c, a);
}
#endif
