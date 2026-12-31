// Ce que tous les sommets calculent : la place dans le monde, la lumiere recue, l'ombre.
uniform mat4 gbufferModelView;
uniform mat4 gbufferModelViewInverse;
#ifdef SOLEIL
uniform vec3 dirLumiere;
#endif

vec3 monde(vec3 vue) {
    return mat3(gbufferModelViewInverse) * vue + gbufferModelViewInverse[3].xyz;
}

vec3 normaleMonde() {
    return normalize(mat3(gbufferModelViewInverse) * (gl_NormalMatrix * gl_Normal));
}

vec2 lumieres() {
    return clamp((gl_TextureMatrix[1] * gl_MultiTexCoord1).xy * 1.0666667 - 0.0333333, 0.0, 1.0);
}

// La part du soleil (ou de la lune) que recoit une face, avant l'ombre.
float face(vec3 n) {
#ifdef SOLEIL
    return max(dot(n, dirLumiere), 0.0);
#else
    return 0.0;
#endif
}
