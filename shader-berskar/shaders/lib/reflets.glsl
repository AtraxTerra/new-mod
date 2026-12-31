// Le reflet du decor dans l'eau : une marche courte dans la profondeur, dans une copie de l'image deux fois plus petite.
uniform sampler2D colortex4;
uniform mat4 gbufferModelView;
uniform mat4 gbufferProjection;
uniform mat4 gbufferProjectionInverse;

vec4 refletEcran(vec3 pos, vec3 r) {
    vec3 o = mat3(gbufferModelView) * pos;
    vec3 dir = mat3(gbufferModelView) * r;
    float pas = 0.35 + length(pos) * 0.045;
    vec3 p = o + dir * pas * (0.4 + 0.8 * grain(gl_FragCoord.xy));
    for (int k = 0; k < 14; k++) {
        vec4 e = gbufferProjection * vec4(p, 1.0);
        vec3 s = e.xyz / e.w * 0.5 + 0.5;
        if (s.x < 0.0 || s.y < 0.0 || s.x > 1.0 || s.y > 1.0 || s.z >= 1.0) {
            break;
        }
        float z = textureLod(depthtex1, s.xy, 0.0).r;
        if (z < s.z && z < 1.0) {
            vec4 q = gbufferProjectionInverse * vec4(s.xy * 2.0 - 1.0, z * 2.0 - 1.0, 1.0);
            float ecart = q.z / q.w - p.z;
            if (ecart < pas * 2.6) {
                vec2 bord = smoothstep(0.0, 0.10, s.xy) * smoothstep(0.0, 0.10, 1.0 - s.xy);
                return vec4(textureLod(colortex4, s.xy, 0.0).rgb, bord.x * bord.y);
            }
        }
        pas *= 1.32;
        p += dir * pas;
    }
    return vec4(0.0);
}
