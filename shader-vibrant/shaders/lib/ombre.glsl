// La carte d'ombres : plus fine pres du joueur, plus lache au loin, en une seule image.

#include "/lib/ombre_torsion.glsl"

// calee sur les pixels des textures, l'ombre se situe fragment par fragment ; sinon, sommet par sommet
#if defined(SOMMET) || defined(OMBRES_PIXELS)
uniform mat4 shadowModelView;
uniform mat4 shadowProjection;

// La place d'un point (relatif au joueur) dans la carte d'ombres, avant torsion : elle s'interpole d'un sommet a l'autre.
vec3 dansOmbre(vec3 pos, vec3 n) {
    float loin = length(pos.xz);
    // un pas vers l'exterieur, d'autant plus grand que les texels le sont
    pos += n * (0.045 + loin * 0.0021);
    vec3 s = mat3(shadowModelView) * pos + shadowModelView[3].xyz;
    return vec3(shadowProjection[0].x * s.x, shadowProjection[1].y * s.y, shadowProjection[2].z * s.z)
            + shadowProjection[3].xyz;
}
#endif

#ifdef FRAGMENT
uniform sampler2DShadow shadowtex0;

float prise(vec2 p, float z) {
    return texture(shadowtex0, vec3(p, z));
}

// 1 au soleil, 0 a l'ombre. Le materiel compare et lisse quatre texels par prise.
float ombre(vec3 s) {
    float bord = max(abs(s.x), abs(s.y));
    if (bord > 0.98) {
        return 1.0;
    }
    vec3 p = tord(s) * 0.5 + 0.5;
    p.z -= 0.00006;
#if OMBRES_DOUCES == 0
    float v = prise(p.xy, p.z);
#elif OMBRES_DOUCES == 1
    const float r = 0.85 / float(shadowMapResolution);
    float v = prise(p.xy + vec2(0.4, 1.0) * r, p.z) + prise(p.xy + vec2(-1.0, 0.4) * r, p.z)
            + prise(p.xy + vec2(-0.4, -1.0) * r, p.z) + prise(p.xy + vec2(1.0, -0.4) * r, p.z);
    v *= 0.25;
#else
    const float r = 2.1 / float(shadowMapResolution);
    float a = grain(gl_FragCoord.xy) * 6.2831853;
    vec2 u = vec2(cos(a), sin(a)) * r;
    vec2 w = vec2(-u.y, u.x);
    float v = prise(p.xy + u * 0.35, p.z) + prise(p.xy - u * 0.60, p.z) + prise(p.xy + w * 0.75, p.z)
            + prise(p.xy - w * 0.90, p.z) + prise(p.xy + (u + w) * 0.70, p.z) + prise(p.xy - (u + w) * 0.45, p.z);
    v /= 6.0;
#endif
    // au bord de la carte, l'ombre s'efface
    return mix(v, 1.0, smoothstep(0.80, 0.98, bord));
}
#endif
